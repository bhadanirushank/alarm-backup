package com.example.mathalarm.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathalarm.viewmodel.TimerViewModel

@Composable
fun TimerScreen(viewModel: TimerViewModel) {
    val timeLeft by viewModel.timeLeftMillis.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val totalTime by viewModel.totalTimeMillis.collectAsState()

    val isSetupPhase = !isRunning && timeLeft == 0L
    
    val gradientBrush = Brush.linearGradient(
        colors = listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Text("Timer", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (isSetupPhase) {
            val recentTimers by viewModel.recentTimers.collectAsState()
            TimerSetupScreen(
                recentTimers = recentTimers,
                gradientBrush = gradientBrush,
                onStart = { h, m, s ->
                    val millis = (h * 3600 + m * 60 + s) * 1000L
                    if (millis > 0) {
                        viewModel.setTime(millis, h, m, s)
                        viewModel.toggle()
                    }
                }
            )
        } else {
            TimerRunningScreen(
                timeLeft = timeLeft,
                totalTime = totalTime,
                isRunning = isRunning,
                gradientBrush = gradientBrush,
                onToggle = { viewModel.toggle() },
                onStop = { viewModel.reset() }
            )
        }
    }
}

@Composable
fun TimerRingingScreen(onDismiss: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background)
    ) {
        Text("Time's Up!", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(64.dp))
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary)))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Stop, contentDescription = "Dismiss Timer", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(48.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Dismiss", color = Color.Gray, fontSize = 20.sp)
    }
}

@Composable
fun TimerSetupScreen(
    recentTimers: List<com.example.mathalarm.data.RecentTimerEntity>,
    gradientBrush: Brush,
    onStart: (Int, Int, Int) -> Unit
) {
    var selectedHour by remember { mutableIntStateOf(0) }
    var selectedMinute by remember { mutableIntStateOf(0) }
    var selectedSecond by remember { mutableIntStateOf(1) }

    val hoursList = (0..23).map { it.toString().padStart(2, '0') }
    val minutesList = (0..59).map { it.toString().padStart(2, '0') }
    val secondsList = (0..59).map { it.toString().padStart(2, '0') }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                .padding(vertical = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WheelPicker(
                    items = hoursList,
                    initialIndex = selectedHour,
                    onItemSelected = { selectedHour = it },
                    modifier = Modifier.weight(1f)
                )
                Text(":", fontSize = 48.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(bottom = 8.dp))
                WheelPicker(
                    items = minutesList,
                    initialIndex = selectedMinute,
                    onItemSelected = { selectedMinute = it },
                    modifier = Modifier.weight(1f)
                )
                Text(":", fontSize = 48.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(bottom = 8.dp))
                WheelPicker(
                    items = secondsList,
                    initialIndex = selectedSecond,
                    onItemSelected = { selectedSecond = it },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Populate presets with recent timers, fallback to defaults if less than 6
        val defaultPresets = listOf(
            Triple(0, 0, 1), Triple(1, 1, 0), Triple(1, 15, 0),
            Triple(1, 34, 0), Triple(0, 18, 0), Triple(2, 10, 0)
        )
        
        val presets = (recentTimers.map { Triple(it.hours, it.minutes, it.seconds) } + defaultPresets)
            .distinct()
            .take(6)
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                presets.take(3).forEach { (h, m, s) ->
                    PresetButton(h, m, s) { 
                        selectedHour = h; selectedMinute = m; selectedSecond = s 
                    }
                }
            }
            if (presets.size > 3) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    presets.drop(3).forEach { (h, m, s) ->
                        PresetButton(h, m, s) { 
                            selectedHour = h; selectedMinute = m; selectedSecond = s 
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(gradientBrush)
                    .clickable { onStart(selectedHour, selectedMinute, selectedSecond) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Start", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(40.dp))
            }
        }
    }
}

@Composable
fun PresetButton(h: Int, m: Int, s: Int, onClick: () -> Unit) {
    val text = "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(32.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground),
        border = BorderStroke(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.surface),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun TimerRunningScreen(
    timeLeft: Long,
    totalTime: Long,
    isRunning: Boolean,
    gradientBrush: Brush,
    onToggle: () -> Unit,
    onStop: () -> Unit
) {
    val totalSeconds = timeLeft / 1000
    val h = (totalSeconds / 3600).toString().padStart(2, '0')
    val m = ((totalSeconds % 3600) / 60).toString().padStart(2, '0')
    val s = (totalSeconds % 60).toString().padStart(2, '0')

    val totalHoursSet = (totalTime / 1000) / 3600
    val totalMinsSet = ((totalTime / 1000) % 3600) / 60

    val progress = if (totalTime > 0) timeLeft.toFloat() / totalTime.toFloat() else 0f

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
        Spacer(modifier = Modifier.height(32.dp))
        
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(320.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 12.dp.toPx()
                drawArc(
                    color = Color(0xFF1A1A1A),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = gradientBrush,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$h:$m:$s",
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                val totalStr = buildString {
                    append("Total ")
                    if (totalHoursSet > 0) append("$totalHoursSet hour ")
                    append("$totalMinsSet minute")
                }
                Text(totalStr.trim(), fontSize = 16.sp, color = Color.Gray)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                        .clickable { /* Keep screen on action */ }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("☀ Keep screen on", color = Color.LightGray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Secondary Button (Stop/Reset)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onStop() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.width(48.dp))

            // Primary Button (Start/Pause)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(gradientBrush)
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                val icon = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow
                Icon(
                    icon, 
                    contentDescription = "Start/Pause", 
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, 
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}
