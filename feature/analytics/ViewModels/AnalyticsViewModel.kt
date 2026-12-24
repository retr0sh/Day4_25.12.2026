package com.finpulse.feature.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finpulse.core.model.AnalyticsSummary
import com.finpulse.core.model.DateTimeUtils
import com.finpulse.core.model.StatsRange
import com.finpulse.feature.analytics.domain.CalculateStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class StatsPeriod(val label: String) {
    WEEK("Неделя"),
    MONTH("Месяц"),
    CUSTOM("Свой период"),
}

data class AnalyticsUiState(
    val period: StatsPeriod = StatsPeriod.MONTH,
    val range: StatsRange = DateTimeUtils.monthRangeFor(),
    val customRange: StatsRange? = null,
    val summary: AnalyticsSummary = AnalyticsSummary(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val calculateStats: CalculateStatsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        selectPeriod(StatsPeriod.MONTH)
    }

    fun selectPeriod(period: StatsPeriod) {
        if (period == StatsPeriod.CUSTOM) {
            _uiState.update { it.copy(period = StatsPeriod.CUSTOM, range = it.customRange ?: it.range) }
            return
        }
        val range = when (period) {
            StatsPeriod.WEEK -> DateTimeUtils.weekRange()
            StatsPeriod.MONTH -> DateTimeUtils.monthRangeFor()
            StatsPeriod.CUSTOM -> return
        }
        _uiState.update { it.copy(period = period, range = range) }
        load(range)
    }

    fun selectCustomRange(from: Long, to: Long) {
        val normalized = if (from <= to) StatsRange(from, to) else StatsRange(to, from)
        _uiState.update {
            it.copy(period = StatsPeriod.CUSTOM, customRange = normalized, range = normalized)
        }
        load(normalized)
    }

    private fun load(range: StatsRange) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val summary = calculateStats(range)
            _uiState.update { it.copy(summary = summary, isLoading = false) }
        }
    }
}
