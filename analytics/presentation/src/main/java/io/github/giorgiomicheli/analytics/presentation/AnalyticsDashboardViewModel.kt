package io.github.giorgiomicheli.analytics.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.giorgiomicheli.analytics.domain.AnalyticsPeriod
import io.github.giorgiomicheli.analytics.domain.AnalyticsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AnalyticsDashboardViewModel(
    private val analyticsRepository: AnalyticsRepository
): ViewModel() {

    var state by mutableStateOf(AnalyticsDashboardState())
        private set

    private var valuesJob: Job? = null

    init {
        loadValues(state.period)
    }

    fun onAction(action: AnalyticsAction) {
        when (action) {
            is AnalyticsAction.OnPeriodClick -> loadValues(action.period)
        }
    }

    private fun loadValues(period: AnalyticsPeriod) {
        // Stop listening to the previous period, otherwise it would keep updating the state
        valuesJob?.cancel()
        valuesJob = analyticsRepository.getAnalyticsValues(period)
            .onEach { values ->
                state = values.toAnalyticsDashboardState(period)
            }
            .launchIn(viewModelScope)
    }
}
