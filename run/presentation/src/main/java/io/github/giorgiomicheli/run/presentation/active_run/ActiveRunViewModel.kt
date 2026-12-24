package io.github.giorgiomicheli.run.presentation.active_run

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.core.domain.run.RunRepository
import io.github.giorgiomicheli.core.domain.util.Result
import io.github.giorgiomicheli.core.presentation.ui.asUiText
import io.github.giorgiomicheli.run.domain.LocationDataCalculator
import io.github.giorgiomicheli.run.domain.RunData
import io.github.giorgiomicheli.run.domain.RunningTracker
import io.github.giorgiomicheli.run.presentation.active_run.service.ActiveRunService
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.time.Duration

class ActiveRunViewModel(
    private val runningTracker: RunningTracker,
    private val runRepository: RunRepository
) : ViewModel() {

    // Jetpack Compose state
    var state by mutableStateOf(ActiveRunState(
        shouldTrack = ActiveRunService.isServiceActive && runningTracker.isTracking.value,
        hasStartedRunning = ActiveRunService.isServiceActive,
        isGeolocalizationEnabled = runningTracker.isGeolocalizationEnabled.value
    ))
        private set

    private val eventChannel = Channel<ActiveRunEvent>()
    val events = eventChannel.receiveAsFlow()

    // We already have a variable called "shouldTrack" in the ActiveRunState, but we also want
    // to react to changes of that variable.
    // The variable in the ActiveRunState is still the single source of truth, but we want to derive
    // flow out of it.
    // We need to use the 'snapshotFlow' function. It returns a cold flow where we can use Jetpack compose state.
    private val shouldTrack = snapshotFlow { state.shouldTrack }
        // We now convert the cold flow returned by "snapshotFlow" to a kotlin state flow.
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            state.shouldTrack
        )

    private val _hasLocationPermission = MutableStateFlow(false)

    private val isTracking = combine(
        shouldTrack,
        _hasLocationPermission
    ) {
        shouldTrack, hasPermission ->
        shouldTrack && hasPermission
    }.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        false
    )

    private var hasProcessedRun = false

    init {
        _hasLocationPermission.onEach {hasPermission ->
            if (hasPermission) runningTracker.startObservingLocation()
            else runningTracker.stopObservingLocation()
        }
        .launchIn(viewModelScope)

        isTracking
            .onEach { isTracking ->
                runningTracker.setIsTracking(isTracking)
            }
            .launchIn(viewModelScope)

        // All the computing logic lives is responsibility of the RunningTracker class
        // Here we just listen to the changes in order to update the screen ui state.

        runningTracker
            .isGeolocalizationEnabled
            .onEach { isEnabled ->
                state = state.copy(
                    isGeolocalizationEnabled = isEnabled,
                    shouldTrack = if (isEnabled) state.shouldTrack else false
                )
            }
            .launchIn(viewModelScope)

        runningTracker
            .currentLocation
            .onEach {
                state = state.copy(currentLocation = it?.location)
            }
            .launchIn(viewModelScope)

        runningTracker
            .runData
            .onEach {
                // While the run is being saved the tracker is reset, but we keep showing the final data
                if (!state.isRunFinished) state = state.copy(runData = it)
            }
            .launchIn(viewModelScope)

        runningTracker
            .elapsedTime
            .onEach {
                if (!state.isRunFinished) state = state.copy(elapsedTime = it)
            }
            .launchIn(viewModelScope)
    }

    fun onAction(action: ActiveRunAction) {
        when(action) {
            is ActiveRunAction.OnBackClick -> {
                // If the run couldn't be saved there's nothing left to do here, so the user can leave
                val hasSaveFailed = state.isRunFinished && !state.isSavingRun

                if (!state.hasStartedRunning || hasSaveFailed) {
                    backButtonPressed()
                } else {
                    pauseAndAskToDiscard()
                }
            }
            is ActiveRunAction.OnDiscardClick -> pauseAndAskToDiscard()
            is ActiveRunAction.OnDiscardConfirm -> discardRun()
            is ActiveRunAction.OnDiscardDismiss -> {
                // The run stays paused, the user decides when to resume it
                state = state.copy(showDiscardDialog = false)
            }
            is ActiveRunAction.OnFinishRunClick -> {
                if (state.isRunFinished) return
                hasProcessedRun = false
                // The run can be finished without pausing it first, so we also stop the time
                state = state.copy(
                    shouldTrack = false,
                    isSavingRun = true,
                    isRunFinished = true
                )
            }
            is ActiveRunAction.OnToggleRunClick -> {
                if (state.canToggleRun) {
                    state = state.copy(
                        hasStartedRunning = true,
                        shouldTrack = !state.shouldTrack
                    )
                }
            }
            is ActiveRunAction.SubmitLocationPermissionInfo -> {
                _hasLocationPermission.value = action.acceptedLocationPermission

                state = state.copy(
                    hasLocationPermission = action.acceptedLocationPermission,
                    showLocationRationale = action.showLocationRationale
                )
            }
            is ActiveRunAction.SubmitNotificationPermissionInfo -> {
                state = state.copy(
                    showNotificationRationale = action.showNotificationRationale
                )
            }
            is ActiveRunAction.DismissRationaleDialog -> {
                state = state.copy(
                    showNotificationRationale = false,
                    showLocationRationale = false
                )
            }
            is ActiveRunAction.OnRunProcessed -> {
                if (!state.isRunFinished || hasProcessedRun) return
                hasProcessedRun = true
                finishRun(action.mapPictureBytes)
            }
        }
    }

    private fun finishRun(mapPictureBytes: ByteArray) {
        val locations = state.runData.locations
        // We consider a valid run to have at least two locations in one of its segments (there's a new
        // segment after every pause, so the first one may be too short even in a long run),
        // otherwise we can't calculate speed and all the other parameters based only on one point in the map.
        if (locations.none { it.size > 1 }) {
            runningTracker.finishRun()
            if (_hasLocationPermission.value) {
                runningTracker.startObservingLocation()
            }
            state = state.copy(
                isSavingRun = false,
                isRunFinished = false,
                hasStartedRunning = false,
                shouldTrack = false,
                elapsedTime = Duration.ZERO,
                runData = RunData()
            )
            viewModelScope.launch {
                eventChannel.send(ActiveRunEvent.InvalidRun)
            }
            return
        }

        viewModelScope.launch {
            val run = Run(
                id = null,
                duration = state.elapsedTime,
                dateTimeUtc = ZonedDateTime.now()
                    .withZoneSameInstant(ZoneId.of("UTC")),
                distanceMeters = state.runData.distanceMeters,
                // The last recorded point: the current location is missing if the GPS has been turned off
                location = locations.last { it.isNotEmpty() }.last().location.location,
                maxSpeedKmh = LocationDataCalculator.getMaxSpeed(locations),
                totalElevationMeters = LocationDataCalculator.getTotalElevationMeters(locations),
                mapPictureUrl = null
            )

            runningTracker.finishRun()

            when(val result = runRepository.upsertRun(run, mapPictureBytes, locations)) {
                is Result.Failure -> {
                    eventChannel.send(ActiveRunEvent.Error(result.failure.asUiText()))
                }
                is Result.Success -> {
                    eventChannel.send(ActiveRunEvent.RunSaved(result.data))
                }
            }

            state = state.copy(isSavingRun = false)
        }
    }

    private fun pauseAndAskToDiscard() {
        // The run is being saved, it's too late to discard it
        if (state.isRunFinished) return

        state = state.copy(
            shouldTrack = false,
            showDiscardDialog = true
        )
    }

    // Deletes the data of the run without saving it
    private fun discardRun() {
        runningTracker.finishRun()
        state = state.copy(
            showDiscardDialog = false,
            hasStartedRunning = false,
            shouldTrack = false
        )
        viewModelScope.launch {
            eventChannel.send(ActiveRunEvent.RunDiscarded)
        }
    }

    private fun backButtonPressed() {
        viewModelScope.launch {
            eventChannel.send(ActiveRunEvent.BackButtonPressed)
        }
    }

    // When the viewModel is cleared
    override fun onCleared() {
        /*
        If we just open the ActiveRun Screen without starting a run and then we just go back to the
        previous screen, we want to stop observing the location cause we're in the RunOverview Screen
        and we don't need to listen to the location of the user there.
         */
        if (!ActiveRunService.isServiceActive) {
            runningTracker.stopObservingLocation()
        }
    }
}