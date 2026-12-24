package com.finpulse.feature.transactions.domain

import com.finpulse.core.data.budget.BudgetAlertManager
import com.finpulse.core.data.repository.TransactionRepository
import com.finpulse.core.model.TransactionDraft
import com.finpulse.core.model.TransactionType
import javax.inject.Inject

class CreateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetAlertManager: BudgetAlertManager,
) {
    suspend operator fun invoke(draft: TransactionDraft): Result<Long> = runCatching {
        validate(draft)
        val id = transactionRepository.createTransaction(draft)
        val categoryId = draft.categoryId
        if (draft.type == TransactionType.EXPENSE && categoryId != null) {
            budgetAlertManager.evaluate(categoryId, draft.timestamp)
        }
        id
    }

    private fun validate(draft: TransactionDraft) {
        require(draft.amount > 0L) { "Сумма должна быть больше нуля" }
        when (draft.type) {
            TransactionType.EXPENSE, TransactionType.INCOME ->
                require(draft.categoryId != null) { "Выберите категорию" }

            TransactionType.TRANSFER -> {
                require(draft.transferAccountId != null) { "Выберите счёт для зачисления" }
                require(draft.transferAccountId != draft.accountId) { "Счёт списания и зачисления должны различаться" }
            }
        }
    }
}

class UpdateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetAlertManager: BudgetAlertManager,
) {
    suspend operator fun invoke(id: Long, draft: TransactionDraft): Result<Unit> = runCatching {
        require(draft.amount > 0L) { "Сумма должна быть больше нуля" }
        when (draft.type) {
            TransactionType.EXPENSE, TransactionType.INCOME ->
                require(draft.categoryId != null) { "Выберите категорию" }

            TransactionType.TRANSFER -> {
                require(draft.transferAccountId != null) { "Выберите счёт для зачисления" }
                require(draft.transferAccountId != draft.accountId) { "Счёт списания и зачисления должны различаться" }
            }
        }
        transactionRepository.updateTransaction(id, draft)
        val categoryId = draft.categoryId
        if (draft.type == TransactionType.EXPENSE && categoryId != null) {
            budgetAlertManager.evaluate(categoryId, draft.timestamp)
        }
    }
}

class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(id: Long): Result<Unit> = runCatching {
        transactionRepository.deleteTransaction(id)
    }
}
