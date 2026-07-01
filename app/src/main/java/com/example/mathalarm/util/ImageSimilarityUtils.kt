package com.example.mathalarm.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Log

object ImageSimilarityUtils {

    /**
     * Calculates the perceptual hash (dHash) of an image file.
     */
    fun calculateDHash(filePath: String): Long {
        val bitmap = BitmapFactory.decodeFile(filePath) ?: return 0L
        val hash = calculateDHash(bitmap)
        bitmap.recycle()
        return hash
    }

    /**
     * Calculates the perceptual hash (dHash) of a Bitmap.
     * Uses a 9x8 downscaling to compare adjacent horizontal pixels.
     */
    fun calculateDHash(bitmap: Bitmap): Long {
        // Resize to 9x8
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, 9, 8, true)
        
        var hash = 0L
        for (y in 0 until 8) {
            for (x in 0 until 8) {
                val leftPixel = getLuminance(scaledBitmap.getPixel(x, y))
                val rightPixel = getLuminance(scaledBitmap.getPixel(x + 1, y))
                
                hash = hash shl 1
                if (leftPixel > rightPixel) {
                    hash = hash or 1L
                }
            }
        }
        scaledBitmap.recycle()
        return hash
    }

    /**
     * Calculates the similarity percentage between two dHashes.
     */
    fun calculateSimilarity(hash1: Long, hash2: Long): Float {
        val distance = java.lang.Long.bitCount(hash1 xor hash2)
        return (64 - distance) / 64f
    }

    private fun getLuminance(color: Int): Int {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        // Standard relative luminance
        return (0.299 * r + 0.587 * g + 0.114 * b).toInt()
    }
}
