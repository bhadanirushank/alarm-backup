package com.example.mathalarm.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedBarcodeDao {
    @Query("SELECT * FROM saved_barcodes")
    fun getAllBarcodes(): Flow<List<SavedBarcodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(barcode: SavedBarcodeEntity)

    @Delete
    suspend fun delete(barcode: SavedBarcodeEntity)
}
