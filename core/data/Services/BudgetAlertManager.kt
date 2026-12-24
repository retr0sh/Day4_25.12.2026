package com.finpulse.core.data.budget

import com.finpulse.core.common.NotificationHelper
import com.finpulse.core.database.dao.BudgetDao
import com.finpulse.core.database.dao.CategoryDao
import com.finpulse.core.database.dao.TransactionDao
import com.finpulse.core.datastore.BudgetAlertStateStore
import com.finpulse.core.model.BudgetMath
import com.finpulse.core.model.DateTimeUtils
import javax.inject.Inject
import javax.inject.Singleton

data class BudgetAlert(
    val budgetId: Long,
    val categoryTitle: String,
    val spent: Long,
    val limit: Long,
    val percent: Int,
)

@Singleton
class BudgetAlertManager @Inject constructor(
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val alertStateStore: BudgetAlertStateStore,
    private val notificationHelper: NotificationHelper,
) {
    suspend fun evaluate(categoryId: Long, timestamp: Long = System.currentTimeMillis()): BudgetAlert? {
        val month = DateTimeUtils.monthOf(timestamp)
        val budget = budgetDao.getForCategoryAndMonth(categoryId, month) ?: return null
        val range = DateTimeUtils.monthRange(month)
        val spent = transactionDao.getExpenseForCategory(categoryId, range.from, range.to)
        val percent = BudgetMath.percent(spent, budget.limitAmount)

        val level = when {
            budget.limitAmount > 0L && spent >= budget.limitAmount -> 100
            percent >= budget.notifyAtPercent -> budget.notifyAtPercent
            else -> 0
        }
        if (level <= 0) return null

        val title = categoryDao.getById(categoryId)?.title ?: "Категория"
        if (level > alertStateStore.getNotifiedLevel(budget.id, month)) {
            notificationHelper.notifyBudgetAlert(
                categoryTitle = title,
                spent = spent,
                limit = budget.limitAmount,
                percent = percent,
            )
            alertStateStore.setNotifiedLevel(budget.id, month, level)
        }
        return BudgetAlert(
            budgetId = budget.id,
            categoryTitle = title,
            spent = spent,
            limit = budget.limitAmount,
            percent = percent,
        )
    }
}
