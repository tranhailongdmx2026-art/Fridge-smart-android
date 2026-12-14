package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppDatabase
import com.example.data.ExpiryStatus
import com.example.data.FoodCategory
import com.example.data.FoodItem
import com.example.data.FoodRepository
import com.example.data.InventoryFilter
import com.example.data.RecipeCatalog
import com.example.data.RecipeMatchResult
import com.example.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.Locale

enum class FridgeTab {
    INVENTORY,
    ADD,
    RECIPES,
    STATS
}

data class FoodFormState(
    val editingId: String? = null,
    val name: String = "",
    val quantity: String = "",
    val category: String = FoodCategory.PRODUCE.displayName,
    val added: String = DateUtils.todayIso(),
    val expiry: String = DateUtils.addDays(DateUtils.todayIso(), 3),
    val note: String = "",
    val nameError: Boolean = false
) {
    val isEditing: Boolean get() = editingId != null
}

data class CategoryCount(
    val category: FoodCategory,
    val count: Int
)

data class FridgeUiState(
    val currentTab: FridgeTab = FridgeTab.INVENTORY,
    val searchQuery: String = "",
    val statusFilter: InventoryFilter = InventoryFilter.ALL,
    val categoryFilter: String? = null,
    val activeItems: List<FoodItem> = emptyList(),
    val filteredItems: List<FoodItem> = emptyList(),
    val usedItems: List<FoodItem> = emptyList(),
    val totalActiveCount: Int = 0,
    val priorityCount: Int = 0,
    val expiredCount: Int = 0,
    val okCount: Int = 0,
    val usedCount: Int = 0,
    val categoryCounts: List<CategoryCount> = emptyList(),
    val formState: FoodFormState = FoodFormState(),
    val recipeInput: String = "",
    val recipeSearched: Boolean = false,
    val recipeMatches: List<RecipeMatchResult> = emptyList(),
    val pendingImportItems: List<FoodItem>? = null,
    val isLoading: Boolean = true
)

private data class LocalUiInputs(
    val currentTab: FridgeTab = FridgeTab.INVENTORY,
    val searchQuery: String = "",
    val statusFilter: InventoryFilter = InventoryFilter.ALL,
    val categoryFilter: String? = null,
    val formState: FoodFormState = FoodFormState(),
    val recipeInput: String = "",
    val recipeSearched: Boolean = false,
    val recipeMatches: List<RecipeMatchResult> = emptyList(),
    val pendingImportItems: List<FoodItem>? = null
)

class FridgeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FoodRepository(AppDatabase.getInstance(application).foodDao())
    private val viLocale = Locale("vi", "VN")
    private val localInputs = MutableStateFlow(LocalUiInputs())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<FridgeUiState> = combine(
        repository.allItems,
        localInputs
    ) { allItems, inputs ->
        val today = DateUtils.todayIso()
        val active = allItems
            .filter { !it.used }
            .sortedWith(
                compareByDescending<FoodItem> { DateUtils.expiryStatus(it.expiry, today).priority }
                    .thenBy { DateUtils.daysLeft(it.expiry, today) }
                    .thenBy { it.name.lowercase(viLocale) }
            )
        val used = allItems.filter { it.used }

        val expired = active.count { DateUtils.expiryStatus(it.expiry, today) == ExpiryStatus.LATE }
        val priority = active.count { DateUtils.expiryStatus(it.expiry, today) == ExpiryStatus.SOON }
        val ok = active.count { DateUtils.expiryStatus(it.expiry, today) == ExpiryStatus.OK }

        val queryLower = inputs.searchQuery.trim().lowercase(viLocale)
        val queryNorm = RecipeCatalog.normalize(inputs.searchQuery)

        val filtered = active.filter { item ->
            val matchesQuery = queryLower.isEmpty() ||
                item.name.lowercase(viLocale).contains(queryLower) ||
                RecipeCatalog.normalize(item.name).contains(queryNorm) ||
                item.note.lowercase(viLocale).contains(queryLower)

            val matchesStatus = when (inputs.statusFilter) {
                InventoryFilter.ALL -> true
                InventoryFilter.SOON -> DateUtils.expiryStatus(item.expiry, today) == ExpiryStatus.SOON
                InventoryFilter.LATE -> DateUtils.expiryStatus(item.expiry, today) == ExpiryStatus.LATE
                InventoryFilter.OK -> DateUtils.expiryStatus(item.expiry, today) == ExpiryStatus.OK
            }

            val matchesCategory = inputs.categoryFilter == null ||
                item.category.equals(inputs.categoryFilter, ignoreCase = true)

            matchesQuery && matchesStatus && matchesCategory
        }

        val categoryCounts = FoodCategory.entries.map { cat ->
            CategoryCount(
                category = cat,
                count = active.count { FoodCategory.fromDisplayName(it.category) == cat }
            )
        }

        FridgeUiState(
            currentTab = inputs.currentTab,
            searchQuery = inputs.searchQuery,
            statusFilter = inputs.statusFilter,
            categoryFilter = inputs.categoryFilter,
            activeItems = active,
            filteredItems = filtered,
            usedItems = used,
            totalActiveCount = active.size,
            priorityCount = priority,
            expiredCount = expired,
            okCount = ok,
            usedCount = used.size,
            categoryCounts = categoryCounts,
            formState = inputs.formState,
            recipeInput = inputs.recipeInput,
            recipeSearched = inputs.recipeSearched,
            recipeMatches = inputs.recipeMatches,
            pendingImportItems = inputs.pendingImportItems,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FridgeUiState()
    )

    fun selectTab(tab: FridgeTab) {
        localInputs.update { it.copy(currentTab = tab) }
    }

    fun applyQuickStatusFilter(filter: InventoryFilter) {
        localInputs.update {
            val nextFilter = if (it.statusFilter == filter && filter != InventoryFilter.ALL && it.currentTab == FridgeTab.INVENTORY) {
                InventoryFilter.ALL
            } else {
                filter
            }
            it.copy(
                currentTab = FridgeTab.INVENTORY,
                statusFilter = nextFilter
            )
        }
    }

    fun updateSearchQuery(query: String) {
        localInputs.update { it.copy(searchQuery = query) }
    }

    fun updateStatusFilter(filter: InventoryFilter) {
        localInputs.update { it.copy(statusFilter = filter) }
    }

    fun toggleCategoryFilter(categoryName: String) {
        localInputs.update {
            val next = if (it.categoryFilter == categoryName) null else categoryName
            it.copy(categoryFilter = next)
        }
    }

    fun startAddFood() {
        localInputs.update {
            it.copy(
                formState = FoodFormState(),
                currentTab = FridgeTab.ADD
            )
        }
    }

    fun startEditFood(item: FoodItem) {
        localInputs.update {
            it.copy(
                formState = FoodFormState(
                    editingId = item.id,
                    name = item.name,
                    quantity = item.quantity,
                    category = item.category,
                    added = item.added,
                    expiry = item.expiry,
                    note = item.note,
                    nameError = false
                ),
                currentTab = FridgeTab.ADD
            )
        }
    }

    fun updateFormName(name: String) {
        localInputs.update {
            it.copy(formState = it.formState.copy(name = name.take(60), nameError = false))
        }
    }

    fun updateFormQuantity(quantity: String) {
        localInputs.update {
            it.copy(formState = it.formState.copy(quantity = quantity.take(40)))
        }
    }

    fun updateFormCategory(category: String) {
        localInputs.update {
            it.copy(formState = it.formState.copy(category = category))
        }
    }

    fun updateFormAddedDate(isoDate: String) {
        localInputs.update {
            it.copy(formState = it.formState.copy(added = isoDate))
        }
    }

    fun updateFormExpiryDate(isoDate: String) {
        localInputs.update {
            it.copy(formState = it.formState.copy(expiry = isoDate))
        }
    }

    fun setQuickExpiryOffset(daysFromAdded: Int) {
        localInputs.update {
            val expiry = DateUtils.addDays(it.formState.added, daysFromAdded)
            it.copy(formState = it.formState.copy(expiry = expiry))
        }
    }

    fun updateFormNote(note: String) {
        localInputs.update {
            it.copy(formState = it.formState.copy(note = note.take(120)))
        }
    }

    fun resetForm() {
        localInputs.update {
            it.copy(formState = FoodFormState())
        }
    }

    fun cancelEdit() {
        localInputs.update {
            it.copy(
                formState = FoodFormState(),
                currentTab = FridgeTab.INVENTORY
            )
        }
    }

    /**
     * Validates the form and saves. Returns true if confirmation dialog for expiry < added is needed.
     */
    fun submitForm(bypassDateConfirm: Boolean = false): Boolean {
        val form = localInputs.value.formState
        val trimmedName = form.name.trim()
        if (trimmedName.isEmpty()) {
            localInputs.update { it.copy(formState = form.copy(nameError = true)) }
            return false
        }
        if (!bypassDateConfirm && form.expiry < form.added) {
            return true
        }

        val existingUsed = if (form.editingId != null) {
            uiState.value.activeItems.firstOrNull { it.id == form.editingId }?.used
                ?: uiState.value.usedItems.firstOrNull { it.id == form.editingId }?.used
                ?: false
        } else {
            false
        }

        val isEditing = form.editingId != null
        val item = FoodItem(
            id = form.editingId ?: System.currentTimeMillis().toString(),
            name = trimmedName,
            quantity = form.quantity.trim(),
            category = form.category,
            added = form.added,
            expiry = form.expiry,
            note = form.note.trim(),
            used = existingUsed
        )

        viewModelScope.launch {
            repository.saveItem(item)
            val msgRes = if (isEditing) R.string.msg_food_updated else R.string.msg_food_saved
            emitMessage(msgRes)
            localInputs.update {
                it.copy(
                    formState = FoodFormState(),
                    currentTab = FridgeTab.INVENTORY
                )
            }
        }
        return false
    }

    fun markUsed(id: String) {
        viewModelScope.launch {
            repository.setUsed(id, true)
            emitMessage(R.string.msg_food_used)
        }
    }

    fun restoreFood(id: String) {
        viewModelScope.launch {
            repository.setUsed(id, false)
            emitMessage(R.string.msg_food_restored)
        }
    }

    fun deleteFood(id: String) {
        viewModelScope.launch {
            repository.deleteById(id)
            emitMessage(R.string.msg_food_deleted)
        }
    }

    fun updateRecipeInput(input: String) {
        localInputs.update { it.copy(recipeInput = input) }
    }

    fun toggleIngredientInInput(ingredient: String) {
        val current = localInputs.value.recipeInput
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableList()

        val existingIdx = current.indexOfFirst {
            it.equals(ingredient, ignoreCase = true) ||
                RecipeCatalog.normalize(it) == RecipeCatalog.normalize(ingredient)
        }
        if (existingIdx >= 0) {
            current.removeAt(existingIdx)
        } else {
            current.add(ingredient)
        }

        val updated = current.joinToString(", ")
        localInputs.update {
            it.copy(
                recipeInput = updated,
                recipeMatches = if (updated.isBlank()) emptyList() else RecipeCatalog.findMatches(updated),
                recipeSearched = updated.isNotBlank()
            )
        }
    }

    fun useAllPantryIngredients() {
        val ingredients = uiState.value.activeItems
            .map { it.name.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { RecipeCatalog.normalize(it) }
        val joined = ingredients.joinToString(", ")
        localInputs.update {
            it.copy(
                recipeInput = joined,
                recipeMatches = RecipeCatalog.findMatches(joined),
                recipeSearched = true
            )
        }
    }

    fun suggestRecipes() {
        val input = localInputs.value.recipeInput
        val matches = RecipeCatalog.findMatches(input)
        localInputs.update {
            it.copy(
                recipeMatches = matches,
                recipeSearched = true
            )
        }
    }

    fun exportBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repository.exportToJson()
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        OutputStreamWriter(stream, Charsets.UTF_8).use { writer ->
                            writer.write(json)
                        }
                    } ?: error("Cannot open output stream")
                }
            }
            if (result.isSuccess) {
                emitMessage(R.string.msg_export_success)
            } else {
                emitMessage(R.string.msg_export_error)
            }
        }
    }

    fun prepareImportFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val parsedResult = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)?.use { stream ->
                        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
                    } ?: error("Cannot open input stream")
                    repository.parseFromJson(text).getOrThrow()
                }
            }
            parsedResult.onSuccess { items ->
                localInputs.update { it.copy(pendingImportItems = items) }
            }.onFailure {
                emitMessage(R.string.msg_import_invalid)
            }
        }
    }

    fun confirmImport() {
        val pending = localInputs.value.pendingImportItems ?: return
        viewModelScope.launch {
            repository.replaceAll(pending)
            localInputs.update { it.copy(pendingImportItems = null) }
            emitMessage(R.string.msg_import_success)
        }
    }

    fun dismissImport() {
        localInputs.update { it.copy(pendingImportItems = null) }
    }

    private fun emitMessage(resId: Int) {
        _events.tryEmit(getApplication<Application>().getString(resId))
    }
}
