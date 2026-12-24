package io.github.giorgiomicheli.run.presentation.run_overview.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.domain.run.Run
import io.github.giorgiomicheli.core.presentation.designsystem.Amber
import io.github.giorgiomicheli.core.presentation.designsystem.ChevronRightIcon
import io.github.giorgiomicheli.core.presentation.designsystem.CloudOffIcon
import io.github.giorgiomicheli.core.presentation.designsystem.MapIcon
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Sizes
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.TrashIcon
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyBadge
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.components.DeleteRunDialog
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toRunUi
import io.github.giorgiomicheli.run.presentation.run_overview.model.RunUi
import java.time.ZonedDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/*
    A saved run. The button that deletes it appears with a swipe to the left or with a long press
 */
@Composable
fun RunListItem(
    modifier: Modifier = Modifier,
    runUi: RunUi,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var showDeleteButton by remember {
        mutableStateOf(false)
    }
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }
    // How much the finger has moved: negative when it goes to the left
    var dragAmount by remember { mutableFloatStateOf(0f) }
    val minDrag = with(LocalDensity.current) { Spacing.space6.toPx() }

    Row(
        modifier = modifier.draggable(
            orientation = Orientation.Horizontal,
            state = rememberDraggableState { delta -> dragAmount += delta },
            onDragStarted = { dragAmount = 0f },
            onDragStopped = {
                if (dragAmount < -minDrag) showDeleteButton = true
                if (dragAmount > minDrag) showDeleteButton = false
            }
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(Radius.lg))
                .background(MaterialTheme.colorScheme.surface)
                .combinedClickable(
                    interactionSource = null,
                    // Without a track there's nothing to open, so the card doesn't react to the tap
                    indication = if (runUi.hasTrack) LocalIndication.current else null,
                    onClick = {
                        // With the delete button visible, the first tap only hides it
                        if (showDeleteButton) {
                            showDeleteButton = false
                        } else if (runUi.hasTrack) {
                            onClick()
                        }
                    },
                    onLongClickLabel = stringResource(R.string.delete_run),
                    onLongClick = { showDeleteButton = !showDeleteButton }
                )
                .padding(Spacing.space3),
            verticalArrangement = Arrangement.spacedBy(Spacing.space3)
        ) {
            Box {
                MapImage(imageUrl = runUi.mapPictureUrl)
                if (runUi.isWaitingToSync) {
                    RunlyBadge(
                        text = stringResource(id = R.string.waiting_to_sync),
                        icon = CloudOffIcon,
                        contentColor = Amber,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.padding(Spacing.space2)
                    )
                }
            }
            RunHeader(
                title = runUi.title.asString(),
                dateTime = runUi.dateTime,
                showArrow = runUi.hasTrack
            )
            RunStats(runUi = runUi)
        }

        AnimatedVisibility(
            visible = showDeleteButton,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            DeleteButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.padding(start = Spacing.space3)
            )
        }
    }

    if (showDeleteDialog) {
        DeleteRunDialog(
            onConfirm = {
                showDeleteDialog = false
                onDeleteClick()
            },
            onDismiss = {
                showDeleteDialog = false
                showDeleteButton = false
            }
        )
    }
}

@Composable
private fun DeleteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(Sizes.roundButton)
            .clip(RoundedCornerShape(Radius.md))
            .background(MaterialTheme.colorScheme.error)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = TrashIcon,
            contentDescription = stringResource(R.string.delete_run),
            tint = MaterialTheme.colorScheme.onError
        )
    }
}

@Composable
private fun MapImage(imageUrl: String?) {
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = stringResource(id = R.string.run_map),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .height(Sizes.mapThumbnail)
            .clip(RoundedCornerShape(Radius.md))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        loading = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Sizes.iconSm),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        // Also shown when the run doesn't have a picture yet
        error = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = MapIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
private fun RunHeader(
    title: String,
    dateTime: String,
    showArrow: Boolean
) {
    Row(
        modifier = Modifier.padding(horizontal = Spacing.space1),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = Spacing.space1)
            )
            Text(
                text = dateTime,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showArrow) {
            Icon(
                imageVector = ChevronRightIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RunStats(runUi: RunUi) {
    Row(
        modifier = Modifier
            .padding(horizontal = Spacing.space1)
            .padding(bottom = Spacing.space1),
        horizontalArrangement = Arrangement.spacedBy(Spacing.space3)
    ) {
        RunlyMetric(
            label = stringResource(id = R.string.distance),
            value = runUi.distanceKm,
            unit = stringResource(id = R.string.unit_km),
            modifier = Modifier.weight(1.2f)
        )
        RunlyMetric(
            label = stringResource(id = R.string.pace),
            value = runUi.pace,
            unit = stringResource(id = R.string.unit_pace),
            modifier = Modifier.weight(1f)
        )
        RunlyMetric(
            label = stringResource(id = R.string.time),
            value = runUi.duration,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview
@Composable
private fun RunListItemPreview() {
    RunlyTheme {
        RunListItem(
            runUi = Run(
                id = "123",
                duration = 42.minutes + 18.seconds,
                dateTimeUtc = ZonedDateTime.now(),
                distanceMeters = 8240,
                location = Location(0.0, 0.0),
                maxSpeedKmh = 15.6234,
                totalElevationMeters = 123,
                mapPictureUrl = null
            ).toRunUi().copy(isWaitingToSync = true, hasTrack = true),
            onClick = { },
            onDeleteClick = { }
        )
    }
}
