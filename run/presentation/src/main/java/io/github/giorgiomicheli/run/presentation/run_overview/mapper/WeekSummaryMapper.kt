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
import kotlin.math.roundToInt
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
        comparisonKm = compareWithLastWeek(monday, today),
        days = weekDays.mapIndexed { index, day ->
            WeekDayUi(
                label = day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.US),
                barFraction = if (longestDay == 0) 0f else metersPerDay[index] / longestDay.toFloat(),
                isToday = day == today
            )
        }
    )
}

/**
 * Compares the same days of the two weeks, from Monday to today: the current week isn't over yet, so
 * it would almost always lose against the whole previous one.
 *
 * @return e.g. "+3.2" or "-1.5", null if there are no runs in the previous week
 */
private fun List<Run>.compareWithLastWeek(monday: LocalDate, today: LocalDate): String? {
    val lastMonday = monday.minusWeeks(1)
    if (none { it.localDate() >= lastMonday && it.localDate() < monday }) return null

    val currentMeters = metersBetween(monday, today)
    val previousMeters = metersBetween(lastMonday, today.minusWeeks(1))
    // Rounded to one decimal before formatting, so a tiny difference isn't shown as "-0.0"
    val hundredsOfMeters = ((currentMeters - previousMeters) / 100.0).roundToInt()

    return if (hundredsOfMeters == 0) "0.0"
    else String.format(Locale.US, "%+.1f", hundredsOfMeters / 10.0)
}

private fun List<Run>.metersBetween(firstDay: LocalDate, lastDay: LocalDate): Int {
    return filter { it.localDate() in firstDay..lastDay }.sumOf { it.distanceMeters }
}

private fun Run.localDate(): LocalDate {
    return dateTimeUtc.withZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
}
