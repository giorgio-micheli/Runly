package io.github.giorgiomicheli.run.presentation.run_detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.giorgiomicheli.core.domain.run.RunId
import io.github.giorgiomicheli.core.domain.run.RunRepository
import io.github.giorgiomicheli.run.domain.RunTrackCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RunDetailViewModel(
    private val runId: RunId,
    private val runRepository: RunRepository,
    private val applicationScope: CoroutineScope
) : ViewModel() {

    var state by mutableStateOf(RunDetailState())
        private set

    private val eventChannel = Channel<RunDetailEvent>()
    val events = eventChannel.receiveAsFlow()

    init {
        loadRun()
    }

    fun onAction(action: RunDetailAction) {
        when (action) {
            is RunDetailAction.OnSampleSelected -> {
                state = state.copy(selectedIndex = action.index)
            }
            is RunDetailAction.OnDeleteConfirm -> deleteRun()
        }
    }

    private fun loadRun() {
        viewModelScope.launch {
            val run = runRepository.getRun(runId) ?: return@launch
            val track = runRepository.getTrack(runId)
            // The track can have thousands of points
            val bestKilometer = withContext(Dispatchers.Default) {
                RunTrackCalculator.getBestKilometer(track)
            }
            val samples = withContext(Dispatchers.Default) {
                RunTrackCalculator.getSamples(track)
            }

            state = state.copy(
                run = run.toRunDetailUi(bestKilometer),
                track = track,
                samples = samples
            )
        }
    }

    private fun deleteRun() {
        // It also deletes the run from the back-end, so it must go on after the screen is closed
        applicationScope.launch {
            runRepository.deleteRun(runId)
        }
        viewModelScope.launch {
            eventChannel.send(RunDetailEvent.RunDeleted)
        }
    }
}
