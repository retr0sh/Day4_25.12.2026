package com.finpulse.core.data.repository

import androidx.paging.PagingData
import com.finpulse.core.model.Account
import com.finpulse.core.model.Budget
import com.finpulse.core.model.BudgetStatus
import com.finpulse.core.model.Category
import com.finpulse.core.model.CategorySum
import com.finpulse.core.model.Currency
import com.finpulse.core.model.MonthTotals
import com.finpulse.core.model.MonthlySum
import com.finpulse.core.model.TransactionDetails
import com.finpulse.core.model.TransactionDraft
import com.finpulse.core.model.TransactionFilter
import com.finpulse.core.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAccounts(): Flow<List<Account>>
    suspend fun getAccounts(): List<Account>
    suspend fun getAccount(id: Long): Account?
    suspend fun createAccount(name: String, balance: Long, currency: Currency, colorHex: String): Long
    suspend fun updateAccount(id: Long, name: String, currency: Currency, colorHex: String)
    suspend fun deleteAccount(id: Long)
}

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    suspend fun getCategories(): List<Category>
    suspend fun getCategory(id: Long): Category?
}

interface TransactionRepository {
    fun observeRecent(limit: Int): Flow<List<TransactionDetails>>
    fun observeMonthTotals(month: String): Flow<MonthTotals>
    fun pagedTransactions(filter: TransactionFilter): Flow<PagingData<TransactionDetails>>
    suspend fun getTransaction(id: Long): TransactionDetails?
    suspend fun createTransaction(draft: TransactionDraft): Long
    suspend fun updateTransaction(id: Long, draft: TransactionDraft)
    suspend fun deleteTransaction(id: Long)
    suspend fun exportAll(): List<TransactionDetails>
    suspend fun getTotal(type: TransactionType, from: Long, to: Long): Long
    suspend fun getCategorySums(from: Long, to: Long): List<CategorySum>
    suspend fun getMonthlySums(from: Long, to: Long): List<MonthlySum>
}

interface BudgetRepository {
    fun observeBudgetStatuses(month: String): Flow<List<BudgetStatus>>
    suspend fun getBudget(id: Long): Budget?
    suspend fun findBudget(categoryId: Long, month: String): Budget?
    suspend fun saveBudget(budget: Budget): Long
    suspend fun deleteBudget(id: Long)
}

sealed interface AuthResult {
    data object Success : AuthResult
    data class Error(val message: String) : AuthResult
}

interface AuthRepository {
    val userEmail: Flow<String?>
    suspend fun login(email: String, password: String): AuthResult
    suspend fun register(email: String, password: String): AuthResult
    suspend fun logout()
    suspend fun isLoggedIn(): Boolean
}

sealed interface SyncOutcome {
    data class Success(val pushed: Int, val pulled: Int) : SyncOutcome
    data object NotAuthorized : SyncOutcome
    data class Failure(val message: String) : SyncOutcome
}

interface SyncRepository {
    suspend fun sync(): SyncOutcome
}
