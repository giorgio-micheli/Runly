package io.github.giorgiomicheli.run.presentation.active_run

import io.github.giorgiomicheli.core.domain.run.RunId
import io.github.giorgiomicheli.core.presentation.ui.UiText

sealed interface ActiveRunEvent {
    data class Error(val error: UiText): ActiveRunEvent
    data class RunSaved(val runId: RunId): ActiveRunEvent
    data object BackButtonPressed: ActiveRunEvent
    data object RunDiscarded: ActiveRunEvent
    data object InvalidRun: ActiveRunEvent
}