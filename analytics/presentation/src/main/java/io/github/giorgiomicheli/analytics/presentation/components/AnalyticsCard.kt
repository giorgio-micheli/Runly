package io.github.giorgiomicheli.analytics.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.StopwatchIcon
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric

@Composable
fun AnalyticsCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    unit: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.lg))
            .padding(Spacing.space4)
    ) {
        RunlyMetric(
            label = title,
            value = value,
            unit = unit,
            icon = icon,
            iconTint = iconTint,
            valueStyle = MaterialTheme.typography.displaySmall
        )
    }
}

@Preview
@Composable
private fun AnalyticsCardPreview() {
    RunlyTheme {
        AnalyticsCard(title = "Total time", value = "7:32:10", icon = StopwatchIcon)
    }
}
