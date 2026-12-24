package io.github.giorgiomicheli.run.domain

import io.github.giorgiomicheli.core.domain.location.Location
import kotlin.time.Duration

/*
    A point of the charts, with the speed around it
 */
data class TrackSample(
    val point: TrackPoint,
    val speedKmh: Double
)

data class TrackPoint(
    val distanceMeters: Double, // since the start of the run
    val elapsedTime: Duration,
    val location: Location,
    val altitude: Double
)
