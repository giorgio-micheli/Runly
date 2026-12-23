package io.github.giorgiomicheli.run.presentation.run_detail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.domain.run.RunId
import io.github.giorgiomicheli.core.presentation.designsystem.ArrowLeftIcon
import io.github.giorgiomicheli.core.presentation.designsystem.CloseIcon
import io.github.giorgiomicheli.core.presentation.designsystem.ExpandIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyRoundButton
import io.github.giorgiomicheli.core.presentation.ui.ObserveAsEvents
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.components.DeleteRunDialog
import io.github.giorgiomicheli.run.presentation.run_detail.components.FullScreenMapCard
import io.github.giorgiomicheli.run.presentation.run_detail.components.RunDetailMap
import io.github.giorgiomicheli.run.presentation.run_detail.components.RunDetailPanel
import io.github.giorgiomicheli.run.presentation.run_detail.components.previewRunDetail
import io.github.giorgiomicheli.run.presentation.run_detail.share.ShareRunDialog
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun RunDetailScreenRoot(
    runId: RunId,
    onBackClick: () -> Unit,
    viewModel: RunDetailViewModel = koinViewModel { parametersOf(runId) }
) {
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is RunDetailEvent.RunDeleted -> onBackClick()
        }
    }

    RunDetailScreen(
        state = viewModel.state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick
    )
}

@Composable
private fun RunDetailScreen(
    state: RunDetailState,
    onAction: (RunDetailAction) -> Unit,
    onBackClick: () -> Unit
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showShareDialog by rememberSaveable { mutableStateOf(false) }
    var isMapFullScreen by rememberSaveable { mutableStateOf(false) }
    var fitRequests by remember { mutableIntStateOf(0) }
    // Height of the panel or, in full screen, of the card with the chart
    var bottomHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val measureBottom = Modifier.onSizeChanged {
        bottomHeight = with(density) { it.height.toDp() }
    }

    // From the full screen map, back returns to the panel
    BackHandler(enabled = isMapFullScreen) {
        isMapFullScreen = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // The map waits for the height of the panel, so the route is centered in the visible part
        if (state.track.isNotEmpty() && bottomHeight > 0.dp) {
            RunDetailMap(
                track = state.track,
                selectedLocation = state.selectedSample?.point?.location,
                bottomPadding = bottomHeight,
                fitRequests = fitRequests,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (state.run != null) {
            Crossfade(
                targetState = isMapFullScreen,
                label = "runDetailContent"
            ) { fullScreen ->
                Column(modifier = Modifier.fillMaxSize()) {
                    // The free part of the map, with its buttons
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(Spacing.space4)
                    ) {
                        RunlyRoundButton(
                            icon = ExpandIcon,
                            contentDescription = stringResource(
                                if (fullScreen) R.string.fit_route else R.string.open_full_map
                            ),
                            onClick = {
                                if (fullScreen) fitRequests++ else isMapFullScreen = true
                            },
                            modifier = Modifier.align(
                                if (fullScreen) Alignment.TopEnd else Alignment.BottomEnd
                            )
                        )
                    }
                    if (fullScreen) {
                        FullScreenMapCard(
                            samples = state.samples,
                            selectedIndex = state.selectedIndex,
                            onSampleSelected = { onAction(RunDetailAction.OnSampleSelected(it)) },
                            modifier = measureBottom
                        )
                    } else {
                        // The map stays still, the content scrolls inside the panel
                        RunDetailPanel(
                            run = state.run,
                            samples = state.samples,
                            selectedIndex = state.selectedIndex,
                            onSampleSelected = { onAction(RunDetailAction.OnSampleSelected(it)) },
                            onShareClick = { showShareDialog = true },
                            onDeleteClick = { showDeleteDialog = true },
                            modifier = measureBottom.fillMaxHeight(0.55f)
                        )
                    }
                }
            }
        }
        // Always visible, even while the run is loading
        RunlyRoundButton(
            icon = if (isMapFullScreen) CloseIcon else ArrowLeftIcon,
            contentDescription = stringResource(
                if (isMapFullScreen) R.string.close_map else R.string.go_back
            ),
            onClick = {
                if (isMapFullScreen) isMapFullScreen = false else onBackClick()
            },
            modifier = Modifier
                .statusBarsPadding()
                .padding(Spacing.space4)
        )
    }

    if (showShareDialog && state.run != null) {
        ShareRunDialog(
            run = state.run,
            track = state.track,
            onDismiss = { showShareDialog = false }
        )
    }

    if (showDeleteDialog) {
        DeleteRunDialog(
            onConfirm = {
                showDeleteDialog = false
                onAction(RunDetailAction.OnDeleteConfirm)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun RunDetailScreenPreview() {
    RunlyTheme {
        RunDetailScreen(
            state = RunDetailState(run = previewRunDetail),
            onAction = {},
            onBackClick = {}
        )
    }
}
