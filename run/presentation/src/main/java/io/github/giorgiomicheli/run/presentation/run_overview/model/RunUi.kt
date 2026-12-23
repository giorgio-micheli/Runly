package io.github.giorgiomicheli.run.presentation.run_overview.model

import io.github.giorgiomicheli.core.presentation.ui.UiText

data class RunUi(
    val id: String,
    val title: UiText,
    val duration: String,
    val dateTime: String,
    val distanceKm: String,
    val pace: String,
    val mapPictureUrl: String?,
    // Only the runs with a GPS track on this device can be opened
    val hasTrack: Boolean = false,
    // TODO: set it to true for the runs that are still in the pending sync table
    val isWaitingToSync: Boolean = false
)
