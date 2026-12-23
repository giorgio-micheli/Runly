package io.github.giorgiomicheli.run.presentation.run_detail

sealed interface RunDetailAction {
    data object OnDeleteConfirm: RunDetailAction
}
