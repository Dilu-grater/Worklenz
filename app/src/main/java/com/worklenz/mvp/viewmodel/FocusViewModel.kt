package com.worklenz.mvp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FocusUiState(
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val running: Boolean = false
) {
    val progress: Float = 1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())
}

class FocusViewModel : ViewModel() {
    private val _state = MutableStateFlow(FocusUiState())
    val state: StateFlow<FocusUiState> = _state.asStateFlow()
    private var ticker: Job? = null

    fun start() {
        if (_state.value.running) return
        _state.value = _state.value.copy(running = true)
        ticker = viewModelScope.launch {
            while (_state.value.remainingSeconds > 0 && _state.value.running) {
                delay(1000)
                _state.value = _state.value.copy(remainingSeconds = _state.value.remainingSeconds - 1)
            }
            if (_state.value.remainingSeconds <= 0) _state.value = _state.value.copy(running = false)
        }
    }

    fun pause() {
        ticker?.cancel()
        _state.value = _state.value.copy(running = false)
    }

    fun reset(minutes: Int = 25) {
        pause()
        val seconds = minutes * 60
        _state.value = FocusUiState(totalSeconds = seconds, remainingSeconds = seconds)
    }
}
