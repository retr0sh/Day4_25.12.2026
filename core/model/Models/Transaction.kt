package com.finpulse.core.model

enum class TransactionType { INCOME, EXPENSE, TRANSFER }

enum class SyncStatus { SYNCED, PENDING, DELETED }

data class Transaction(
    val id: Long = 0L,
    val accountId: Long,
    val categoryId: Long? = null,
    val amount: Long,
    val type: TransactionType,
    val timestamp: Long,
    val note: String = "",
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val transferAccountId: Long? = null,
    val updatedAt: Long = timestamp,
)

data class TransactionDetails(
    val transaction: Transaction,
    val categoryTitle: String?,
    val categoryIcon: String?,
    val categoryColor: String?,
    val accountName: String,
    val accountColor: String,
    val transferAccountName: String? = null,
    val accountCurrency: Currency = Currency.RUB,
)

data class TransactionDraft(
    val accountId: Long,
    val categoryId: Long?,
    val amount: Long,
    val type: TransactionType,
    val timestamp: Long,
    val note: String = "",
    val transferAccountId: Long? = null,
)

data class TransactionFilter(
    val query: String = "",
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val type: TransactionType? = null,
)
