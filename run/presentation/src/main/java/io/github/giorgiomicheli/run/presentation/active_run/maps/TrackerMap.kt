package io.github.giorgiomicheli.run.presentation.active_run.maps

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.awaitSnapshot
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.maps.RunlyPolylines
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val SNAPSHOT_TIMEOUT = 5.seconds

@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun TrackerMap(
    modifier: Modifier,
    isRunFinished: Boolean,
    currentLocation: Location?,
    locations: List<List<LocationTimestamp>>,
    isFollowingUser: Boolean,
    onUserMovedMap: () -> Unit,
    bottomPadding: Dp, // part of the map covered by the run panel
    onSnapshot: (Bitmap?) -> Unit,
) {
    val context = LocalContext.current
    val mapStyle = remember {
        MapStyleOptions.loadRawResourceStyle(context, R.raw.map_style)
    }
    val cameraPositionState = rememberCameraPositionState()
    val currentOnUserMovedMap by rememberUpdatedState(onUserMovedMap)

    // When the user moves the map with a gesture, the camera stops following the position
    LaunchedEffect(cameraPositionState.isMoving, cameraPositionState.cameraMoveStartedReason) {
        if (
            cameraPositionState.isMoving &&
            cameraPositionState.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE
        ) {
            currentOnUserMovedMap()
        }
    }
    // Animate the reposition of the camera everytime that the position change
    LaunchedEffect(currentLocation, isRunFinished, isFollowingUser) {
        if (currentLocation != null && !isRunFinished && isFollowingUser) {
            val latLng = LatLng(currentLocation.latitude, currentLocation.longitude)
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(latLng, 16.7f)
            )
        }
    }

    // Capture the map's snapshot when true
    var triggerCapture by remember { mutableStateOf(false) }

    var hasDeliveredSnapshot by remember { mutableStateOf(false) }

    val snapshotJob = remember { mutableStateOf<Job?>(null) }

    val scope = rememberCoroutineScope()

    val currentOnSnapshot by rememberUpdatedState(onSnapshot)

    val currentRunIsFinished by rememberUpdatedState(isRunFinished)

    fun deliverSnapshot(bitmap: Bitmap?) {
        if (hasDeliveredSnapshot || !currentRunIsFinished) return
        hasDeliveredSnapshot = true
        snapshotJob.value?.cancel()
        currentOnSnapshot(bitmap)
    }

    /*
    Safety net: whatever happens (the camera idle listener never fires, awaitSnapshot() hangs or
    returns null) after SNAPSHOT_TIMEOUT the caller gets an answer, so the loading can't spin forever.
    If the real snapshot was already delivered, deliverSnapshot() ignores this call.
     */
    LaunchedEffect(isRunFinished) {
        if (isRunFinished) {
            delay(SNAPSHOT_TIMEOUT)
            deliverSnapshot(null)
        } else {
            // New run (after an invalid one): reset the snapshot state
            hasDeliveredSnapshot = false
            triggerCapture = false
            snapshotJob.value?.cancel()
            snapshotJob.value = null
        }
    }

    GoogleMap(
        modifier = if (isRunFinished) {
            modifier
                .width(300.dp)
                .aspectRatio(16/9f)
                .alpha(0f)
                .onSizeChanged {
                    if (it.width >= 300) triggerCapture = true
                }
        } else modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(mapStyleOptions = mapStyle),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = false,
            compassEnabled = false,
            mapToolbarEnabled = false
        ),
        // The snapshot must use the whole map
        contentPadding = PaddingValues(bottom = if (isRunFinished) 0.dp else bottomPadding)
    ) {

        RunlyPolylines(locations = locations)

        MapEffect(locations, isRunFinished, triggerCapture) { map ->
            // 1) Run not finished: make sure no listener from a previous run is left behind
            if (!isRunFinished) {
                map.setOnCameraIdleListener(null)
                return@MapEffect
            }

            if (!triggerCapture || hasDeliveredSnapshot) return@MapEffect
            triggerCapture = false

            val points = locations.flatten()
            // LatLngBounds.build() throws with no points: there's no map to capture, answer right away
            if (points.isEmpty()) {
                deliverSnapshot(null)
                return@MapEffect
            }

            // Register the listener BEFORE moving the camera, so the "idle" event can't be lost
            map.setOnCameraIdleListener {
                // 2) Extra safety: if the snapshot was already delivered, do nothing
                if (hasDeliveredSnapshot || !currentRunIsFinished) return@setOnCameraIdleListener
                snapshotJob.value?.cancel()
                snapshotJob.value = scope.launch {
                    // We wait just to be sure that the map is focused and rendered properly
                    // before taking the screenshot
                    delay(500L.milliseconds)
                    val bitmap = map.awaitSnapshot()
                    map.setOnCameraIdleListener(null)
                    // It may be null: the caller falls back to the placeholder image
                    deliverSnapshot(bitmap)
                }
            }

            val boundsBuilder = LatLngBounds.builder()
            points.forEach { location ->
                boundsBuilder.include(
                    LatLng(
                        location.location.location.latitude,
                        location.location.location.longitude
                    )
                )
            }
            map.moveCamera(
                CameraUpdateFactory.newLatLngBounds(
                    boundsBuilder.build(),
                    100
                )
            )
        }

        val startPoint = locations.firstOrNull { it.isNotEmpty() }?.first()
        if (startPoint != null) {
            StartMarker(location = startPoint.location.location)
        }

        if (!isRunFinished && currentLocation != null) {
            UserMarker(location = currentLocation)
        }
    }
}

/*
    Ring on the point where the run started
 */
@Composable
@GoogleMapComposable
private fun StartMarker(location: Location) {
    MarkerComposable(
        state = rememberUpdatedMarkerState(LatLng(location.latitude, location.longitude)),
        anchor = Offset(0.5f, 0.5f),
        zIndex = 2f // above the route
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(MaterialTheme.colorScheme.surface, CircleShape)
                .border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
        )
    }
}

/*
    Live position of the user, it slides from a position to the next one
 */
@Composable
@GoogleMapComposable
private fun UserMarker(location: Location) {
    val latitude by animateFloatAsState(
        targetValue = location.latitude.toFloat(),
        animationSpec = tween(durationMillis = 500),
        label = "markerLatitude"
    )
    val longitude by animateFloatAsState(
        targetValue = location.longitude.toFloat(),
        animationSpec = tween(durationMillis = 500),
        label = "markerLongitude"
    )

    MarkerComposable(
        state = rememberUpdatedMarkerState(LatLng(latitude.toDouble(), longitude.toDouble())),
        anchor = Offset(0.5f, 0.5f),
        zIndex = 3f
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), CircleShape), // halo
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
            )
        }
    }
}
