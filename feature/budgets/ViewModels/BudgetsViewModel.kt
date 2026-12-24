package com.finpulse.feature.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finpulse.core.data.repository.BudgetRepository
import com.finpulse.core.data.repository.CategoryRepository
import com.finpulse.core.model.Budget
import com.finpulse.core.model.BudgetStatus
import com.finpulse.core.model.Category
import com.finpulse.core.model.CategoryType
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.MoneyFormatter
import com.finpulse.feature.budgets.domain.CheckBudgetLimitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetsUiState(
    val budgets: List<BudgetStatus> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val totalPlanned: Long = 0L,
    val totalSpent: Long = 0L,
)

data class BudgetDialogState(
    val editingId: Long? = null,
    val categoryId: Long? = null,
    val amountInput: String = "",
    val notifyAtPercent: Int = 80,
    val error: String? = null,
)

@HiltViewModel
class BudgetsViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val checkBudgetLimit: CheckBudgetLimitUseCase,
) : ViewModel() {

    private val month: String = DateTimeUtils.currentMonth()
    val monthLabel: String = DateTimeUtils.monthLabel(month)

    private val _dialog = MutableStateFlow<BudgetDialogState?>(null)
    val dialog: StateFlow<BudgetDialogState?> = _dialog.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val uiState: StateFlow<BudgetsUiState> = combine(
        budgetRepository.observeBudgetStatuses(month),
        categoryRepository.observeCategories(),
    ) { budgets, categories ->
        BudgetsUiState(
            budgets = budgets,
            expenseCategories = categories.filter { it.type == CategoryType.EXPENSE },
            totalPlanned = budgets.sumOf { it.budget.limitAmount },
            totalSpent = budgets.sumOf { it.spent },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetsUiState())

    init {

        viewModelScope.launch {
            budgetRepository.observeBudgetStatuses(month).first().forEach { status ->
                checkBudgetLimit(status.budget.categoryId)
            }
        }
    }

    fun openCreateDialog() {
        _dialog.value = BudgetDialogState()
    }

    fun openEditDialog(status: BudgetStatus) {
        _dialog.value = BudgetDialogState(
            editingId = status.budget.id,
            categoryId = status.budget.categoryId,
            amountInput = MoneyFormatter.minorToInput(status.budget.limitAmount),
            notifyAtPercent = status.budget.notifyAtPercent,
        )
    }

    fun updateDialog(transform: (BudgetDialogState) -> BudgetDialogState) {
        _dialog.update { current -> current?.let(transform) }
    }

    fun closeDialog() {
        _dialog.value = null
    }

    fun saveBudget() {
        val draft = _dialog.value ?: return
        val categoryId = draft.categoryId
        if (categoryId == null) {
            _dialog.value = draft.copy(error = "Выберите категорию")
            return
        }
        val amount = MoneyFormatter.parseToMinor(draft.amountInput)
        if (amount == null || amount <= 0L) {
            _dialog.value = draft.copy(error = "Введите лимит больше нуля")
            return
        }
        viewModelScope.launch {
            try {
                if (draft.editingId == null && budgetRepository.findBudget(categoryId, month) != null) {
                    _dialog.value = draft.copy(error = "Лимит для этой категории уже задан — измените его")
                    return@launch
                }
                budgetRepository.saveBudget(
                    Budget(
                        id = draft.editingId ?: 0L,
                        categoryId = categoryId,
                        limitAmount = amount,
                        periodMonth = month,
                        notifyAtPercent = draft.notifyAtPercent,
                    ),
                )
                _dialog.value = null
                checkBudgetLimit(categoryId)
            } catch (e: Exception) {
                _dialog.value = draft.copy(error = e.message ?: "Не удалось сохранить лимит")
            }
        }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch {
            try {
                budgetRepository.deleteBudget(id)
            } catch (e: Exception) {
                _message.value = e.message ?: "Не удалось удалить лимит"
            }
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}
