package io.github.giorgiomicheli.run.domain

import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import kotlin.time.Duration

data class RunData(
    val distanceMeters: Int = 0,
    val pace: Duration = Duration.ZERO,
    val elevationMeters: Int = 0,
    val locations: List<List<LocationTimestamp>> = emptyList()
)
