package io.github.giorgiomicheli.run.presentation.run_detail

import io.github.giorgiomicheli.core.domain.location.LocationTimestamp
import io.github.giorgiomicheli.run.domain.TrackSample

data class RunDetailState(
    val run: RunDetailUi? = null, // null while it's loading
    val track: List<List<LocationTimestamp>> = emptyList(),
    val samples: List<TrackSample> = emptyList(), // points of the chart
    val selectedIndex: Int? = null // sample touched on the chart
) {
    val selectedSample: TrackSample?
        get() = selectedIndex?.let { samples.getOrNull(it) }
}
