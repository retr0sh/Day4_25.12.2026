package com.finpulse.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val balance: Long,
    val currency: String,
    val colorHex: String,
    val syncStatus: String,
    val updatedAt: Long,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val type: String,
    val iconName: String,
    val colorHex: String,
    val syncStatus: String,
    val updatedAt: Long,
)

@Entity(
    tableName = "transactions",
    indices = [Index("accountId"), Index("categoryId"), Index("timestamp")],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val accountId: Long,
    val categoryId: Long?,
    val amount: Long,
    val type: String,
    val timestamp: Long,
    val note: String,
    val syncStatus: String,
    val transferAccountId: Long? = null,
    val updatedAt: Long,
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["categoryId", "periodMonth"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryId: Long,
    val limitAmount: Long,
    val periodMonth: String,
    val notifyAtPercent: Int,
    val syncStatus: String,
    val updatedAt: Long,
)
