package io.github.giorgiomicheli.analytics.presentation

import io.github.giorgiomicheli.analytics.domain.AnalyticsPeriod
import io.github.giorgiomicheli.core.presentation.ui.UiText

data class AnalyticsDashboardState(
    val period: AnalyticsPeriod = AnalyticsPeriod.MONTH,
    val totalDistanceKm: String = "0.0",
    val totalTime: String = "0:00",
    val avgPace: String = "-",
    val maxSpeedKmh: String = "0.0",
    val avgDistanceKm: String = "0.0",
    val bars: List<AnalyticsBarUi> = emptyList()
)

data class AnalyticsBarUi(
    val label: UiText,
    val value: String, // empty when there are no runs
    val fraction: Float, // from 0 (no runs) to 1 (the highest bar)
    val isCurrent: Boolean
)
