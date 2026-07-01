package com.example.mathalarm.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromList(list: List<Int>?): String {
        return list?.joinToString(separator = ",") ?: ""
    }

    @TypeConverter
    fun toList(data: String?): List<Int> {
        if (data.isNullOrEmpty()) return emptyList()
        return data.split(",").mapNotNull { it.toIntOrNull() }
    }

    @TypeConverter
    fun fromMissionList(list: List<MissionConfig>?): String {
        return list?.joinToString(separator = ",") { 
            val encodedTarget = if (it.targetData != null) java.net.URLEncoder.encode(it.targetData, "UTF-8") else ""
            "${it.type.name}:${it.difficulty}:${it.repeatCount}:$encodedTarget"
        } ?: ""
    }

    @TypeConverter
    fun toMissionList(data: String?): List<MissionConfig> {
        if (data.isNullOrEmpty()) return emptyList()
        return data.split(",").mapNotNull {
            val parts = it.split(":")
            if (parts.isNotEmpty()) {
                val type = try { ChallengeType.valueOf(parts[0]) } catch (e: Exception) { null }
                val diff = parts.getOrNull(1)?.toIntOrNull() ?: 0
                val repeat = parts.getOrNull(2)?.toIntOrNull() ?: 1
                val target = parts.getOrNull(3)?.takeIf { it.isNotEmpty() }?.let { java.net.URLDecoder.decode(it, "UTF-8") }
                if (type != null) MissionConfig(type, diff, repeat, target) else null
            } else null
        }
    }

    @TypeConverter
    fun fromRepeatMode(mode: RepeatMode): String = mode.name

    @TypeConverter
    fun toRepeatMode(name: String): RepeatMode = try { RepeatMode.valueOf(name) } catch (e: Exception) { RepeatMode.ONCE }
}
