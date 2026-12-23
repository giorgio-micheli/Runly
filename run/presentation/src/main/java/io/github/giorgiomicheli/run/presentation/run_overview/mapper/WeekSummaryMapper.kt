package io.github.giorgiomicheli.run.presentation.run_overview.mapper

import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.core.presentation.ui.toPaceValue
import io.github.giorgiomicheli.core.presentation.ui.toShortTime
import io.github.giorgiomicheli.run.presentation.run_overview.model.WeekDayUi
import io.github.giorgiomicheli.run.presentation.run_overview.model.WeekSummaryUi
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

/**
 * Summary of the current week, from Monday to Sunday
 */
fun List<Run>.toWeekSummaryUi(today: LocalDate = LocalDate.now()): WeekSummaryUi {
    val monday = today.with(DayOfWeek.MONDAY)
    val weekDays = List(7) { monday.plusDays(it.toLong()) }

    val weekRuns = filter { it.localDate() in weekDays }
    val metersPerDay = weekDays.map { day ->
        weekRuns.filter { it.localDate() == day }.sumOf { it.distanceMeters }
    }
    val longestDay = metersPerDay.max()

    val totalKm = metersPerDay.sum() / 1000.0
    val totalTime = weekRuns.sumOf { it.duration.inWholeSeconds }.seconds

    return WeekSummaryUi(
        distanceKm = String.format(Locale.US, "%.1f", totalKm),
        runsCount = weekRuns.size.toString(),
        time = totalTime.toShortTime(),
        pace = totalTime.toPaceValue(totalKm),
        days = weekDays.mapIndexed { index, day ->
            WeekDayUi(
                label = day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.US),
                barFraction = if (longestDay == 0) 0f else metersPerDay[index] / longestDay.toFloat(),
                isToday = day == today
            )
        }
    )
}

private fun Run.localDate(): LocalDate {
    return dateTimeUtc.withZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
}
