package io.github.giorgiomicheli.run.presentation.run_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.presentation.designsystem.ClockIcon
import io.github.giorgiomicheli.core.presentation.designsystem.GaugeIcon
import io.github.giorgiomicheli.core.presentation.designsystem.MountainIcon
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyActionButton
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric
import io.github.giorgiomicheli.core.presentation.ui.UiText
import io.github.giorgiomicheli.run.domain.TrackSample
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.run_detail.RunDetailUi

/*
    Panel above the bottom part of the map, with all the data of the run
 */
@Composable
fun RunDetailPanel(
    run: RunDetailUi,
    samples: List<TrackSample>,
    selectedIndex: Int?,
    onSampleSelected: (Int) -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(topStart = Radius.xl, topEnd = Radius.xl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            // Darker than the map, with a border that draws its outline
            .background(MaterialTheme.colorScheme.background)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = shape
            )
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.space5, vertical = Spacing.space6),
        verticalArrangement = Arrangement.spacedBy(Spacing.space6)
    ) {
        Column {
            Text(
                text = run.title.asString(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = run.dateTime,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        RunlyMetric(
            label = stringResource(R.string.distance),
            value = run.distanceKm,
            unit = stringResource(R.string.unit_km),
            valueStyle = MaterialTheme.typography.displayLarge
        )
        MainStats(run = run)
        SecondaryStats(run = run)
        if (samples.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = stringResource(R.string.pace_and_elevation),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            RunChart(
                samples = samples,
                selectedIndex = selectedIndex,
                onSampleSelected = onSampleSelected
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space3)) {
            RunlyActionButton(
                text = stringResource(R.string.share),
                isLoading = false,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                onClick = onShareClick
            )
            RunlyActionButton(
                text = stringResource(R.string.delete_run),
                isLoading = false,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
                onClick = onDeleteClick
            )
        }
    }
}

@Composable
private fun MainStats(run: RunDetailUi) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.space2)
    ) {
        RunlyMetric(
            label = stringResource(R.string.time),
            value = run.duration,
            valueStyle = MaterialTheme.typography.displaySmall,
            icon = ClockIcon,
            modifier = Modifier.weight(1f)
        )
        RunlyMetric(
            label = stringResource(R.string.avg_pace),
            value = run.pace,
            unit = stringResource(R.string.unit_pace),
            valueStyle = MaterialTheme.typography.displaySmall,
            icon = GaugeIcon,
            modifier = Modifier.weight(1f)
        )
        RunlyMetric(
            label = stringResource(R.string.elevation),
            value = run.elevationMeters,
            unit = stringResource(R.string.unit_m),
            valueStyle = MaterialTheme.typography.displaySmall,
            icon = MountainIcon,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SecondaryStats(run: RunDetailUi) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.space2)
    ) {
        RunlyMetric(
            label = stringResource(R.string.avg_speed),
            value = run.avgSpeedKmh,
            unit = stringResource(R.string.unit_kmh),
            modifier = Modifier.weight(1f)
        )
        RunlyMetric(
            label = stringResource(R.string.max_speed),
            value = run.maxSpeedKmh,
            unit = stringResource(R.string.unit_kmh),
            modifier = Modifier.weight(1f)
        )
        RunlyMetric(
            label = stringResource(R.string.best_km),
            value = run.bestKilometerPace,
            unit = stringResource(R.string.unit_pace),
            modifier = Modifier.weight(1f)
        )
    }
}

internal val previewRunDetail = RunDetailUi(
    title = UiText.DynamicString("Evening run"),
    dateTime = "Nov 6, 2026 · 6:06 PM",
    distanceKm = "8.24",
    duration = "42:18",
    pace = "5:08",
    elevationMeters = "64",
    avgSpeedKmh = "11.7",
    maxSpeedKmh = "16.2",
    bestKilometerPace = "4:42"
)

@Preview
@Composable
private fun RunDetailPanelPreview() {
    RunlyTheme {
        RunDetailPanel(
            run = previewRunDetail,
            samples = emptyList(),
            selectedIndex = null,
            onSampleSelected = {},
            onShareClick = {},
            onDeleteClick = {}
        )
    }
}
