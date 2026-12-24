package com.finpulse.feature.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import com.finpulse.core.data.repository.AccountRepository
import com.finpulse.core.data.repository.CategoryRepository
import com.finpulse.core.data.repository.TransactionRepository
import com.finpulse.core.model.Account
import com.finpulse.core.model.Category
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.TransactionDetails
import com.finpulse.core.model.TransactionType
import com.finpulse.feature.transactions.domain.FilterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

sealed interface TransactionListRow {
    data class Header(val dayKey: String, val label: String) : TransactionListRow
    data class Item(val details: TransactionDetails) : TransactionListRow
}

data class TransactionsUiState(
    val query: String = "",
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedAccountId: Long? = null,
    val selectedCategoryId: Long? = null,
    val selectedType: TransactionType? = null,
) {
    val hasActiveFilters: Boolean
        get() = selectedAccountId != null || selectedCategoryId != null || selectedType != null
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class TransactionsListViewModel @Inject constructor(
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    transactionRepository: TransactionRepository,
    private val filterUseCase: FilterUseCase,
) : ViewModel() {

    private val filters = MutableStateFlow(TransactionsUiState())

    val uiState: StateFlow<TransactionsUiState> = combine(
        filters,
        accountRepository.observeAccounts(),
        categoryRepository.observeCategories(),
    ) { filter, accounts, categories ->
        filter.copy(accounts = accounts, categories = categories)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TransactionsUiState())

    val transactions: Flow<PagingData<TransactionListRow>> = filters
        .debounce(200)
        .map { state ->
            filterUseCase(
                query = state.query,
                accountId = state.selectedAccountId,
                categoryId = state.selectedCategoryId,
                type = state.selectedType,
            )
        }
        .distinctUntilChanged()
        .flatMapLatest { filter ->
            transactionRepository.pagedTransactions(filter).map { paging ->
                paging
                    .map<TransactionDetails, TransactionListRow> { details -> TransactionListRow.Item(details) }
                    .insertSeparators { before, after ->
                        val nextItem = after as? TransactionListRow.Item ?: return@insertSeparators null
                        val nextDate = DateTimeUtils.dayKey(nextItem.details.transaction.timestamp)
                        val prevDate = (before as? TransactionListRow.Item)?.let {
                            DateTimeUtils.dayKey(it.details.transaction.timestamp)
                        }
                        if (prevDate != nextDate) {
                            TransactionListRow.Header(
                                dayKey = nextDate,
                                label = DateTimeUtils.dayLabel(nextItem.details.transaction.timestamp),
                            )
                        } else {
                            null
                        }
                    }
            }
        }
        .cachedIn(viewModelScope)

    fun onQueryChange(value: String) {
        filters.update { it.copy(query = value.take(MAX_QUERY_LENGTH)) }
    }

    fun onAccountFilter(id: Long?) {
        filters.update { it.copy(selectedAccountId = id) }
    }

    fun onCategoryFilter(id: Long?) {
        filters.update { it.copy(selectedCategoryId = id) }
    }

    fun onTypeFilter(type: TransactionType?) {
        filters.update { it.copy(selectedType = type) }
    }

    fun clearFilters() {
        filters.update {
            it.copy(selectedAccountId = null, selectedCategoryId = null, selectedType = null)
        }
    }

    private companion object {
        const val MAX_QUERY_LENGTH = 80
    }
}
