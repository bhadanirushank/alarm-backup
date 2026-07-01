package com.example.mathalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathalarm.viewmodel.StopwatchViewModel

@Composable
fun StopwatchScreen(viewModel: StopwatchViewModel) {
    val timeMillis by viewModel.timeMillis.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val laps by viewModel.laps.collectAsState()

    val gradientBrush = Brush.linearGradient(
        colors = listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary)
    )

    val minutes = (timeMillis / 60000).toString().padStart(2, '0')
    val seconds = ((timeMillis % 60000) / 1000).toString().padStart(2, '0')
    val millis = ((timeMillis % 1000) / 10).toString().padStart(2, '0')

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Text("Stopwatch", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = com.example.mathalarm.ui.theme.PlayfulBg.copy(alpha = 0f)) // Invisible to keep spacing, we don't need header as tab bar exists
        }
        
        Spacer(modifier = Modifier.height(48.dp))

        // Main Timer Display
        Box(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .height(200.dp)
                .background(com.example.mathalarm.ui.theme.PlayfulCard, RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$minutes:$seconds.$millis",
                fontSize = 72.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = com.example.mathalarm.ui.theme.PlayfulMint
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Lap List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Lap", color = Color.Gray, fontSize = 14.sp)
                        Text("Lap Time", color = Color.Gray, fontSize = 14.sp)
                        Text("Total", color = Color.Gray, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                itemsIndexed(laps) { index, lapData ->
                    val totalTime = lapData.first
                    val lapDuration = lapData.second
                    
                    val lapMin = (lapDuration / 60000).toString().padStart(2, '0')
                    val lapSec = ((lapDuration % 60000) / 1000).toString().padStart(2, '0')
                    val lapMil = ((lapDuration % 1000) / 10).toString().padStart(2, '0')

                    val totalMin = (totalTime / 60000).toString().padStart(2, '0')
                    val totalSec = ((totalTime % 60000) / 1000).toString().padStart(2, '0')
                    val totalMil = ((totalTime % 1000) / 10).toString().padStart(2, '0')
                    
                    val textColor = if (index == 0) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else Color.Gray

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = (laps.size - index).toString().padStart(2, '0'),
                            fontSize = 18.sp,
                            color = textColor,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "+$lapMin:$lapSec.$lapMil",
                            fontSize = 18.sp,
                            color = textColor,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "$totalMin:$totalSec.$totalMil",
                            fontSize = 18.sp,
                            color = textColor,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Secondary Button (Lap/Reset)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                    .clickable {
                        if (isRunning) viewModel.lap()
                        else if (timeMillis > 0) viewModel.reset()
                    },
                contentAlignment = Alignment.Center
            ) {
                val icon = if (isRunning || timeMillis == 0L) Icons.Filled.Flag else Icons.Filled.Stop
                Icon(icon, contentDescription = "Lap/Reset", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            }

            Spacer(modifier = Modifier.width(48.dp))

            // Primary Button (Start/Pause)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(gradientBrush)
                    .clickable { viewModel.toggle() },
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
