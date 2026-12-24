package io.github.giorgiomicheli.run.presentation.run_overview.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing
import io.github.giorgiomicheli.run.presentation.R
import io.github.giorgiomicheli.core.presentation.ui.R as UiR

/*
    Shown when there are no saved runs
 */
@Composable
fun EmptyContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.lg))
            .padding(Spacing.space3),
        verticalArrangement = Arrangement.spacedBy(Spacing.space3)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_empty_runs_map),
            contentDescription = null, // decorative
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(974f / 490f)
                .clip(RoundedCornerShape(Radius.md))
        )
        Column(
            modifier = Modifier
                .padding(horizontal = Spacing.space1)
                .padding(top = Spacing.space1, bottom = Spacing.space2),
            verticalArrangement = Arrangement.spacedBy(Spacing.space2)
        ) {
            Text(
                text = stringResource(id = UiR.string.empty_overview_screen_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(id = UiR.string.empty_overview_screen_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
private fun EmptyContentPreview() {
    RunlyTheme {
        EmptyContent()
    }
}
