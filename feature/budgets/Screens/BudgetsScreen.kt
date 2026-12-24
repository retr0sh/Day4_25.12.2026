package com.finpulse.feature.budgets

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finpulse.core.model.BudgetState
import com.finpulse.core.model.BudgetStatus
import com.finpulse.core.model.Currency
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.core.ui.component.CategoryIcon
import com.finpulse.core.ui.component.EmptyState
import com.finpulse.core.ui.component.FinPulseCard
import com.finpulse.core.ui.component.hexToColor
import com.finpulse.core.ui.theme.ExpenseRed
import com.finpulse.core.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    viewModel: BudgetsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dialogState by viewModel.dialog.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Бюджеты")
                        Text(
                            text = viewModel.monthLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::openCreateDialog,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Лимит") },
            )
        },
    ) { padding ->
        if (state.budgets.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding).padding(bottom = 72.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    icon = Icons.Rounded.Savings,
                    title = "Лимитов пока нет",
                    subtitle = "Установите месячный лимит на категорию, например «Продукты — 25 000 ₽», и приложение предупредит о перерасходе",
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SummaryCard(
                        planned = state.totalPlanned,
                        spent = state.totalSpent,
                    )
                }
                items(state.budgets, key = { it.budget.id }) { status ->
                    BudgetCard(
                        status = status,
                        onClick = { viewModel.openEditDialog(status) },
                        onDelete = { viewModel.deleteBudget(status.budget.id) },
                    )
                }
            }
        }
    }

    dialogState?.let { dialog ->
        CreateBudgetDialog(
            editingId = dialog.editingId,
            categories = state.expenseCategories,
            selectedCategoryId = dialog.categoryId,
            amountInput = dialog.amountInput,
            notifyAtPercent = dialog.notifyAtPercent,
            error = dialog.error,
            onCategorySelect = { id -> viewModel.updateDialog { it.copy(categoryId = id, error = null) } },
            onAmountChange = { value -> viewModel.updateDialog { it.copy(amountInput = value, error = null) } },
            onNotifyPercentChange = { percent -> viewModel.updateDialog { it.copy(notifyAtPercent = percent) } },
            onSave = viewModel::saveBudget,
            onDismiss = viewModel::closeDialog,
        )
    }
}

@Composable
private fun SummaryCard(planned: Long, spent: Long) {
    FinPulseCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Запланировано",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = MoneyFormatter.format(planned, Currency.RUB),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Потрачено по лимитам",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = MoneyFormatter.format(spent, Currency.RUB),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun BudgetCard(status: BudgetStatus, onClick: () -> Unit, onDelete: () -> Unit) {
    val categoryColor = hexToColor(status.categoryColor)
    val progressColor = when (status.state) {
        BudgetState.OK -> MaterialTheme.colorScheme.primary
        BudgetState.WARNING -> WarningAmber
        BudgetState.EXCEEDED -> ExpenseRed
    }

    FinPulseCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CategoryIcon(iconName = status.categoryIcon, color = categoryColor)
                Column(Modifier.weight(1f)) {
                    Text(
                        text = status.categoryTitle,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${MoneyFormatter.format(status.spent, Currency.RUB)} из ${MoneyFormatter.format(status.budget.limitAmount, Currency.RUB)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Удалить лимит",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (status.progressPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = when (status.state) {
                        BudgetState.EXCEEDED -> "Превышено на ${MoneyFormatter.format(status.overspent, Currency.RUB)}"
                        else -> "Осталось ${MoneyFormatter.format(status.remaining, Currency.RUB)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (status.state == BudgetState.EXCEEDED) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${status.progressPercent}% · порог ${status.budget.notifyAtPercent}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = progressColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}
