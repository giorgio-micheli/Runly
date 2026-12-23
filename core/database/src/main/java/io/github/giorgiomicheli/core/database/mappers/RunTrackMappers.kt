package io.github.giorgiomicheli.core.database.mappers

import io.github.giorgiomicheli.core.database.entity.RunTrackPointEntity
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.core.domain.location.LocationWithAltitude
import io.github.giorgiomicheli.core.domain.run.RunId
import kotlin.time.Duration.Companion.milliseconds

fun List<List<LocationTimestamp>>.toTrackPointEntities(runId: RunId): List<RunTrackPointEntity> {
    return flatMapIndexed { segmentIndex, segment ->
        segment.mapIndexed { pointIndex, point ->
            RunTrackPointEntity(
                runId = runId,
                segmentIndex = segmentIndex,
                pointIndex = pointIndex,
                latitude = point.location.location.latitude,
                longitude = point.location.location.longitude,
                altitude = point.location.altitude,
                elapsedMillis = point.durationTimestamp.inWholeMilliseconds
            )
        }
    }
}

/**
 * The points must be already sorted by segment and position
 */
fun List<RunTrackPointEntity>.toTrack(): List<List<LocationTimestamp>> {
    return groupBy { it.segmentIndex }.values.map { segment ->
        segment.map { point ->
            LocationTimestamp(
                location = LocationWithAltitude(
                    location = Location(
                        latitude = point.latitude,
                        longitude = point.longitude
                    ),
                    altitude = point.altitude
                ),
                durationTimestamp = point.elapsedMillis.milliseconds
            )
        }
    }
}
