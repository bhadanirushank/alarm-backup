package com.example.mathalarm.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedPhotoDao {
    @Query("SELECT * FROM saved_photos ORDER BY createdAt DESC")
    fun getAllPhotos(): Flow<List<SavedPhotoEntity>>

    @Insert
    suspend fun insertPhoto(photo: SavedPhotoEntity): Long

    @Delete
    suspend fun deletePhoto(photo: SavedPhotoEntity)
}
