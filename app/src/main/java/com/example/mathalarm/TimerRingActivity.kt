package com.example.mathalarm

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import com.example.mathalarm.service.AlarmService
import com.example.mathalarm.ui.TimerRingingScreen
import com.example.mathalarm.ui.theme.MathAlarmTheme

class TimerRingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        if (!AlarmService.isRunning) {
            finish()
            return
        }

        val settingsManager = com.example.mathalarm.data.SettingsManager(this)

        setContent {
            MathAlarmTheme {
                BackHandler {
                    // Do nothing to prevent backing out without dismissing
                }
                
                TimerRingingScreen(onDismiss = {
                    AlarmService.isRunning = false
                    stopService(Intent(this, AlarmService::class.java))
                    finish()
                })
            }
        }
    }
}
