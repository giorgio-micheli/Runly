package io.github.giorgiomicheli.run.presentation.run_overview.mapper

import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.core.presentation.ui.UiText
import io.github.giorgiomicheli.core.presentation.ui.toPaceValue
import io.github.giorgiomicheli.core.presentation.ui.toShortTime
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.run_overview.model.RunUi
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Run.toRunUi(): RunUi {
    val dateTimeInLocalTime = dateTimeUtc
        .withZoneSameInstant(ZoneId.systemDefault())

    val formattedDateTime = DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a", Locale.US)
        .format(dateTimeInLocalTime)

    val distanceKm = distanceMeters / 1000.0

    // We are sure that an id is present
    return RunUi(
        id = id!!,
        title = getRunTitle(dateTimeInLocalTime.hour),
        duration = duration.toShortTime(),
        dateTime = formattedDateTime,
        distanceKm = String.format(Locale.US, "%.2f", distanceKm),
        pace = duration.toPaceValue(distanceKm),
        mapPictureUrl = mapPictureUrl
    )
}

// TODO: add the place of the run, e.g. "Evening run · Pisa"
private fun getRunTitle(hour: Int): UiText {
    val title = when (hour) {
        in 5..11 -> R.string.morning_run
        in 12..16 -> R.string.afternoon_run
        in 17..21 -> R.string.evening_run
        else -> R.string.night_run
    }
    return UiText.StringResource(title)
}
