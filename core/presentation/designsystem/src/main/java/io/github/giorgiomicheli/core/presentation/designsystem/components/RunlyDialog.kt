package io.github.giorgiomicheli.core.presentation.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.giorgiomicheli.core.presentation.designsystem.Radius
import io.github.giorgiomicheli.core.presentation.designsystem.RunlyTheme
import io.github.giorgiomicheli.core.presentation.designsystem.Spacing

/*
    The buttons share the width of the dialog: give each of them Modifier.weight(1f)
 */
@Composable
fun RunlyDialog(
    modifier: Modifier = Modifier,
    title: String,
    onDismiss: () -> Unit,
    description: String,
    primaryButton: @Composable RowScope.() -> Unit,
    secondaryButton: @Composable RowScope.() -> Unit = {}
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = modifier
                .widthIn(max = 312.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.xl))
                .padding(Spacing.space6),
            verticalArrangement = Arrangement.spacedBy(Spacing.space3)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.space2),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space3)
            ) {
                secondaryButton()
                primaryButton()
            }
        }
    }
}

@Preview
@Composable
private fun RunlyDialogPreview() {
    RunlyTheme {
        RunlyDialog(
            title = "Finish this run?",
            description = "The run will be saved and you can't resume it.",
            onDismiss = {},
            primaryButton = {
                RunlyActionButton(
                    text = "Finish",
                    isLoading = false,
                    modifier = Modifier.weight(1f),
                    onClick = {}
                )
            }
        )
    }
}
