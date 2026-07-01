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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.mathalarm.data.ChallengeType
import com.example.mathalarm.data.MissionConfig
import com.example.mathalarm.ui.PhotoChallengeGame
import com.example.mathalarm.ui.QRChallengeGame
import com.example.mathalarm.ui.ShakeChallengeGame
import com.example.mathalarm.ui.ItemHuntChallengeGame
import com.example.mathalarm.data.Converters
import com.example.mathalarm.service.AlarmService
import com.example.mathalarm.ui.theme.MathAlarmTheme
import com.example.mathalarm.util.MathProblemGenerator
import androidx.core.view.WindowCompat
import java.util.Calendar

class MathActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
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

        val missionsStr = intent.getStringExtra("MISSIONS") ?: ""
        val missionsList = Converters().toMissionList(missionsStr)
        val flattenedMissions = missionsList.flatMap { config -> 
            if (config.type in listOf(ChallengeType.STEP, ChallengeType.SHAKE, ChallengeType.ITEM_HUNT, ChallengeType.QR, ChallengeType.PHOTO)) {
                listOf(config)
            } else {
                List(config.repeatCount) { config }
            }
        }
        val isPreview = intent.getBooleanExtra("IS_PREVIEW", false)

        if (!isPreview && !AlarmService.isRunning) {
            finish()
            return
        }

        val settingsManager = com.example.mathalarm.data.SettingsManager(this)

        setContent {
            MathAlarmTheme {
                var remainingChallenges by remember { mutableStateOf(flattenedMissions) }
                
                if (remainingChallenges.isNotEmpty()) {
                    androidx.compose.runtime.key(remainingChallenges.size) {
                        ChallengeScreen(
                            missionConfig = remainingChallenges.first(),
                            isPreview = isPreview,
                            onDismiss = {
                                remainingChallenges = remainingChallenges.drop(1)
                                if (remainingChallenges.isEmpty()) {
                                    AlarmService.isRunning = false
                                    stopService(Intent(this@MathActivity, AlarmService::class.java))
                                    finish()
                                }
                            },
                            onExitPreview = {
                                finish()
                            }
                        )
                    }
                } else {
                    AlarmService.isRunning = false
                    stopService(Intent(this@MathActivity, AlarmService::class.java))
                    finish()
                }
            }
        }
    }
}

@Composable
fun ChallengeScreen(missionConfig: MissionConfig, isPreview: Boolean = false, onDismiss: () -> Unit, onExitPreview: () -> Unit = {}) {
    BackHandler(enabled = !isPreview) {
        // Do nothing to prevent backing out during the actual alarm
    }

    val currentTime = remember {
        val cal = Calendar.getInstance()
        val h = if (cal.get(Calendar.HOUR) == 0) 12 else if (cal.get(Calendar.HOUR) > 12) cal.get(Calendar.HOUR) - 12 else cal.get(Calendar.HOUR)
        val m = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
        "$h:$m"
    }

    var mathProblem by remember { mutableStateOf(Pair("", "")) }
    var textProblem by remember { mutableStateOf("") }
    
    LaunchedEffect(missionConfig) {
        if (missionConfig.type == ChallengeType.MATH) {
            mathProblem = MathProblemGenerator.generateMathProblem(missionConfig.difficulty)
        } else if (missionConfig.type == ChallengeType.TEXT) {
            textProblem = MathProblemGenerator.generateTextProblem(missionConfig.difficulty)
        }
    }

    var userInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val isImeVisible = WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
    Box(modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background).systemBarsPadding()) {
        val isCameraGame = missionConfig.type in listOf(ChallengeType.ITEM_HUNT, ChallengeType.QR, ChallengeType.PHOTO)

        if (isCameraGame) {
            if (missionConfig.type == ChallengeType.ITEM_HUNT) {
                ItemHuntChallengeGame(missionConfig, onDismiss)
            } else if (missionConfig.type == ChallengeType.QR) {
                QRChallengeGame(missionConfig, onDismiss)
            } else if (missionConfig.type == ChallengeType.PHOTO) {
                PhotoChallengeGame(missionConfig, onDismiss)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .padding(top = 24.dp, bottom = if (isImeVisible) 0.dp else if (isPreview) 84.dp else 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(currentTime, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(horizontal = 24.dp))
                Spacer(modifier = Modifier.height(if (isImeVisible) 16.dp else 64.dp))

                if (missionConfig.type == ChallengeType.NONE) {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(60.dp).background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF6200EA), Color(0xFF2962FF))),
                    shape = RoundedCornerShape(16.dp)
                ),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues()
            ) {
                Text("Complete", fontSize = 24.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
            }
        } else if (missionConfig.type == ChallengeType.MATH) {
            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                MathChallengeGame(missionConfig, mathProblem, onDismiss)
            }
        } else if (missionConfig.type == ChallengeType.MEMORY) {
            MemoryChallengeGame(missionConfig, onDismiss)
        } else if (missionConfig.type == ChallengeType.SYMBOL) {
            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                SymbolChallengeGame(missionConfig, onDismiss)
            }
        } else if (missionConfig.type == ChallengeType.STEP) {
            StepChallengeGame(missionConfig, onDismiss)
        } else if (missionConfig.type == ChallengeType.BLOW) {
            com.example.mathalarm.ui.BlowChallengeGame(missionConfig, onDismiss)
        } else if (missionConfig.type == ChallengeType.BLOW2) {
            com.example.mathalarm.ui.BalloonGameScreen(missionConfig, onDismiss)
        } else if (missionConfig.type == ChallengeType.SHAKE) {
            ShakeChallengeGame(missionConfig, onDismiss)
        } else if (missionConfig.type == ChallengeType.TEXT) {
            val target = textProblem
            val typed = userInput
            
            val onBgColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
            Column(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp)) {
                BasicTextField(
                    value = userInput,
                    onValueChange = { userInput = it },
                    textStyle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    visualTransformation = { text ->
                        val annotatedString = buildAnnotatedString {
                            val maxLen = maxOf(target.length, text.text.length)
                            for (i in 0 until maxLen) {
                                if (i < text.text.length) {
                                    if (i < target.length && text.text[i] == target[i]) {
                                        withStyle(SpanStyle(color = onBgColor, background = Color(0xFF4CAF50))) { // Green
                                            append(text.text[i])
                                        }
                                    } else {
                                        withStyle(SpanStyle(color = onBgColor, background = Color(0xFFE53935))) { // Red
                                            append(text.text[i])
                                        }
                                    }
                                } else {
                                    withStyle(SpanStyle(color = Color.Gray, background = Color.Transparent)) {
                                        append(target[i])
                                    }
                                }
                            }
                        }
                        val offsetMapping = object : OffsetMapping {
                            override fun originalToTransformed(offset: Int): Int = offset
                            override fun transformedToOriginal(offset: Int): Int = minOf(offset, userInput.length)
                        }
                        TransformedText(annotatedString, offsetMapping)
                    },
                    cursorBrush = SolidColor(Color(0xFF4285F4)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(if (isImeVisible) 16.dp else 64.dp))
            
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFF4285F4))) {
                        append(typed.length.toString())
                    }
                    withStyle(SpanStyle(color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)) {
                        append(" / ${target.length}")
                    }
                },
                fontSize = 18.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val isComplete = typed == target
            
            Button(
                onClick = {
                    if (isComplete) {
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(
                        brush = if (isComplete) androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF6200EA), Color(0xFF2962FF))) else SolidColor(Color(0xFF333333))
                    ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = if (isComplete) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else Color.Gray
                ),
                shape = androidx.compose.ui.graphics.RectangleShape,
                contentPadding = PaddingValues(),
                enabled = isComplete
            ) {
                Text("Complete", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    } // Close Column
    } // Close else

    if (isPreview) {
        IconButton(
            onClick = onExitPreview,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "Exit preview", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(32.dp))
        }
    }
}
}


@Composable
fun MemoryChallengeGame(missionConfig: MissionConfig, onDismiss: () -> Unit) {
    val gridCols = when (missionConfig.difficulty) {
        0 -> 5 // Very Easy
        1 -> 5 // Easy
        2 -> 6 // Normal
        3 -> 6 // Hard
        4 -> 7 // Very Hard
        else -> 7 // Extreme
    }
    val gridRows = when (missionConfig.difficulty) {
        0 -> 5
        1 -> 6
        2 -> 6
        3 -> 7
        4 -> 7
        else -> 8
    }
    val tilesToRemember = 5 + (missionConfig.difficulty * 2)
    val totalTiles = gridCols * gridRows
    
    val tileSize = when (gridCols) {
        5 -> 56.dp
        6 -> 48.dp
        else -> 40.dp
    }
    
    var targetTiles by remember { mutableStateOf(emptySet<Int>()) }
    var selectedTiles by remember { mutableStateOf(emptySet<Int>()) }
    var gameState by remember { mutableStateOf(0) } // 0=PREVIEW, 1=PLAY, 2=SUCCESS
    var restartKey by remember { mutableStateOf(0) }
    
    LaunchedEffect(restartKey) {
        if (targetTiles.isEmpty()) {
            val randomTiles = mutableSetOf<Int>()
            while (randomTiles.size < tilesToRemember) {
                randomTiles.add(kotlin.random.Random.nextInt(totalTiles))
            }
            targetTiles = randomTiles
        }
        gameState = 0
        kotlinx.coroutines.delay(2500L + (missionConfig.difficulty * 500L).toLong())
        gameState = 1
    }
    
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.primary))
            Spacer(modifier = Modifier.width(12.dp))
            val titleText = when (gameState) {
                0 -> "Remember the color tiles"
                1 -> if (selectedTiles.isEmpty()) "Find the color tiles" else "${tilesToRemember - selectedTiles.size} left"
                else -> "All clear!"
            }
            Text(titleText, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Column {
            for (row in 0 until gridRows) {
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until gridCols) {
                        val index = row * gridCols + col
                        val isTarget = targetTiles.contains(index)
                        val isSelected = selectedTiles.contains(index)
                        
                        val colorModifier = if ((gameState == 0 && isTarget) || (gameState == 1 && isSelected) || (gameState == 2 && isTarget)) {
                            Modifier.background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF6200EA), Color(0xFF2962FF))))
                        } else {
                            Modifier.background(Color(0xFF333333))
                        }
                        
                        val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val scale by androidx.compose.animation.core.animateFloatAsState(
                            targetValue = if (isPressed) 0.85f else 1f,
                            animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy)
                        )
                        
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(tileSize)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(CircleShape)
                                .then(colorModifier)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) {
                                    if (gameState == 1) {
                                        if (isTarget) {
                                            selectedTiles = selectedTiles + index
                                            if (selectedTiles.size == targetTiles.size) {
                                                gameState = 2
                                            }
                                        } else {
                                            selectedTiles = emptySet()
                                            restartKey++
                                        }
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
    
    if (gameState == 2) {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(1000L)
            onDismiss()
        }
    }
}

@Composable
fun SymbolChallengeGame(missionConfig: com.example.mathalarm.data.MissionConfig, onDismiss: () -> Unit) {
    var symbolProblem by remember { mutableStateOf(Pair("", "")) }
    var showError by remember { mutableStateOf(false) }
    var userInputs by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        symbolProblem = com.example.mathalarm.util.MathProblemGenerator.generateSymbolProblem(missionConfig.difficulty)
    }

    val displayText = remember(symbolProblem, userInputs) {
        var text = symbolProblem.first
        for (char in userInputs) {
            text = text.replaceFirst("_", char.toString())
        }
        text
    }

    Column(
        modifier = Modifier.fillMaxWidth().background(androidx.compose.material3.MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            displayText, 
            fontSize = 40.sp, 
            lineHeight = 56.sp,
            fontWeight = FontWeight.Bold, 
            color = if (showError) Color(0xFFE53935) else androidx.compose.material3.MaterialTheme.colorScheme.onBackground, 
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, 
            style = androidx.compose.ui.text.TextStyle(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = if (showError) Color(0xFFE53935) else androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    blurRadius = 24f
                )
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(48.dp))

        val signKeys = listOf("+", "-", "×", "÷")
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth(0.9f)) {
            // First Row: +, -, ×, ÷
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (keyText in signKeys) {
                    val keyColor = com.example.mathalarm.ui.theme.PlayfulMint
                    val shadowColor = Color(0xFF7CB8A0)
                    val textColor = com.example.mathalarm.ui.theme.PlayfulBg

                    Box(modifier = Modifier.weight(1f)) {
                        val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        
                        val paddingBottom by androidx.compose.animation.core.animateDpAsState(if (isPressed) 2.dp else 8.dp)
                        val paddingTop by androidx.compose.animation.core.animateDpAsState(if (isPressed) 6.dp else 0.dp)
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clickable(interactionSource = interactionSource, indication = null) {
                                    if (showError) return@clickable
                                    if (userInputs.length < symbolProblem.second.length) {
                                        userInputs += keyText
                                    } else if (userInputs.isNotEmpty()) {
                                        userInputs = userInputs.dropLast(1) + keyText
                                    }
                                }
                        ) {
                            // Shadow base
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 8.dp)
                                    .background(shadowColor, RoundedCornerShape(16.dp))
                            )
                            // Top cap
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = paddingTop, bottom = paddingBottom)
                                    .background(keyColor, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(keyText, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                            }
                        }
                    }
                }
            }
            // Second Row: DEL, OK
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                val actionKeys = listOf("DEL", "OK")
                for (keyText in actionKeys) {
                    val keyColor = if (keyText == "DEL") com.example.mathalarm.ui.theme.PlayfulOrange else com.example.mathalarm.ui.theme.PlayfulMint
                    val shadowColor = if (keyText == "DEL") Color(0xFFC97A63) else Color(0xFF7CB8A0)
                    val textColor = com.example.mathalarm.ui.theme.PlayfulBg

                    Box(modifier = Modifier.weight(if (keyText == "OK") 2f else 1f)) {
                        val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        
                        val paddingBottom by androidx.compose.animation.core.animateDpAsState(if (isPressed) 2.dp else 8.dp)
                        val paddingTop by androidx.compose.animation.core.animateDpAsState(if (isPressed) 6.dp else 0.dp)
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clickable(interactionSource = interactionSource, indication = null) {
                                    if (showError) return@clickable
                                    if (keyText == "DEL") {
                                        if (userInputs.isNotEmpty()) {
                                            userInputs = userInputs.dropLast(1)
                                        }
                                    } else if (keyText == "OK") {
                                        if (userInputs.length == symbolProblem.second.length) {
                                            if (userInputs == symbolProblem.second) {
                                                onDismiss()
                                            } else {
                                                showError = true
                                            }
                                        }
                                    }
                                }
                        ) {
                            // Shadow base
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 8.dp)
                                    .background(shadowColor, RoundedCornerShape(16.dp))
                            )
                            // Top cap
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = paddingTop, bottom = paddingBottom)
                                    .background(keyColor, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (keyText == "DEL") {
                                    Icon(Icons.Filled.Backspace, contentDescription = "Delete", tint = textColor, modifier = Modifier.size(32.dp))
                                } else {
                                    Icon(Icons.Filled.Check, contentDescription = "Submit", tint = textColor, modifier = Modifier.size(40.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showError) {
            LaunchedEffect(showError) {
                kotlinx.coroutines.delay(500)
                symbolProblem = com.example.mathalarm.util.MathProblemGenerator.generateSymbolProblem(missionConfig.difficulty)
                userInputs = ""
                showError = false
            }
        }
    }
}

@Composable
fun MathChallengeGame(missionConfig: MissionConfig, mathProblem: Pair<String, String>, onDismiss: () -> Unit) {
    var userInput by remember { mutableStateOf("") }
    var answerState by remember { mutableStateOf(0) } // 0 = typing, 1 = success, 2 = error

    LaunchedEffect(answerState) {
        if (answerState == 1) {
            kotlinx.coroutines.delay(1000)
            onDismiss()
        } else if (answerState == 2) {
            kotlinx.coroutines.delay(1000)
            answerState = 0
            userInput = ""
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val diffName = when(missionConfig.difficulty) { 0->"Very easy"; 1->"Easy"; 2->"Normal"; 3->"Hard"; 4->"Very hard"; else->"Extreme" }
            Text("Level\n$diffName", color = Color.Gray, fontSize = 14.sp)
            Text("MATH PUZZLE!", color = com.example.mathalarm.ui.theme.PlayfulMint, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("1/${missionConfig.repeatCount}", color = Color.Gray, fontSize = 14.sp)
        }
        
        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = mathProblem.first,
            fontSize = 48.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            lineHeight = 60.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.White,
                    blurRadius = 16f
                )
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Input Box
        val boxColor = when (answerState) {
            0 -> com.example.mathalarm.ui.theme.PlayfulCard
            1 -> com.example.mathalarm.ui.theme.PlayfulMint
            else -> Color(0xFFE53935)
        }
        val textColor = if (answerState == 1) Color.Black else Color.White

        Box(
            modifier = Modifier
                .width(200.dp)
                .height(80.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(boxColor)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (answerState == 1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF1B5E20), modifier = Modifier.size(32.dp))
                    Text(userInput, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                }
            } else if (answerState == 2) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text(userInput, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF8A80)) // Light red
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(userInput, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                    var cursorVisible by remember { mutableStateOf(true) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            kotlinx.coroutines.delay(500)
                            cursorVisible = !cursorVisible
                        }
                    }
                    if (cursorVisible) {
                        Box(modifier = Modifier.width(3.dp).height(40.dp).background(androidx.compose.material3.MaterialTheme.colorScheme.onBackground))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Keypad
        val keys = listOf(
            listOf("1", "2", "3", "C"),
            listOf("4", "5", "6", "DEL"),
            listOf("7", "8", "9", "-"),
            listOf("0", "00", ".", "OK")
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(0.9f)) {
            for (row in keys) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (keyText in row) {
                        val keyColor = when (keyText) {
                            "C", "-" -> com.example.mathalarm.ui.theme.PlayfulOrange
                            "OK" -> com.example.mathalarm.ui.theme.PlayfulMint
                            else -> com.example.mathalarm.ui.theme.PlayfulInactive
                        }
                        val shadowColor = when (keyText) {
                            "C", "-" -> Color(0xFFC97A63)
                            "OK" -> Color(0xFF7CB8A0)
                            else -> com.example.mathalarm.ui.theme.PlayfulShadowOuter
                        }
                        val textColor = if (keyText == "C" || keyText == "-" || keyText == "OK") com.example.mathalarm.ui.theme.PlayfulBg else Color.White

                        Box(modifier = Modifier.weight(1f)) {
                            val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()
                            
                            val paddingBottom by androidx.compose.animation.core.animateDpAsState(if (isPressed) 2.dp else 8.dp)
                            val paddingTop by androidx.compose.animation.core.animateDpAsState(if (isPressed) 6.dp else 0.dp)
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .clickable(interactionSource = interactionSource, indication = null) {
                                        if (answerState == 1) return@clickable
                                        if (answerState == 2) {
                                            answerState = 0
                                            userInput = ""
                                        }

                                        when (keyText) {
                                            "C" -> userInput = ""
                                            "DEL" -> if (userInput.isNotEmpty()) userInput = userInput.dropLast(1)
                                            "OK" -> {
                                                if (userInput.trim() == mathProblem.second) {
                                                    answerState = 1
                                                } else {
                                                    answerState = 2
                                                }
                                            }
                                            else -> {
                                                if (userInput.length < 10) userInput += keyText
                                            }
                                        }
                                    }
                            ) {
                                // Shadow base
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = 8.dp)
                                        .background(shadowColor, RoundedCornerShape(16.dp))
                                )
                                // Top cap
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = paddingTop, bottom = paddingBottom)
                                        .background(keyColor, RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (keyText == "DEL") {
                                        Icon(Icons.Filled.Close, contentDescription = "Delete", tint = textColor)
                                    } else if (keyText == "OK") {
                                        Icon(Icons.Filled.Check, contentDescription = "Submit", tint = textColor)
                                    } else {
                                        Text(keyText, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepChallengeGame(missionConfig: com.example.mathalarm.data.MissionConfig, onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sensorManager = androidx.compose.runtime.remember { context.getSystemService(android.content.Context.SENSOR_SERVICE) as android.hardware.SensorManager }
    val vibrator = androidx.compose.runtime.remember { context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator }
    val accelerometer = androidx.compose.runtime.remember { 
        sensorManager.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER) 
    }
    
    val stepsRequired = if (missionConfig.repeatCount >= 10 && missionConfig.repeatCount % 10 == 0) missionConfig.repeatCount else 20
    
    var stepsTaken by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var lastMag by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var lastTime by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    
    val vibrateStep = {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(android.os.VibrationEffect.createOneShot(50, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }
    
    androidx.compose.runtime.DisposableEffect(sensorManager, accelerometer) {
        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent?) {
                if (event?.sensor?.type == android.hardware.Sensor.TYPE_ACCELEROMETER) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val magnitude = kotlin.math.sqrt((x * x + y * y + z * z).toDouble()).toFloat()
                    val currentTime = System.currentTimeMillis()
                    
                    if (magnitude > 12.0f && lastMag <= 12.0f) {
                        if (currentTime - lastTime > 300) {
                            stepsTaken++
                            vibrateStep()
                            lastTime = currentTime
                        }
                    }
                    lastMag = magnitude
                }
            }
            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) {}
        }
        
        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, android.hardware.SensorManager.SENSOR_DELAY_GAME)
        }
        
        onDispose {
            if (accelerometer != null) {
                sensorManager.unregisterListener(listener)
            }
        }
    }
    
    val isComplete = stepsTaken >= stepsRequired
    
    androidx.compose.runtime.LaunchedEffect(isComplete) {
        if (isComplete) {
            onDismiss()
        }
    }
    
    androidx.compose.foundation.layout.Column(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.DirectionsWalk, contentDescription = "Walk", modifier = androidx.compose.ui.Modifier.size(80.dp), tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(24.dp))
        
        androidx.compose.material3.Text("$stepsTaken / $stepsRequired", fontSize = 48.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        androidx.compose.material3.Text("Steps", fontSize = 24.sp, color = androidx.compose.ui.graphics.Color.Gray)
        
        if (accelerometer == null) {
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
            androidx.compose.material3.Text("Accelerometer not found. Please click complete to skip.", color = androidx.compose.ui.graphics.Color.Red, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(64.dp))
        
        androidx.compose.material3.Button(
            onClick = {
                if (isComplete || accelerometer == null) {
                    onDismiss()
                }
            },
            modifier = androidx.compose.ui.Modifier.fillMaxWidth().height(60.dp).background(
                brush = if (isComplete || accelerometer == null) androidx.compose.ui.graphics.Brush.linearGradient(listOf(androidx.compose.ui.graphics.Color(0xFF6200EA), androidx.compose.ui.graphics.Color(0xFF2962FF))) else androidx.compose.ui.graphics.SolidColor(androidx.compose.ui.graphics.Color(0xFF333333)),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            ),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = if (isComplete || accelerometer == null) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else androidx.compose.ui.graphics.Color.Gray
            ),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(),
            enabled = isComplete || accelerometer == null
        ) {
            androidx.compose.material3.Text("Complete", fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
    }
}
