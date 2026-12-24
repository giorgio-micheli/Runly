package io.github.giorgiomicheli.run.presentation.run_detail.share

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyActionButton
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyOutlinedActionButton
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.run_detail.RunDetailUi
import kotlinx.coroutines.launch

// 360 x 640 dp with this density are exactly 2160 x 3840 pixels, twice the size of a story, so the
// image stays sharp after Instagram has reduced and compressed it.
// The font size chosen in the system settings doesn't change the image
private val StoryDensity = Density(density = 6f, fontScale = 1f)

/*
    Preview of the image, with the button that opens the share menu of Android
 */
@Composable
fun ShareRunDialog(
    run: RunDetailUi,
    track: List<List<LocationTimestamp>>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSharing by remember { mutableStateOf(false) }
    // The story is recorded here while it's drawn, so we can turn it into a bitmap
    val storyLayer = rememberGraphicsLayer()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(Spacing.space4) // distance from the borders of the screen
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.xl))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(Radius.xl)
                )
                .padding(Spacing.space5),
            verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .aspectRatio(StoryWidth / StoryHeight)
                    .clip(RoundedCornerShape(Radius.lg))
                    // The image is almost black like the dialog, the border separates them
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(Radius.lg)
                    )
                    .padding(1.dp), // so the image doesn't cover the border
                contentAlignment = Alignment.Center
            ) {
                val storyWidthPx = with(StoryDensity) { StoryWidth.toPx() }
                val previewScale = constraints.maxWidth / storyWidthPx

                CompositionLocalProvider(LocalDensity provides StoryDensity) {
                    // The story keeps its real size, even if it's bigger than the preview. The scale is
                    // applied outside of the recording, so the image isn't reduced
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = previewScale
                                scaleY = previewScale
                            }
                            .requiredSize(width = StoryWidth, height = StoryHeight)
                            .drawWithContent {
                                storyLayer.record { this@drawWithContent.drawContent() }
                                drawLayer(storyLayer)
                            }
                    ) {
                        RunStory(run = run, track = track)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space3)
            ) {
                RunlyOutlinedActionButton(
                    text = stringResource(R.string.close),
                    isLoading = false,
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss
                )
                RunlyActionButton(
                    text = stringResource(R.string.share),
                    isLoading = isSharing,
                    enabled = !isSharing,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        scope.launch {
                            isSharing = true
                            val bitmap = storyLayer.toImageBitmap().asAndroidBitmap()
                            context.shareRunImage(bitmap)
                            isSharing = false
                        }
                    }
                )
            }
        }
    }
}
