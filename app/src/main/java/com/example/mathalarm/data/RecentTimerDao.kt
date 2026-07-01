package com.example.mathalarm.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentTimerDao {
    @Query("SELECT * FROM recent_timers ORDER BY timestamp DESC LIMIT 6")
    fun getRecentTimers(): Flow<List<RecentTimerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimer(timer: RecentTimerEntity)

    // Keep only the 6 most recent unique timers. We can delete oldest, or just limit UI to 6.
    @Query("DELETE FROM recent_timers WHERE id NOT IN (SELECT id FROM recent_timers ORDER BY timestamp DESC LIMIT 6)")
    suspend fun deleteOldTimers()
}
