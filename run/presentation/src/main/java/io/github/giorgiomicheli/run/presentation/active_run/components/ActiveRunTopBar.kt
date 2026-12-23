package io.github.giorgiomicheli.run.presentation.active_run.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.giorgiomicheli.core.presentation.designsystem.Amber
import io.github.giorgiomicheli.core.presentation.designsystem.ArrowLeftIcon
import io.github.giorgiomicheli.core.presentation.designsystem.LocateIcon
import io.github.giorgiomicheli.core.presentation.designsystem.LocationOffIcon
import io.github.giorgiomicheli.core.presentation.designsystem.Mint
import io.github.giorgiomicheli.core.presentation.designsystem.PauseIcon
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyBadge
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyRoundButton
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.run.presentation.active_run.ActiveRunState

/*
    Back button and status badge, shown above the map
 */
@Composable
fun ActiveRunTopBar(
    state: ActiveRunState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RunlyRoundButton(
            icon = ArrowLeftIcon,
            contentDescription = stringResource(R.string.go_back),
            onClick = onBackClick
        )
        StatusBadge(state = state)
    }
}

@Composable
private fun StatusBadge(state: ActiveRunState) {
    val containerColor = MaterialTheme.colorScheme.surface

    when {
        // Without the permission the app can't use the GPS, as if it was off
        !state.isGeolocalizationEnabled || !state.hasLocationPermission -> RunlyBadge(
            text = stringResource(R.string.gps_off),
            icon = LocationOffIcon,
            contentColor = MaterialTheme.colorScheme.error,
            containerColor = containerColor
        )
        state.isPaused -> RunlyBadge(
            text = stringResource(R.string.paused),
            icon = PauseIcon,
            contentColor = Amber,
            containerColor = containerColor
        )
        state.currentLocation == null -> RunlyBadge(
            text = stringResource(R.string.gps_searching),
            icon = LocateIcon,
            contentColor = Amber,
            containerColor = containerColor
        )
        else -> RunlyBadge(
            text = stringResource(R.string.gps_locked),
            icon = LocateIcon,
            contentColor = Mint,
            containerColor = containerColor
        )
    }
}

@Preview
@Composable
private fun ActiveRunTopBarPreview() {
    RunlyTheme {
        ActiveRunTopBar(
            state = ActiveRunState(),
            onBackClick = {}
        )
    }
}
