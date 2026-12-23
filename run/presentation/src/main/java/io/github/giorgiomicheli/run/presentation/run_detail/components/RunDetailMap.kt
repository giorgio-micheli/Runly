package io.github.giorgiomicheli.run.presentation.run_detail.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.rememberCameraPositionState
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.maps.FinishMarker
import io.github.giorgiomicheli.run.presentation.maps.RunlyPolylines
import io.github.giorgiomicheli.run.presentation.maps.SelectedPointMarker
import io.github.giorgiomicheli.run.presentation.maps.StartMarker

/**
 * Interactive map with the route of a saved run
 *
 * @param track it must have at least one point
 * @param selectedLocation point touched on the chart
 * @param bottomPadding part of the map covered by the content at the bottom
 * @param fitRequests change it to show the whole route again
 */
@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun RunDetailMap(
    track: List<List<LocationTimestamp>>,
    selectedLocation: Location?,
    bottomPadding: Dp,
    fitRequests: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mapStyle = remember {
        MapStyleOptions.loadRawResourceStyle(context, R.raw.map_style)
    }
    val points = remember(track) { track.flatten().map { it.location.location } }
    val bounds = remember(points) {
        val builder = LatLngBounds.builder()
        points.forEach { builder.include(LatLng(it.latitude, it.longitude)) }
        builder.build()
    }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(bounds.center, 14f)
    }
    val routePadding = with(LocalDensity.current) { Spacing.space12.roundToPx() }

    var isMapLoaded by remember { mutableStateOf(false) }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(mapStyleOptions = mapStyle),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = false,
            compassEnabled = false,
            mapToolbarEnabled = false
        ),
        contentPadding = PaddingValues(bottom = bottomPadding),
        onMapLoaded = { isMapLoaded = true }
    ) {
        // The camera can show the whole route only when the map is ready. It's a MapEffect, so it runs
        // after the map has received its new padding
        MapEffect(isMapLoaded, bottomPadding, fitRequests) {
            if (isMapLoaded) {
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngBounds(bounds, routePadding)
                )
            }
        }

        RunlyPolylines(locations = track)
        StartMarker(location = points.first())
        FinishMarker(location = points.last())
        if (selectedLocation != null) {
            SelectedPointMarker(location = selectedLocation)
        }
    }
}
