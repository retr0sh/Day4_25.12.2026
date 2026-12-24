package com.finpulse.feature.transactions.domain

import com.finpulse.core.model.TransactionFilter
import com.finpulse.core.model.TransactionType
import javax.inject.Inject

class FilterUseCase @Inject constructor() {
    operator fun invoke(
        query: String,
        accountId: Long?,
        categoryId: Long?,
        type: TransactionType?,
    ): TransactionFilter = TransactionFilter(
        query = query.trim().take(MAX_QUERY_LENGTH),
        accountId = accountId?.takeIf { it > 0L },
        categoryId = categoryId?.takeIf { it > 0L },
        type = type,
    )

    private companion object {
        const val MAX_QUERY_LENGTH = 80
    }
}
