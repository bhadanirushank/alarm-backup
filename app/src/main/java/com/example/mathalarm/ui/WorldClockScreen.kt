package com.example.mathalarm.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathalarm.data.WorldClockEntity
import com.example.mathalarm.viewmodel.WorldClockViewModel
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldClockScreen(viewModel: WorldClockViewModel) {
    var currentTime by remember { mutableStateOf(Calendar.getInstance()) }
    val savedClocks by viewModel.worldClocks.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val gradientBrush = Brush.linearGradient(
        colors = listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary)
    )

    LaunchedEffect(Unit) {
        while (true) {
            androidx.compose.runtime.withFrameMillis {
                currentTime = Calendar.getInstance()
            }
        }
    }

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        floatingActionButton = {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(gradientBrush)
                    .clickable { showAddDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Time Zone", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(32.dp))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                Text("World clock", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            }
            
            Spacer(modifier = Modifier.height(40.dp))

            // Top Hero Section
            Box(modifier = Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                AnalogClock(currentTime, gradientBrush)
            }

            Spacer(modifier = Modifier.height(24.dp))

            val h = if (currentTime.get(Calendar.HOUR) == 0) 12 else currentTime.get(Calendar.HOUR)
            val m = currentTime.get(Calendar.MINUTE).toString().padStart(2, '0')
            val amPm = if (currentTime.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
            
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$h:$m", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                Text(
                    text = " $amPm",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Text("Local Time", fontSize = 16.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(40.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(savedClocks, key = { it.id }) { clock ->
                    WorldClockItem(
                        worldClock = clock,
                        onDelete = { viewModel.deleteWorldClock(clock) }
                    )
                }
            }
        }

        if (showAddDialog) {
            TimeZoneSelectionDialog(
                onDismiss = { showAddDialog = false },
                onTimeZoneSelected = { timeZoneId ->
                    viewModel.addTimeZone(timeZoneId)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun WorldClockItem(worldClock: WorldClockEntity, onDelete: () -> Unit) {
    var currentTime by remember { mutableStateOf(Calendar.getInstance(TimeZone.getTimeZone(worldClock.timeZoneId))) }

    LaunchedEffect(worldClock.timeZoneId) {
        while (true) {
            currentTime = Calendar.getInstance(TimeZone.getTimeZone(worldClock.timeZoneId))
            delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Side
            Column(modifier = Modifier.weight(1f)) {
                val city = worldClock.timeZoneId.split("/").last().replace("_", " ")
                Text(city, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Calculate time difference
                val localTz = TimeZone.getDefault()
                val itemTz = TimeZone.getTimeZone(worldClock.timeZoneId)
                val diffMillis = itemTz.rawOffset - localTz.rawOffset
                val diffHours = diffMillis / (1000 * 60 * 60)
                val diffString = if (diffHours > 0) "+$diffHours HRS" else if (diffHours < 0) "$diffHours HRS" else "Same time"
                
                Text(diffString, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            }
            
            // Right Side
            Row(verticalAlignment = Alignment.CenterVertically) {
                val h = if (currentTime.get(Calendar.HOUR) == 0) 12 else currentTime.get(Calendar.HOUR)
                val m = currentTime.get(Calendar.MINUTE).toString().padStart(2, '0')
                val amPm = if (currentTime.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
                
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("$h:$m", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                    Text(
                        text = " $amPm",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFF555555))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeZoneSelectionDialog(onDismiss: () -> Unit, onTimeZoneSelected: (String) -> Unit) {
    val allZones = remember { TimeZone.getAvailableIDs().toList().sorted() }
    var searchQuery by remember { mutableStateOf("") }
    
    val filteredZones = remember(searchQuery) {
        if (searchQuery.isEmpty()) allZones else allZones.filter { it.contains(searchQuery, ignoreCase = true) }
    }
    
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val gradientBrush = Brush.linearGradient(
        colors = listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Column(
            modifier = Modifier.fillMaxHeight().fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search city or timezone", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                    focusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                ),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Result List Items
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredZones) { zone ->
                    val city = zone.split("/").last().replace("_", " ")
                    val localTz = TimeZone.getDefault()
                    val itemTz = TimeZone.getTimeZone(zone)
                    val diffMillis = itemTz.rawOffset - localTz.rawOffset
                    val diffHours = diffMillis / (1000 * 60 * 60)
                    val diffString = if (diffHours > 0) "+$diffHours HRS" else if (diffHours < 0) "$diffHours HRS" else "Same time"
                    
                    val currentTime = Calendar.getInstance(itemTz)
                    val h = if (currentTime.get(Calendar.HOUR) == 0) 12 else currentTime.get(Calendar.HOUR)
                    val m = currentTime.get(Calendar.MINUTE).toString().padStart(2, '0')
                    val amPm = if (currentTime.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(32.dp))
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                            .clickable { onTimeZoneSelected(zone) }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(city, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(diffString, color = Color.Gray, fontSize = 12.sp)
                            }
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("$h:$m", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Text(" $amPm", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 3.dp))
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Cancel Action
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .clickable { onDismiss() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Cancel",
                    style = androidx.compose.ui.text.TextStyle(
                        brush = gradientBrush,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun AnalogClock(time: Calendar, gradientBrush: Brush) {
    val onBgColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
    val androidOnBgColor = android.graphics.Color.parseColor(
        if (onBgColor == androidx.compose.material3.MaterialTheme.colorScheme.onBackground) "#FFFFFF" else "#000000"
    )

    Canvas(modifier = Modifier.size(240.dp)) {
        val radius = size.minDimension / 2
        val center = Offset(size.width / 2, size.height / 2)

        // Draw outer circle
        drawCircle(
            color = onBgColor,
            radius = radius,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
        )

        // Draw tick marks
        for (i in 0..59) {
            val angle = Math.toRadians(i * 6.0 - 90.0)
            val isHourMark = i % 5 == 0
            val tickLength = if (isHourMark) 15f else 8f
            val tickWidth = if (isHourMark) 6f else 2f
            val tickColor = if (isHourMark) onBgColor else Color.Gray

            val startX = center.x + radius * kotlin.math.cos(angle).toFloat()
            val startY = center.y + radius * kotlin.math.sin(angle).toFloat()
            val endX = center.x + (radius - tickLength) * kotlin.math.cos(angle).toFloat()
            val endY = center.y + (radius - tickLength) * kotlin.math.sin(angle).toFloat()

            drawLine(
                color = tickColor,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = tickWidth,
                cap = StrokeCap.Round
            )
        }

        // Draw numbers 1..12
        val paint = android.graphics.Paint().apply {
            color = androidOnBgColor
            textSize = 44f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }

        for (i in 1..12) {
            val angle = Math.toRadians((i * 30.0) - 90.0)
            val numRadius = radius - 45f
            val x = center.x + numRadius * kotlin.math.cos(angle).toFloat()
            val y = center.y + numRadius * kotlin.math.sin(angle).toFloat() - ((paint.descent() + paint.ascent()) / 2)
            drawContext.canvas.nativeCanvas.drawText(i.toString(), x, y, paint)
        }

        val hour = time.get(Calendar.HOUR)
        val minute = time.get(Calendar.MINUTE)
        val second = time.get(Calendar.SECOND)
        val millisecond = time.get(Calendar.MILLISECOND)

        val secAngle = Math.toRadians(((second + millisecond / 1000.0) * 6.0) - 90.0)
        val minAngle = Math.toRadians(((minute + second / 60.0) * 6.0) - 90.0)
        val hrAngle = Math.toRadians(((hour + minute / 60.0) * 30.0) - 90.0)

        val hrLength = radius * 0.45f
        val minLength = radius * 0.65f
        val secLength = radius * 0.85f

        // Draw Hour Hand
        drawLine(
            color = onBgColor,
            start = center,
            end = Offset(
                center.x + hrLength * kotlin.math.cos(hrAngle).toFloat(),
                center.y + hrLength * kotlin.math.sin(hrAngle).toFloat()
            ),
            strokeWidth = 14f,
            cap = StrokeCap.Round
        )

        // Draw Minute Hand
        drawLine(
            color = onBgColor,
            start = center,
            end = Offset(
                center.x + minLength * kotlin.math.cos(minAngle).toFloat(),
                center.y + minLength * kotlin.math.sin(minAngle).toFloat()
            ),
            strokeWidth = 10f,
            cap = StrokeCap.Round
        )

        // Draw Second Hand
        drawLine(
            color = Color(0xFFFF3B5C),
            start = center,
            end = Offset(
                center.x + secLength * kotlin.math.cos(secAngle).toFloat(),
                center.y + secLength * kotlin.math.sin(secAngle).toFloat()
            ),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )

        // Center dot
        drawCircle(
            color = onBgColor,
            radius = 12f,
            center = center
        )
        // Inner red dot
        drawCircle(
            color = Color(0xFFFF3B5C),
            radius = 6f,
            center = center
        )
    }
}
