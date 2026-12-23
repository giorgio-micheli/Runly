package io.github.giorgiomicheli.run.presentation.maps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.RoundCap
import com.google.android.gms.maps.model.StyleSpan
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.Polyline
import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.core.presentation.designsystem.MapGround

/*
    The route of a run: a line for each segment between the pauses, colored by speed
 */
@Composable
@GoogleMapComposable
fun RunlyPolylines(locations: List<List<LocationTimestamp>>) {
    locations.forEachIndexed { index, segment ->
        // A line needs at least two points
        if (segment.size > 1) {
            key(index) {
                SegmentPolyline(segment = segment)
            }
        }
    }
}

@Composable
@GoogleMapComposable
private fun SegmentPolyline(segment: List<LocationTimestamp>) {
    val points = remember(segment) {
        segment.map {
            LatLng(it.location.location.latitude, it.location.location.longitude)
        }
    }
    // A span is the color of the stretch between two points, so a single line can have many colors
    val spans = remember(segment) {
        segment.zipWithNext { location1, location2 ->
            StyleSpan(PolylineColorCalculator.locationsToColor(location1, location2).toArgb())
        }
    }
    val density = LocalDensity.current
    val routeWidth = with(density) { 5.dp.toPx() }
    val casingWidth = with(density) { 10.dp.toPx() }

    // Dark border that separates the route from the streets
    Polyline(
        points = points,
        color = MapGround,
        width = casingWidth,
        startCap = RoundCap(),
        endCap = RoundCap(),
        jointType = JointType.ROUND
    )
    Polyline(
        points = points,
        spans = spans,
        width = routeWidth,
        startCap = RoundCap(),
        endCap = RoundCap(),
        jointType = JointType.ROUND,
        zIndex = 1f
    )
}
