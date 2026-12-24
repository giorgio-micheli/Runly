package io.github.giorgiomicheli.run.presentation.run_overview

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.giorgiomicheli.core.domain.run.RunRepository
import io.github.giorgiomicheli.core.domain.run.SyncRunScheduler
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toRunUi
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toWeekSummaryUi
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch

class RunOverviewViewModel(
    private val runRepository: RunRepository,
    private val syncRunScheduler: SyncRunScheduler
) : ViewModel() {

    var state by mutableStateOf(RunOverviewState())
        private set

    init {
        // Start fetching runs from the remote server after 30 minutes
        viewModelScope.launch {
            syncRunScheduler.scheduleSync(
                type = SyncRunScheduler.SyncType.FetchRuns(30.minutes)
            )
        }
        /*
         We collect this cold flow in the viewModelScop.
         Whenever the runs table is updated this a new list of runs will arrive and
         will be displayed, until the viewModel exist in memory.
         */
        // combine runs every time that one of these flows emits a new value
        combine(
            runRepository.getRuns(),
            runRepository.getRunIdsWithTrack(),
            runRepository.getPendingRunIds()
        ) { runs, runIdsWithTrack, pendingRunIds ->
            val runsUi = runs.map {
                it.toRunUi().copy(
                    hasTrack = it.id in runIdsWithTrack,
                    isWaitingToSync = it.id in pendingRunIds
                )
            }
            state = state.copy(
                runs = runsUi,
                weekSummary = runs.toWeekSummaryUi()
            )
        }.launchIn(viewModelScope)

        // executed only one time, it's not a flow
        viewModelScope.launch {
            /*
            Only after syncing the pending runs that we still have locally
            we know that the backend is up-to-date.
            So the runs that we fetch after the sync reflect the real runs.
             */
            runRepository.syncPendingRuns()
            runRepository.fetchRuns()
        }
    }

    fun onAction(action: RunOverviewAction) {
        when (action) {
            is RunOverviewAction.OnWeekCardClick -> {
                state = state.copy(isWeekCardExpanded = !state.isWeekCardExpanded)
            }
            is RunOverviewAction.DeleteRun -> {
                viewModelScope.launch {
                    runRepository.deleteRun(action.runUi.id)
                }
            }
        }
    }
}
