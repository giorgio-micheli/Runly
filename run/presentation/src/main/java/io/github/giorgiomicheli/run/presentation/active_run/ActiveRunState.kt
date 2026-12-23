package io.github.giorgiomicheli.run.presentation.active_run

import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.run.domain.RunData
import kotlin.time.Duration

data class ActiveRunState(
    val elapsedTime: Duration = Duration.ZERO,
    val runData: RunData = RunData(),
    val isGeolocalizationEnabled: Boolean = true,
    val hasLocationPermission: Boolean = true,
    val shouldTrack: Boolean = false,
    val hasStartedRunning: Boolean = false,
    val currentLocation: Location? = null,
    val isRunFinished: Boolean = false,
    val isSavingRun: Boolean = false,
    val showLocationRationale: Boolean = false,
    val showNotificationRationale: Boolean = false,
    val showDiscardDialog: Boolean = false
) {
    val isPaused: Boolean
        get() = hasStartedRunning && !shouldTrack

    // Pausing is always allowed. Resuming needs the geolocalization, starting also needs a position
    val canToggleRun: Boolean
        get() = when {
            isRunFinished -> false
            shouldTrack -> true
            hasStartedRunning -> isGeolocalizationEnabled
            else -> isGeolocalizationEnabled && currentLocation != null
        }
}
