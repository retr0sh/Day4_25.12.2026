package com.finpulse.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.withTransaction
import com.finpulse.core.data.mapper.toDomain
import com.finpulse.core.data.mapper.toEntity
import com.finpulse.core.data.sync.SyncScheduler
import com.finpulse.core.database.FinPulseDatabase
import com.finpulse.core.database.dao.AccountDao
import com.finpulse.core.database.dao.TransactionDao
import com.finpulse.core.model.CategorySum
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.MonthTotals
import com.finpulse.core.model.MonthlySum
import com.finpulse.core.model.SyncStatus
import com.finpulse.core.model.TransactionDetails
import com.finpulse.core.model.TransactionDraft
import com.finpulse.core.model.TransactionFilter
import com.finpulse.core.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val database: FinPulseDatabase,
    private val transactionDao: TransactionDao,
    private val accountDao: AccountDao,
    private val syncScheduler: SyncScheduler,
) : TransactionRepository {

    override fun observeRecent(limit: Int): Flow<List<TransactionDetails>> =
        transactionDao.observeRecent(limit).map { rows -> rows.map { it.toDomain() } }

    override fun observeMonthTotals(month: String): Flow<MonthTotals> {
        val range = DateTimeUtils.monthRange(month)
        return combine(
            transactionDao.observeSumByType(TransactionType.INCOME.name, range.from, range.to),
            transactionDao.observeSumByType(TransactionType.EXPENSE.name, range.from, range.to),
        ) { income, expense -> MonthTotals(income, expense) }
    }

    override fun pagedTransactions(filter: TransactionFilter): Flow<PagingData<TransactionDetails>> =
        Pager(
            config = PagingConfig(pageSize = PAGE_SIZE, prefetchDistance = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                transactionDao.pagingSource(
                    accountId = filter.accountId,
                    categoryId = filter.categoryId,
                    type = filter.type?.name,
                    query = filter.query.trim(),
                )
            },
        ).flow.map { paging -> paging.map { row -> row.toDomain() } }

    override suspend fun getTransaction(id: Long): TransactionDetails? =
        transactionDao.getRowById(id)?.toDomain()

    override suspend fun createTransaction(draft: TransactionDraft): Long {
        val now = System.currentTimeMillis()
        val id = database.withTransaction {
            val newId = transactionDao.upsert(draft.toEntity(updatedAt = now))
            applyBalanceDelta(draft.type, draft.accountId, draft.transferAccountId, draft.amount, now)
            newId
        }
        syncScheduler.schedule()
        return id
    }

    override suspend fun updateTransaction(id: Long, draft: TransactionDraft) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val old = transactionDao.getEntityById(id) ?: return@withTransaction
            revertBalanceDelta(
                type = TransactionType.valueOf(old.type),
                accountId = old.accountId,
                transferAccountId = old.transferAccountId,
                amount = old.amount,
                now = now,
            )
            transactionDao.upsert(draft.toEntity(updatedAt = now).copy(id = id))
            applyBalanceDelta(draft.type, draft.accountId, draft.transferAccountId, draft.amount, now)
        }
        syncScheduler.schedule()
    }

    override suspend fun deleteTransaction(id: Long) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val old = transactionDao.getEntityById(id) ?: return@withTransaction
            revertBalanceDelta(
                type = TransactionType.valueOf(old.type),
                accountId = old.accountId,
                transferAccountId = old.transferAccountId,
                amount = old.amount,
                now = now,
            )
            transactionDao.markDeleted(id, now)
        }
        syncScheduler.schedule()
    }

    override suspend fun exportAll(): List<TransactionDetails> =
        transactionDao.getAllRows().map { it.toDomain() }

    override suspend fun getTotal(type: TransactionType, from: Long, to: Long): Long =
        transactionDao.getSumByType(type.name, from, to)

    override suspend fun getCategorySums(from: Long, to: Long): List<CategorySum> =
        transactionDao.getExpenseSumsByCategory(from, to)

    override suspend fun getMonthlySums(from: Long, to: Long): List<MonthlySum> =
        transactionDao.getMonthlySums(from, to)

    private suspend fun applyBalanceDelta(
        type: TransactionType,
        accountId: Long,
        transferAccountId: Long?,
        amount: Long,
        now: Long,
    ) {
        when (type) {
            TransactionType.EXPENSE ->
                accountDao.applyDelta(accountId, -amount, SyncStatus.PENDING.name, now)

            TransactionType.INCOME ->
                accountDao.applyDelta(accountId, amount, SyncStatus.PENDING.name, now)

            TransactionType.TRANSFER -> {
                accountDao.applyDelta(accountId, -amount, SyncStatus.PENDING.name, now)
                if (transferAccountId != null && transferAccountId != accountId) {
                    accountDao.applyDelta(transferAccountId, amount, SyncStatus.PENDING.name, now)
                }
            }
        }
    }

    private suspend fun revertBalanceDelta(
        type: TransactionType,
        accountId: Long,
        transferAccountId: Long?,
        amount: Long,
        now: Long,
    ) {
        when (type) {
            TransactionType.EXPENSE ->
                accountDao.applyDelta(accountId, amount, SyncStatus.PENDING.name, now)

            TransactionType.INCOME ->
                accountDao.applyDelta(accountId, -amount, SyncStatus.PENDING.name, now)

            TransactionType.TRANSFER -> {
                accountDao.applyDelta(accountId, amount, SyncStatus.PENDING.name, now)
                if (transferAccountId != null && transferAccountId != accountId) {
                    accountDao.applyDelta(transferAccountId, -amount, SyncStatus.PENDING.name, now)
                }
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 30
    }
}
