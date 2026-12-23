package io.github.giorgiomicheli.run.presentation.run_detail

sealed interface RunDetailEvent {
    data object RunDeleted: RunDetailEvent
}
