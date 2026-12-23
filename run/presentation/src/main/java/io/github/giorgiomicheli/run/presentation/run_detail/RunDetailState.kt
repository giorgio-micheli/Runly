package io.github.giorgiomicheli.run.presentation.run_detail

import io.github.giorgiomicheli.core.domain.location.LocationTimestamp

data class RunDetailState(
    val run: RunDetailUi? = null, // null while it's loading
    val track: List<List<LocationTimestamp>> = emptyList()
)
