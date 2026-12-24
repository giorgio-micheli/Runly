package io.github.giorgiomicheli.run.presentation.run_overview

import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toWeekSummaryUi
import io.github.giorgiomicheli.run.presentation.run_overview.model.RunUi
import io.github.giorgiomicheli.run.presentation.run_overview.model.WeekSummaryUi

data class RunOverviewState(
    val runs: List<RunUi> = emptyList(),
    val weekSummary: WeekSummaryUi = emptyList<Run>().toWeekSummaryUi(),
    val isWeekCardExpanded: Boolean = true
)
