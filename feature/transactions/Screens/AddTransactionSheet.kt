package com.finpulse.feature.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finpulse.core.model.Account
import com.finpulse.core.model.Category
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.TransactionType
import com.finpulse.core.ui.component.CategoryIcon
import com.finpulse.core.ui.component.NumPadView
import com.finpulse.core.ui.component.hexToColor
import com.finpulse.core.ui.theme.ExpenseRed
import com.finpulse.core.ui.theme.IncomeGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    transactionId: Long? = null,
    onDismiss: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(transactionId) { viewModel.start(transactionId) }
    LaunchedEffect(state.saved) { if (state.saved) onDismiss() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (state.isEditing) "Редактирование" else "Новая операция",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                if (state.isEditing) {
                    IconButton(onClick = viewModel::delete, enabled = !state.isSaving) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Удалить",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Закрыть")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TypeChip("Расход", state.type == TransactionType.EXPENSE, Modifier.weight(1f)) {
                    viewModel.onTypeChange(TransactionType.EXPENSE)
                }
                TypeChip("Доход", state.type == TransactionType.INCOME, Modifier.weight(1f)) {
                    viewModel.onTypeChange(TransactionType.INCOME)
                }
                TypeChip("Перевод", state.type == TransactionType.TRANSFER, Modifier.weight(1f)) {
                    viewModel.onTypeChange(TransactionType.TRANSFER)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (state.type != TransactionType.TRANSFER) {
                    FieldLabel("Категория")
                    if (state.filteredCategories.isEmpty()) {
                        Text(
                            text = "Категории загружаются…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.filteredCategories, key = { it.id }) { category ->
                                CategoryChip(
                                    category = category,
                                    selected = category.id == state.selectedCategoryId,
                                    onClick = { viewModel.onCategorySelect(category.id) },
                                )
                            }
                        }
                    }
                }

                FieldLabel(if (state.type == TransactionType.TRANSFER) "Откуда" else "Счёт")
                AccountChips(
                    accounts = state.accounts,
                    selectedId = state.selectedAccountId,
                    onSelect = viewModel::onAccountSelect,
                )

                if (state.type == TransactionType.TRANSFER) {
                    FieldLabel("Куда")
                    AccountChips(
                        accounts = state.accounts.filter { it.id != state.selectedAccountId },
                        selectedId = state.transferAccountId,
                        onSelect = viewModel::onTransferAccountSelect,
                    )
                }

                FieldLabel("Комментарий")
                OutlinedTextField(
                    value = state.note,
                    onValueChange = viewModel::onNoteChange,
                    placeholder = { Text("Например, «Пятёрочка»") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving,
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = DateTimeUtils.dateTime(state.timestamp),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { showDatePicker = true }) { Text("Изменить") }
                }

                state.error?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = "Сумма",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = "${state.amountInput.ifEmpty { "0" }} ${state.currency.symbol}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = when (state.type) {
                    TransactionType.INCOME -> IncomeGreen
                    TransactionType.EXPENSE -> ExpenseRed
                    TransactionType.TRANSFER -> MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )

            NumPadView(
                amount = state.amountInput,
                onAmountChange = viewModel::onAmountChange,
                doneLabel = if (state.isEditing) "Сохранить" else "Добавить",
                doneEnabled = !state.isSaving && state.amountInput.isNotBlank(),
                onDone = viewModel::save,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateTimeUtils.localDateToPickerUtc(state.timestamp),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val selected = datePickerState.selectedDateMillis
                    if (selected != null) {
                        val oldDayStart = DateTimeUtils.pickerUtcToLocalStart(
                            DateTimeUtils.localDateToPickerUtc(state.timestamp),
                        )
                        val newDayStart = DateTimeUtils.pickerUtcToLocalStart(selected)
                        viewModel.onDateSelect(newDayStart + (state.timestamp - oldDayStart))
                    }
                    showDatePicker = false
                }) { Text("Готово") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun TypeChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
        modifier = modifier,
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun CategoryChip(category: Category, selected: Boolean, onClick: () -> Unit) {
    val color = hexToColor(category.colorHex)
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .border(1.5.dp, if (selected) color else Color.Transparent, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CategoryIcon(iconName = category.iconName, color = color, size = 28.dp)
        Text(text = category.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
    }
}

@Composable
private fun AccountChips(accounts: List<Account>, selectedId: Long?, onSelect: (Long) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(accounts, key = { it.id }) { account ->
            val selected = account.id == selectedId
            val color = hexToColor(account.colorHex)
            val shape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .clip(shape)
                    .background(if (selected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .border(1.5.dp, if (selected) color else Color.Transparent, shape)
                    .clickable { onSelect(account.id) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(10.dp).background(color, CircleShape))
                Text(text = account.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            }
        }
    }
}
