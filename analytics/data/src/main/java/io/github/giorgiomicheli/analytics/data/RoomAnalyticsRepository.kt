package io.github.giorgiomicheli.analytics.data

import io.github.giorgiomicheli.analytics.domain.AnalyticsBar
import io.github.giorgiomicheli.analytics.domain.AnalyticsPeriod
import io.github.giorgiomicheli.analytics.domain.AnalyticsRepository
import io.github.giorgiomicheli.analytics.domain.AnalyticsValues
import io.github.giorgiomicheli.core.database.dao.AnalyticsDao
import io.github.giorgiomicheli.core.database.mappers.toDomain
import io.github.giorgiomicheli.core.domain.run.Run
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Duration.Companion.milliseconds

class RoomAnalyticsRepository(
    private val analyticsDao: AnalyticsDao
): AnalyticsRepository {

    override fun getAnalyticsValues(period: AnalyticsPeriod): Flow<AnalyticsValues> {
        val today = LocalDate.now()
        val barDates = getBarDates(period, today)

        // The first bar starts together with the period
        val startUtc = barDates.first()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toString()

        return analyticsDao.getRunsFrom(startUtc).map { entities ->
            val runs = entities.map { it.toDomain() }
            val totalMeters = runs.sumOf { it.distanceMeters }

            AnalyticsValues(
                totalDistanceMeters = totalMeters,
                totalTime = runs.sumOf { it.duration.inWholeMilliseconds }.milliseconds,
                maxSpeedKmh = runs.maxOfOrNull { it.maxSpeedKmh } ?: 0.0,
                avgDistanceMeters = if (runs.isEmpty()) 0.0 else totalMeters.toDouble() / runs.size,
                bars = getBars(barDates, runs, today)
            )
        }
    }

    /**
     * The first day of every bar: the days of the week, the weeks of the month or the months of the year
     */
    private fun getBarDates(period: AnalyticsPeriod, today: LocalDate): List<LocalDate> {
        return when (period) {
            AnalyticsPeriod.WEEK -> {
                val monday = today.with(DayOfWeek.MONDAY)
                List(7) { monday.plusDays(it.toLong()) }
            }
            AnalyticsPeriod.MONTH -> {
                // The first bar starts on the first day of the month, the others on Monday
                val firstDay = today.withDayOfMonth(1)
                val monthDays = List(today.lengthOfMonth()) { firstDay.plusDays(it.toLong()) }
                monthDays.filter { it == firstDay || it.dayOfWeek == DayOfWeek.MONDAY }
            }
            AnalyticsPeriod.YEAR -> {
                val firstDay = today.withDayOfYear(1)
                List(12) { firstDay.plusMonths(it.toLong()) }
            }
        }
    }

    private fun getBars(
        barDates: List<LocalDate>,
        runs: List<Run>,
        today: LocalDate
    ): List<AnalyticsBar> {
        // A date belongs to the last bar that starts before it, or on the same day
        val currentBarDate = barDates.last { it <= today }
        val runsPerBar = runs.groupBy { run ->
            val runDate = run.dateTimeUtc
                .withZoneSameInstant(ZoneId.systemDefault())
                .toLocalDate()
            barDates.last { it <= runDate }
        }

        return barDates.map { date ->
            AnalyticsBar(
                startDate = date,
                distanceMeters = runsPerBar[date].orEmpty().sumOf { it.distanceMeters },
                isCurrent = date == currentBarDate
            )
        }
    }
}
