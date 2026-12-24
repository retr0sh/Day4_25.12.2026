package com.finpulse.feature.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finpulse.core.model.Currency
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.core.model.TransactionDetails
import com.finpulse.core.model.TransactionType
import com.finpulse.core.ui.component.CategoryIcon
import com.finpulse.core.ui.component.EmptyState
import com.finpulse.core.ui.component.FinPulseCard
import com.finpulse.core.ui.component.SectionTitle
import com.finpulse.core.ui.component.hexToColor
import com.finpulse.core.ui.theme.BrandBlue
import com.finpulse.core.ui.theme.BrandGreen
import com.finpulse.core.ui.theme.ExpenseRed
import com.finpulse.core.ui.theme.IncomeGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onAddTransaction: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTransactions: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FinPulse", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Настройки")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Добавить операцию")
            }
        },
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            val summary = state.summary
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    BalanceCard(
                        totalMinor = summary.totalBalance,
                        currency = summary.currency,
                        accountsCount = summary.accounts.size,
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MonthStatCard(
                            title = "Доходы за месяц",
                            amountMinor = summary.monthIncome,
                            currency = summary.currency,
                            accent = IncomeGreen,
                            modifier = Modifier.weight(1f),
                        )
                        MonthStatCard(
                            title = "Расходы за месяц",
                            amountMinor = summary.monthExpense,
                            currency = summary.currency,
                            accent = ExpenseRed,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                item {
                    SectionTitle(
                        text = "Последние операции",
                        action = {
                            if (summary.recentTransactions.isNotEmpty()) {
                                TextButton(onClick = onOpenTransactions) { Text("Все") }
                            }
                        },
                    )
                }
                if (summary.recentTransactions.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Rounded.ReceiptLong,
                            title = "Пока нет операций",
                            subtitle = "Нажмите «+», чтобы добавить первый доход или расход",
                        )
                    }
                } else {
                    items(summary.recentTransactions, key = { it.transaction.id }) { details ->
                        RecentTransactionRow(details)
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(totalMinor: Long, currency: Currency, accountsCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(BrandGreen, BrandBlue)))
            .padding(20.dp),
    ) {
        Column {
            Text(
                text = "Общий баланс",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = MoneyFormatter.format(totalMinor, currency),
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Счетов: $accountsCount",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun MonthStatCard(
    title: String,
    amountMinor: Long,
    currency: Currency,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    FinPulseCard(modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = MoneyFormatter.format(amountMinor, currency),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecentTransactionRow(details: TransactionDetails) {
    val tx = details.transaction
    val iconName = details.categoryIcon ?: if (tx.type == TransactionType.TRANSFER) "wallet" else "other"
    val iconColor = hexToColor(details.categoryColor ?: details.accountColor)

    FinPulseCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CategoryIcon(iconName = iconName, color = iconColor)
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
                        append(" · ${DateTimeUtils.shortDateTime(tx.timestamp)}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val (sign, color) = when (tx.type) {
                TransactionType.INCOME -> "+" to IncomeGreen
                TransactionType.EXPENSE -> "\u2212" to ExpenseRed
                TransactionType.TRANSFER -> "" to MaterialTheme.colorScheme.onSurface
            }
            Text(
                text = sign + MoneyFormatter.format(tx.amount, details.accountCurrency),
                style = MaterialTheme.typography.titleSmall,
                color = color,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}
