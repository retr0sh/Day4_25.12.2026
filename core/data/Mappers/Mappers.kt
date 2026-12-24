package com.finpulse.core.data.mapper

import com.finpulse.core.database.dao.BudgetStatusRow
import com.finpulse.core.database.dao.TransactionRow
import com.finpulse.core.database.entity.AccountEntity
import com.finpulse.core.database.entity.BudgetEntity
import com.finpulse.core.database.entity.CategoryEntity
import com.finpulse.core.database.entity.TransactionEntity
import com.finpulse.core.model.Account
import com.finpulse.core.model.Budget
import com.finpulse.core.model.BudgetMath
import com.finpulse.core.model.BudgetStatus
import com.finpulse.core.model.Category
import com.finpulse.core.model.CategoryType
import com.finpulse.core.model.Currency
import com.finpulse.core.model.SyncStatus
import com.finpulse.core.model.Transaction
import com.finpulse.core.model.TransactionDetails
import com.finpulse.core.model.TransactionDraft
import com.finpulse.core.model.TransactionType
import com.finpulse.core.network.dto.AccountDto
import com.finpulse.core.network.dto.BudgetDto
import com.finpulse.core.network.dto.CategoryDto
import com.finpulse.core.network.dto.TransactionDto

fun AccountEntity.toDomain(): Account = Account(
    id = id,
    name = name,
    balance = balance,
    currency = Currency.fromCode(currency),
    colorHex = colorHex,
)

fun Account.toEntity(
    syncStatus: SyncStatus = SyncStatus.PENDING,
    updatedAt: Long = System.currentTimeMillis(),
): AccountEntity = AccountEntity(
    id = id,
    name = name,
    balance = balance,
    currency = currency.isoCode,
    colorHex = colorHex,
    syncStatus = syncStatus.name,
    updatedAt = updatedAt,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    title = title,
    type = CategoryType.valueOf(type),
    iconName = iconName,
    colorHex = colorHex,
)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    accountId = accountId,
    categoryId = categoryId,
    amount = amount,
    type = TransactionType.valueOf(type),
    timestamp = timestamp,
    note = note,
    syncStatus = SyncStatus.valueOf(syncStatus),
    transferAccountId = transferAccountId,
    updatedAt = updatedAt,
)

fun TransactionDraft.toEntity(
    syncStatus: SyncStatus = SyncStatus.PENDING,
    updatedAt: Long = System.currentTimeMillis(),
): TransactionEntity = TransactionEntity(
    accountId = accountId,
    categoryId = categoryId,
    amount = amount,
    type = type.name,
    timestamp = timestamp,
    note = note.trim(),
    syncStatus = syncStatus.name,
    transferAccountId = transferAccountId,
    updatedAt = updatedAt,
)

fun TransactionRow.toDomain(): TransactionDetails = TransactionDetails(
    transaction = transaction.toDomain(),
    categoryTitle = categoryTitle,
    categoryIcon = categoryIcon,
    categoryColor = categoryColor,
    accountName = accountName,
    accountColor = accountColor,
    transferAccountName = transferAccountName,
    accountCurrency = Currency.fromCode(accountCurrency),
)

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    categoryId = categoryId,
    limitAmount = limitAmount,
    periodMonth = periodMonth,
    notifyAtPercent = notifyAtPercent,
)

fun Budget.toEntity(
    syncStatus: SyncStatus = SyncStatus.PENDING,
    updatedAt: Long = System.currentTimeMillis(),
): BudgetEntity = BudgetEntity(
    id = id,
    categoryId = categoryId,
    limitAmount = limitAmount,
    periodMonth = periodMonth,
    notifyAtPercent = notifyAtPercent,
    syncStatus = syncStatus.name,
    updatedAt = updatedAt,
)

fun BudgetStatusRow.toDomain(): BudgetStatus {
    val budget = budget.toDomain()
    val limit = budget.limitAmount
    return BudgetStatus(
        budget = budget,
        categoryTitle = categoryTitle ?: "Без категории",
        categoryIcon = categoryIcon ?: "other",
        categoryColor = categoryColor ?: "#8D99AE",
        spent = spent,
        progressPercent = BudgetMath.percent(spent, limit),
        state = BudgetMath.state(spent, limit, budget.notifyAtPercent),
    )
}

fun AccountEntity.toDto(): AccountDto = AccountDto(
    id = id,
    name = name,
    balance = balance,
    currency = currency,
    colorHex = colorHex,
    updatedAt = updatedAt,
    deleted = syncStatus == SyncStatus.DELETED.name,
)

fun AccountDto.toEntity(): AccountEntity = AccountEntity(
    id = id,
    name = name,
    balance = balance,
    currency = currency,
    colorHex = colorHex,
    syncStatus = SyncStatus.SYNCED.name,
    updatedAt = updatedAt,
)

fun CategoryEntity.toDto(): CategoryDto = CategoryDto(
    id = id,
    title = title,
    type = type,
    iconName = iconName,
    colorHex = colorHex,
    updatedAt = updatedAt,
    deleted = syncStatus == SyncStatus.DELETED.name,
)

fun CategoryDto.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    title = title,
    type = type,
    iconName = iconName,
    colorHex = colorHex,
    syncStatus = SyncStatus.SYNCED.name,
    updatedAt = updatedAt,
)

fun TransactionEntity.toDto(): TransactionDto = TransactionDto(
    id = id,
    accountId = accountId,
    categoryId = categoryId,
    amount = amount,
    type = type,
    timestamp = timestamp,
    note = note,
    transferAccountId = transferAccountId,
    updatedAt = updatedAt,
    deleted = syncStatus == SyncStatus.DELETED.name,
)

fun TransactionDto.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    accountId = accountId,
    categoryId = categoryId,
    amount = amount,
    type = type,
    timestamp = timestamp,
    note = note,
    syncStatus = SyncStatus.SYNCED.name,
    transferAccountId = transferAccountId,
    updatedAt = updatedAt,
)

fun BudgetEntity.toDto(): BudgetDto = BudgetDto(
    id = id,
    categoryId = categoryId,
    limitAmount = limitAmount,
    periodMonth = periodMonth,
    notifyAtPercent = notifyAtPercent,
    updatedAt = updatedAt,
    deleted = syncStatus == SyncStatus.DELETED.name,
)

fun BudgetDto.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    categoryId = categoryId,
    limitAmount = limitAmount,
    periodMonth = periodMonth,
    notifyAtPercent = notifyAtPercent,
    syncStatus = SyncStatus.SYNCED.name,
    updatedAt = updatedAt,
)
