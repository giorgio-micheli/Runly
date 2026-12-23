package io.github.giorgiomicheli.run.presentation.run_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChart
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.axis.Axis
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.LineCartesianLayerModel
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.CartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.marker.CartesianMarkerVisibilityListener
import com.patrykandpatrick.vico.compose.cartesian.marker.DefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.ShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import io.github.giorgiomicheli.core.presentation.designsystem.PaceSteady
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyMetric
import io.github.giorgiomicheli.core.presentation.ui.toPaceValue
import io.github.giorgiomicheli.core.presentation.ui.toShortTime
import io.github.giorgiomicheli.run.domain.TrackSample
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.maps.PolylineColorCalculator
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.hours

private const val STEADY_SPEED = 12.5 // km/h, middle of the pace scale
private const val AXIS_LABEL_SPACING = 15 // a label every 15 samples

/*
    Speed (line) and elevation (area) along the run, with the values of the touched point above
 */
@Composable
fun RunChart(
    samples: List<TrackSample>,
    selectedIndex: Int?,
    onSampleSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.space3)
    ) {
        SelectedSampleStats(sample = selectedIndex?.let { samples.getOrNull(it) })
        Chart(
            samples = samples,
            selectedIndex = selectedIndex,
            onSampleSelected = onSampleSelected
        )
    }
}

@Composable
private fun SelectedSampleStats(sample: TrackSample?) {
    val kilometers = sample?.let {
        String.format(Locale.US, "%.1f", it.point.distanceMeters / 1000)
    }
    val pace = sample?.let {
        // Time needed to run one kilometer at this speed
        if (it.speedKmh > 0.0) (1 / it.speedKmh).hours.toPaceValue(distanceKM = 1.0) else "-"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.space2)
    ) {
        RunlyMetric(
            label = stringResource(R.string.at_km, kilometers ?: "-"),
            value = pace ?: "-",
            unit = stringResource(R.string.unit_pace),
            modifier = Modifier.weight(1f)
        )
        RunlyMetric(
            label = stringResource(R.string.altitude),
            value = sample?.point?.altitude?.roundToInt()?.toString() ?: "-",
            unit = stringResource(R.string.unit_m),
            modifier = Modifier.weight(1f)
        )
        RunlyMetric(
            label = stringResource(R.string.elapsed),
            value = sample?.point?.elapsedTime?.toShortTime() ?: "-",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Chart(
    samples: List<TrackSample>,
    selectedIndex: Int?,
    onSampleSelected: (Int) -> Unit
) {
    // The x of every point is its position in the list
    val model = remember(samples) {
        CartesianChartModel(
            LineCartesianLayerModel.build { series(samples.map { it.point.altitude }) },
            LineCartesianLayerModel.build { series(samples.map { it.speedKmh }) }
        )
    }
    val marker = rememberSelectionMarker()
    val currentOnSampleSelected by rememberUpdatedState(onSampleSelected)
    val selectionListener = remember {
        object : CartesianMarkerVisibilityListener {
            override fun onShown(marker: CartesianMarker, targets: List<CartesianMarker.Target>) {
                targets.firstOrNull()?.let { currentOnSampleSelected(it.x.toInt()) }
            }

            override fun onUpdated(marker: CartesianMarker, targets: List<CartesianMarker.Target>) {
                onShown(marker, targets)
            }
        }
    }
    // Keeps the point selected when the finger is lifted
    val selectedMarker: (CartesianChart.PersistentMarkerScope.(ExtraStore) -> Unit)? =
        remember(marker, selectedIndex) {
            if (selectedIndex == null) null else { _ -> marker at selectedIndex }
        }
    val distanceFormatter = remember(samples) {
        CartesianValueFormatter { _, value, _ ->
            val meters = samples.getOrNull(value.toInt())?.point?.distanceMeters ?: 0.0
            String.format(Locale.US, "%.1f", meters / 1000)
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberElevationLayer(samples),
            rememberSpeedLayer(samples),
            bottomAxis = HorizontalAxis.rememberBottom(
                line = null,
                tick = null,
                guideline = null,
                label = rememberTextComponent(
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ),
                valueFormatter = distanceFormatter,
                itemPlacer = remember {
                    HorizontalAxis.ItemPlacer.aligned(spacing = { AXIS_LABEL_SPACING })
                }
            ),
            marker = marker,
            markerVisibilityListener = selectionListener,
            persistentMarkers = selectedMarker
        ),
        model = model,
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp),
        // The whole run is always visible, so the finger only selects a point
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        zoomState = rememberVicoZoomState(zoomEnabled = false, initialZoom = Zoom.Content)
    )
}

/*
    The two layers have different units, so each one has its own vertical range (start and end).
    The ranges keep the elevation in the lower half of the chart and the speed in the upper one.
 */
@Composable
private fun rememberElevationLayer(samples: List<TrackSample>): LineCartesianLayer {
    val min = samples.minOf { it.point.altitude }
    val max = samples.maxOf { it.point.altitude }
    val range = (max - min).coerceAtLeast(10.0) // a flat run must look flat
    val bottom = min - range * 0.2

    return rememberLineCartesianLayer(
        lineProvider = LineCartesianLayer.LineProvider.series(
            LineCartesianLayer.rememberLine(
                fill = LineCartesianLayer.LineFill.single(Fill(MaterialTheme.colorScheme.secondary)),
                stroke = LineCartesianLayer.LineStroke.Continuous(thickness = 1.dp),
                areaFill = LineCartesianLayer.AreaFill.single(
                    fill = Fill(MaterialTheme.colorScheme.secondaryContainer),
                    splitY = { bottom }
                )
            )
        ),
        rangeProvider = remember(samples) {
            CartesianLayerRangeProvider.fixed(minY = bottom, maxY = min + range * 2)
        },
        verticalAxisPosition = Axis.Position.Vertical.End
    )
}

@Composable
private fun rememberSpeedLayer(samples: List<TrackSample>): LineCartesianLayer {
    val min = samples.minOf { it.speedKmh }
    val max = samples.maxOf { it.speedKmh }
    val range = (max - min).coerceAtLeast(2.0)
    val bottom = min - range
    val top = max + range * 0.1

    // Same colors as the route on the map. The scale needs its first and last color exactly at the
    // limits of the chart
    val lineFill = remember(samples) {
        LineCartesianLayer.LineFill.colorScale(verticalAxisPosition = Axis.Position.Vertical.Start) {
            PolylineColorCalculator.speedToColor(bottom) at bottom
            if (STEADY_SPEED > bottom && STEADY_SPEED < top) PaceSteady at STEADY_SPEED
            PolylineColorCalculator.speedToColor(top) at top
        }
    }

    return rememberLineCartesianLayer(
        lineProvider = LineCartesianLayer.LineProvider.series(
            LineCartesianLayer.rememberLine(
                fill = lineFill,
                stroke = LineCartesianLayer.LineStroke.Continuous(thickness = 3.dp)
            )
        ),
        rangeProvider = remember(samples) {
            CartesianLayerRangeProvider.fixed(minY = bottom, maxY = top)
        },
        verticalAxisPosition = Axis.Position.Vertical.Start
    )
}

/*
    Vertical line with a dot. It has no text, because the values are above the chart
 */
@Composable
private fun rememberSelectionMarker(): CartesianMarker {
    val dotColor = MaterialTheme.colorScheme.onSurface
    val borderColor = MaterialTheme.colorScheme.background // same as the panel behind the chart

    return rememberDefaultCartesianMarker(
        label = rememberTextComponent(),
        valueFormatter = remember { DefaultCartesianMarker.ValueFormatter { _, _ -> "" } },
        labelPosition = DefaultCartesianMarker.LabelPosition.AroundPoint,
        indicator = {
            ShapeComponent(
                fill = Fill(dotColor),
                shape = CircleShape,
                strokeFill = Fill(borderColor),
                strokeThickness = 3.dp
            )
        },
        indicatorSize = 14.dp,
        guideline = rememberLineComponent(
            fill = Fill(dotColor),
            thickness = 1.5.dp
        )
    )
}
