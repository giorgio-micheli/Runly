package io.github.giorgiomicheli.core.presentation.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val RUN_CYCLE_MILLIS = 800 // two steps
private const val WIND_CYCLE_MILLIS = 1200
private const val HALF_CYCLE = PI.toFloat()

// Like the other icons, the man is drawn on a 24x24 grid with lines of 2
private const val GRID_SIZE = 24f
private const val LINE_WIDTH = 2f
private const val WIND_WIDTH = 1.3f
private const val WIND_LENGTH = 5f

/*
    The man of RunIcon, always running, with the wind behind. The wind goes a little out of the
    left side of the icon, so leave some space there.
 */
@Composable
fun RunningManIcon(
    contentDescription: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "runningMan")
    // Starts with the legs apart, the pose shown when the animations are disabled on the device
    val phase by transition.animateFloat(
        initialValue = HALF_CYCLE / 2,
        targetValue = HALF_CYCLE / 2 + 2 * HALF_CYCLE,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = RUN_CYCLE_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "runningManPhase"
    )
    // The wind is slower than the steps, so it has its own animation
    val windProgress by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = WIND_CYCLE_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "windProgress"
    )

    Canvas(modifier = modifier, contentDescription = contentDescription) {
        // The body goes up and down at every step
        val bounce = 0.6f * cos(2 * phase)
        val head = Offset(15.2f, 4f + bounce)
        val shoulder = Offset(13.6f, 8.2f + bounce)
        val hip = Offset(12f, 13.2f + bounce)
        val farColor = tint.copy(alpha = 0.85f)

        // The lines start at different moments, so they are never all the same
        drawWindLine(Offset(8f, 6.5f), windProgress, tint)
        drawWindLine(Offset(5f, 11f), windProgress + 0.35f, tint)
        drawWindLine(Offset(2f, 15f), windProgress + 0.7f, tint)

        // The far arm and leg are half a cycle away from the near ones
        drawArm(shoulder, phase + HALF_CYCLE, farColor)
        drawLeg(hip, phase + HALF_CYCLE, farColor)

        drawCircle(color = tint, radius = 2f * gridUnit, center = head * gridUnit)
        drawLine(
            color = tint,
            start = shoulder * gridUnit,
            end = hip * gridUnit,
            strokeWidth = LINE_WIDTH * gridUnit,
            cap = StrokeCap.Round
        )
        drawLeg(hip, phase, tint)
        drawArm(shoulder, phase, tint)
    }
}

private fun DrawScope.drawLeg(hip: Offset, phase: Float, color: Color) {
    val thighAngle = 12f + 38f * sin(phase)
    val kneeBend = 50f + 40f * cos(phase) // the knee bends more while the leg moves forward
    val knee = hip.moveBy(angle = thighAngle, length = 4.2f)
    val foot = knee.moveBy(angle = thighAngle - kneeBend, length = 4.2f)

    drawLimb(color, hip, knee, foot)
}

private fun DrawScope.drawArm(shoulder: Offset, phase: Float, color: Color) {
    val armAngle = -8f - 38f * sin(phase) // opposite to the leg of the same side
    val elbow = shoulder.moveBy(angle = armAngle, length = 3.4f)
    val hand = elbow.moveBy(angle = armAngle + 85f, length = 3.2f)

    drawLimb(color, shoulder, elbow, hand)
}

/*
    A line that grows towards the left and then shrinks in the same direction until it disappears
 */
private fun DrawScope.drawWindLine(start: Offset, cycleProgress: Float, color: Color) {
    // The line is visible for the first 75% of its cycle
    val progress = (cycleProgress % 1f) / 0.75f
    if (progress >= 1f) return

    val leftEnd = start.x - WIND_LENGTH * (2 * progress).coerceAtMost(1f)
    val rightEnd = start.x - WIND_LENGTH * (2 * progress - 1f).coerceAtLeast(0f)

    drawLine(
        color = color,
        start = Offset(rightEnd, start.y) * gridUnit,
        end = Offset(leftEnd, start.y) * gridUnit,
        strokeWidth = WIND_WIDTH * gridUnit,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawLimb(color: Color, start: Offset, joint: Offset, end: Offset) {
    val path = Path()
    path.moveTo(start.x * gridUnit, start.y * gridUnit)
    path.lineTo(joint.x * gridUnit, joint.y * gridUnit)
    path.lineTo(end.x * gridUnit, end.y * gridUnit)

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = LINE_WIDTH * gridUnit,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

// The size in pixels of one unit of the grid
private val DrawScope.gridUnit: Float
    get() = size.minDimension / GRID_SIZE

/*
    The angle is in degrees: 0 points down, positive angles go forward (right)
 */
private fun Offset.moveBy(angle: Float, length: Float): Offset {
    val radians = angle * PI.toFloat() / 180f
    return Offset(x = x + length * sin(radians), y = y + length * cos(radians))
}

@Preview
@Composable
private fun RunningManIconPreview() {
    RunlyTheme {
        RunningManIcon(
            contentDescription = "Start run",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(96.dp)
        )
    }
}
