package com.finpulse.core.data.repository

import androidx.room.withTransaction
import com.finpulse.core.data.mapper.toDto
import com.finpulse.core.data.mapper.toEntity
import com.finpulse.core.database.FinPulseDatabase
import com.finpulse.core.database.dao.AccountDao
import com.finpulse.core.database.dao.BudgetDao
import com.finpulse.core.database.dao.CategoryDao
import com.finpulse.core.database.dao.TransactionDao
import com.finpulse.core.datastore.SecureTokenStore
import com.finpulse.core.network.SyncApiService
import com.finpulse.core.network.dto.SyncRequest
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepositoryImpl @Inject constructor(
    private val database: FinPulseDatabase,
    private val accountDao: AccountDao,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val api: SyncApiService,
    private val tokenStore: SecureTokenStore,
) : SyncRepository {

    override suspend fun sync(): SyncOutcome {
        if (tokenStore.getToken() == null) return SyncOutcome.NotAuthorized
        return try {
            val now = System.currentTimeMillis()
            val dirtyAccounts = accountDao.getNotSynced()
            val dirtyCategories = categoryDao.getNotSynced()
            val dirtyTransactions = transactionDao.getNotSynced()
            val dirtyBudgets = budgetDao.getNotSynced()
            val pushed = dirtyAccounts.size + dirtyCategories.size + dirtyTransactions.size + dirtyBudgets.size

            val request = SyncRequest(
                since = null,
                accounts = dirtyAccounts.map { it.toDto() },
                categories = dirtyCategories.map { it.toDto() },
                transactions = dirtyTransactions.map { it.toDto() },
                budgets = dirtyBudgets.map { it.toDto() },
            )
            val response = api.sync(request)
            val pulled = response.accounts.size + response.categories.size +
                response.transactions.size + response.budgets.size

            database.withTransaction {
                accountDao.markPendingSynced()
                categoryDao.markPendingSynced()
                transactionDao.markPendingSynced()
                budgetDao.markPendingSynced()

                accountDao.deleteMarked()
                transactionDao.deleteMarked()
                budgetDao.deleteMarked()

                if (response.accounts.isNotEmpty()) accountDao.upsertAll(response.accounts.map { it.toEntity() })
                if (response.categories.isNotEmpty()) categoryDao.upsertAll(response.categories.map { it.toEntity() })
                if (response.transactions.isNotEmpty()) transactionDao.upsertAll(response.transactions.map { it.toEntity() })
                if (response.budgets.isNotEmpty()) budgetDao.upsertAll(response.budgets.map { it.toEntity() })
            }
            SyncOutcome.Success(pushed = pushed, pulled = pulled)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SyncOutcome.Failure(e.message ?: "Ошибка синхронизации")
        }
    }
}
