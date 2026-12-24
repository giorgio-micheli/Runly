package io.github.giorgiomicheli.core.presentation.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Sizes
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing

/*
    A row of options where only one can be selected, e.g. Week / Month / Year
 */
@Composable
fun RunlySegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Sizes.touchMin)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(Radius.md))
            .padding(Spacing.space1)
    ) {
        SelectedOptionBackground(selectedIndex = selectedIndex, optionCount = options.size)
        Row(modifier = Modifier.selectableGroup()) {
            options.forEachIndexed { index, option ->
                OptionItem(
                    text = option,
                    selected = index == selectedIndex,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onSelect(index)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/*
    Slides below the selected option
 */
@Composable
private fun BoxScope.SelectedOptionBackground(selectedIndex: Int, optionCount: Int) {
    // -1 is the first option, 1 the last one
    val position by animateFloatAsState(
        targetValue = if (optionCount > 1) 2f * selectedIndex / (optionCount - 1) - 1f else 0f,
        animationSpec = tween(durationMillis = 350),
        label = "selectedOptionPosition"
    )

    Box(
        modifier = Modifier
            .align(BiasAlignment(horizontalBias = position, verticalBias = 0f))
            .fillMaxWidth(1f / optionCount)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.sm))
    )
}

@Composable
private fun OptionItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "optionText"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null, // the ripple would cover the background that slides
                role = Role.RadioButton,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Preview
@Composable
private fun RunlySegmentedControlPreview() {
    RunlyTheme {
        RunlySegmentedControl(
            options = listOf("Week", "Month", "Year"),
            selectedIndex = 1,
            onSelect = {}
        )
    }
}
