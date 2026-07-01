package com.example.mathalarm.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mathalarm.data.AppDatabase
import com.example.mathalarm.util.AlarmSchedulerImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val dao = AppDatabase.getDatabase(context).alarmDao()
            val scheduler = AlarmSchedulerImpl(context)
            CoroutineScope(Dispatchers.IO).launch {
                val alarms = dao.getAllAlarms().firstOrNull()
                alarms?.forEach { alarm ->
                    if (alarm.isEnabled) {
                        scheduler.schedule(alarm)
                    }
                }
            }
        }
    }
}
