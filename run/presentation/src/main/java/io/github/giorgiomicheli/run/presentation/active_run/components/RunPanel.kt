package io.github.giorgiomicheli.run.presentation.active_run.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.presentation.designsystem.GaugeIcon
import io.github.giorgiomicheli.core.presentation.designsystem.MountainIcon
import io.github.giorgiomicheli.core.presentation.designsystem.PauseIcon
import io.github.giorgiomicheli.core.presentation.designsystem.PlayIcon
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RouteIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Sizes
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.StopIcon
import io.github.giorgiomicheli.core.presentation.designsystem.TrashIcon
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyRecordButton
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyRoundButton
import io.github.giorgiomicheli.core.presentation.ui.formatted
import io.github.giorgiomicheli.core.presentation.ui.toPaceValue
import io.github.giorgiomicheli.run.domain.RunData
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.active_run.ActiveRunState
import java.util.Locale
import kotlin.time.Duration.Companion.minutes

/*
    Panel below the map with the data and the controls of the run.
    It expands and collapses with a tap on the handle or by dragging it up and down.
 */
@Composable
fun RunPanel(
    state: ActiveRunState,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onToggleRunClick: () -> Unit,
    onFinishClick: () -> Unit,
    onDiscardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // How much the finger has moved: positive when it goes down
    var dragAmount by remember { mutableFloatStateOf(0f) }
    val minDrag = with(LocalDensity.current) { Spacing.space6.toPx() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = Radius.xl, topEnd = Radius.xl)
            )
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta -> dragAmount += delta },
                onDragStarted = { dragAmount = 0f },
                onDragStopped = {
                    if (dragAmount > minDrag) onExpandedChange(false)
                    if (dragAmount < -minDrag) onExpandedChange(true)
                }
            )
            .navigationBarsPadding()
            .padding(horizontal = Spacing.space5)
            .padding(bottom = Spacing.space5)
    ) {
        Handle(
            isExpanded = isExpanded,
            onClick = { onExpandedChange(!isExpanded) }
        )
        // Fades between the two versions and animates the height of the panel
        AnimatedContent(
            targetState = isExpanded,
            label = "runPanel"
        ) { expanded ->
            if (expanded) {
                ExpandedContent(
                    state = state,
                    onToggleRunClick = onToggleRunClick,
                    onFinishClick = onFinishClick,
                    onDiscardClick = onDiscardClick
                )
            } else {
                CollapsedContent(
                    state = state,
                    onToggleRunClick = onToggleRunClick,
                    onFinishClick = onFinishClick
                )
            }
        }
    }
}

@Composable
private fun Handle(
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(Spacing.space8)
            .clickable(
                interactionSource = null,
                indication = null,
                onClickLabel = stringResource(
                    if (isExpanded) R.string.collapse else R.string.expand
                ),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 4.dp)
                .background(MaterialTheme.colorScheme.outline, CircleShape)
        )
    }
}

@Composable
private fun ExpandedContent(
    state: ActiveRunState,
    onToggleRunClick: () -> Unit,
    onFinishClick: () -> Unit,
    onDiscardClick: () -> Unit
) {
    Column {
        RunlyMetric(
            label = stringResource(R.string.duration),
            value = state.elapsedTime.formatted(),
            valueStyle = MaterialTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(Spacing.space5))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.space2)
        ) {
            RunlyMetric(
                label = stringResource(R.string.distance),
                value = state.distanceText(),
                unit = stringResource(R.string.unit_km),
                valueStyle = MaterialTheme.typography.displaySmall,
                icon = RouteIcon,
                modifier = Modifier.weight(1f)
            )
            RunlyMetric(
                label = stringResource(R.string.pace),
                value = state.paceText(),
                unit = stringResource(R.string.unit_pace),
                valueStyle = MaterialTheme.typography.displaySmall,
                icon = GaugeIcon,
                modifier = Modifier.weight(1f)
            )
            RunlyMetric(
                label = stringResource(R.string.elevation),
                value = state.runData.elevationMeters.toString(),
                unit = stringResource(R.string.unit_m),
                valueStyle = MaterialTheme.typography.displaySmall,
                icon = MountainIcon,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(Spacing.space5))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.space8, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.hasStartedRunning) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.space2)
                ) {
                    FinishButton(
                        isLoading = state.isSavingRun,
                        size = Sizes.roundButton,
                        onClick = onFinishClick
                    )
                    ButtonLabel(text = stringResource(R.string.finish))
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RecordButton(
                    state = state,
                    size = Sizes.record,
                    onClick = onToggleRunClick
                )
                ButtonLabel(text = state.recordLabel())
            }
            if (state.hasStartedRunning) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.space2)
                ) {
                    RunlyRoundButton(
                        icon = TrashIcon,
                        contentDescription = stringResource(R.string.discard),
                        size = Sizes.roundButton,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        onClick = onDiscardClick
                    )
                    ButtonLabel(text = stringResource(R.string.discard))
                }
            }
        }
    }
}

@Composable
private fun CollapsedContent(
    state: ActiveRunState,
    onToggleRunClick: () -> Unit,
    onFinishClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.space2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.space2)
        ) {
            RunlyMetric(
                label = stringResource(R.string.duration),
                value = state.elapsedTime.formatted(),
                valueStyle = MaterialTheme.typography.displayMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.space3)) {
                SmallMetric(
                    icon = RouteIcon,
                    value = state.distanceText(),
                    unit = stringResource(R.string.unit_km)
                )
                SmallMetric(
                    icon = GaugeIcon,
                    value = state.paceText(),
                    unit = stringResource(R.string.unit_pace)
                )
            }
        }
        if (state.hasStartedRunning) {
            FinishButton(
                isLoading = state.isSavingRun,
                size = Sizes.touchMin,
                onClick = onFinishClick
            )
        }
        RecordButton(
            state = state,
            size = Sizes.recordSmall,
            onClick = onToggleRunClick
        )
    }
}

@Composable
private fun SmallMetric(
    icon: ImageVector,
    value: String,
    unit: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.space1),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(Sizes.iconSm)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun RecordButton(
    state: ActiveRunState,
    size: Dp,
    onClick: () -> Unit
) {
    RunlyRecordButton(
        icon = if (state.shouldTrack) PauseIcon else PlayIcon,
        contentDescription = state.recordLabel(),
        enabled = state.canToggleRun,
        isPaused = state.isPaused,
        isPulsing = !state.hasStartedRunning,
        size = size,
        onClick = onClick
    )
}

@Composable
private fun FinishButton(
    isLoading: Boolean,
    size: Dp,
    onClick: () -> Unit
) {
    RunlyRoundButton(
        icon = StopIcon,
        contentDescription = stringResource(R.string.finish),
        isLoading = isLoading,
        size = size,
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.error,
        onClick = onClick
    )
}

@Composable
private fun ButtonLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        // The button above already has the same description
        modifier = Modifier.clearAndSetSemantics { }
    )
}

@Composable
private fun ActiveRunState.recordLabel(): String {
    return stringResource(
        when {
            shouldTrack -> R.string.pause_run
            hasStartedRunning -> R.string.resume
            else -> R.string.start_run
        }
    )
}

private fun ActiveRunState.distanceText(): String {
    return String.format(Locale.US, "%.2f", runData.distanceMeters / 1000.0)
}

private fun ActiveRunState.paceText(): String {
    return elapsedTime.toPaceValue(distanceKM = runData.distanceMeters / 1000.0)
}

private val previewState = ActiveRunState(
    elapsedTime = 24.minutes,
    runData = RunData(distanceMeters = 4620, elevationMeters = 38),
    hasStartedRunning = true,
    shouldTrack = true
)

@Preview
@Composable
private fun RunPanelExpandedPreview() {
    RunlyTheme {
        RunPanel(
            state = previewState,
            isExpanded = true,
            onExpandedChange = {},
            onToggleRunClick = {},
            onFinishClick = {},
            onDiscardClick = {}
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun RunPanelCollapsedPreview() {
    RunlyTheme {
        RunPanel(
            state = previewState.copy(shouldTrack = false),
            isExpanded = false,
            onExpandedChange = {},
            onToggleRunClick = {},
            onFinishClick = {},
            onDiscardClick = {}
        )
    }
}
