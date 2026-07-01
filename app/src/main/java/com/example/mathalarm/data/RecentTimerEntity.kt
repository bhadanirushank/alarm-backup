package com.example.mathalarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_timers")
data class RecentTimerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val timestamp: Long
)
