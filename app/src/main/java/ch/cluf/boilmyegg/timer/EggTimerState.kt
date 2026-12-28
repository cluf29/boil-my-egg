package ch.cluf.boilmyegg.timer

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * État en mémoire du minuteur, partagé entre le foreground service et l'UI
 * (même processus). Le service vit pendant toute la cuisson.
 */
object EggTimerState {
    sealed interface State {
        data object Idle : State
        data class Running(val endElapsedMs: Long, val totalMs: Long, val label: String) : State
        data class Finished(val label: String) : State
    }

    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    fun setRunning(endElapsedMs: Long, totalMs: Long, label: String) {
        _state.value = State.Running(endElapsedMs, totalMs, label)
    }

    fun setFinished(label: String) {
        _state.value = State.Finished(label)
    }

    fun setIdle() {
        _state.value = State.Idle
    }

    fun dismissFinished() {
        if (_state.value is State.Finished) {
            _state.value = State.Idle
        }
    }
}
