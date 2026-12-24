package com.finpulse.core.data.repository

import com.finpulse.core.data.mapper.toDomain
import com.finpulse.core.data.mapper.toEntity
import com.finpulse.core.data.sync.SyncScheduler
import com.finpulse.core.database.dao.AccountDao
import com.finpulse.core.database.dao.TransactionDao
import com.finpulse.core.model.Account
import com.finpulse.core.model.Currency
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    private val syncScheduler: SyncScheduler,
) : AccountRepository {

    override fun observeAccounts(): Flow<List<Account>> =
        accountDao.observeActive().map { list -> list.map { it.toDomain() } }

    override suspend fun getAccounts(): List<Account> = accountDao.getActive().map { it.toDomain() }

    override suspend fun getAccount(id: Long): Account? = accountDao.getById(id)?.toDomain()

    override suspend fun createAccount(name: String, balance: Long, currency: Currency, colorHex: String): Long {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Введите название счёта" }
        val id = accountDao.upsert(Account(0L, cleanName, balance, currency, colorHex).toEntity())
        syncScheduler.schedule()
        return id
    }

    override suspend fun updateAccount(id: Long, name: String, currency: Currency, colorHex: String) {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Введите название счёта" }
        accountDao.updateMeta(id, cleanName, currency.isoCode, colorHex, System.currentTimeMillis())
        syncScheduler.schedule()
    }

    override suspend fun deleteAccount(id: Long) {
        val active = accountDao.getActive()
        require(active.size > 1) { "Нельзя удалить единственный счёт" }
        require(transactionDao.countForAccount(id) == 0) { "На счёте есть операции — сначала перенесите или удалите их" }
        accountDao.markDeleted(id, System.currentTimeMillis())
        syncScheduler.schedule()
    }
}
