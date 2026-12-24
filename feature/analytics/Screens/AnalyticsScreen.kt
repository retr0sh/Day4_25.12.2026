package com.finpulse.feature.analytics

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finpulse.core.model.AnalyticsSummary
import com.finpulse.core.model.CategoryShare
import com.finpulse.core.model.Currency
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.core.ui.component.CategoryIcon
import com.finpulse.core.ui.component.EmptyState
import com.finpulse.core.ui.component.FinPulseCard
import com.finpulse.core.ui.component.hexToColor
import com.finpulse.core.ui.theme.ExpenseRed
import com.finpulse.core.ui.theme.IncomeGreen
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var pickerStep by remember { mutableStateOf(0) }
    var pickedStartUtc by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Аналитика") }) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(StatsPeriod.entries) { period ->
                    FilterChip(
                        selected = state.period == period,
                        onClick = {
                            if (period == StatsPeriod.CUSTOM && state.customRange == null) {
                                pickedStartUtc = null
                                pickerStep = 1
                            } else {
                                viewModel.selectPeriod(period)
                            }
                        },
                        label = { Text(period.label) },
                    )
                }
                if (state.period == StatsPeriod.CUSTOM) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = {
                                pickedStartUtc = null
                                pickerStep = 1
                            },
                            label = { Text("Изменить даты") },
                        )
                    }
                }
            }

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                state.summary.totalExpense == 0L && state.summary.totalIncome == 0L -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            icon = Icons.Rounded.BarChart,
                            title = "Нет данных за период",
                            subtitle = "Добавьте доходы или расходы, чтобы увидеть структуру трат и динамику по месяцам",
                        )
                    }
                }

                else -> {
                    AnalyticsContent(
                        summary = state.summary,
                        period = state.period,
                        customRangeText = state.customRange?.let { range ->
                            "${DateTimeUtils.dateLabel(range.from)} — ${DateTimeUtils.dateLabel(range.to - 1)}"
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    if (pickerStep == 1) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.customRange?.let {
                DateTimeUtils.localDateToPickerUtc(it.from)
            },
        )
        DatePickerDialog(
            onDismissRequest = { pickerStep = 0 },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selected = datePickerState.selectedDateMillis
                        if (selected != null) {
                            pickedStartUtc = selected
                            pickerStep = 2
                        }
                    },
                    enabled = datePickerState.selectedDateMillis != null,
                ) { Text("Далее") }
            },
            dismissButton = { TextButton(onClick = { pickerStep = 0 }) { Text("Отмена") } },
        ) {
            Column {
                Text(
                    text = "Дата начала периода",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp),
                )
                DatePicker(state = datePickerState)
            }
        }
    }

    if (pickerStep == 2) {
        val startUtc = pickedStartUtc
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.customRange?.let {
                DateTimeUtils.localDateToPickerUtc(it.to - 1)
            } ?: startUtc,
        )
        DatePickerDialog(
            onDismissRequest = { pickerStep = 0 },
            confirmButton = {
                TextButton(
                    onClick = {
                        val endUtc = datePickerState.selectedDateMillis
                        if (startUtc != null && endUtc != null) {
                            val startDay = DateTimeUtils.pickerUtcToLocalStart(startUtc)
                            val endDay = DateTimeUtils.pickerUtcToLocalStart(endUtc)
                            val from = minOf(startDay, endDay)
                            val to = if (startDay <= endDay) {
                                DateTimeUtils.pickerUtcToLocalEndExclusive(endUtc)
                            } else {
                                DateTimeUtils.pickerUtcToLocalEndExclusive(startUtc)
                            }
                            viewModel.selectCustomRange(from = from, to = to)
                        }
                        pickerStep = 0
                    },
                    enabled = datePickerState.selectedDateMillis != null,
                ) { Text("Применить") }
            },
            dismissButton = { TextButton(onClick = { pickerStep = 0 }) { Text("Отмена") } },
        ) {
            Column {
                Text(
                    text = "Дата окончания периода",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp),
                )
                DatePicker(state = datePickerState)
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    summary: AnalyticsSummary,
    period: StatsPeriod,
    customRangeText: String?,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TotalsCard(summary = summary, period = period, customRangeText = customRangeText)
        }

        if (summary.byCategory.isNotEmpty()) {
            item {
                FinPulseCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Расходы по категориям",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            PieChartCanvas(
                                slices = summary.byCategory.map { share ->
                                    PieSlice(
                                        value = share.amount,
                                        color = hexToColor(share.colorHex),
                                        label = share.title,
                                    )
                                },
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = shortenAmount(summary.totalExpense),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "расходы",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        summary.byCategory.forEach { share ->
                            CategoryLegendRow(share)
                        }
                    }
                }
            }
        }

        if (summary.topCategories.isNotEmpty()) {
            item {
                FinPulseCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = "Топ-5 самых затратных категорий",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        summary.topCategories.forEachIndexed { index, share ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(18.dp),
                                )
                                CategoryIcon(
                                    iconName = share.iconName,
                                    color = hexToColor(share.colorHex),
                                    size = 32.dp,
                                )
                                Text(
                                    text = share.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = MoneyFormatter.format(share.amount, Currency.RUB),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            MonthlyComparisonCard(summary = summary)
        }
    }
}

@Composable
private fun TotalsCard(summary: AnalyticsSummary, period: StatsPeriod, customRangeText: String?) {
    val periodText = if (period == StatsPeriod.CUSTOM && customRangeText != null) customRangeText else period.label
    FinPulseCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = "Период: $periodText",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TotalColumn(
                    title = "Доходы",
                    amount = summary.totalIncome,
                    color = IncomeGreen,
                    modifier = Modifier.weight(1f),
                )
                TotalColumn(
                    title = "Расходы",
                    amount = summary.totalExpense,
                    color = ExpenseRed,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Сальдо за период", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = MoneyFormatter.format(summary.balance, Currency.RUB, withSign = true),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.balance >= 0L) IncomeGreen else ExpenseRed,
                )
            }
        }
    }
}

@Composable
private fun TotalColumn(title: String, amount: Long, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = MoneyFormatter.format(amount, Currency.RUB),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CategoryLegendRow(share: CategoryShare) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .size(10.dp)
                .background(hexToColor(share.colorHex), CircleShape),
        )
        Text(
            text = share.title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = formatPercent(share.share),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = MoneyFormatter.format(share.amount, Currency.RUB),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun MonthlyComparisonCard(summary: AnalyticsSummary) {
    FinPulseCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = "Доходы и расходы по месяцам",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot(color = IncomeGreen, label = "Доходы")
                LegendDot(color = ExpenseRed, label = "Расходы")
            }
            Spacer(Modifier.height(12.dp))
            BarChartCanvas(points = summary.monthly)
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth()) {
                summary.monthly.forEach { point ->
                    Text(
                        text = DateTimeUtils.monthLabel(point.month).take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

private fun formatPercent(share: Double): String =
    String.format(Locale.forLanguageTag("ru-RU"), "%.1f%%", share * 100.0)

private fun shortenAmount(minor: Long): String {
    val major = minor / 100L
    return when {
        major >= 1_000_000L -> String.format(Locale.forLanguageTag("ru-RU"), "%.1f млн ₽", major / 1_000_000.0)
        major >= 10_000L -> String.format(Locale.forLanguageTag("ru-RU"), "%.1f тыс. ₽", major / 1_000.0)
        else -> MoneyFormatter.format(minor, Currency.RUB)
    }
}
