package com.example.mathalarm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StopwatchViewModel : ViewModel() {
    private val _timeMillis = MutableStateFlow(0L)
    val timeMillis: StateFlow<Long> = _timeMillis

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning

    private val _laps = MutableStateFlow<List<Pair<Long, Long>>>(emptyList())
    val laps: StateFlow<List<Pair<Long, Long>>> = _laps

    private var lastLapTime = 0L
    private var job: Job? = null

    fun toggle() {
        if (_isRunning.value) {
            _isRunning.value = false
            job?.cancel()
        } else {
            _isRunning.value = true
            job = viewModelScope.launch {
                while (true) {
                    delay(10)
                    _timeMillis.value += 10
                }
            }
        }
    }

    fun lap() {
        val currentTime = _timeMillis.value
        val lapDuration = currentTime - lastLapTime
        lastLapTime = currentTime
        _laps.value = listOf(Pair(currentTime, lapDuration)) + _laps.value
    }

    fun reset() {
        _isRunning.value = false
        job?.cancel()
        _timeMillis.value = 0L
        lastLapTime = 0L
        _laps.value = emptyList()
    }
}
