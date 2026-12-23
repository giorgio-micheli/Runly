package io.github.giorgiomicheli.run.presentation.run_detail.share

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.run.presentation.maps.PolylineColorCalculator
import kotlin.math.cos
import kotlin.math.min

/*
    Only the shape of the route, colored by speed. There's no map, so it doesn't show where the user ran
 */
@Composable
fun RouteDrawing(
    track: List<List<LocationTimestamp>>,
    modifier: Modifier = Modifier
) {
    val markerColor = MaterialTheme.colorScheme.onSurface
    val backgroundColor = MaterialTheme.colorScheme.background

    Canvas(modifier = modifier) {
        val padding = 12.dp.toPx() // so the markers on the border aren't cut
        val area = Size(size.width - padding * 2, size.height - padding * 2)
        val segments = projectTrack(
            track = track.map { segment -> segment.map { it.location.location } },
            area = area
        ).map { segment -> segment.map { it + Offset(padding, padding) } }

        segments.forEachIndexed { segmentIndex, points ->
            // The GPS points are so close that thousands of tiny lines would overlap and make the
            // borders jagged, so we skip the ones that are too near to the last one drawn
            var lastIndex = 0
            for (index in 1 until points.size) {
                val distance = (points[index] - points[lastIndex]).getDistance()
                val isLastPoint = index == points.lastIndex
                if (distance >= 4.dp.toPx() || isLastPoint) {
                    drawLine(
                        color = PolylineColorCalculator.locationsToColor(
                            track[segmentIndex][lastIndex],
                            track[segmentIndex][index]
                        ),
                        start = points[lastIndex],
                        end = points[index],
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    lastIndex = index
                }
            }
        }

        val points = segments.flatten()
        if (points.isNotEmpty()) {
            // Start: ring. Finish: disc
            drawCircle(color = backgroundColor, radius = 7.dp.toPx(), center = points.first())
            drawCircle(
                color = markerColor,
                radius = 7.dp.toPx(),
                center = points.first(),
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(color = backgroundColor, radius = 10.dp.toPx(), center = points.last())
            drawCircle(color = markerColor, radius = 7.dp.toPx(), center = points.last())
        }
    }
}

/**
 * Converts the locations to positions inside the area. The route is centered and as big as possible,
 * without changing its proportions
 */
fun projectTrack(track: List<List<Location>>, area: Size): List<List<Offset>> {
    val locations = track.flatten()
    if (locations.isEmpty()) return emptyList()

    val minLatitude = locations.minOf { it.latitude }
    val maxLatitude = locations.maxOf { it.latitude }
    val minLongitude = locations.minOf { it.longitude }
    val maxLongitude = locations.maxOf { it.longitude }

    // Far from the equator a degree of longitude is shorter than a degree of latitude
    val longitudeScale = cos(Math.toRadians((minLatitude + maxLatitude) / 2))
    // The minimum avoids a division by zero, e.g. when the route is a straight line
    val routeWidth = ((maxLongitude - minLongitude) * longitudeScale).coerceAtLeast(1e-9)
    val routeHeight = (maxLatitude - minLatitude).coerceAtLeast(1e-9)
    val scale = min(area.width / routeWidth, area.height / routeHeight)

    val left = (area.width - routeWidth * scale) / 2
    val top = (area.height - routeHeight * scale) / 2

    return track.map { segment ->
        segment.map { location ->
            Offset(
                x = (left + (location.longitude - minLongitude) * longitudeScale * scale).toFloat(),
                // The latitude grows upwards, the y of the screen downwards
                y = (top + (maxLatitude - location.latitude) * scale).toFloat()
            )
        }
    }
}
