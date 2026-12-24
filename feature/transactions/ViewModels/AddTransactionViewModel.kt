package com.finpulse.feature.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finpulse.core.data.repository.AccountRepository
import com.finpulse.core.data.repository.CategoryRepository
import com.finpulse.core.data.repository.TransactionRepository
import com.finpulse.core.model.Account
import com.finpulse.core.model.Category
import com.finpulse.core.model.CategoryType
import com.finpulse.core.model.Currency
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.core.model.TransactionDraft
import com.finpulse.core.model.TransactionType
import com.finpulse.feature.transactions.domain.CreateTransactionUseCase
import com.finpulse.feature.transactions.domain.DeleteTransactionUseCase
import com.finpulse.feature.transactions.domain.UpdateTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddTransactionUiState(
    val editingId: Long? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val amountInput: String = "",
    val selectedCategoryId: Long? = null,
    val selectedAccountId: Long? = null,
    val transferAccountId: Long? = null,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
) {
    val isEditing: Boolean get() = editingId != null

    val filteredCategories: List<Category>
        get() = when (type) {
            TransactionType.EXPENSE -> categories.filter { it.type == CategoryType.EXPENSE }
            TransactionType.INCOME -> categories.filter { it.type == CategoryType.INCOME }
            TransactionType.TRANSFER -> emptyList()
        }

    val currency: Currency
        get() = accounts.firstOrNull { it.id == selectedAccountId }?.currency ?: Currency.RUB
}

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val createTransaction: CreateTransactionUseCase,
    private val updateTransaction: UpdateTransactionUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                accountRepository.observeAccounts(),
                categoryRepository.observeCategories(),
            ) { accounts, categories -> accounts to categories }
                .collect { (accounts, categories) ->
                    _uiState.update { state ->
                        val selectedAccount = state.selectedAccountId
                            ?: accounts.firstOrNull()?.id
                        state.copy(
                            accounts = accounts,
                            categories = categories,
                            selectedAccountId = selectedAccount,
                        )
                    }
                }
        }
    }

    fun start(transactionId: Long?) {
        viewModelScope.launch {
            val accounts = accountRepository.getAccounts()
            val categories = categoryRepository.getCategories()
            if (transactionId == null) {
                _uiState.value = AddTransactionUiState(
                    accounts = accounts,
                    categories = categories,
                    selectedAccountId = accounts.firstOrNull()?.id,
                )
                return@launch
            }
            val details = transactionRepository.getTransaction(transactionId)
            if (details == null) {
                _uiState.value = AddTransactionUiState(
                    accounts = accounts,
                    categories = categories,
                    error = "Операция не найдена",
                )
                return@launch
            }
            val tx = details.transaction
            _uiState.value = AddTransactionUiState(
                editingId = tx.id,
                type = tx.type,
                amountInput = MoneyFormatter.minorToInput(tx.amount),
                selectedCategoryId = tx.categoryId,
                selectedAccountId = tx.accountId,
                transferAccountId = tx.transferAccountId,
                note = tx.note,
                timestamp = tx.timestamp,
                accounts = accounts,
                categories = categories,
            )
        }
    }

    fun onTypeChange(type: TransactionType) {
        _uiState.update { state ->
            val allowed = when (type) {
                TransactionType.EXPENSE -> state.categories.filter { it.type == CategoryType.EXPENSE }
                TransactionType.INCOME -> state.categories.filter { it.type == CategoryType.INCOME }
                TransactionType.TRANSFER -> emptyList()
            }
            state.copy(
                type = type,
                selectedCategoryId = if (type == TransactionType.TRANSFER) {
                    null
                } else {
                    state.selectedCategoryId?.takeIf { id -> allowed.any { it.id == id } }
                },
                transferAccountId = if (type == TransactionType.TRANSFER) state.transferAccountId else null,
                error = null,
            )
        }
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amountInput = value, error = null) }
    }

    fun onCategorySelect(id: Long) {
        _uiState.update { it.copy(selectedCategoryId = id, error = null) }
    }

    fun onAccountSelect(id: Long) {
        _uiState.update { state ->
            state.copy(
                selectedAccountId = id,
                transferAccountId = state.transferAccountId?.takeIf { it != id },
                error = null,
            )
        }
    }

    fun onTransferAccountSelect(id: Long) {
        _uiState.update { it.copy(transferAccountId = id, error = null) }
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(note = value.take(120)) }
    }

    fun onDateSelect(timestamp: Long) {
        _uiState.update { it.copy(timestamp = timestamp) }
    }

    fun consumeError() {
        _uiState.update { it.copy(error = null) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return
        val amount = MoneyFormatter.parseToMinor(state.amountInput)
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(error = "Введите сумму больше нуля") }
            return
        }
        if (state.selectedAccountId == null) {
            _uiState.update { it.copy(error = "Выберите счёт") }
            return
        }
        val draft = TransactionDraft(
            accountId = state.selectedAccountId,
            categoryId = if (state.type == TransactionType.TRANSFER) null else state.selectedCategoryId,
            amount = amount,
            type = state.type,
            timestamp = state.timestamp,
            note = state.note.trim(),
            transferAccountId = if (state.type == TransactionType.TRANSFER) state.transferAccountId else null,
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            val result = if (state.editingId == null) {
                createTransaction(draft).map { Unit }
            } else {
                updateTransaction(state.editingId, draft)
            }
            result.fold(
                onSuccess = { _uiState.update { it.copy(isSaving = false, saved = true) } },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = error.message ?: "Не удалось сохранить операцию",
                        )
                    }
                },
            )
        }
    }

    fun delete() {
        val id = _uiState.value.editingId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            deleteTransaction(id).fold(
                onSuccess = { _uiState.update { it.copy(isSaving = false, saved = true) } },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = error.message ?: "Не удалось удалить операцию",
                        )
                    }
                },
            )
        }
    }
}
