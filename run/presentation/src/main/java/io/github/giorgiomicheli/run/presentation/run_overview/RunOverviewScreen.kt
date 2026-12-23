@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.giorgiomicheli.run.presentation.run_overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.core.presentation.designsystem.LogoIcon
import io.github.giorgiomicheli.core.presentation.designsystem.LogoutIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyFloatingBottomBar
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyScaffold
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyToolbar
import io.github.giorgiomicheli.core.presentation.designsystem.components.Tab
import io.github.giorgiomicheli.core.presentation.designsystem.components.util.DropDownItem
import io.github.giorgiomicheli.core.presentation.ui.ObserveAsEvents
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
import io.github.giorgiomicheli.core.presentation.ui.R as UiR

// TODO: replace with the user's real initials when the profile screen is added
private const val PLACEHOLDER_INITIALS = "GM"

@Composable
fun RunOverviewScreenRoot(
    viewModel: RunOverviewViewModel = koinViewModel(),
    onActiveRunButtonClick: () -> Unit,
    onAnalyticsButtonClick: () -> Unit,
    onLogoutClick: () -> Unit
) {

    ObserveAsEvents(viewModel.events) {event ->
        when(event) {
            is RunOverviewEvent.ActiveRunButtonClicked -> onActiveRunButtonClick()
            is RunOverviewEvent.AnalyticsButtonClicked -> onAnalyticsButtonClick()
            is RunOverviewEvent.LogoutButtonClicked -> onLogoutClick()
        }
    }
    RunOverviewScreen(
        state = viewModel.state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun RunOverviewScreen(
    state: RunOverviewState,
    onAction: (RunOverviewAction) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    RunlyScaffold(
        topAppBar = {
            RunlyToolbar(
                showBackButton = false,
                title = stringResource(id = UiR.string.runly),
                scrollBehavior = scrollBehavior,
                // The system bars padding is already applied by the Scaffold in MainActivity
                windowInsets = WindowInsets(0),
                modifier = Modifier.padding(end = Spacing.space2),
                avatarInitials = PLACEHOLDER_INITIALS,
                menuItems = listOf(
                    DropDownItem(
                        icon = LogoutIcon,
                        title = stringResource(id = UiR.string.logout)
                    )
                ),
                onMenuItemClick = { onAction(RunOverviewAction.OnLogoutClick) },
                startContent = {
                    Icon(
                        modifier = Modifier.size(36.dp),
                        imageVector = LogoIcon,
                        contentDescription = null,
                        tint = Color.Unspecified // keeps the original colors of the logo
                    )
                }
            )
        },
        bottomBar = {
            RunlyFloatingBottomBar(
                selected = Tab.Runs,
                onSelect = { tab ->
                    if (tab == Tab.Analytics) onAction(RunOverviewAction.OnAnalyticsClick)
                },
                onStartRun = { onAction(RunOverviewAction.OnStartClick) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = padding.plus(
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
        RunOverviewScreen(
            state = RunOverviewState(
                runs = runs.map { it.toRunUi() },
                weekSummary = runs.toWeekSummaryUi()
            ),
            onAction = {}
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun RunOverviewScreenEmptyPreview() {
    RunlyTheme {
        RunOverviewScreen(
            state = RunOverviewState(),
            onAction = {}
        )
    }
}
