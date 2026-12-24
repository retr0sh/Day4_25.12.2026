package com.finpulse.feature.dashboard.domain

import com.finpulse.core.data.repository.AccountRepository
import com.finpulse.core.data.repository.TransactionRepository
import com.finpulse.core.model.BalanceSummary
import com.finpulse.core.model.DateTimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetBalanceSummaryUseCase @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(): Flow<BalanceSummary> {
        val month = DateTimeUtils.currentMonth()
        return combine(
            accountRepository.observeAccounts(),
            transactionRepository.observeMonthTotals(month),
            transactionRepository.observeRecent(5),
        ) { accounts, totals, recent ->
            BalanceSummary(
                totalBalance = accounts.sumOf { it.balance },
                accounts = accounts,
                monthIncome = totals.income,
                monthExpense = totals.expense,
                recentTransactions = recent,
            )
        }
    }
}
