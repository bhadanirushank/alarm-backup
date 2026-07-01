package com.example.mathalarm.ui

import android.Manifest
import android.content.Context
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.mathalarm.R
import com.example.mathalarm.data.MissionConfig
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.sin

@Composable
fun BlowChallengeGame(missionConfig: MissionConfig, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember { 
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) 
    }

    if (!hasPermission) {
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            hasPermission = isGranted
        }
        LaunchedEffect(Unit) {
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Microphone permission required for Lung Capacity mission", color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) }) {
                Text("Grant Permission")
            }
        }
        return
    }

    var progress by remember { mutableFloatStateOf(0f) }
    var isSuccess by remember { mutableStateOf(false) }
    
    // Difficulty logic: higher difficulty requires blowing longer/louder
    val maxProgress = 100f
    val decayRate = when (missionConfig.difficulty) {
        0 -> 0.2f
        1 -> 0.4f
        2 -> 0.6f
        3 -> 0.8f
        4 -> 1.0f
        else -> 1.2f
    }
    
    val fillMultiplier = when (missionConfig.difficulty) {
        0 -> 3.0f
        1 -> 2.5f
        2 -> 2.0f
        3 -> 1.5f
        4 -> 1.2f
        else -> 1.0f
    }

    LaunchedEffect(isSuccess) {
        if (isSuccess) return@LaunchedEffect
        
        var recorder: MediaRecorder? = null
        val audioFile = File(context.cacheDir, "temp_blow_audio.3gp")
        
        try {
            recorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(audioFile.absolutePath)
                prepare()
                start()
            }

            while (!isSuccess) {
                delay(50) // Poll every 50ms
                val amplitude = recorder.maxAmplitude
                
                // Max amplitude is 32767. 
                // We define a base threshold to ignore background noise.
                val threshold = 3000
                if (amplitude > threshold) {
                    val normalized = (amplitude - threshold) / (32767f - threshold)
                    progress = (progress + normalized * fillMultiplier).coerceAtMost(maxProgress)
                } else {
                    progress = (progress - decayRate).coerceAtLeast(0f)
                }
                
                if (progress >= maxProgress) {
                    isSuccess = true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback in case of permission or hardware error
            delay(2000)
            isSuccess = true
        } finally {
            try {
                recorder?.stop()
                recorder?.release()
                audioFile.delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            delay(1500) // Show success state briefly
            onDismiss()
        }
    }

    // UI rendering
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "Balloon Progress")
    val popScale by animateFloatAsState(
        targetValue = if (isSuccess) 1.5f else 1f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "Pop Scale"
    )
    val popAlpha by animateFloatAsState(
        targetValue = if (isSuccess) 0f else 1f,
        animationSpec = tween(300, delayMillis = 100),
        label = "Pop Alpha"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isSuccess) {
            Text(
                "Great Job!", 
                fontSize = 32.sp, 
                fontWeight = FontWeight.Bold, 
                color = Color(0xFF00E676)
            )
            Spacer(modifier = Modifier.height(24.dp))
        } else {
            Text(
                "Blow continuously!", 
                fontSize = 28.sp, 
                fontWeight = FontWeight.Bold, 
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Keep blowing into the microphone to inflate the balloon.", 
                fontSize = 16.sp, 
                color = Color.LightGray
            )
            Spacer(modifier = Modifier.height(48.dp))
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(300.dp)
        ) {
            if (!isSuccess) {
                // Background target outline
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.DarkGray,
                        radius = size.minDimension / 2,
                        style = Stroke(width = 4.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                    )
                }
            }

            // The balloon
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerRadius = (size.minDimension / 2) * (animatedProgress / maxProgress).coerceAtLeast(0.1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF5252), Color(0xFFD50000)),
                        radius = centerRadius * popScale
                    ),
                    radius = centerRadius * popScale,
                    alpha = popAlpha
                )
            }

            if (isSuccess) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Success",
                    tint = Color(0xFF00E676),
                    modifier = Modifier.size(80.dp)
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.mic),
                    contentDescription = "Mic",
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}
