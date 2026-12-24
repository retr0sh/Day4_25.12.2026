package com.finpulse.feature.budgets.domain

import com.finpulse.core.data.budget.BudgetAlert
import com.finpulse.core.data.budget.BudgetAlertManager
import javax.inject.Inject

class CheckBudgetLimitUseCase @Inject constructor(
    private val budgetAlertManager: BudgetAlertManager,
) {
    suspend operator fun invoke(
        categoryId: Long,
        timestamp: Long = System.currentTimeMillis(),
    ): BudgetAlert? = budgetAlertManager.evaluate(categoryId, timestamp)
}
