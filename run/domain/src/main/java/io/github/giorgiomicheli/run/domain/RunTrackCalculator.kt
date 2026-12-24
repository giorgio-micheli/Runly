package io.github.giorgiomicheli.run.domain

import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import kotlin.time.Duration
import kotlin.time.DurationUnit

/*
    Calculates the data of a saved run starting from its GPS track.
    The tracks can have thousands of points, so don't use it on the main thread.
 */
object RunTrackCalculator {

    private const val SAMPLE_INTERVALS = 60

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

    /**
     * Points at the same distance from each other, from the start to the end of the run.
     * The charts use them because they are much fewer than the points of the track, and because
     * the average speed around each one is steadier than the speed between two GPS points.
     */
    fun getSamples(track: List<List<LocationTimestamp>>): List<TrackSample> {
        val points = getPoints(track)
        val totalMeters = points.lastOrNull()?.distanceMeters ?: 0.0
        if (totalMeters == 0.0) return emptyList()

        val step = totalMeters / SAMPLE_INTERVALS
        return (0..SAMPLE_INTERVALS).map { index ->
            val distance = step * index
            val before = getPointAt(points, (distance - step).coerceAtLeast(0.0))
            val after = getPointAt(points, (distance + step).coerceAtMost(totalMeters))
            val hours = (after.elapsedTime - before.elapsedTime).toDouble(DurationUnit.HOURS)
            val kilometers = (after.distanceMeters - before.distanceMeters) / 1000

            TrackSample(
                point = getPointAt(points, distance),
                speedKmh = if (hours > 0.0) kilometers / hours else 0.0
            )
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
