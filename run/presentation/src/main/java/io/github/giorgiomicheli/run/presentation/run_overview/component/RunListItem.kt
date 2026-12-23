package io.github.giorgiomicheli.run.presentation.run_overview.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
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
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyBadge
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.components.DeleteRunDialog
import io.github.giorgiomicheli.run.presentation.run_overview.mapper.toRunUi
import io.github.giorgiomicheli.run.presentation.run_overview.model.RunUi
import java.time.ZonedDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Composable
fun RunListItem(
    modifier: Modifier = Modifier,
    runUi: RunUi,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var showDropDown by remember {
        mutableStateOf(false)
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    // We need the box in order to make the Column the anchor for the DropDownMenu
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(MaterialTheme.colorScheme.surface)
                .combinedClickable(
                    interactionSource = null,
                    // Without a track there's nothing to open, so the card doesn't react to the tap
                    indication = if (runUi.hasTrack) LocalIndication.current else null,
                    onClick = { if (runUi.hasTrack) onClick() },
                    onLongClick = {
                        showDropDown = true
                    }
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

        DropdownMenu(
            expanded = showDropDown,
            onDismissRequest = { showDropDown = false },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            DropdownMenuItem(
                text = {
                    Text(text = stringResource(R.string.delete))
                },
                onClick = {
                    showDropDown = false
                    showDeleteDialog = true
                }
            )
        }
    }

    if (showDeleteDialog) {
        DeleteRunDialog(
            onConfirm = {
                showDeleteDialog = false
                onDeleteClick()
            },
            onDismiss = { showDeleteDialog = false }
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
