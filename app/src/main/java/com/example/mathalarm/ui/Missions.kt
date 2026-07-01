@file:androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)

package com.example.mathalarm.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mathalarm.data.HouseholdItemsRegistry
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.filled.ArrowBack
import com.example.mathalarm.data.MissionConfig
import kotlin.math.sqrt

enum class QRGameState {
    READY, SCANNING, ERROR
}

@Composable
fun ShakeChallengeGame(missionConfig: MissionConfig, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val vibrator = remember { androidx.core.content.ContextCompat.getSystemService(context, Vibrator::class.java) }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    
    val shakesRequired = missionConfig.repeatCount
    var shakesTaken by remember { mutableIntStateOf(0) }
    
    var lastTime by remember { mutableLongStateOf(0L) }
    
    val vibrateAction = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(50)
        }
    }
    
    DisposableEffect(sensorManager, accelerometer) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val gX = x / SensorManager.GRAVITY_EARTH
                    val gY = y / SensorManager.GRAVITY_EARTH
                    val gZ = z / SensorManager.GRAVITY_EARTH
                    val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()
                    
                    if (gForce > 2.5f) { // Shake threshold
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastTime > 300) {
                            shakesTaken++
                            vibrateAction()
                            lastTime = currentTime
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        
        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
        
        onDispose {
            if (accelerometer != null) {
                sensorManager.unregisterListener(listener)
            }
        }
    }
    
    val isComplete = shakesTaken >= shakesRequired
    LaunchedEffect(isComplete) {
        if (isComplete) {
            onDismiss()
        }
    }
    
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.Vibration, contentDescription = "Shake", modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("$shakesTaken / $shakesRequired", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        Text("Shakes", fontSize = 24.sp, color = Color.Gray)
        
        if (accelerometer == null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Accelerometer not found. Please click complete to skip.", color = Color.Red, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
        
        Spacer(modifier = Modifier.height(64.dp))
        
        Button(
            onClick = {
                if (isComplete || accelerometer == null) onDismiss()
            },
            modifier = Modifier.fillMaxWidth().height(60.dp).background(
                brush = if (isComplete || accelerometer == null) {
                    androidx.compose.ui.graphics.Brush.linearGradient(listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary))
                } else {
                    androidx.compose.ui.graphics.SolidColor(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                },
                shape = RoundedCornerShape(32.dp)
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = if (isComplete || accelerometer == null) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else Color.Gray
            ),
            shape = RoundedCornerShape(32.dp),
            contentPadding = PaddingValues(),
            enabled = isComplete || accelerometer == null
        ) {
            Text("Complete", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ItemHuntChallengeGame(missionConfig: MissionConfig, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    var hasPermission by remember { mutableStateOf(androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) }

    var selectedIds by remember { mutableStateOf(missionConfig.targetData?.split(",")?.toSet() ?: emptySet()) }
    
    var targetItem by remember(selectedIds) { 
        mutableStateOf(
            HouseholdItemsRegistry.getAllItems()
                .filter { selectedIds.contains(it.id) }
                .randomOrNull() ?: HouseholdItemsRegistry.getAllItems().first()
        )
    }

    var isComplete by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(false) }

    // Countdown timer for changing item
    var timerValue by remember { mutableFloatStateOf(35.00f) }
    var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }
    var isFlashOn by remember { mutableStateOf(false) }
    var lensFacing by remember { mutableStateOf(androidx.camera.core.CameraSelector.LENS_FACING_BACK) }

    LaunchedEffect(isScanning) {
        if (isScanning) {
            kotlinx.coroutines.delay(2000)
            isComplete = true
        }
    }

    LaunchedEffect(isComplete, isScanning) {
        if (!isComplete && !isScanning) {
            while (true) {
                while (timerValue > 0f) {
                    kotlinx.coroutines.delay(10)
                    timerValue -= 0.01f
                }
                val remaining = selectedIds.filter { it != targetItem.id }
                if (remaining.isNotEmpty()) {
                    targetItem = HouseholdItemsRegistry.getItemById(remaining.random()) ?: targetItem
                }
                timerValue = 35.00f
            }
        }
    }

    if (!hasPermission) {
        val launcher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { isGranted ->
            hasPermission = isGranted
        }
        LaunchedEffect(Unit) {
            launcher.launch(android.Manifest.permission.CAMERA)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background)) {
        // Picture to dismiss
        if (!isComplete && targetItem.videoResId == null) {
            Column(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 16.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (targetItem.iconResId != null) {
                    androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(id = targetItem.iconResId!!), contentDescription = null, modifier = Modifier.size(64.dp))
                } else {
                    Text(targetItem.emoji, fontSize = 64.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    targetItem.name,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = androidx.compose.ui.graphics.Shadow(color = androidx.compose.material3.MaterialTheme.colorScheme.background, offset = Offset(2f, 2f), blurRadius = 8f)
                    )
                )
            }
        }

        // Camera Screen Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(androidx.compose.material3.MaterialTheme.colorScheme.background)) {
            // Camera Background
        key(lensFacing) {
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { ctx ->
                    androidx.camera.view.PreviewView(ctx).apply {
                        this.scaleType = androidx.camera.view.PreviewView.ScaleType.FILL_CENTER
                        val cameraProviderFuture = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = androidx.camera.core.Preview.Builder().build().also {
                                it.setSurfaceProvider(this.surfaceProvider)
                            }
                            
                            val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
                            val imageAnalyzer = androidx.camera.core.ImageAnalysis.Builder()
                                .setBackpressureStrategy(androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also {
                                    it.setAnalyzer(androidx.core.content.ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                        @androidx.camera.core.ExperimentalGetImage
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null && !isComplete && !isScanning) {
                                            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                            labeler.process(image)
                                                .addOnSuccessListener { labels ->
                                                    val matchedLabel = labels.find { label -> 
                                                        targetItem.mlKitLabels.any { target -> target.equals(label.text, ignoreCase = true) } 
                                                    }
                                                    if (matchedLabel != null && matchedLabel.confidence > targetItem.minConfidence) {
                                                        isScanning = true
                                                    }
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }
                                }

                            val cameraSelector = androidx.camera.core.CameraSelector.Builder().requireLensFacing(lensFacing).build()
                            try {
                                cameraProvider.unbindAll()
                                if (!isComplete) {
                                    camera = cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalyzer)
                                    camera?.cameraControl?.enableTorch(isFlashOn)
                                }
                            } catch (exc: Exception) { }
                        }, androidx.core.content.ContextCompat.getMainExecutor(ctx))
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isScanning) {
            val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition()
            val scanPosition by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(1000, easing = androidx.compose.animation.core.LinearEasing),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                )
            )
            
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val yPos = scanPosition * size.height
                drawLine(
                    color = Color.Green,
                    start = androidx.compose.ui.geometry.Offset(0f, yPos),
                    end = androidx.compose.ui.geometry.Offset(size.width, yPos),
                    strokeWidth = 8f
                )
                
                // Glowing gradient
                drawRect(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Green.copy(alpha = 0.3f), Color.Transparent),
                        startY = yPos - 100f,
                        endY = yPos + 100f
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, yPos - 100f),
                    size = androidx.compose.ui.geometry.Size(size.width, 200f)
                )
            }
        }

        // Fullscreen video overlay if it's a video item
        if (targetItem.videoResId != null) {
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { ctx ->
                    android.widget.VideoView(ctx).apply {
                        setVideoURI(android.net.Uri.parse("android.resource://${ctx.packageName}/${targetItem.videoResId}"))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                },
                modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            )
        }

        // Dim overlay if complete
        if (isComplete) {
            Box(modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha = 0.5f)))
        }

        if (!isComplete) {
            // Bottom Controls & Hint
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(if (isFlashOn) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else Color(0x80000000)).clickable {
                            isFlashOn = !isFlashOn
                            camera?.cameraControl?.enableTorch(isFlashOn)
                        }, 
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⚡", fontSize = 24.sp)
                    }
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0x80000000)).clickable {
                            lensFacing = if (lensFacing == androidx.camera.core.CameraSelector.LENS_FACING_BACK) {
                                androidx.camera.core.CameraSelector.LENS_FACING_FRONT
                            } else {
                                androidx.camera.core.CameraSelector.LENS_FACING_BACK
                            }
                            isFlashOn = false
                        }, 
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🔄", fontSize = 24.sp)
                    }
                }
            }
        } else {
            // Success State
            val particleAlpha by androidx.compose.animation.core.animateFloatAsState(targetValue = 1f, animationSpec = androidx.compose.animation.core.tween(1000))
            Box(
                modifier = Modifier.align(Alignment.Center).size(120.dp).clip(CircleShape).background(
                    androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF22C55E), Color(0xFF16A34A)))
                ).alpha(particleAlpha),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Success", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(60.dp))
            }

            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(1500)
                onDismiss()
            }
        }
        } // Close Camera Box

        // Exit Bar
        Box(
            modifier = Modifier.fillMaxWidth().background(androidx.compose.material3.MaterialTheme.colorScheme.background).clickable { onDismiss() }.navigationBarsPadding().padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Exit preview", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun QRChallengeGame(missionConfig: MissionConfig, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    var hasPermission by remember { mutableStateOf(androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) }
    var isComplete by remember { mutableStateOf(false) }
    var gameState by remember { mutableStateOf(QRGameState.READY) }

    val db = remember { com.example.mathalarm.data.AppDatabase.getDatabase(context) }
    val dao = remember { db.savedBarcodeDao() }
    val savedBarcodes by dao.getAllBarcodes().collectAsState(initial = emptyList())
    
    val isIdFormat = missionConfig.targetData?.startsWith("ID:") == true
    val targetBarcodeEntity = if (isIdFormat) {
        val id = missionConfig.targetData!!.substringAfter("ID:").toIntOrNull()
        savedBarcodes.find { it.id == id }
    } else {
        savedBarcodes.find { it.barcodeValue == missionConfig.targetData }
    }
    
    val matchedBarcodeName = targetBarcodeEntity?.name ?: missionConfig.targetData?.removePrefix("ID:")
    val actualTargetBarcodeValue = targetBarcodeEntity?.barcodeValue ?: missionConfig.targetData?.removePrefix("ID:")

    LaunchedEffect(isComplete) {
        if (isComplete) {
            onDismiss()
        }
    }

    LaunchedEffect(gameState) {
        if (gameState == QRGameState.ERROR) {
            kotlinx.coroutines.delay(2000)
            gameState = QRGameState.SCANNING
        }
    }

    if (!hasPermission) {
        val launcher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { isGranted ->
            hasPermission = isGranted
        }
        LaunchedEffect(Unit) {
            launcher.launch(android.Manifest.permission.CAMERA)
        }
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Camera permission required", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        }
        return
    }

    when (gameState) {
        QRGameState.READY -> {
            Column(
                modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.surface).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Get ready to\nscan the QR/barcode",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(48.dp))
                Icon(
                    Icons.Filled.QrCodeScanner,
                    contentDescription = "Barcode",
                    tint = Color.Gray,
                    modifier = Modifier.size(120.dp)
                )
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    matchedBarcodeName ?: "Any Barcode",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(48.dp))
                Button(
                    onClick = { gameState = QRGameState.SCANNING },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("I'm ready", color = androidx.compose.material3.MaterialTheme.colorScheme.background, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        QRGameState.ERROR -> {
            Column(
                modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.surface).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Error",
                    tint = Color(0xFFFF4E4E),
                    modifier = Modifier.size(120.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Code does not\nmatch!",
                    color = Color(0xFFFF4E4E),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
        QRGameState.SCANNING -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    if (missionConfig.targetData.isNullOrEmpty()) "Scan any QR/Barcode to dismiss" else "Scan your saved QR/Barcode to dismiss",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, 
                    fontSize = 24.sp, 
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(48.dp))
                androidx.compose.ui.viewinterop.AndroidView(
                    factory = { ctx ->
                        androidx.camera.view.PreviewView(ctx).apply {
                            this.scaleType = androidx.camera.view.PreviewView.ScaleType.FILL_CENTER
                            val cameraProviderFuture = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = androidx.camera.core.Preview.Builder().build().also {
                                    it.setSurfaceProvider(this.surfaceProvider)
                                }
                                
                                val imageAnalyzer = androidx.camera.core.ImageAnalysis.Builder()
                                    .setBackpressureStrategy(androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    
                                val scanner = com.google.mlkit.vision.barcode.BarcodeScanning.getClient(
                                    com.google.mlkit.vision.barcode.BarcodeScannerOptions.Builder()
                                        .setBarcodeFormats(com.google.mlkit.vision.barcode.common.Barcode.FORMAT_ALL_FORMATS)
                                        .build()
                                )
                                
                                imageAnalyzer.setAnalyzer(androidx.core.content.ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (mediaImage != null) {
                                        val image = com.google.mlkit.vision.common.InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                        scanner.process(image)
                                            .addOnSuccessListener { barcodes ->
                                                if (barcodes.isNotEmpty()) {
                                                    val allowedBarcodes = actualTargetBarcodeValue?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
                                                    val scannedValue = barcodes.first().rawValue
                                                    if (allowedBarcodes.isEmpty() || allowedBarcodes.contains(scannedValue)) {
                                                        isComplete = true
                                                    } else {
                                                        if (gameState == QRGameState.SCANNING) {
                                                            gameState = QRGameState.ERROR
                                                        }
                                                    }
                                                }
                                            }
                                            .addOnCompleteListener {
                                                imageProxy.close()
                                            }
                                    } else {
                                        imageProxy.close()
                                    }
                                }

                                val cameraSelector = androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA
                                try {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview,
                                        imageAnalyzer
                                    )
                                } catch (exc: Exception) {
                                }
                            }, androidx.core.content.ContextCompat.getMainExecutor(ctx))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().aspectRatio(3f/4f)
                )
            }
        }
    }
}

enum class PhotoGameState {
    READY, CAMERA, ERROR
}

@Composable
fun PhotoChallengeGame(missionConfig: MissionConfig, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    var hasPermission by remember { mutableStateOf(androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) }
    var isComplete by remember { mutableStateOf(false) }
    var gameState by remember { mutableStateOf(PhotoGameState.READY) }

    val db = remember { com.example.mathalarm.data.AppDatabase.getDatabase(context) }
    val dao = remember { db.savedPhotoDao() }
    val savedPhotos by dao.getAllPhotos().collectAsState(initial = emptyList())
    
    val targetId = missionConfig.targetData?.removePrefix("ID:")?.toIntOrNull()
    val targetPhoto = savedPhotos.find { it.id == targetId }

    LaunchedEffect(isComplete) {
        if (isComplete) {
            onDismiss()
        }
    }

    LaunchedEffect(gameState) {
        if (gameState == PhotoGameState.ERROR) {
            kotlinx.coroutines.delay(2000)
            gameState = PhotoGameState.CAMERA
        }
    }

    if (!hasPermission) {
        val launcher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { isGranted ->
            hasPermission = isGranted
        }
        LaunchedEffect(Unit) {
            launcher.launch(android.Manifest.permission.CAMERA)
        }
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Camera permission required", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        }
        return
    }

    when (gameState) {
        PhotoGameState.READY -> {
            Column(
                modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.surface).padding(horizontal = 24.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Get ready to\ntake the photo",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(48.dp))
                if (targetPhoto != null) {
                    androidx.compose.foundation.Image(
                        painter = coil.compose.rememberAsyncImagePainter(java.io.File(targetPhoto.filePath)),
                        contentDescription = "Target Photo",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.size(240.dp).clip(RoundedCornerShape(24.dp))
                    )
                } else {
                    Box(modifier = Modifier.size(240.dp).background(Color.Gray).clip(RoundedCornerShape(24.dp)))
                }
                Spacer(modifier = Modifier.height(48.dp))
                Button(
                    onClick = { gameState = PhotoGameState.CAMERA },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("I'm ready", color = androidx.compose.material3.MaterialTheme.colorScheme.background, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        PhotoGameState.ERROR -> {
            Column(
                modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.surface).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Error",
                    tint = Color(0xFFFF4E4E),
                    modifier = Modifier.size(120.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Photo does not\nmatch!",
                    color = Color(0xFFFF4E4E),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
        PhotoGameState.CAMERA -> {
            Column(
                modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp)
                ) {
                    Text(
                        "Take a photo of a part of\nyour morning routine",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                
                Box(modifier = Modifier.weight(1f).padding(24.dp)) {
                    var imageCapture: androidx.camera.core.ImageCapture? by remember { mutableStateOf(null) }
                    
                    androidx.compose.ui.viewinterop.AndroidView(
                        factory = { ctx ->
                            androidx.camera.view.PreviewView(ctx).apply {
                                this.scaleType = androidx.camera.view.PreviewView.ScaleType.FILL_CENTER
                                val cameraProviderFuture = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = androidx.camera.core.Preview.Builder().build().also {
                                        it.setSurfaceProvider(this.surfaceProvider)
                                    }
                                    
                                    imageCapture = androidx.camera.core.ImageCapture.Builder().build()
                                    
                                    val cameraSelector = androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA
                                    try {
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            cameraSelector,
                                            preview,
                                            imageCapture
                                        )
                                    } catch (exc: Exception) { }
                                }, androidx.core.content.ContextCompat.getMainExecutor(ctx))
                            }
                        },
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp))
                    )
                    
                    // Viewfinder overlay
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                        Icon(
                            androidx.compose.material.icons.Icons.Filled.Add,
                            contentDescription = null,
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            modifier = Modifier.align(Alignment.Center).size(48.dp)
                        )
                        Box(modifier = Modifier.align(Alignment.TopStart).size(32.dp).border(4.dp, androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha=0.6f), RoundedCornerShape(topStart = 8.dp)))
                        Box(modifier = Modifier.align(Alignment.TopEnd).size(32.dp).border(4.dp, androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha=0.6f), RoundedCornerShape(topEnd = 8.dp)))
                        Box(modifier = Modifier.align(Alignment.BottomStart).size(32.dp).border(4.dp, androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha=0.6f), RoundedCornerShape(bottomStart = 8.dp)))
                        Box(modifier = Modifier.align(Alignment.BottomEnd).size(32.dp).border(4.dp, androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha=0.6f), RoundedCornerShape(bottomEnd = 8.dp)))
                    }
                    
                    // Shutter button inside the box at the bottom
                    Button(
                        onClick = {
                            if (targetPhoto == null) {
                                isComplete = true
                                return@Button
                            }
                            
                            val photoFile = java.io.File(context.filesDir, "temp_capture_${System.currentTimeMillis()}.jpg")
                            val outputOptions = androidx.camera.core.ImageCapture.OutputFileOptions.Builder(photoFile).build()
                            
                            imageCapture?.takePicture(
                                outputOptions,
                                androidx.core.content.ContextCompat.getMainExecutor(context),
                                object : androidx.camera.core.ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults: androidx.camera.core.ImageCapture.OutputFileResults) {
                                        // Compare hashes
                                        val targetHash = com.example.mathalarm.util.ImageSimilarityUtils.calculateDHash(targetPhoto.filePath)
                                        val capturedHash = com.example.mathalarm.util.ImageSimilarityUtils.calculateDHash(photoFile.absolutePath)
                                        
                                        val similarity = com.example.mathalarm.util.ImageSimilarityUtils.calculateSimilarity(targetHash, capturedHash)
                                        photoFile.delete() // Cleanup
                                        
                                        if (similarity >= 0.50f) {
                                            isComplete = true
                                        } else {
                                            gameState = PhotoGameState.ERROR
                                        }
                                    }
                                    override fun onError(exception: androidx.camera.core.ImageCaptureException) {
                                        android.widget.Toast.makeText(context, "Failed to capture photo", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        },
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp).size(80.dp),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        // User wants white button, so just an empty white circle button 
                        // matching the user request "use white color for button in this mission"
                        // Since containerColor is white, it will just be a solid white circle.
                    }
                }
            }
        }
    }
}
