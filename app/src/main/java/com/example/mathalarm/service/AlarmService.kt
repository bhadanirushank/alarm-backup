package com.example.mathalarm.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.mathalarm.MathActivity
import com.example.mathalarm.data.AppDatabase
import com.example.mathalarm.data.RepeatMode
import com.example.mathalarm.util.AlarmSchedulerImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmService : Service() {
    companion object {
        var isRunning = false
        var currentMissions: String = ""
        var currentAlarmId: Int = -1
        var isTimerRing: Boolean = false
    }

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "ALARM_CHANNEL",
                "Alarm Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmId = intent?.getIntExtra("ALARM_ID", -1) ?: -1
        val missions = intent?.getStringExtra("MISSIONS") ?: ""
        val isTimer = intent?.getBooleanExtra("IS_TIMER", false) ?: false

        currentAlarmId = alarmId
        currentMissions = missions
        isTimerRing = isTimer

        // Create Full-Screen Intent
        val fullScreenIntent = if (isTimer) {
            Intent(this, com.example.mathalarm.TimerRingActivity::class.java).apply {
                this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
        } else {
            Intent(this, MathActivity::class.java).apply {
                this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("ALARM_ID", alarmId)
                putExtra("MISSIONS", missions)
            }
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            if (isTimer) 1001 else alarmId,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, "ALARM_CHANNEL")
            .setContentTitle("Alarm Ringing")
            .setContentText("Wake up!")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()

        notification.flags = notification.flags or Notification.FLAG_NO_CLEAR or Notification.FLAG_ONGOING_EVENT

        startForeground(1, notification)

        // Vibrate
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
        }

        val pattern = longArrayOf(0, 500, 500)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(android.os.VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, 0)
        }

        // Launch full-screen intent directly as well to be safe on some devices
        try {
            startActivity(fullScreenIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (isTimer) {
            playSound("Default", null)
            return START_STICKY
        }

        // Database and Rescheduling Logic
        if (alarmId != -1) {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            val wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MathAlarm::AlarmServiceWakeLock")
            wakeLock.acquire(10000L) // 10 seconds max

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(applicationContext)
                    val alarm = db.alarmDao().getAlarmById(alarmId)
                    if (alarm != null) {
                        launch(Dispatchers.Main) {
                            playSound(alarm.soundName, alarm.soundUri)
                        }
                        
                        if (alarm.repeatMode == RepeatMode.ONCE) {
                            if (alarm.deleteAfterGoesOff) {
                                db.alarmDao().deleteAlarm(alarm)
                            } else {
                                db.alarmDao().updateAlarm(alarm.copy(isEnabled = false))
                            }
                        } else {
                            // Reschedule next occurrence
                            AlarmSchedulerImpl(applicationContext).schedule(alarm)
                        }
                    } else {
                        launch(Dispatchers.Main) {
                            playSound("Default", null)
                        }
                    }
                } finally {
                    if (wakeLock.isHeld) {
                        wakeLock.release()
                    }
                }
            }
        } else {
            playSound("Default", null)
        }

        return START_STICKY
    }

    private fun playSound(soundName: String, soundUriStr: String?) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            
            val uri = if (soundUriStr != null) {
                android.net.Uri.parse(soundUriStr)
            } else {
                when (soundName) {
                    "Birds" -> android.net.Uri.parse("android.resource://$packageName/" + com.example.mathalarm.R.raw.birds)
                    "Slow Morning" -> android.net.Uri.parse("android.resource://$packageName/" + com.example.mathalarm.R.raw.slow_morning)
                    "Morning Joy" -> android.net.Uri.parse("android.resource://$packageName/" + com.example.mathalarm.R.raw.morning_joy)
                    "Sweet Alarm" -> android.net.Uri.parse("android.resource://$packageName/" + com.example.mathalarm.R.raw.sweet_alarm)
                    else -> {
                        var ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        if (ringtoneUri == null) {
                            ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                        }
                        if (ringtoneUri == null) {
                            ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        }
                        ringtoneUri
                    }
                }
            }

            if (uri != null) {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(applicationContext, uri)
                    val audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setAudioAttributes(audioAttributes)
                    isLooping = true
                    prepare()
                    start()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        mediaPlayer?.stop()
        mediaPlayer?.release()
        vibrator?.cancel()
    }
}
