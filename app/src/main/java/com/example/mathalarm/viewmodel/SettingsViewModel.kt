package com.example.mathalarm.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.mathalarm.data.SettingsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsManager = SettingsManager(application)

    private val _defaultRingtone = MutableStateFlow(settingsManager.defaultRingtone)
    val defaultRingtone: StateFlow<String> = _defaultRingtone.asStateFlow()

    private val _defaultRingtoneUri = MutableStateFlow(settingsManager.defaultRingtoneUri)
    val defaultRingtoneUri: StateFlow<String?> = _defaultRingtoneUri.asStateFlow()

    private val _defaultSnoozeDuration = MutableStateFlow(settingsManager.defaultSnoozeDuration)
    val defaultSnoozeDuration: StateFlow<Int> = _defaultSnoozeDuration.asStateFlow()

    private val _defaultDifficulty = MutableStateFlow(settingsManager.defaultDifficulty)
    val defaultDifficulty: StateFlow<String> = _defaultDifficulty.asStateFlow()

    private val _appTheme = MutableStateFlow(settingsManager.appTheme)
    val appTheme: StateFlow<String> = _appTheme.asStateFlow()

    private val _increasingVolume = MutableStateFlow(settingsManager.increasingVolume)
    val increasingVolume: StateFlow<Boolean> = _increasingVolume.asStateFlow()

    private val _activeMissions = MutableStateFlow(settingsManager.activeMissions)
    val activeMissions: StateFlow<Set<String>> = _activeMissions.asStateFlow()

    private val _defaultMathProblems = MutableStateFlow(settingsManager.defaultMathProblems)
    val defaultMathProblems: StateFlow<Int> = _defaultMathProblems.asStateFlow()

    private val _defaultSteps = MutableStateFlow(settingsManager.defaultSteps)
    val defaultSteps: StateFlow<Int> = _defaultSteps.asStateFlow()

    private val _defaultShakes = MutableStateFlow(settingsManager.defaultShakes)
    val defaultShakes: StateFlow<Int> = _defaultShakes.asStateFlow()

    fun updateDefaultRingtone(ringtone: String, uri: String?) {
        settingsManager.defaultRingtone = ringtone
        settingsManager.defaultRingtoneUri = uri
        _defaultRingtone.value = ringtone
        _defaultRingtoneUri.value = uri
    }

    fun updateDefaultSnoozeDuration(duration: Int) {
        settingsManager.defaultSnoozeDuration = duration
        _defaultSnoozeDuration.value = duration
    }

    fun updateDefaultDifficulty(difficulty: String) {
        settingsManager.defaultDifficulty = difficulty
        _defaultDifficulty.value = difficulty
    }

    fun updateAppTheme(theme: String) {
        settingsManager.appTheme = theme
        _appTheme.value = theme
    }

    fun updateIncreasingVolume(increasing: Boolean) {
        settingsManager.increasingVolume = increasing
        _increasingVolume.value = increasing
    }

    fun updateActiveMissions(missions: Set<String>) {
        settingsManager.activeMissions = missions
        _activeMissions.value = missions
    }

    fun updateDefaultMathProblems(problems: Int) {
        settingsManager.defaultMathProblems = problems
        _defaultMathProblems.value = problems
    }

    fun updateDefaultSteps(steps: Int) {
        settingsManager.defaultSteps = steps
        _defaultSteps.value = steps
    }

    fun updateDefaultShakes(shakes: Int) {
        settingsManager.defaultShakes = shakes
        _defaultShakes.value = shakes
    }
}
