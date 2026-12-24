package com.finpulse.feature.transactions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.core.model.SyncStatus
import com.finpulse.core.model.TransactionDetails
import com.finpulse.core.model.TransactionType
import com.finpulse.core.ui.component.CategoryIcon
import com.finpulse.core.ui.component.EmptyState
import com.finpulse.core.ui.component.hexToColor
import com.finpulse.core.ui.theme.ExpenseRed
import com.finpulse.core.ui.theme.IncomeGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsListScreen(
    onEditTransaction: (Long) -> Unit,
    viewModel: TransactionsListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val transactions = viewModel.transactions.collectAsLazyPagingItems()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Операции") }) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Поиск по комментарию или категории") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Очистить")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )

            FilterRow(state = state, viewModel = viewModel)

            val isEmpty = transactions.itemCount == 0
            when {
                transactions.loadState.refresh is LoadState.Loading && isEmpty -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                isEmpty -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            icon = Icons.Rounded.ReceiptLong,
                            title = if (state.query.isBlank() && !state.hasActiveFilters) {
                                "Операций пока нет"
                            } else {
                                "Ничего не найдено"
                            },
                            subtitle = if (state.query.isBlank() && !state.hasActiveFilters) {
                                "Добавьте первую операцию кнопкой «+» на главном экране"
                            } else {
                                "Попробуйте изменить запрос или сбросить фильтры"
                            },
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(
                            count = transactions.itemCount,
                            key = { index ->
                                when (val row = transactions.peek(index)) {
                                    is TransactionListRow.Item -> "tx_${row.details.transaction.id}"
                                    is TransactionListRow.Header -> "header_${row.dayKey}"
                                    null -> "placeholder_$index"
                                }
                            },
                        ) { index ->
                            when (val row = transactions[index]) {
                                is TransactionListRow.Header -> DayHeader(row.label)
                                is TransactionListRow.Item -> TransactionRowItem(
                                    details = row.details,
                                    onClick = { onEditTransaction(row.details.transaction.id) },
                                )

                                null -> Unit
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(state: TransactionsUiState, viewModel: TransactionsListViewModel) {
    var accountMenu by remember { mutableStateOf(false) }
    var categoryMenu by remember { mutableStateOf(false) }

    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Box {
                FilterChip(
                    selected = state.selectedAccountId != null,
                    onClick = { accountMenu = true },
                    label = {
                        Text(
                            state.accounts.firstOrNull { it.id == state.selectedAccountId }?.name
                                ?: "Все счета",
                        )
                    },
                )
                DropdownMenu(expanded = accountMenu, onDismissRequest = { accountMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Все счета") },
                        onClick = {
                            viewModel.onAccountFilter(null)
                            accountMenu = false
                        },
                    )
                    state.accounts.forEach { account ->
                        DropdownMenuItem(
                            text = { Text(account.name) },
                            onClick = {
                                viewModel.onAccountFilter(account.id)
                                accountMenu = false
                            },
                        )
                    }
                }
            }
        }
        item {
            Box {
                FilterChip(
                    selected = state.selectedCategoryId != null,
                    onClick = { categoryMenu = true },
                    label = {
                        Text(
                            state.categories.firstOrNull { it.id == state.selectedCategoryId }?.title
                                ?: "Все категории",
                        )
                    },
                )
                DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Все категории") },
                        onClick = {
                            viewModel.onCategoryFilter(null)
                            categoryMenu = false
                        },
                    )
                    state.categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.title) },
                            onClick = {
                                viewModel.onCategoryFilter(category.id)
                                categoryMenu = false
                            },
                        )
                    }
                }
            }
        }
        item {
            FilterChip(
                selected = state.selectedType == null,
                onClick = { viewModel.onTypeFilter(null) },
                label = { Text("Все типы") },
            )
        }
        item {
            FilterChip(
                selected = state.selectedType == TransactionType.EXPENSE,
                onClick = { viewModel.onTypeFilter(TransactionType.EXPENSE) },
                label = { Text("Расходы") },
            )
        }
        item {
            FilterChip(
                selected = state.selectedType == TransactionType.INCOME,
                onClick = { viewModel.onTypeFilter(TransactionType.INCOME) },
                label = { Text("Доходы") },
            )
        }
        item {
            FilterChip(
                selected = state.selectedType == TransactionType.TRANSFER,
                onClick = { viewModel.onTypeFilter(TransactionType.TRANSFER) },
                label = { Text("Переводы") },
            )
        }
        if (state.hasActiveFilters) {
            item {
                FilterChip(
                    selected = false,
                    onClick = viewModel::clearFilters,
                    label = { Text("Сбросить") },
                )
            }
        }
    }
}

@Composable
private fun DayHeader(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
    )
}

@Composable
private fun TransactionRowItem(details: TransactionDetails, onClick: () -> Unit) {
    val tx = details.transaction
    val color = hexToColor(details.categoryColor ?: details.accountColor)
    val iconName = details.categoryIcon ?: if (tx.type == TransactionType.TRANSFER) "wallet" else "other"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CategoryIcon(iconName = iconName, color = color)
        Column(Modifier.weight(1f)) {
            Text(
                text = if (tx.type == TransactionType.TRANSFER) "Перевод" else details.categoryTitle ?: "Без категории",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(details.accountName)
                    if (tx.type == TransactionType.TRANSFER && details.transferAccountName != null) {
                        append(" → ${details.transferAccountName}")
                    }
                    if (tx.note.isNotBlank()) append(" · ${tx.note}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            val (prefix, amountColor) = when (tx.type) {
                TransactionType.INCOME -> "+" to IncomeGreen
                TransactionType.EXPENSE -> "\u2212" to ExpenseRed
                TransactionType.TRANSFER -> "" to MaterialTheme.colorScheme.onSurface
            }
            Text(
                text = prefix + MoneyFormatter.format(tx.amount, details.accountCurrency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = amountColor,
                maxLines = 1,
            )
            if (tx.syncStatus == SyncStatus.PENDING) {
                Text(
                    text = "не синхронизировано",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
