package io.github.giorgiomicheli.run.presentation.run_detail

import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.core.presentation.ui.UiText
import io.github.giorgiomicheli.core.presentation.ui.toPaceValue
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toRunUi
import java.util.Locale
import kotlin.time.Duration

data class RunDetailUi(
    val title: UiText,
    val dateTime: String,
    val distanceKm: String,
    val duration: String,
    val pace: String,
    val elevationMeters: String,
    val avgSpeedKmh: String,
    val maxSpeedKmh: String,
    val bestKilometerPace: String
)

/**
 * @param bestKilometer null if the run is shorter than one kilometer
 */
fun Run.toRunDetailUi(bestKilometer: Duration?): RunDetailUi {
    // The data shown in the list has the same format here
    val runUi = toRunUi()

    return RunDetailUi(
        title = runUi.title,
        dateTime = runUi.dateTime,
        distanceKm = runUi.distanceKm,
        duration = runUi.duration,
        pace = runUi.pace,
        elevationMeters = totalElevationMeters.toString(),
        avgSpeedKmh = String.format(Locale.US, "%.1f", avgSpeedKmh),
        maxSpeedKmh = String.format(Locale.US, "%.1f", maxSpeedKmh),
        bestKilometerPace = bestKilometer?.toPaceValue(distanceKM = 1.0) ?: "-"
    )
}
