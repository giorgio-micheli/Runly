package io.github.giorgiomicheli.run.domain

import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import kotlin.time.Duration

/*
    Calculates the data of a saved run starting from its GPS track.
    The tracks can have thousands of points, so don't use it on the main thread.
 */
object RunTrackCalculator {

    /**
     * Time of the fastest kilometer, or null if the run is shorter than one kilometer
     */
    fun getBestKilometer(track: List<List<LocationTimestamp>>): Duration? {
        val points = getPoints(track)
        val totalMeters = points.lastOrNull()?.distanceMeters ?: return null
        val kilometers = (totalMeters / 1000).toInt()

        return (0 until kilometers).minOfOrNull { kilometer ->
            val start = getPointAt(points, kilometer * 1000.0)
            val end = getPointAt(points, (kilometer + 1) * 1000.0)
            end.elapsedTime - start.elapsedTime
        }
    }

    // Every point with the distance covered until there. The distance between two segments isn't
    // counted, because the run was paused
    internal fun getPoints(track: List<List<LocationTimestamp>>): List<TrackPoint> {
        var distanceMeters = 0.0
        return track.flatMap { segment ->
            segment.mapIndexed { index, point ->
                if (index > 0) {
                    val previous = segment[index - 1]
                    distanceMeters += previous.location.location.distanceTo(point.location.location)
                }
                TrackPoint(
                    distanceMeters = distanceMeters,
                    elapsedTime = point.durationTimestamp,
                    location = point.location.location,
                    altitude = point.location.altitude
                )
            }
        }
    }

    // The point at an exact distance, calculated between the two nearest points of the track
    internal fun getPointAt(points: List<TrackPoint>, distanceMeters: Double): TrackPoint {
        val nextIndex = points.indexOfFirst { it.distanceMeters >= distanceMeters }
        if (nextIndex == -1) return points.last()
        if (nextIndex == 0) return points.first()

        val previous = points[nextIndex - 1]
        val next = points[nextIndex]
        val ratio = (distanceMeters - previous.distanceMeters) /
                (next.distanceMeters - previous.distanceMeters)

        return TrackPoint(
            distanceMeters = distanceMeters,
            elapsedTime = previous.elapsedTime + (next.elapsedTime - previous.elapsedTime) * ratio,
            location = next.location,
            altitude = previous.altitude + (next.altitude - previous.altitude) * ratio
        )
    }
}
