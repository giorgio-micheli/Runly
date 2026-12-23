package io.github.giorgiomicheli.analytics.presentation

import io.github.giorgiomicheli.analytics.domain.AnalyticsPeriod

sealed interface AnalyticsAction {
    data class OnPeriodClick(val period: AnalyticsPeriod): AnalyticsAction
}
