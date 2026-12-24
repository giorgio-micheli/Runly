package io.github.giorgiomicheli.core.presentation.ui

import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.time.Duration

fun Duration.formatted(): String {
    // Converts the whatever the current duration is, in seconds
    val totalSeconds = inWholeSeconds
    // By dividng by 3600 (seconds in an hour) we get the amount of hours indicated by the totalSeconds value
    val hours = String.format("%02d",totalSeconds / 3600)
    // totalSeconds % 3600 gives back the minutes expressed in seconds.
    // By dividing by 60 (seconds in a minute) we get the correct amount of minutes
    val minutes = String.format("%02d", (totalSeconds % 3600) / 60)
    val seconds = String.format("%02d", totalSeconds % 60)

    return "$hours:$minutes:$seconds"
}

fun Double.toFormattedKM(): String {
    return "${this.roundToDecimals(1)} km"
}

fun Double.toFormattedKmh(): String {
    return "${roundToDecimals(1)} km/h"
}

fun Int.toFormattedMeters(): String {
    return "$this m"
}

/**
 * Like formatted(), but the hours are shown only when needed: 42:18 or 2:08:12
 */
fun Duration.toShortTime(): String {
    val hours = inWholeSeconds / 3600
    val minutes = (inWholeSeconds % 3600) / 60
    val seconds = String.format("%02d", inWholeSeconds % 60)

    return if (hours > 0) {
        "$hours:${String.format("%02d", minutes)}:$seconds"
    } else {
        "$minutes:$seconds"
    }
}

fun Duration.toFormattedPace(distanceKM: Double): String {
    val pace = toPaceValue(distanceKM)
    return if (pace == "-") pace else "$pace / km"
}

/**
 * The pace without its unit, e.g. 5:08
 */
fun Duration.toPaceValue(distanceKM: Double): String {
    if (this == Duration.ZERO || distanceKM <= 0.0) return "-"

    val secondsPerKm = (this.inWholeSeconds / distanceKM).roundToInt()
    val avgPaceMinutes = secondsPerKm / 60
    val avgPaceSeconds = String.format("%02d", secondsPerKm % 60)
    return "$avgPaceMinutes:$avgPaceSeconds"
}

/**
 * Rounds the double value to 'decimalValue' positions
 */
private fun Double.roundToDecimals(decimalCount: Int): Double {
    val factor = 10f.pow(decimalCount)
    return round(this * factor) / factor
}