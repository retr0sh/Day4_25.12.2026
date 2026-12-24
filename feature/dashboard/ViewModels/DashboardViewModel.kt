package com.finpulse.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finpulse.core.model.BalanceSummary
import com.finpulse.feature.dashboard.domain.GetBalanceSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val summary: BalanceSummary = BalanceSummary(),
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    getBalanceSummary: GetBalanceSummaryUseCase,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = getBalanceSummary()
        .map { DashboardUiState(isLoading = false, summary = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
}
