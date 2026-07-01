package com.example.mathalarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_photos")
data class SavedPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis()
)
