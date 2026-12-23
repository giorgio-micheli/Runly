package io.github.giorgiomicheli.core.presentation.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import io.github.giorgiomicheli.core.presentation.designsystem.PlayIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Sizes
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing

/*
    The disc that starts, pauses and resumes a run, with a soft halo around it.
    isPaused changes its colors, isPulsing animates the halo (only before the run starts).
 */
@Composable
fun RunlyRecordButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPaused: Boolean = false,
    isPulsing: Boolean = false,
    size: Dp = Sizes.record
) {
    val containerColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant
        isPaused -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.primary
    }
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.outline
        isPaused -> MaterialTheme.colorScheme.background
        else -> MaterialTheme.colorScheme.onPrimary
    }
    val haloColor = if (isPaused) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        if (enabled) {
            Halo(
                color = haloColor,
                isPulsing = isPulsing,
                modifier = Modifier.matchParentSize()
            )
        }
        Box(
            modifier = Modifier
                .padding(Spacing.space2) // the space of the halo
                .size(size)
                .clip(CircleShape)
                .background(containerColor)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(Sizes.iconLg)
            )
        }
    }
}

@Composable
private fun Halo(
    color: Color,
    isPulsing: Boolean,
    modifier: Modifier = Modifier
) {
    if (isPulsing) {
        val transition = rememberInfiniteTransition(label = "halo")
        val scale by transition.animateFloat(
            initialValue = 0.85f, // hidden behind the disc
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000),
                repeatMode = RepeatMode.Reverse
            ),
            label = "haloScale"
        )
        Box(
            modifier = modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .background(color, CircleShape)
        )
    } else {
        Box(modifier = modifier.background(color, CircleShape))
    }
}

@Preview
@Composable
private fun RunlyRecordButtonPreview() {
    RunlyTheme {
        RunlyRecordButton(
            icon = PlayIcon,
            contentDescription = "Start run",
            onClick = {}
        )
    }
}
