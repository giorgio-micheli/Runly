package io.github.giorgiomicheli.run.presentation.run_overview.model

data class WeekSummaryUi(
    val distanceKm: String = "0.0",
    val runsCount: String = "0",
    val time: String = "0:00",
    val pace: String = "-",
    val days: List<WeekDayUi> = emptyList(),
    // Difference with the previous week, e.g. "+3.2". The badge is hidden when null
    val comparisonKm: String? = null
)

data class WeekDayUi(
    val label: String,
    val barFraction: Float, // from 0 (no runs) to 1 (the day with the longest distance)
    val isToday: Boolean
)
