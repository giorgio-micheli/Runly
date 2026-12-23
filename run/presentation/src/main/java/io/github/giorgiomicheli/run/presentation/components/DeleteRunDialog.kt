package io.github.giorgiomicheli.run.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyActionButton
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyDialog
import io.github.giorgiomicheli.core.presentation.designsystem.components.RunlyOutlinedActionButton
import io.github.giorgiomicheli.run.presentation.R

/*
    Asks for a confirmation before deleting a run, both in the list and in the detail
 */
@Composable
fun DeleteRunDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    RunlyDialog(
        title = stringResource(R.string.delete_run_title),
        description = stringResource(R.string.delete_run_description),
        onDismiss = onDismiss,
        primaryButton = {
            RunlyActionButton(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.delete),
                isLoading = false,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                onClick = onConfirm
            )
        },
        secondaryButton = {
            RunlyOutlinedActionButton(
                modifier = Modifier.weight(1f),
                text = stringResource(R.string.keep),
                isLoading = false,
                onClick = onDismiss
            )
        }
    )
}
