package io.github.giorgiomicheli.run.presentation.run_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.run.domain.TrackSample

/*
    Card at the bottom of the full screen map: the chart selects a point of the route
 */
@Composable
fun FullScreenMapCard(
    samples: List<TrackSample>,
    selectedIndex: Int?,
    onSampleSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(Spacing.space4)
            .fillMaxWidth()
            // Darker than the map, with a border that draws its outline
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(Radius.lg))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(Radius.lg)
            )
            // The touches on the card must not reach the map behind it
            .pointerInput(Unit) { detectTapGestures() }
            .padding(Spacing.space4)
    ) {
        if (samples.isNotEmpty()) {
            RunChart(
                samples = samples,
                selectedIndex = selectedIndex,
                onSampleSelected = onSampleSelected
            )
        }
    }
}
