package io.github.giorgiomicheli.run.presentation.run_detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyRoundButton
import io.github.giorgiomicheli.core.presentation.ui.ObserveAsEvents
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.components.DeleteRunDialog
import io.github.giorgiomicheli.run.presentation.run_detail.components.RunDetailMap
import io.github.giorgiomicheli.run.presentation.run_detail.components.RunDetailPanel
import io.github.giorgiomicheli.run.presentation.run_detail.components.previewRunDetail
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
    var panelHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // The map waits for the height of the panel, so the route is centered in the visible part
        if (state.track.isNotEmpty() && panelHeight > 0.dp) {
            RunDetailMap(
                track = state.track,
                selectedLocation = state.selectedSample?.point?.location,
                bottomPadding = panelHeight,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (state.run != null) {
            // The map stays still, the content scrolls inside the panel
            RunDetailPanel(
                run = state.run,
                samples = state.samples,
                selectedIndex = state.selectedIndex,
                onSampleSelected = { onAction(RunDetailAction.OnSampleSelected(it)) },
                onDeleteClick = { showDeleteDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxHeight(0.55f)
                    .onSizeChanged {
                        panelHeight = with(density) { it.height.toDp() }
                    }
            )
        }
        RunlyRoundButton(
            icon = ArrowLeftIcon,
            contentDescription = stringResource(R.string.go_back),
            onClick = onBackClick,
            modifier = Modifier
                .statusBarsPadding()
                .padding(Spacing.space4)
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
