package com.finpulse.feature.analytics.domain

import com.finpulse.core.data.repository.CategoryRepository
import com.finpulse.core.data.repository.TransactionRepository
import com.finpulse.core.model.AnalyticsSummary
import com.finpulse.core.model.CategoryShare
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.MonthlyPoint
import com.finpulse.core.model.StatsRange
import com.finpulse.core.model.TransactionType
import javax.inject.Inject

class CalculateStatsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(range: StatsRange): AnalyticsSummary {
        val categories = categoryRepository.getCategories().associateBy { it.id }
        val totalExpense = transactionRepository.getTotal(TransactionType.EXPENSE, range.from, range.to)
        val totalIncome = transactionRepository.getTotal(TransactionType.INCOME, range.from, range.to)

        val sums = transactionRepository.getCategorySums(range.from, range.to).filter { it.total > 0L }
        val byCategory = sums.map { sum ->
            val category = sum.categoryId?.let { categories[it] }
            CategoryShare(
                categoryId = sum.categoryId ?: 0L,
                title = category?.title ?: "Без категории",
                colorHex = category?.colorHex ?: "#8D99AE",
                iconName = category?.iconName ?: "other",
                amount = sum.total,
                share = if (totalExpense > 0L) sum.total.toDouble() / totalExpense.toDouble() else 0.0,
            )
        }.sortedByDescending { it.amount }

        val months = DateTimeUtils.lastMonths(MONTHS_FOR_CHART)
        val chartFrom = DateTimeUtils.monthRange(months.first()).from
        val chartTo = DateTimeUtils.monthRange(months.last()).to
        val monthlySums = transactionRepository.getMonthlySums(chartFrom, chartTo)
        val monthly = months.map { month ->
            MonthlyPoint(
                month = month,
                income = monthlySums
                    .firstOrNull { it.month == month && it.type == TransactionType.INCOME.name }?.total ?: 0L,
                expense = monthlySums
                    .firstOrNull { it.month == month && it.type == TransactionType.EXPENSE.name }?.total ?: 0L,
            )
        }

        return AnalyticsSummary(
            totalExpense = totalExpense,
            totalIncome = totalIncome,
            byCategory = byCategory,
            topCategories = byCategory.take(TOP_CATEGORIES),
            monthly = monthly,
        )
    }

    private companion object {
        const val MONTHS_FOR_CHART = 6
        const val TOP_CATEGORIES = 5
    }
}
