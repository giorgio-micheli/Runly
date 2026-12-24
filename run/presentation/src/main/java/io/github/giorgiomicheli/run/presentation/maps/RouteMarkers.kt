package io.github.giorgiomicheli.run.presentation.maps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberUpdatedMarkerState
import io.github.giorgiomicheli.core.domain.location.Location
import io.github.giorgiomicheli.core.presentation.designsystem.FlagIcon

/*
    Ring on the point where the run started
 */
@Composable
@GoogleMapComposable
fun StartMarker(location: Location) {
    MarkerComposable(
        state = rememberUpdatedMarkerState(LatLng(location.latitude, location.longitude)),
        anchor = Offset(0.5f, 0.5f),
        zIndex = 2f // above the route
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(MaterialTheme.colorScheme.surface, CircleShape)
                .border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
        )
    }
}

/*
    Point selected on the chart
 */
@Composable
@GoogleMapComposable
fun SelectedPointMarker(location: Location) {
    MarkerComposable(
        state = rememberUpdatedMarkerState(LatLng(location.latitude, location.longitude)),
        anchor = Offset(0.5f, 0.5f),
        zIndex = 4f
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f), CircleShape), // halo
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(MaterialTheme.colorScheme.onSurface, CircleShape)
                    .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }
    }
}

/*
    Disc with a flag on the point where the run ended
 */
@Composable
@GoogleMapComposable
fun FinishMarker(location: Location) {
    MarkerComposable(
        state = rememberUpdatedMarkerState(LatLng(location.latitude, location.longitude)),
        anchor = Offset(0.5f, 0.5f),
        zIndex = 3f // above the start, when the run ends where it started
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(MaterialTheme.colorScheme.onSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = FlagIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
