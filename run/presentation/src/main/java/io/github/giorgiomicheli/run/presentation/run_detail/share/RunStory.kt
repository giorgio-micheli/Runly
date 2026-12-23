package io.github.giorgiomicheli.run.presentation.run_detail.share

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.core.presentation.designsystem.LogoIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.WordmarkStyle
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.run_detail.RunDetailUi
import io.github.giorgiomicheli.run.presentation.run_detail.components.previewRunDetail

val StoryWidth = 360.dp
val StoryHeight = 640.dp

// Instagram covers the top and the bottom of a story with its own controls
private val StoryTopMargin = 88.dp
private val StoryBottomMargin = 116.dp

/*
    The image that is shared, with the 9:16 format of the Instagram stories
 */
@Composable
fun RunStory(
    run: RunDetailUi,
    track: List<List<LocationTimestamp>>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .size(width = StoryWidth, height = StoryHeight)
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = Spacing.space8)
            .padding(top = StoryTopMargin, bottom = StoryBottomMargin),
        verticalArrangement = Arrangement.spacedBy(Spacing.space4)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.space2),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = LogoIcon,
                contentDescription = null,
                tint = Color.Unspecified, // keeps the original colors of the logo
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(R.string.app_brand),
                style = WordmarkStyle,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        RouteDrawing(
            track = track,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        Column {
            Text(
                text = run.title.asString(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = run.dateTime,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        RunlyMetric(
            label = stringResource(R.string.distance),
            value = run.distanceKm,
            unit = stringResource(R.string.unit_km),
            valueStyle = MaterialTheme.typography.displayLarge
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.space2)
        ) {
            RunlyMetric(
                label = stringResource(R.string.time),
                value = run.duration,
                valueStyle = MaterialTheme.typography.displaySmall,
                modifier = Modifier.weight(1f)
            )
            RunlyMetric(
                label = stringResource(R.string.avg_pace),
                value = run.pace,
                unit = stringResource(R.string.unit_pace),
                valueStyle = MaterialTheme.typography.displaySmall,
                modifier = Modifier.weight(1f)
            )
            RunlyMetric(
                label = stringResource(R.string.elevation),
                value = run.elevationMeters,
                unit = stringResource(R.string.unit_m),
                valueStyle = MaterialTheme.typography.displaySmall,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RunStoryPreview() {
    RunlyTheme {
        RunStory(run = previewRunDetail, track = emptyList())
    }
}
