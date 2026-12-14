package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FoodCategory
import com.example.ui.FoodFormState
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.NoticeBanner
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalFridgeColors
import com.example.util.DateUtils

private enum class DateFieldTarget { ADDED, EXPIRY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditFoodScreen(
    formState: FoodFormState,
    headerContent: @Composable () -> Unit,
    onNameChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAddedDateChange: (String) -> Unit,
    onExpiryDateChange: (String) -> Unit,
    onQuickExpiryOffset: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmit: (bypassDateConfirm: Boolean) -> Boolean,
    onReset: () -> Unit,
    onCancelEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalFridgeColors.current
    var categoryExpanded by remember { mutableStateOf(false) }
    var activeDatePicker by remember { mutableStateOf<DateFieldTarget?>(null) }
    var showExpiryWarningDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                headerContent()
            }

            item(key = "form_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp,
                    border = BorderStroke(1.dp, extended.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(
                                    if (formState.isEditing) R.string.form_title_edit
                                    else R.string.form_title_add
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (formState.isEditing) {
                                TextButton(
                                    onClick = onCancelEdit,
                                    modifier = Modifier.testTag("cancel_edit_button")
                                ) {
                                    Text(stringResource(R.string.btn_cancel_edit))
                                }
                            }
                        }

                        // Name field
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.field_name_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = formState.name,
                                onValueChange = onNameChange,
                                placeholder = { Text(stringResource(R.string.field_name_placeholder)) },
                                isError = formState.nameError,
                                supportingText = if (formState.nameError) {
                                    { Text(stringResource(R.string.field_name_error)) }
                                } else {
                                    { Text("${formState.name.length}/60") }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = formFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("food_name_input")
                            )
                        }

                        // Quantity & Category
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.field_quantity_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                OutlinedTextField(
                                    value = formState.quantity,
                                    onValueChange = onQuantityChange,
                                    placeholder = { Text(stringResource(R.string.field_quantity_placeholder)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = formFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("food_quantity_input")
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.field_category_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                ExposedDropdownMenuBox(
                                    expanded = categoryExpanded,
                                    onExpandedChange = { categoryExpanded = it }
                                ) {
                                    val selectedCategory = FoodCategory.fromDisplayName(formState.category)
                                    OutlinedTextField(
                                        value = formState.category,
                                        onValueChange = {},
                                        readOnly = true,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = categoryIcon(selectedCategory),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = formFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                            .testTag("food_category_dropdown")
                                    )
                                    ExposedDropdownMenu(
                                        expanded = categoryExpanded,
                                        onDismissRequest = { categoryExpanded = false }
                                    ) {
                                        FoodCategory.entries.forEach { category ->
                                            DropdownMenuItem(
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = categoryIcon(category),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                },
                                                text = { Text(category.displayName) },
                                                onClick = {
                                                    onCategoryChange(category.displayName)
                                                    categoryExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Dates row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DatePickerField(
                                label = stringResource(R.string.field_added_label),
                                displayValue = DateUtils.formatVi(formState.added),
                                icon = Icons.Outlined.CalendarToday,
                                onClick = { activeDatePicker = DateFieldTarget.ADDED },
                                testTag = "food_added_date_button",
                                modifier = Modifier.weight(1f)
                            )
                            DatePickerField(
                                label = stringResource(R.string.field_expiry_label),
                                displayValue = DateUtils.formatVi(formState.expiry),
                                icon = Icons.Outlined.EventAvailable,
                                onClick = { activeDatePicker = DateFieldTarget.EXPIRY },
                                testTag = "food_expiry_date_button",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Quick expiry suggestions
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.quick_expiry_label),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(2, 5, 7, 14).forEach { days ->
                                    AssistChip(
                                        onClick = { onQuickExpiryOffset(days) },
                                        label = { Text("+$days ngày") },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("quick_expiry_${days}d")
                                    )
                                }
                            }
                        }

                        // Note field
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.field_note_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = formState.note,
                                onValueChange = onNoteChange,
                                placeholder = { Text(stringResource(R.string.field_note_placeholder)) },
                                supportingText = { Text("${formState.note.length}/120") },
                                maxLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                colors = formFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("food_note_input")
                            )
                        }

                        // Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val needsConfirm = onSubmit(false)
                                    if (needsConfirm) {
                                        showExpiryWarningDialog = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(50.dp)
                                    .testTag("save_food_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (formState.isEditing) R.string.btn_update_food
                                        else R.string.btn_save_food
                                    ),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Button(
                                onClick = onReset,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extended.secondaryButtonBg,
                                    contentColor = extended.secondaryButtonFg
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("reset_form_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.btn_reset_form),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        NoticeBanner(text = stringResource(R.string.add_notice))
                    }
                }
            }
        }
    }

    activeDatePicker?.let { target ->
        val initialIso = if (target == DateFieldTarget.ADDED) formState.added else formState.expiry
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.isoToUtcPickerMillis(initialIso)
        )
        DatePickerDialog(
            onDismissRequest = { activeDatePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val pickedIso = DateUtils.utcPickerMillisToIso(millis)
                            if (target == DateFieldTarget.ADDED) {
                                onAddedDateChange(pickedIso)
                            } else {
                                onExpiryDateChange(pickedIso)
                            }
                        }
                        activeDatePicker = null
                    },
                    modifier = Modifier.testTag("date_picker_confirm")
                ) {
                    Text(stringResource(R.string.dialog_pick_date_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDatePicker = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showExpiryWarningDialog) {
        ConfirmationDialog(
            title = stringResource(R.string.dialog_confirm_expiry_title),
            message = stringResource(R.string.dialog_confirm_expiry_body),
            confirmText = stringResource(R.string.dialog_confirm_save),
            onConfirm = {
                showExpiryWarningDialog = false
                onSubmit(true)
            },
            onDismiss = { showExpiryWarningDialog = false }
        )
    }
}

@Composable
private fun DatePickerField(
    label: String,
    displayValue: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
                .clickable(onClick = onClick)
        ) {
            OutlinedTextField(
                value = displayValue,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(R.string.cd_pick_date),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                    disabledLeadingIconColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline
)
