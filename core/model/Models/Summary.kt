package com.finpulse.core.model

data class MonthTotals(
    val income: Long = 0L,
    val expense: Long = 0L,
)

data class BalanceSummary(
    val totalBalance: Long = 0L,
    val accounts: List<Account> = emptyList(),
    val monthIncome: Long = 0L,
    val monthExpense: Long = 0L,
    val recentTransactions: List<TransactionDetails> = emptyList(),
) {
    val currency: Currency get() = accounts.firstOrNull()?.currency ?: Currency.RUB
}

data class CategoryShare(
    val categoryId: Long,
    val title: String,
    val colorHex: String,
    val iconName: String,
    val amount: Long,

    val share: Double,
)

data class MonthlyPoint(
    val month: String,
    val income: Long,
    val expense: Long,
)

data class AnalyticsSummary(
    val totalExpense: Long = 0L,
    val totalIncome: Long = 0L,
    val byCategory: List<CategoryShare> = emptyList(),
    val topCategories: List<CategoryShare> = emptyList(),
    val monthly: List<MonthlyPoint> = emptyList(),
) {
    val balance: Long get() = totalIncome - totalExpense
}

data class CategorySum(
    val categoryId: Long?,
    val total: Long,
)

data class MonthlySum(
    val month: String,
    val type: String,
    val total: Long,
)

data class StatsRange(
    val from: Long,
    val to: Long,
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }
