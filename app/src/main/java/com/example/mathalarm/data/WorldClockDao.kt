package com.example.mathalarm.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldClockDao {
    @Query("SELECT * FROM world_clocks ORDER BY id ASC")
    fun getAllWorldClocks(): Flow<List<WorldClockEntity>>

    @Insert
    suspend fun insert(worldClock: WorldClockEntity)

    @Delete
    suspend fun delete(worldClock: WorldClockEntity)
}
