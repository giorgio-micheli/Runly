package io.github.giorgiomicheli.run.presentation.run_detail

sealed interface RunDetailAction {
    data class OnSampleSelected(val index: Int): RunDetailAction
    data object OnDeleteConfirm: RunDetailAction
}
