package com.finpulse.core.model

data class Budget(
    val id: Long = 0L,
    val categoryId: Long,

    val limitAmount: Long,

    val periodMonth: String,
    val notifyAtPercent: Int = 80,
)

enum class BudgetState { OK, WARNING, EXCEEDED }

data class BudgetStatus(
    val budget: Budget,
    val categoryTitle: String,
    val categoryIcon: String,
    val categoryColor: String,
    val spent: Long,

    val progressPercent: Int,
    val state: BudgetState,
) {
    val remaining: Long get() = budget.limitAmount - spent
    val overspent: Long get() = if (spent > budget.limitAmount) spent - budget.limitAmount else 0L
}

object BudgetMath {
    fun percent(spent: Long, limit: Long): Int {
        if (limit <= 0L || spent <= 0L) return 0
        val value = (spent.toDouble() * 100.0) / limit.toDouble()
        return if (value >= Int.MAX_VALUE) Int.MAX_VALUE else value.toInt()
    }

    fun state(spent: Long, limit: Long, notifyAtPercent: Int): BudgetState = when {
        limit > 0L && spent >= limit -> BudgetState.EXCEEDED
        percent(spent, limit) >= notifyAtPercent -> BudgetState.WARNING
        else -> BudgetState.OK
    }
}
