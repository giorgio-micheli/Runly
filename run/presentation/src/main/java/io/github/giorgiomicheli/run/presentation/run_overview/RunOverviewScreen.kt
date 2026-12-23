package io.github.giorgiomicheli.run.presentation.run_overview

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.core.domain.run.RunId
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyBackground
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.run_overview.component.CompactWeekCard
import io.github.giorgiomicheli.run.presentation.run_overview.component.EmptyContent
import io.github.giorgiomicheli.run.presentation.run_overview.component.RunListItem
import io.github.giorgiomicheli.run.presentation.run_overview.component.WeekCard
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toRunUi
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toWeekSummaryUi
import java.time.ZonedDateTime
import kotlin.time.Duration.Companion.minutes
import org.koin.androidx.compose.koinViewModel

/**
 * @param contentPadding the space covered by the bars of the home screen
 * @param onRunClick opens the detail of a run
 * @param onRunsEmpty called when there are no runs, e.g. after deleting the last one
 */
@Composable
fun RunOverviewScreenRoot(
    viewModel: RunOverviewViewModel = koinViewModel(),
    contentPadding: PaddingValues,
    onRunClick: (RunId) -> Unit,
    onRunsEmpty: () -> Unit
) {
    val hasNoRuns = viewModel.state.runs.isEmpty()
    LaunchedEffect(hasNoRuns) {
        if (hasNoRuns) onRunsEmpty()
    }

    RunOverviewScreen(
        state = viewModel.state,
        contentPadding = contentPadding,
        onRunClick = onRunClick,
        onAction = viewModel::onAction
    )
}

@Composable
private fun RunOverviewScreen(
    state: RunOverviewState,
    contentPadding: PaddingValues,
    onRunClick: (RunId) -> Unit,
    onAction: (RunOverviewAction) -> Unit
) {
    val weekCardTransition = updateTransition(
        targetState = state.isWeekCardExpanded,
        label = "weekCard"
    )
    // The runs glide to their new position when one is deleted. While the week card changes its height
    // they must follow it exactly, otherwise they lag behind and cover the "Recent runs" text
    val runPlacementSpec = if (weekCardTransition.isRunning) {
        null
    } else {
        spring(
            stiffness = Spring.StiffnessMediumLow,
            visibilityThreshold = IntOffset.VisibilityThreshold
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        userScrollEnabled = state.runs.isNotEmpty(),
        contentPadding = contentPadding.plus(
            PaddingValues(horizontal = Spacing.space4, vertical = Spacing.space3)
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.space3)
    ) {
        if (state.runs.isEmpty()) {
            item { CompactWeekCard(week = state.weekSummary) }
            item { EmptyContent() }
        } else {
            item {
                WeekCard(
                    week = state.weekSummary,
                    expandTransition = weekCardTransition,
                    onClick = { onAction(RunOverviewAction.OnWeekCardClick) }
                )
            }
            item {
                Text(
                    text = stringResource(id = R.string.recent_runs),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = Spacing.space3)
                )
            }
            items(
                items = state.runs,
                key = { it.id }
            ) { run ->
                RunListItem(
                    modifier = Modifier.animateItem(placementSpec = runPlacementSpec),
                    runUi = run,
                    onClick = { onRunClick(run.id) },
                    onDeleteClick = {
                        onAction(RunOverviewAction.DeleteRun(run))
                    }
                )
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun RunOverviewScreenPreview() {
    val runs = listOf(
        Run(
            id = "1",
            duration = 42.minutes,
            dateTimeUtc = ZonedDateTime.now(),
            distanceMeters = 8240,
            location = Location(0.0, 0.0),
            maxSpeedKmh = 15.0,
            totalElevationMeters = 38,
            mapPictureUrl = null
        )
    )
    RunlyTheme {
        RunlyBackground {
            RunOverviewScreen(
                state = RunOverviewState(
                    runs = runs.map { it.toRunUi() },
                    weekSummary = runs.toWeekSummaryUi()
                ),
                contentPadding = PaddingValues(),
                onRunClick = {},
                onAction = {}
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun RunOverviewScreenEmptyPreview() {
    RunlyTheme {
        RunlyBackground {
            RunOverviewScreen(
                state = RunOverviewState(),
                contentPadding = PaddingValues(),
                onRunClick = {},
                onAction = {}
            )
        }
    }
}
