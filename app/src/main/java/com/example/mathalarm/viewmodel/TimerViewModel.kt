package com.example.mathalarm.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mathalarm.data.AppDatabase
import com.example.mathalarm.data.RecentTimerEntity
import com.example.mathalarm.util.TimerScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TimerViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).recentTimerDao()
    
    val recentTimers: StateFlow<List<RecentTimerEntity>> = dao.getRecentTimers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _timeLeftMillis = MutableStateFlow(0L)
    val timeLeftMillis: StateFlow<Long> = _timeLeftMillis

    private val _totalTimeMillis = MutableStateFlow(0L)
    val totalTimeMillis: StateFlow<Long> = _totalTimeMillis

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning

    private var job: Job? = null
    private val scheduler = TimerScheduler(application)

    private fun saveRecentTimer(h: Int, m: Int, s: Int) {
        viewModelScope.launch {
            dao.insertTimer(RecentTimerEntity(hours = h, minutes = m, seconds = s, timestamp = System.currentTimeMillis()))
            dao.deleteOldTimers()
        }
    }

    fun setTime(millis: Long, h: Int, m: Int, s: Int) {
        if (!_isRunning.value) {
            _timeLeftMillis.value = millis
            _totalTimeMillis.value = millis
            saveRecentTimer(h, m, s)
        }
    }

    fun toggle() {
        if (_isRunning.value) {
            _isRunning.value = false
            job?.cancel()
            scheduler.cancelTimer()
        } else {
            if (_timeLeftMillis.value > 0) {
                _isRunning.value = true
                val endTime = System.currentTimeMillis() + _timeLeftMillis.value
                scheduler.scheduleTimer(_timeLeftMillis.value)
                job = viewModelScope.launch {
                    while (true) {
                        val now = System.currentTimeMillis()
                        if (now >= endTime) {
                            _timeLeftMillis.value = 0L
                            _isRunning.value = false
                            
                            scheduler.cancelTimer()
                            val intent = android.content.Intent(getApplication(), com.example.mathalarm.service.AlarmService::class.java).apply {
                                putExtra("IS_TIMER", true)
                            }
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                getApplication<Application>().startForegroundService(intent)
                            } else {
                                getApplication<Application>().startService(intent)
                            }
                            break
                        } else {
                            _timeLeftMillis.value = endTime - now
                            delay(10)
                        }
                    }
                }
            }
        }
    }

    fun reset() {
        _isRunning.value = false
        job?.cancel()
        scheduler.cancelTimer()
        _timeLeftMillis.value = 0L
    }
}
