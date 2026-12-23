package io.github.giorgiomicheli.run.presentation.run_overview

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyBackground
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.run_overview.component.EmptyContent
import io.github.giorgiomicheli.run.presentation.run_overview.component.EmptyWeekCard
import io.github.giorgiomicheli.run.presentation.run_overview.component.RunListItem
import io.github.giorgiomicheli.run.presentation.run_overview.component.WeekCard
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toRunUi
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toWeekSummaryUi
import org.koin.androidx.compose.koinViewModel
import java.time.ZonedDateTime
import kotlin.time.Duration.Companion.minutes

/**
 * @param contentPadding the space covered by the bars of the home screen
 */
@Composable
fun RunOverviewScreenRoot(
    viewModel: RunOverviewViewModel = koinViewModel(),
    contentPadding: PaddingValues
) {
    RunOverviewScreen(
        state = viewModel.state,
        contentPadding = contentPadding,
        onAction = viewModel::onAction
    )
}

@Composable
private fun RunOverviewScreen(
    state: RunOverviewState,
    contentPadding: PaddingValues,
    onAction: (RunOverviewAction) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding.plus(
            PaddingValues(horizontal = Spacing.space4, vertical = Spacing.space3)
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.space3)
    ) {
        if (state.runs.isEmpty()) {
            item { EmptyWeekCard(week = state.weekSummary) }
            item { EmptyContent() }
        } else {
            item { WeekCard(week = state.weekSummary) }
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
                    modifier = Modifier.animateItem(),
                    runUi = run,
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
                onAction = {}
            )
        }
    }
}
