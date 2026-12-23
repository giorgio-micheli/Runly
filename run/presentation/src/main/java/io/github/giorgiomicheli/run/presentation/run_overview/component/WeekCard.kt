package io.github.giorgiomicheli.run.presentation.run_overview.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.presentation.designsystem.ChevronDownIcon
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Sizes
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.TrendIcon
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyBadge
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.run_overview.model.WeekDayUi
import io.github.giorgiomicheli.run.presentation.run_overview.model.WeekSummaryUi

private val MinBarHeight = 4.dp
private val MaxBarHeight = 56.dp

// Room for the arrow in the top right corner
private val ArrowSpace = Sizes.iconMd + Spacing.space2

/*
    Summary of the current week. A click switches between the full and the compact version.
    The transition comes from the screen, which needs to know when the card is changing its height
 */
@Composable
fun WeekCard(
    week: WeekSummaryUi,
    expandTransition: Transition<Boolean>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isExpanded = expandTransition.targetState
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "arrowRotation"
    )
    val clickLabel = stringResource(id = if (isExpanded) R.string.collapse else R.string.expand)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClickLabel = clickLabel, onClick = onClick)
    ) {
        // AnimatedContent fades between the two versions and animates the height of the card
        expandTransition.AnimatedContent { expanded ->
            if (expanded) {
                FullWeekCard(week = week)
            } else {
                CompactWeekCard(
                    week = week,
                    modifier = Modifier.padding(end = ArrowSpace)
                )
            }
        }
        // Outside of AnimatedContent, so it rotates without fading
        Icon(
            imageVector = ChevronDownIcon,
            contentDescription = null, // the click label already describes the action
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(Spacing.space4)
                .size(Sizes.iconMd)
                .rotate(arrowRotation)
        )
    }
}

/*
    Distance, chart and totals of the current week
 */
@Composable
private fun FullWeekCard(
    week: WeekSummaryUi,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.lg))
            .padding(Spacing.space4),
        verticalArrangement = Arrangement.spacedBy(Spacing.space4)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = ArrowSpace),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WeekDistance(distanceKm = week.distanceKm)
            if (week.comparisonKm != null) {
                val isDecreasing = week.comparisonKm.startsWith("-")
                RunlyBadge(
                    text = stringResource(id = R.string.km_vs_last_week, week.comparisonKm),
                    icon = TrendIcon,
                    // The arrow points up, so we flip it when the distance decreases
                    iconModifier = Modifier.scale(scaleX = 1f, scaleY = if (isDecreasing) -1f else 1f)
                )
            }
        }

        WeekChart(days = week.days, modifier = Modifier.fillMaxWidth())

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space4)) {
            RunlyMetric(
                label = stringResource(id = R.string.runs),
                value = week.runsCount,
                modifier = Modifier.weight(1f)
            )
            RunlyMetric(
                label = stringResource(id = R.string.time),
                value = week.time,
                modifier = Modifier.weight(1f)
            )
            RunlyMetric(
                label = stringResource(id = R.string.avg_pace),
                value = week.pace,
                unit = stringResource(id = R.string.unit_pace),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/*
    Smaller version, used when the card is collapsed or there are no saved runs
 */
@Composable
fun CompactWeekCard(
    week: WeekSummaryUi,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.lg))
            .padding(Spacing.space4),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        WeekDistance(distanceKm = week.distanceKm)
        WeekChart(days = week.days, modifier = Modifier.width(168.dp))
    }
}

@Composable
private fun WeekDistance(distanceKm: String) {
    RunlyMetric(
        label = stringResource(id = R.string.this_week),
        value = distanceKm,
        unit = stringResource(id = R.string.unit_km),
        valueStyle = MaterialTheme.typography.displayMedium
    )
}

@Composable
private fun WeekChart(
    days: List<WeekDayUi>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.space2),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { day ->
            DayBar(day = day, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DayBar(
    day: WeekDayUi,
    modifier: Modifier = Modifier
) {
    val barHeight: Dp = (MaxBarHeight * day.barFraction).coerceAtLeast(MinBarHeight)
    val barColor = when {
        day.isToday -> MaterialTheme.colorScheme.primary
        day.barFraction > 0f -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.space1)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .background(barColor, RoundedCornerShape(6.dp))
        )
        Text(
            text = day.label,
            style = MaterialTheme.typography.bodySmall,
            color = if (day.isToday) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

private val previewWeek = WeekSummaryUi(
    distanceKm = "24.6",
    runsCount = "4",
    time = "2:08:12",
    pace = "5:12",
    days = listOf(
        WeekDayUi("M", 0.6f, false),
        WeekDayUi("T", 0f, false),
        WeekDayUi("W", 0.8f, false),
        WeekDayUi("T", 0f, false),
        WeekDayUi("F", 0.5f, false),
        WeekDayUi("S", 1f, true),
        WeekDayUi("S", 0f, false)
    ),
    comparisonKm = "+3.2"
)

@Preview
@Composable
private fun WeekCardPreview() {
    RunlyTheme {
        WeekCard(week = previewWeek, expandTransition = updateTransition(true), onClick = {})
    }
}

@Preview
@Composable
private fun CollapsedWeekCardPreview() {
    RunlyTheme {
        WeekCard(week = previewWeek, expandTransition = updateTransition(false), onClick = {})
    }
}
