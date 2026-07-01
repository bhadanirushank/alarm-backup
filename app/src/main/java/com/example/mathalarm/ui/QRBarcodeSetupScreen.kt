package com.example.mathalarm.ui

import android.Manifest
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import com.example.mathalarm.data.SavedBarcodeEntity
import com.example.mathalarm.viewmodel.AlarmViewModel
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

@OptIn(androidx.camera.core.ExperimentalGetImage::class, ExperimentalMaterial3Api::class)
@Composable
fun QRBarcodeSetupScreen(
    viewModel: AlarmViewModel,
    initialTargetData: String?,
    onComplete: (String?) -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    val savedBarcodes by viewModel.savedBarcodes.collectAsState()
    var selectedTarget by remember(initialTargetData) { mutableStateOf(initialTargetData) }
    
    var showScanner by remember { mutableStateOf(false) }
    var scannedValueToSave by remember { mutableStateOf<String?>(null) }
    var barcodeToRename by remember { mutableStateOf<SavedBarcodeEntity?>(null) }

    if (showScanner) {
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        var hasPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) }

        if (!hasPermission) {
            val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                hasPermission = isGranted
                if (!isGranted) showScanner = false
            }
            LaunchedEffect(Unit) {
                launcher.launch(Manifest.permission.CAMERA)
            }
            return
        }

        Box(modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background)) {
            val cameraController = remember { LifecycleCameraController(context) }
            
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        this.controller = cameraController
                        cameraController.bindToLifecycle(lifecycleOwner)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            val scanner = remember {
                val options = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                    .build()
                BarcodeScanning.getClient(options)
            }

            LaunchedEffect(cameraController) {
                cameraController.setImageAnalysisAnalyzer(
                    ContextCompat.getMainExecutor(context),
                    ImageAnalysis.Analyzer { imageProxy: ImageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                            scanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    val firstBarcode = barcodes.firstOrNull()?.rawValue
                                    if (firstBarcode != null) {
                                        scannedValueToSave = firstBarcode
                                    }
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        } else {
                            imageProxy.close()
                        }
                    }
                )
            }

            Box(modifier = Modifier.fillMaxWidth().padding(16.dp).align(Alignment.TopCenter)) {
                IconButton(onClick = { showScanner = false }, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                }
                Text("Scan QR or Barcode", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
            }

            if (scannedValueToSave != null) {
                var scannedName by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { scannedValueToSave = null },
                    title = { Text("Barcode Scanned") },
                    text = { 
                        Column {
                            Text("Value: $scannedValueToSave\n\nEnter a name to save it:")
                            Spacer(modifier = Modifier.height(8.dp))
                            TextField(
                                value = scannedName,
                                onValueChange = { scannedName = it },
                                placeholder = { Text("e.g. Bathroom Toothpaste") },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                                    unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                                    focusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val value = scannedValueToSave!!
                            viewModel.insertBarcode(com.example.mathalarm.data.SavedBarcodeEntity(name = scannedName.ifEmpty { "Barcode" }, barcodeValue = value))
                            selectedTarget = value
                            scannedValueToSave = null
                            showScanner = false
                        }) {
                            Text("Save", color = Color(0xFF00C4FF))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { scannedValueToSave = null }) {
                            Text("Cancel", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                        }
                    },
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                    titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    textContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                )
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = 24.dp, vertical = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Back", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(32.dp))
            }
            Text("QR / Barcode", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                .clickable { showScanner = true }
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Scan New Code", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Saved Codes", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(savedBarcodes) { barcode ->
                val isSelected = selectedTarget == barcode.barcodeValue
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                        .clickable { selectedTarget = barcode.barcodeValue }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.QrCodeScanner, 
                        contentDescription = null, 
                        tint = if (isSelected) Color(0xFF00C4FF) else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(barcode.name, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(barcode.barcodeValue, color = Color.Gray, fontSize = 12.sp)
                    }
                    if (isSelected) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = Color(0xFF00C4FF))
                    }
                }
            }
            if (savedBarcodes.isEmpty()) {
                item {
                    Text(
                        "No saved codes yet.\nScan a code to use it for an alarm.",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            val context = LocalContext.current
            Button(
                onClick = {
                    if (selectedTarget != null) {
                        val tempConfig = com.example.mathalarm.data.MissionConfig(
                            type = com.example.mathalarm.data.ChallengeType.QR,
                            repeatCount = 1,
                            targetData = selectedTarget
                        )
                        val intent = android.content.Intent(context, com.example.mathalarm.MathActivity::class.java).apply {
                            putExtra("MISSIONS", com.example.mathalarm.data.Converters().fromMissionList(listOf(tempConfig)))
                            putExtra("IS_PREVIEW", true)
                        }
                        context.startActivity(intent)
                    } else {
                        android.widget.Toast.makeText(context, "Please select a code to preview", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(32.dp)
            ) {
                Text("Preview", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
            }
            Button(
                onClick = {
                    if (selectedTarget != null) {
                        onComplete(selectedTarget)
                    } else {
                        val toastContext = context
                        android.widget.Toast.makeText(toastContext, "Please select a code to save", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(2f).height(56.dp).background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary)),
                    shape = RoundedCornerShape(32.dp)
                ),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(32.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues()
            ) {
                Text("Complete", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
