package com.example.mathalarm.ui

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mathalarm.data.MissionConfig

class BlowDetector {
    private var audioRecord: AudioRecord? = null
    @Volatile private var isRecording = false

    fun start(onLevelChanged: (Float, Boolean) -> Unit) {
        val sampleRate = 44100
        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )

            audioRecord?.startRecording()
            isRecording = true

            Thread {
                val buffer = ShortArray(bufferSize)
                var lowPass = 0f
                while (isRecording && audioRecord?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    val read = audioRecord!!.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sumSq = 0.0
                        var lowEnergy = 0.0
                        var highEnergy = 0.0
                        var zcrCount = 0

                        for (i in 0 until read) {
                            val sample = buffer[i].toFloat()
                            sumSq += sample * sample
                            
                            // Simple low-pass filter to detect wind rumble
                            lowPass += 0.05f * (sample - lowPass)
                            lowEnergy += lowPass * lowPass
                            
                            val hpSample = sample - lowPass
                            highEnergy += hpSample * hpSample
                            
                            if (i > 0) {
                                val currentSign = buffer[i] > 0
                                val prevSign = buffer[i-1] > 0
                                if (currentSign != prevSign) zcrCount++
                            }
                        }
                        
                        val rms = kotlin.math.sqrt(sumSq / read).toFloat()
                        val zcr = zcrCount.toFloat() / read
                        
                        // Blowing creates huge low-frequency pressure variations (wind rumble)
                        // Speech has more balanced high-frequency harmonics
                        // Also, blowing often causes clipping which results in very low ZCR
                        val isBlowing = lowEnergy > highEnergy * 2.0 || zcr < 0.05f

                        onLevelChanged(rms, isBlowing)
                    }
                }
            }.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stop() {
        isRecording = false
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioRecord = null
    }
}

class BalloonViewModel : ViewModel() {
    var progress by mutableStateOf(0f)
        private set

    var micLevel by mutableStateOf(0f)
        private set

    var popped by mutableStateOf(false)
        private set

    var threshold by mutableStateOf(1800f)
        private set
        
    var durationMs by mutableStateOf(5000f)
        private set

    private var lastUpdateTime = 0L

    fun setDifficulty(difficulty: Int) {
        val diff = difficulty.coerceIn(0, 5)
        // Difficulty 0: 1000f threshold, 3s duration
        // Difficulty 5: 3000f threshold, 8s duration
        threshold = 1000f + (diff * 400f)
        durationMs = 3000f + (diff * 1000f)
    }

    fun updateMic(level: Float, isBlowing: Boolean) {
        val currentTime = System.currentTimeMillis()
        val dt = if (lastUpdateTime == 0L) 0L else currentTime - lastUpdateTime
        lastUpdateTime = currentTime

        micLevel = level
        if (popped) return

        if (level > threshold && isBlowing) {
            val delta = dt.toFloat() / durationMs
            progress += delta
        } else {
            progress -= (dt.toFloat() / 5000f) // deflate over 5 seconds
        }
        progress = progress.coerceIn(0f, 1f)

        if (progress >= 1f) {
            popped = true
        }
    }

    fun reset() {
        progress = 0f
        popped = false
        lastUpdateTime = 0L
    }
}

@Composable
fun BalloonGameScreen(
    missionConfig: MissionConfig,
    onDismiss: () -> Unit,
    vm: BalloonViewModel = viewModel()
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED)
    }

    LaunchedEffect(missionConfig.difficulty) {
        vm.setDifficulty(missionConfig.difficulty)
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
            Text("Microphone permission required", color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) }) {
                Text("Grant Permission")
            }
        }
        return
    }

    val detector = remember { BlowDetector() }

    LaunchedEffect(Unit) {
        detector.start { level, isBlowing ->
            vm.updateMic(level, isBlowing)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            detector.stop()
        }
    }

    var showExplosion by remember { mutableStateOf(false) }
    var showBalloon by remember { mutableStateOf(true) }

    LaunchedEffect(vm.popped) {
        if (vm.popped) {
            val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(android.os.VibrationEffect.createOneShot(300, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(300)
            }
            kotlinx.coroutines.delay(150)
            showBalloon = false
            showExplosion = true
            kotlinx.coroutines.delay(1000)
            onDismiss()
        }
    }

    val progress = vm.progress

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF8B5CF6),
                        Color(0xFF6D28D9),
                        Color(0xFF4C1D95)
                    ),
                    radius = 1800f
                )
            )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .align(Alignment.Center),
            colors = CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground.copy(alpha = 0.18f)
            ),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "🎈 Balloon Blow Challenge",
                    fontSize = 24.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(24.dp))

                androidx.compose.animation.AnimatedVisibility(
                    visible = showBalloon
                ) {
                    Balloon(progress, vm.micLevel > vm.threshold, vm.popped, vm.durationMs)
                }

                if (showExplosion) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = true,
                        enter = androidx.compose.animation.scaleIn() + androidx.compose.animation.fadeIn(),
                        exit = androidx.compose.animation.fadeOut()
                    ) {
                        Text(
                            text = "💥",
                            fontSize = 120.sp
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                LinearProgressIndicator(
                    progress = (vm.micLevel / 6000f).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                )
                Text(
                    text = "Blow Strength",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(16.dp))
                
                if (!vm.popped) {
                    val statusText = if (progress > 0.8f) "ALMOST THERE!" else if (progress > 0f) "KEEP BLOWING!" else "Keep blowing to pop the balloon!"
                    Text(
                        statusText,
                        color = Color.LightGray,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun Balloon(
    progress: Float,
    isBlowing: Boolean,
    popped: Boolean,
    durationMs: Float
) {
    val scale by animateFloatAsState(
        targetValue = if (popped) 1.15f else 0.85f + progress * 0.75f,
        label = ""
    )

    val infinite = androidx.compose.animation.core.rememberInfiniteTransition()
    val rotation by infinite.animateFloat(
        initialValue = if (isBlowing) -5f else -1f,
        targetValue = if (isBlowing) 5f else 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(700),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = ""
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(1200),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = ""
    )

    val onBackgroundColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp),
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .size(320.dp)
                .background(
                    onBackgroundColor.copy(.04f),
                    CircleShape
                )
        )

        Canvas(
            modifier = Modifier.size(300.dp)
        ) {
            drawArc(
                color = onBackgroundColor.copy(alpha = 0.15f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 12.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )

            drawArc(
                color = onBackgroundColor,
                startAngle = -90f,
                sweepAngle = progress * 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 12.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale * pulse
                        scaleY = scale * pulse
                        rotationZ = rotation
                    }
            ) {

                Canvas(
                    modifier = Modifier.size(
                        width = 140.dp,
                        height = 180.dp
                    )
                ) {

                    val balloonColor =
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFF84C8),
                                Color(0xFFFF4D8D)
                            )
                        )

                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width / 2f, 0f)
                        cubicTo(
                            size.width,
                            size.height * .15f,
                            size.width,
                            size.height * .75f,
                            size.width / 2f,
                            size.height * .92f
                        )
                        cubicTo(
                            0f,
                            size.height * .75f,
                            0f,
                            size.height * .15f,
                            size.width / 2f,
                            0f
                        )
                        close()
                    }

                    drawPath(
                        path = path,
                        brush = balloonColor
                    )

                    drawOval(
                        color = onBackgroundColor.copy(alpha = 0.25f),
                        topLeft = androidx.compose.ui.geometry.Offset(
                            size.width * 0.2f,
                            size.height * 0.15f
                        ),
                        size = androidx.compose.ui.geometry.Size(
                            size.width * 0.15f,
                            size.height * 0.25f
                        )
                    )

                    drawPath(
                        path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width / 2 - 12f, size.height - 35f)
                            lineTo(size.width / 2 + 12f, size.height - 35f)
                            lineTo(size.width / 2, size.height)
                            close()
                        },
                        color = Color(0xFFFF4D8D)
                    )
                }

                Text(
                    text = String.format("%.1fs", progress * (durationMs / 1000f)),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    fontSize = 28.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(60.dp)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            )
        }
    }
}
