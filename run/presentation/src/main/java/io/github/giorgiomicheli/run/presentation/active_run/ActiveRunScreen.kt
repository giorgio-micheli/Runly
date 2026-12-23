package io.github.giorgiomicheli.run.presentation.active_run

import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.giorgiomicheli.core.domain.run.RunId
import io.github.giorgiomicheli.core.presentation.designsystem.LocateIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyActionButton
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyDialog
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyOutlinedActionButton
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyRoundButton
import io.github.giorgiomicheli.core.presentation.ui.ObserveAsEvents
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.active_run.components.ActiveRunTopBar
import io.github.giorgiomicheli.run.presentation.active_run.components.RunPanel
import io.github.giorgiomicheli.run.presentation.active_run.maps.TrackerMap
import io.github.giorgiomicheli.run.presentation.active_run.service.ActiveRunService
import io.github.giorgiomicheli.run.presentation.util.hasLocationPermission
import io.github.giorgiomicheli.run.presentation.util.hasNotificationPermission
import io.github.giorgiomicheli.run.presentation.util.shouldShowLocationPermissionRationale
import io.github.giorgiomicheli.run.presentation.util.shouldShowNotificationPermissionRationale
import java.io.ByteArrayOutputStream
import org.koin.androidx.compose.koinViewModel

@Composable
fun ActiveRunScreenRoot(
    onServiceToggle: (isServiceRunning: Boolean) -> Unit,
    viewModel: ActiveRunViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    onFinish: (RunId) -> Unit,
) {
    val context = LocalContext.current
    var runIsInvalid by remember { mutableStateOf(false) }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ActiveRunEvent.BackButtonPressed -> onBackClick()
            is ActiveRunEvent.RunDiscarded -> {
                // The run is over, so the foreground service and its notification must stop too
                onServiceToggle(false)
                onBackClick()
            }
            is ActiveRunEvent.Error -> {
                Toast.makeText(
                    context,
                    event.error.asString(context),
                    Toast.LENGTH_LONG
                ).show()
            }
            is ActiveRunEvent.RunSaved -> onFinish(event.runId)
            is ActiveRunEvent.InvalidRun -> { runIsInvalid = true }
        }
    }

    ActiveRunScreen(
        state = viewModel.state,
        onServiceToggle = onServiceToggle,
        onAction = viewModel::onAction
    )

    if (runIsInvalid) {
        RunlyDialog(
            title = stringResource(R.string.invalid_run),
            onDismiss = { runIsInvalid = false },
            description = stringResource(R.string.invalid_run_description),
            primaryButton = {
                RunlyActionButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.okay),
                    isLoading = false,
                    onClick = {
                        runIsInvalid = false
                    }
                )
            }
        )
    }
}

@Composable
private fun ActiveRunScreen(
    state: ActiveRunState,
    onServiceToggle: (isServiceRunning: Boolean) -> Unit,
    onAction: (ActiveRunAction) -> Unit
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity

    // true when the location has been declined permanently by the user
    // the only solution is to send the user to the app's settings
    var showSettingsDialog by remember { mutableStateOf(false) }

    /**
     * Reads the real state of the permissions and send them to the viewModel
     * Used both by the launcher and the LaunchedEffect, this way the rule is the same everywhere.
     *
     * @return true if the location permission has been declined permanently
     */
    fun submitPermissionInfo(): Boolean {
        // Checks both if the location and notification permissions are currently granted
        val hasLocation = context.hasLocationPermission()
        val hasNotification = context.hasNotificationPermission()
        // Checks if we should show the rationale dialog to inform the user about why we need those permissions
        // The rationale dialog needs to be shown only if the user already declined the permissions once
        val showLocationRationale = activity.shouldShowLocationPermissionRationale()
        // We want the notification rationale to be present only if we also need to show the location's one
        val showNotificationRationale =
            showLocationRationale && activity.shouldShowNotificationPermissionRationale()

        onAction(
            ActiveRunAction.SubmitLocationPermissionInfo(
                acceptedLocationPermission = hasLocation,
                showLocationRationale = showLocationRationale
            )
        )
        onAction(
            ActiveRunAction.SubmitNotificationPermissionInfo(
                acceptedNotificationPermission = hasNotification,
                showNotificationRationale = showNotificationRationale
            )
        )

        return !hasLocation && !showLocationRationale
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        /*
        If we just asked for the permission e the permission and the rationale are not present,
        this means that the user decided to permanently decline the permission.
        We read the real state usign this utility function instead of the map "perms" cause the map
        only contains the permissions that we actually required.
         */
        showSettingsDialog = submitPermissionInfo()
    }

    LaunchedEffect(key1 = Unit) {
        submitPermissionInfo()
        //val locationPermanentlyDenied = submitPermissionInfo()

        val showLocationRationale = activity.shouldShowLocationPermissionRationale()

        // If the rationale message is visible we wait for the user click on "Okay" to show again
        // the android permission dialog. Otherwise, we directly request again the permissions
        if (!showLocationRationale) {
            permissionLauncher.requestRunlyPermissions(context)
        }
    }
    // When the user comes back from the app's settings we update the state
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (showSettingsDialog && context.hasLocationPermission()) {
            showSettingsDialog = false
            submitPermissionInfo()
        }
    }

    // When we start tracking the run we also start the foreground service
    LaunchedEffect(key1 = state.shouldTrack) {
        if (context.hasLocationPermission() && state.shouldTrack && !ActiveRunService.isServiceActive) {
            onServiceToggle(true)
        }
    }

    // If the run is finished we stop the foreground service
    LaunchedEffect(key1 = state.isRunFinished) {
        if (state.isRunFinished) onServiceToggle(false)
    }

    // During a run the back gesture does the same as the back button: it pauses the run and asks
    // if it must be discarded
    BackHandler(enabled = state.hasStartedRunning) {
        onAction(ActiveRunAction.OnBackClick)
    }

    var isPanelExpanded by rememberSaveable { mutableStateOf(true) }
    var showFinishDialog by rememberSaveable { mutableStateOf(false) }
    // The camera follows the user until they move the map
    var isFollowingUser by rememberSaveable { mutableStateOf(true) }
    var panelHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TrackerMap(
            modifier = Modifier.fillMaxSize(),
            isRunFinished = state.isRunFinished,
            currentLocation = state.currentLocation,
            locations = state.runData.locations,
            isFollowingUser = isFollowingUser,
            onUserMovedMap = { isFollowingUser = false },
            bottomPadding = panelHeight,
            onSnapshot = { bitmap ->
                val imageByteArray = if (bitmap != null) {
                    val stream = ByteArrayOutputStream()
                    stream.use {
                        bitmap.compress(
                            Bitmap.CompressFormat.JPEG,
                            80,
                            it
                        )
                    }
                    stream.toByteArray()
                } else {
                    context.resources.openRawResource(R.raw.map_placeholder).use { it.readBytes() }
                }

                onAction(ActiveRunAction.OnRunProcessed(imageByteArray))
            }
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // The free part of the map, above the panel
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(Spacing.space4)
            ) {
                ActiveRunTopBar(
                    state = state,
                    onBackClick = { onAction(ActiveRunAction.OnBackClick) },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                RunlyRoundButton(
                    icon = LocateIcon,
                    contentDescription = stringResource(R.string.center_on_my_position),
                    onClick = { isFollowingUser = true },
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
            RunPanel(
                state = state,
                isExpanded = isPanelExpanded,
                onExpandedChange = { isPanelExpanded = it },
                onToggleRunClick = { onAction(ActiveRunAction.OnToggleRunClick) },
                onFinishClick = { showFinishDialog = true },
                onDiscardClick = { onAction(ActiveRunAction.OnDiscardClick) },
                modifier = Modifier.onSizeChanged {
                    panelHeight = with(density) { it.height.toDp() }
                }
            )
        }
    }

    if (state.showDiscardDialog) {
        RunlyDialog(
            title = stringResource(R.string.discard_run_title),
            description = stringResource(R.string.discard_run_description),
            onDismiss = { onAction(ActiveRunAction.OnDiscardDismiss) },
            primaryButton = {
                RunlyActionButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.discard),
                    isLoading = false,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    onClick = { onAction(ActiveRunAction.OnDiscardConfirm) }
                )
            },
            secondaryButton = {
                RunlyOutlinedActionButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.keep),
                    isLoading = false,
                    onClick = { onAction(ActiveRunAction.OnDiscardDismiss) }
                )
            }
        )
    }

    // The run goes on (or stays paused) until the user confirms
    if (showFinishDialog) {
        RunlyDialog(
            title = stringResource(R.string.finish_run_title),
            description = stringResource(R.string.finish_run_description),
            onDismiss = { showFinishDialog = false },
            primaryButton = {
                RunlyActionButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.finish),
                    isLoading = false,
                    onClick = {
                        showFinishDialog = false
                        onAction(ActiveRunAction.OnFinishRunClick)
                    }
                )
            },
            secondaryButton = {
                RunlyOutlinedActionButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.not_yet),
                    isLoading = false,
                    onClick = { showFinishDialog = false }
                )
            }
        )
    }

    // Rationale's dialog (single refuse)
    if (state.showLocationRationale || state.showNotificationRationale) {
        RunlyDialog(
            title = stringResource(R.string.permission_required),
            description = when {
                state.showLocationRationale && state.showNotificationRationale ->
                    stringResource(id = R.string.location_notification_rationale)
                state.showLocationRationale -> stringResource(id = R.string.location_rationale)
                else -> stringResource(id = R.string.notification_rationale)
            },
            primaryButton = {
                RunlyActionButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(id = R.string.okay),
                    isLoading = false,
                    onClick = {
                        onAction(ActiveRunAction.DismissRationaleDialog)
                        permissionLauncher.requestRunlyPermissions(context)
                    }
                )
            },
            onDismiss = { },
        )
    }

    // Dialog for informing the user that he declined permanently the location permission,
    // By clicking on "Open settings" the user will be taken to the app's settings
    if (showSettingsDialog && !state.showLocationRationale) {
        RunlyDialog(
            title = stringResource(R.string.permission_required),
            description = stringResource(id = R.string.location_permanently_denied),
            primaryButton = {
                RunlyActionButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(id = R.string.open_settings),
                    isLoading = false,
                    onClick = {
                        context.openAppSettings()
                    }
                )
            },
            onDismiss = { showSettingsDialog = false },
        )
    }
}



private fun ActivityResultLauncher<Array<String>>.requestRunlyPermissions(
    context: Context
) {
    val hasLocationPermission = context.hasLocationPermission()
    val hasNotificationPermission = context.hasNotificationPermission()

    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    val notificationPermission = if (Build.VERSION.SDK_INT >= 33) {
        arrayOf(Manifest.permission.POST_NOTIFICATIONS)
    } else arrayOf()

    when {
        !hasLocationPermission && !hasNotificationPermission -> {
            launch(locationPermissions + notificationPermission)
        }
        !hasLocationPermission -> launch(locationPermissions)
        !hasNotificationPermission -> launch(notificationPermission)
    }
}

private fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    )
}

@Preview
@Composable
private fun ActiveRunScreenPreview() {
    RunlyTheme {
        ActiveRunScreen(
            state = ActiveRunState(),
            onServiceToggle = {},
            onAction = {}
        )
    }
}