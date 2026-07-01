package com.example.mathalarm.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mathalarm.data.AppDatabase
import com.example.mathalarm.data.WorldClockEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorldClockViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).worldClockDao()

    val worldClocks = dao.getAllWorldClocks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTimeZone(timeZoneId: String) {
        viewModelScope.launch {
            if (worldClocks.value.none { it.timeZoneId == timeZoneId }) {
                dao.insert(WorldClockEntity(timeZoneId = timeZoneId))
            }
        }
    }

    fun deleteWorldClock(worldClock: WorldClockEntity) {
        viewModelScope.launch {
            dao.delete(worldClock)
        }
    }
}
