package io.github.giorgiomicheli.analytics.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.giorgiomicheli.analytics.domain.AnalyticsPeriod
import io.github.giorgiomicheli.analytics.presentation.components.AnalyticsCard
import io.github.giorgiomicheli.analytics.presentation.components.DistanceCard
import io.github.giorgiomicheli.core.presentation.designsystem.GaugeIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RouteIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.StopwatchIcon
import io.github.giorgiomicheli.core.presentation.designsystem.TrophyIcon
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyBackground
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlySegmentedControl
import io.github.giorgiomicheli.core.presentation.ui.UiText
import org.koin.androidx.compose.koinViewModel

/**
 * @param contentPadding the space covered by the bars of the home screen
 */
@Composable
fun AnalyticsDashboardScreenRoot(
    viewModel: AnalyticsDashboardViewModel = koinViewModel(),
    contentPadding: PaddingValues
) {
    AnalyticsDashboardScreen(
        state = viewModel.state,
        contentPadding = contentPadding,
        onAction = viewModel::onAction
    )
}

@Composable
private fun AnalyticsDashboardScreen(
    state: AnalyticsDashboardState,
    contentPadding: PaddingValues,
    onAction: (AnalyticsAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = Spacing.space4, vertical = Spacing.space3),
        verticalArrangement = Arrangement.spacedBy(Spacing.space4)
    ) {
        Text(
            text = stringResource(id = R.string.analytics),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        // Same order as the AnalyticsPeriod enum
        RunlySegmentedControl(
            options = listOf(
                stringResource(id = R.string.week),
                stringResource(id = R.string.month),
                stringResource(id = R.string.year)
            ),
            selectedIndex = state.period.ordinal,
            onSelect = { index ->
                onAction(AnalyticsAction.OnPeriodClick(AnalyticsPeriod.entries[index]))
            }
        )
        DistanceCard(
            distanceKm = state.totalDistanceKm,
            bars = state.bars
        )
        StatsGrid(state = state)
    }
}

@Composable
private fun StatsGrid(state: AnalyticsDashboardState) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.space3)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space3)) {
            AnalyticsCard(
                title = stringResource(id = R.string.total_time),
                value = state.totalTime,
                icon = StopwatchIcon,
                modifier = Modifier.weight(1f)
            )
            AnalyticsCard(
                title = stringResource(id = R.string.avg_pace),
                value = state.avgPace,
                unit = stringResource(id = R.string.unit_pace),
                icon = GaugeIcon,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space3)) {
            AnalyticsCard(
                title = stringResource(id = R.string.fastest_run),
                value = state.maxSpeedKmh,
                unit = stringResource(id = R.string.unit_kmh),
                icon = TrophyIcon,
                iconTint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            AnalyticsCard(
                title = stringResource(id = R.string.avg_distance),
                value = state.avgDistanceKm,
                unit = stringResource(id = R.string.unit_km),
                icon = RouteIcon,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun AnalyticsDashboardScreenPreview() {
    RunlyTheme {
        RunlyBackground {
            AnalyticsDashboardScreen(
                state = AnalyticsDashboardState(
                    totalDistanceKm = "86.4",
                    totalTime = "7:32:10",
                    avgPace = "5:14",
                    maxSpeedKmh = "13.6",
                    avgDistanceKm = "7.2",
                    bars = listOf(
                        AnalyticsBarUi(UiText.DynamicString("Wk 41"), "14.2", 0.58f, false),
                        AnalyticsBarUi(UiText.DynamicString("Wk 42"), "18.6", 0.76f, false),
                        AnalyticsBarUi(UiText.DynamicString("Wk 43"), "24.6", 1f, false),
                        AnalyticsBarUi(UiText.DynamicString("Wk 44"), "15.8", 0.64f, false),
                        AnalyticsBarUi(UiText.DynamicString("Wk 45"), "13.2", 0.54f, true)
                    )
                ),
                contentPadding = PaddingValues(),
                onAction = {}
            )
        }
    }
}
