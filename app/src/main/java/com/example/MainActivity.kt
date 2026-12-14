package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.FridgeTab
import com.example.ui.FridgeViewModel
import com.example.ui.components.HeroHeaderWithStats
import com.example.ui.screens.AddEditFoodScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.RecipesScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.FridgeSmartTheme

private data class NavTabMeta(
    val tab: FridgeTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navTabs = listOf(
    NavTabMeta(
        tab = FridgeTab.INVENTORY,
        labelRes = R.string.tab_inventory,
        selectedIcon = Icons.Rounded.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        testTag = "nav_tab_inventory"
    ),
    NavTabMeta(
        tab = FridgeTab.ADD,
        labelRes = R.string.tab_add,
        selectedIcon = Icons.Rounded.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircleOutline,
        testTag = "nav_tab_add"
    ),
    NavTabMeta(
        tab = FridgeTab.RECIPES,
        labelRes = R.string.tab_recipes,
        selectedIcon = Icons.Rounded.RestaurantMenu,
        unselectedIcon = Icons.Outlined.RestaurantMenu,
        testTag = "nav_tab_recipes"
    ),
    NavTabMeta(
        tab = FridgeTab.STATS,
        labelRes = R.string.tab_stats,
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_tab_stats"
    )
)

class MainActivity : ComponentActivity() {
    private val viewModel: FridgeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FridgeSmartTheme {
                FridgeSmartApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FridgeSmartApp(viewModel: FridgeViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back from secondary tabs returns to Inventory
    BackHandler(enabled = uiState.currentTab != FridgeTab.INVENTORY) {
        if (uiState.currentTab == FridgeTab.ADD && uiState.formState.isEditing) {
            viewModel.cancelEdit()
        } else {
            viewModel.selectTab(FridgeTab.INVENTORY)
        }
    }

    val header: @Composable () -> Unit = {
        HeroHeaderWithStats(
            totalCount = uiState.totalActiveCount,
            priorityCount = uiState.priorityCount,
            expiredCount = uiState.expiredCount,
            activeFilter = uiState.statusFilter,
            isOnInventoryTab = uiState.currentTab == FridgeTab.INVENTORY,
            onStatClick = { filter -> viewModel.applyQuickStatusFilter(filter) }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    navTabs.forEach { item ->
                        val selected = uiState.currentTab == item.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    containerColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    TabContentHost(
                        uiState = uiState,
                        viewModel = viewModel,
                        header = header,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    )
                }
            }
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 3.dp
                    ) {
                        navTabs.forEach { item ->
                            val selected = uiState.currentTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                TabContentHost(
                    uiState = uiState,
                    viewModel = viewModel,
                    header = header,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun TabContentHost(
    uiState: com.example.ui.FridgeUiState,
    viewModel: FridgeViewModel,
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = uiState.currentTab,
        animationSpec = tween(durationMillis = 180),
        label = "tab_crossfade",
        modifier = modifier
    ) { tab ->
        when (tab) {
            FridgeTab.INVENTORY -> InventoryScreen(
                uiState = uiState,
                headerContent = header,
                onSearchChange = viewModel::updateSearchQuery,
                onStatusFilterChange = viewModel::updateStatusFilter,
                onCategoryFilterToggle = viewModel::toggleCategoryFilter,
                onAddClick = viewModel::startAddFood,
                onEditClick = viewModel::startEditFood,
                onMarkUsed = viewModel::markUsed,
                onDelete = viewModel::deleteFood
            )

            FridgeTab.ADD -> AddEditFoodScreen(
                formState = uiState.formState,
                headerContent = header,
                onNameChange = viewModel::updateFormName,
                onQuantityChange = viewModel::updateFormQuantity,
                onCategoryChange = viewModel::updateFormCategory,
                onAddedDateChange = viewModel::updateFormAddedDate,
                onExpiryDateChange = viewModel::updateFormExpiryDate,
                onQuickExpiryOffset = viewModel::setQuickExpiryOffset,
                onNoteChange = viewModel::updateFormNote,
                onSubmit = viewModel::submitForm,
                onReset = viewModel::resetForm,
                onCancelEdit = viewModel::cancelEdit
            )

            FridgeTab.RECIPES -> RecipesScreen(
                uiState = uiState,
                headerContent = header,
                onInputChange = viewModel::updateRecipeInput,
                onToggleIngredient = viewModel::toggleIngredientInInput,
                onUseAllPantry = viewModel::useAllPantryIngredients,
                onSuggestClick = viewModel::suggestRecipes
            )

            FridgeTab.STATS -> StatsScreen(
                uiState = uiState,
                headerContent = header,
                onExportToUri = viewModel::exportBackupToUri,
                onPrepareImportFromUri = viewModel::prepareImportFromUri,
                onConfirmImport = viewModel::confirmImport,
                onDismissImport = viewModel::dismissImport,
                onRestoreUsedItem = viewModel::restoreFood,
                onDeleteItem = viewModel::deleteFood
            )
        }
    }
}
