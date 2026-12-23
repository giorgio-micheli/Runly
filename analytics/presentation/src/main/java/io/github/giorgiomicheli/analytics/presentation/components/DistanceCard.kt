package io.github.giorgiomicheli.analytics.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.analytics.presentation.AnalyticsBarUi
import io.github.giorgiomicheli.analytics.presentation.R
import io.github.giorgiomicheli.core.presentation.designsystem.ChartValueStyle
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric
import io.github.giorgiomicheli.core.presentation.ui.UiText

private val ChartHeight = 150.dp
private val MinBarHeight = 4.dp
private val MaxBarHeight = 94.dp

/*
    Total distance of the period, with a bar for each day, week or month
 */
@Composable
fun DistanceCard(
    distanceKm: String,
    bars: List<AnalyticsBarUi>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.lg))
            .padding(Spacing.space4),
        verticalArrangement = Arrangement.spacedBy(Spacing.space5)
    ) {
        RunlyMetric(
            label = stringResource(id = R.string.total_distance),
            value = distanceKm,
            unit = stringResource(id = R.string.unit_km),
            valueStyle = MaterialTheme.typography.displayMedium
        )

        // The 12 months of the year need more room
        val barSpacing = if (bars.size > 7) Spacing.space1 else Spacing.space2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(ChartHeight),
            horizontalArrangement = Arrangement.spacedBy(barSpacing),
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEach { bar ->
                DistanceBar(bar = bar, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DistanceBar(
    bar: AnalyticsBarUi,
    modifier: Modifier = Modifier
) {
    val barHeight = (MaxBarHeight * bar.fraction).coerceAtLeast(MinBarHeight)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.space1)
    ) {
        Text(
            text = bar.value,
            style = ChartValueStyle,
            maxLines = 1,
            softWrap = false,
            color = if (bar.isCurrent) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .background(
                    color = if (bar.isCurrent) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(Radius.sm)
                )
        )
        Text(
            text = bar.label.asString(),
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            softWrap = false,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview
@Composable
private fun DistanceCardPreview() {
    RunlyTheme {
        DistanceCard(
            distanceKm = "86.4",
            bars = listOf(
                AnalyticsBarUi(UiText.DynamicString("Wk 41"), "14.2", 0.58f, false),
                AnalyticsBarUi(UiText.DynamicString("Wk 42"), "18.6", 0.76f, false),
                AnalyticsBarUi(UiText.DynamicString("Wk 43"), "24.6", 1f, false),
                AnalyticsBarUi(UiText.DynamicString("Wk 44"), "15.8", 0.64f, false),
                AnalyticsBarUi(UiText.DynamicString("Wk 45"), "13.2", 0.54f, true)
            )
        )
    }
}
