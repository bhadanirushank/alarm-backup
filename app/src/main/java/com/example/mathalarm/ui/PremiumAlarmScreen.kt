package com.example.mathalarm.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Premium Colors
val PremiumBackground = Color(0xFF141416)
val PremiumCard = Color(0xFF232428)
val PremiumCardBorder = Color(0x0DFFFFFF) // 5% white
val PremiumTextPrimary = Color(0xFFFFFFFF)
val PremiumTextSecondary = Color(0xFFA7A7A7)
val PremiumOrangeGlow = Color(0xFFFF9D73)
val PremiumGreenGlow = Color(0xFF71FFC4)
val PremiumGreenGlowEnd = Color(0xFFA3FFE0)
val PremiumDisabled = Color(0xFF6B6B6B)
val PremiumDockGlass = Color(0x3371FFC4) // Translucent green

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumAlarmScreen() {
    Scaffold(
        containerColor = PremiumBackground,
        contentColor = PremiumTextPrimary,
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                TopSection()
                AlarmCardsList()
            }
            
            BottomGlassDock(modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
fun TopSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 24.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                tint = PremiumTextPrimary,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { }
            )
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(
                text = "07",
                fontSize = 72.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumTextPrimary,
                modifier = Modifier.glowingText(PremiumOrangeGlow)
            )
            Text(
                text = ":",
                fontSize = 72.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumTextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Text(
                text = "30",
                fontSize = 72.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PremiumTextPrimary,
                modifier = Modifier.glowingText(PremiumGreenGlow)
            )
            Text(
                text = "AM",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumTextPrimary,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
            )
        }

        Text(
            text = "Tuesday, Oct 26",
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            color = PremiumTextSecondary,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun AlarmCardsList() {
    val alarms = listOf(
        AlarmItemData("07:45 AM", "Wake Up • Daily", true, PremiumOrangeGlow),
        AlarmItemData("08:15 AM", "Gym Session • Mon, Wed, Fri", true, PremiumGreenGlow),
        AlarmItemData("09:00 AM", "Meeting • Weekdays", false, PremiumDisabled)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 32.dp),
        contentPadding = PaddingValues(bottom = 140.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = "Alarms",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = PremiumTextPrimary,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(bottom = 12.dp)
            )
        }
        items(alarms) { alarm ->
            AlarmCard(alarm)
        }
    }
}

@Composable
fun AlarmCard(alarm: AlarmItemData) {
    var isEnabled by remember { mutableStateOf(alarm.isEnabled) }
    
    val elevation by animateDpAsState(
        targetValue = if (isEnabled) 16.dp else 4.dp,
        animationSpec = tween(300)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .height(130.dp)
            .customShadow(
                color = if (isEnabled) alarm.glowColor.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.3f),
                borderRadius = 36.dp,
                blurRadius = elevation
            )
            .clip(RoundedCornerShape(36.dp))
            .background(PremiumCard)
            .border(1.dp, PremiumCardBorder, RoundedCornerShape(36.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { isEnabled = !isEnabled }
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.Bottom) {
                    val timeParts = alarm.time.split(" ")
                    Text(
                        text = timeParts[0],
                        fontSize = 58.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PremiumTextPrimary,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = timeParts.getOrNull(1) ?: "",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumTextPrimary,
                        modifier = Modifier.padding(start = 6.dp, bottom = 12.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = PremiumTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = alarm.subtitle,
                        fontSize = 18.sp,
                        color = PremiumTextSecondary,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            
            PremiumToggle(
                checked = isEnabled,
                onCheckedChange = { isEnabled = it },
                activeColor = alarm.glowColor
            )
        }
    }
}

@Composable
fun PremiumToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    activeColor: Color
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (checked) activeColor else PremiumCard,
        animationSpec = tween(400)
    )
    
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 40.dp else 4.dp,
        animationSpec = tween(400)
    )

    Box(
        modifier = Modifier
            .width(92.dp)
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(backgroundColor)
            .border(
                1.dp, 
                if (checked) Color.Transparent else PremiumDisabled, 
                RoundedCornerShape(26.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .then(
                if (checked) Modifier.customShadow(activeColor, 26.dp, 16.dp)
                else Modifier
            )
    ) {
        Box(
            modifier = Modifier
                .padding(4.dp)
                .size(44.dp)
                .offset(x = thumbOffset)
                .clip(CircleShape)
                .background(PremiumBackground)
        )
    }
}

@Composable
fun BottomGlassDock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Glass Dock
        Row(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(84.dp)
                .clip(RoundedCornerShape(40.dp))
                .background(PremiumDockGlass)
                .blur(20.dp) // Glassmorphism blur
                .border(1.dp, PremiumCardBorder, RoundedCornerShape(40.dp))
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockItem(Icons.Rounded.Alarm, "Alarm", PremiumGreenGlow, true)
            DockItem(Icons.Rounded.Timer, "Timer", PremiumTextSecondary, false)
            Spacer(modifier = Modifier.width(80.dp)) // Space for FAB
            DockItem(Icons.Rounded.AccessTime, "Stopwatch", PremiumTextSecondary, false)
            DockItem(Icons.Rounded.Settings, "Settings", PremiumTextSecondary, false)
        }

        // Floating + Button
        Box(
            modifier = Modifier
                .padding(bottom = 26.dp) // Align slightly above the dock center
                .size(80.dp)
                .customShadow(PremiumGreenGlow, 40.dp, 24.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(PremiumGreenGlow, PremiumGreenGlowEnd)
                    )
                )
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Alarm",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
fun DockItem(icon: ImageVector, label: String, tint: Color, isSelected: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.width(64.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(28.dp).then(
                if (isSelected) Modifier.glowingText(tint, 12.dp) else Modifier
            )
        )
        Text(
            text = label,
            color = tint,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

// Utility class for alarms
data class AlarmItemData(
    val time: String,
    val subtitle: String,
    val isEnabled: Boolean,
    val glowColor: Color
)

// Custom Modifier for Text Glows
fun Modifier.glowingText(color: Color, blurRadius: Dp = 16.dp): Modifier = this.drawBehind {
    drawIntoCanvas {
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()
        frameworkPaint.color = color.toArgb()
        frameworkPaint.setShadowLayer(
            blurRadius.toPx(),
            0f,
            0f,
            color.copy(alpha = 0.5f).toArgb()
        )
        it.drawRoundRect(
            0f, 0f, size.width, size.height, 0f, 0f, paint
        )
    }
}

// Custom Modifier for Soft Ambient Shadows
fun Modifier.customShadow(
    color: Color,
    borderRadius: Dp,
    blurRadius: Dp,
    offsetY: Dp = 4.dp,
    offsetX: Dp = 0.dp
) = this.drawBehind {
    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()
        frameworkPaint.color = Color.Transparent.toArgb()
        frameworkPaint.setShadowLayer(
            blurRadius.toPx(),
            offsetX.toPx(),
            offsetY.toPx(),
            color.toArgb()
        )
        
        canvas.drawRoundRect(
            left = 0f,
            top = 0f,
            right = size.width,
            bottom = size.height,
            radiusX = borderRadius.toPx(),
            radiusY = borderRadius.toPx(),
            paint = paint
        )
    }
}
