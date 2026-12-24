package com.finpulse.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val email: String, val password: String)

@Serializable
data class AuthResponse(
    val token: String,
    val email: String,
    val refreshToken: String? = null,
)

@Serializable
data class AccountDto(
    val id: Long,
    val name: String,
    val balance: Long,
    val currency: String,
    val colorHex: String,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

@Serializable
data class CategoryDto(
    val id: Long,
    val title: String,
    val type: String,
    val iconName: String,
    val colorHex: String,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

@Serializable
data class TransactionDto(
    val id: Long,
    val accountId: Long,
    val categoryId: Long? = null,
    val amount: Long,
    val type: String,
    val timestamp: Long,
    val note: String = "",
    val transferAccountId: Long? = null,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

@Serializable
data class BudgetDto(
    val id: Long,
    val categoryId: Long,
    val limitAmount: Long,
    val periodMonth: String,
    val notifyAtPercent: Int,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

@Serializable
data class SyncRequest(
    val since: Long? = null,
    val accounts: List<AccountDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val transactions: List<TransactionDto> = emptyList(),
    val budgets: List<BudgetDto> = emptyList(),
)

@Serializable
data class SyncResponse(
    val serverTime: Long = 0L,
    val accounts: List<AccountDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val transactions: List<TransactionDto> = emptyList(),
    val budgets: List<BudgetDto> = emptyList(),
)
