package com.example.mathalarm.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mathalarm.data.AlarmEntity
import com.example.mathalarm.data.AppDatabase
import com.example.mathalarm.util.AlarmSchedulerImpl
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).alarmDao()
    private val barcodeDao = AppDatabase.getDatabase(application).savedBarcodeDao()
    private val scheduler = AlarmSchedulerImpl(application)

    val alarms = dao.getAllAlarms().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val savedBarcodes = barcodeDao.getAllBarcodes().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun insertBarcode(barcode: com.example.mathalarm.data.SavedBarcodeEntity) = viewModelScope.launch {
        barcodeDao.insert(barcode)
    }

    fun deleteBarcode(barcode: com.example.mathalarm.data.SavedBarcodeEntity) = viewModelScope.launch {
        barcodeDao.delete(barcode)
    }

    fun insert(alarm: AlarmEntity) = viewModelScope.launch {
        val id = dao.insertAlarm(alarm)
        if (alarm.isEnabled) {
            scheduler.schedule(alarm.copy(id = id.toInt()))
        }
    }

    fun update(alarm: AlarmEntity) = viewModelScope.launch {
        dao.updateAlarm(alarm)
        if (alarm.isEnabled) {
            scheduler.schedule(alarm)
        } else {
            scheduler.cancel(alarm)
        }
    }

    fun toggleAlarm(alarm: AlarmEntity) = viewModelScope.launch {
        val toggled = alarm.copy(isEnabled = !alarm.isEnabled)
        update(toggled)
    }

    fun delete(alarm: AlarmEntity) = viewModelScope.launch {
        scheduler.cancel(alarm)
        dao.deleteAlarm(alarm)
    }
}
