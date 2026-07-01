package com.example.mathalarm.data

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)

    var defaultRingtone: String
        get() = prefs.getString("default_ringtone", "System Default") ?: "System Default"
        set(value) = prefs.edit().putString("default_ringtone", value).apply()

    var defaultRingtoneUri: String?
        get() = prefs.getString("default_ringtone_uri", null)
        set(value) = prefs.edit().putString("default_ringtone_uri", value).apply()

    var defaultSnoozeDuration: Int
        get() = prefs.getInt("default_snooze_duration", 5)
        set(value) = prefs.edit().putInt("default_snooze_duration", value).apply()

    var defaultDifficulty: String
        get() = prefs.getString("default_math_difficulty", "Normal") ?: "Normal"
        set(value) = prefs.edit().putString("default_math_difficulty", value).apply()

    var appTheme: String
        get() = prefs.getString("app_theme", "Dark") ?: "Dark"
        set(value) = prefs.edit().putString("app_theme", value).apply()

    var increasingVolume: Boolean
        get() = prefs.getBoolean("increasing_volume", false)
        set(value) = prefs.edit().putBoolean("increasing_volume", value).apply()

    // Active Missions default set
    var activeMissions: Set<String>
        get() = prefs.getStringSet("active_missions", setOf(ChallengeType.NONE.name)) ?: setOf(ChallengeType.NONE.name)
        set(value) = prefs.edit().putStringSet("active_missions", value).apply()

    // Mission Counters
    var defaultMathProblems: Int
        get() = prefs.getInt("default_math_problems", 3)
        set(value) = prefs.edit().putInt("default_math_problems", value).apply()

    var defaultSteps: Int
        get() = prefs.getInt("default_steps", 30)
        set(value) = prefs.edit().putInt("default_steps", value).apply()

    var defaultShakes: Int
        get() = prefs.getInt("default_shakes", 15)
        set(value) = prefs.edit().putInt("default_shakes", value).apply()
}
