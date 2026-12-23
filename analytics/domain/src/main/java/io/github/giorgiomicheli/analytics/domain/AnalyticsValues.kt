package io.github.giorgiomicheli.analytics.domain

import java.time.LocalDate
import kotlin.time.Duration

data class AnalyticsValues(
    val totalDistanceMeters: Int = 0,
    val totalTime: Duration = Duration.ZERO,
    val maxSpeedKmh: Double = 0.0,
    val avgDistanceMeters: Double = 0.0,
    val bars: List<AnalyticsBar> = emptyList()
)

/*
    One bar of the chart: a day, a week or a month, depending on the period
 */
data class AnalyticsBar(
    val startDate: LocalDate,
    val distanceMeters: Int,
    val isCurrent: Boolean // true if it contains today
)
