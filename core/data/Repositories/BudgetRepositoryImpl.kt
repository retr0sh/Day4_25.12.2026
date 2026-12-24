package com.finpulse.core.data.repository

import com.finpulse.core.data.mapper.toDomain
import com.finpulse.core.data.mapper.toEntity
import com.finpulse.core.data.sync.SyncScheduler
import com.finpulse.core.database.dao.BudgetDao
import com.finpulse.core.model.Budget
import com.finpulse.core.model.BudgetStatus
import com.finpulse.core.model.DateTimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val syncScheduler: SyncScheduler,
) : BudgetRepository {

    override fun observeBudgetStatuses(month: String): Flow<List<BudgetStatus>> {
        val range = DateTimeUtils.monthRange(month)
        return budgetDao.observeStatuses(month, range.from, range.to)
            .map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun getBudget(id: Long): Budget? = budgetDao.getById(id)?.toDomain()

    override suspend fun findBudget(categoryId: Long, month: String): Budget? =
        budgetDao.getForCategoryAndMonth(categoryId, month)?.toDomain()

    override suspend fun saveBudget(budget: Budget): Long {
        require(budget.limitAmount > 0L) { "Лимит должен быть больше нуля" }
        require(budget.notifyAtPercent in 1..100) { "Порог уведомления должен быть от 1 до 100%" }
        val id = budgetDao.upsert(budget.toEntity(updatedAt = System.currentTimeMillis()))
        syncScheduler.schedule()
        return id
    }

    override suspend fun deleteBudget(id: Long) {
        budgetDao.markDeleted(id, System.currentTimeMillis())
        syncScheduler.schedule()
    }
}
