package com.example.mathalarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val label: String = "",
    val vibrate: Boolean = true,
    val deleteAfterGoesOff: Boolean = false,
    val missions: List<MissionConfig> = emptyList(),
    val repeatMode: RepeatMode = RepeatMode.ONCE,
    val customDays: List<Int> = emptyList(), // Days of week (1=Sunday, 7=Saturday)
    val soundName: String = "Default",
    val soundUri: String? = null
) {
    fun formatTime(): String {
        val h = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
        val m = minute.toString().padStart(2, '0')
        return "$h:$m"
    }

    fun getAmPm(): String {
        return if (hour >= 12) "PM" else "AM"
    }

    fun getNextAlarmTimeMillis(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val now = System.currentTimeMillis() + 10000L // 10 seconds buffer to prevent double triggering

        when (repeatMode) {
            RepeatMode.ONCE, RepeatMode.DAILY -> {
                if (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            RepeatMode.MON_TO_FRI -> {
                if (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
                while (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || 
                       calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            RepeatMode.CUSTOM -> {
                if (customDays.isEmpty()) {
                    if (calendar.timeInMillis <= now) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }
                } else {
                    if (calendar.timeInMillis <= now) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }
                    while (!customDays.contains(calendar.get(Calendar.DAY_OF_WEEK))) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
            }
        }
        return calendar.timeInMillis
    }
}

data class MissionConfig(
    val type: ChallengeType,
    val difficulty: Int = 0, // 0 to 5
    val repeatCount: Int = 1, // 1 to 3, or number of steps/shakes/squats
    val targetData: String? = null // For QR code data or photo URI
)
