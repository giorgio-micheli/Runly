package io.github.giorgiomicheli.run.presentation.run_overview

import io.github.giorgiomicheli.run.presentation.run_overview.model.RunUi

/*
    Actions that a user can do on the RunOverview screen
*/

sealed interface RunOverviewAction {
    data object OnWeekCardClick: RunOverviewAction
    data class DeleteRun(val runUi: RunUi): RunOverviewAction
}