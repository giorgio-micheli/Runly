package io.github.giorgiomicheli.analytics.presentation

import io.github.giorgiomicheli.analytics.domain.AnalyticsBar
import io.github.giorgiomicheli.analytics.domain.AnalyticsPeriod
import io.github.giorgiomicheli.analytics.domain.AnalyticsValues
import io.github.giorgiomicheli.core.presentation.ui.UiText
import io.github.giorgiomicheli.core.presentation.ui.toPaceValue
import io.github.giorgiomicheli.core.presentation.ui.toShortTime
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.IsoFields
import java.util.Locale

fun AnalyticsValues.toAnalyticsDashboardState(period: AnalyticsPeriod): AnalyticsDashboardState {
    val totalKm = totalDistanceMeters / 1000.0
    val highestBar = bars.maxOfOrNull { it.distanceMeters } ?: 0

    return AnalyticsDashboardState(
        period = period,
        totalDistanceKm = totalKm.oneDecimal(),
        totalTime = totalTime.toShortTime(),
        avgPace = totalTime.toPaceValue(totalKm),
        maxSpeedKmh = maxSpeedKmh.oneDecimal(),
        avgDistanceKm = (avgDistanceMeters / 1000.0).oneDecimal(),
        bars = bars.map { it.toAnalyticsBarUi(period, highestBar) }
    )
}

private fun AnalyticsBar.toAnalyticsBarUi(period: AnalyticsPeriod, highestBar: Int): AnalyticsBarUi {
    val km = distanceMeters / 1000.0
    val value = when {
        distanceMeters == 0 -> ""
        // The bars of the year are narrow, there is no room for decimals in the longer values
        period == AnalyticsPeriod.YEAR && km >= 10 -> String.format(Locale.US, "%.0f", km)
        else -> km.oneDecimal()
    }

    return AnalyticsBarUi(
        label = getBarLabel(period, startDate),
        value = value,
        fraction = if (highestBar == 0) 0f else distanceMeters / highestBar.toFloat(),
        isCurrent = isCurrent
    )
}

private fun getBarLabel(period: AnalyticsPeriod, date: LocalDate): UiText {
    return when (period) {
        AnalyticsPeriod.WEEK -> UiText.DynamicString(
            date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.US)
        )
        AnalyticsPeriod.MONTH -> UiText.StringResource(
            id = R.string.week_number,
            args = arrayOf(date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR))
        )
        AnalyticsPeriod.YEAR -> UiText.DynamicString(
            date.month.getDisplayName(TextStyle.NARROW, Locale.US)
        )
    }
}

private fun Double.oneDecimal(): String {
    return String.format(Locale.US, "%.1f", this)
}
