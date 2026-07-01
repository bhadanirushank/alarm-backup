package com.example.mathalarm.ui

import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.mathalarm.data.AppDatabase
import com.example.mathalarm.data.SavedPhotoEntity
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PhotoSetupScreen(
    initialTargetData: String?,
    onComplete: (String?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    
    val db = remember { AppDatabase.getDatabase(context) }
    val dao = remember { db.savedPhotoDao() }
    val savedPhotos by dao.getAllPhotos().collectAsState(initial = emptyList())
    
    var photoToDelete by remember { mutableStateOf<SavedPhotoEntity?>(null) }
    
    var selectedId by remember(initialTargetData, savedPhotos) { 
        val id = if (initialTargetData?.startsWith("ID:") == true) {
            initialTargetData.substringAfter("ID:").toIntOrNull()
        } else null
        mutableStateOf(id) 
    }
    
    var showCamera by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) }

    if (showCamera) {
        if (!hasPermission) {
            val launcher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { isGranted ->
                hasPermission = isGranted
                if (!isGranted) showCamera = false
            }
            LaunchedEffect(Unit) {
                launcher.launch(android.Manifest.permission.CAMERA)
            }
            return
        }

        Box(modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.surface)) {
            var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
            
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp)
                ) {
                    IconButton(
                        onClick = { showCamera = false },
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                    }
                    Text(
                        "Take a photo of a part of\nyour morning routine",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    CameraPreviewView(
                        lifecycleOwner = lifecycleOwner,
                        onImageCaptureReady = { capture -> imageCapture = capture }
                    )
                    
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Box(modifier = Modifier.size(280.dp).border(2.dp, Color(0xFF00C4FF), RoundedCornerShape(32.dp)))
                    }
                }
                
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp).background(androidx.compose.material3.MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = {
                            val capture = imageCapture ?: return@IconButton
                            val photoFile = File(context.filesDir, "photo_${System.currentTimeMillis()}.jpg")
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                            
                            capture.takePicture(
                                outputOptions,
                                androidx.core.content.ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                        coroutineScope.launch {
                                            val newId = dao.insertPhoto(SavedPhotoEntity(filePath = photoFile.absolutePath))
                                            selectedId = newId.toInt()
                                            showCamera = false
                                        }
                                    }
                                    override fun onError(exception: ImageCaptureException) {
                                        exception.printStackTrace()
                                        android.widget.Toast.makeText(context, "Failed to save photo", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        },
                        modifier = Modifier.size(72.dp).background(androidx.compose.material3.MaterialTheme.colorScheme.onBackground, CircleShape)
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "Capture", tint = androidx.compose.material3.MaterialTheme.colorScheme.background, modifier = Modifier.size(36.dp))
                    }
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = 24.dp, vertical = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Back", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(32.dp))
            }
            Text("Take a Photo", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                            .clickable { showCamera = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Filled.Add, contentDescription = "Add", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
                        }
                    }
                }
                
                items(savedPhotos) { photo ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                width = if (selectedId == photo.id) 3.dp else 0.dp,
                                color = if (selectedId == photo.id) Color(0xFF00C4FF) else Color.Transparent,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .combinedClickable(
                                onClick = { selectedId = photo.id },
                                onLongClick = { photoToDelete = photo }
                            )
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(File(photo.filePath)),
                            contentDescription = "Saved Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        if (selectedId == photo.id) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Color(0xFF00C4FF),
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = {
                    if (selectedId != null) {
                        val valueToSave = "ID:$selectedId"
                        val tempConfig = com.example.mathalarm.data.MissionConfig(
                            type = com.example.mathalarm.data.ChallengeType.PHOTO,
                            repeatCount = 1,
                            targetData = valueToSave
                        )
                        val intent = android.content.Intent(context, com.example.mathalarm.MathActivity::class.java).apply {
                            putExtra("MISSIONS", com.example.mathalarm.data.Converters().fromMissionList(listOf(tempConfig)))
                            putExtra("IS_PREVIEW", true)
                        }
                        context.startActivity(intent)
                    } else {
                        android.widget.Toast.makeText(context, "Please select a photo to preview", android.widget.Toast.LENGTH_SHORT).show()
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
                    if (selectedId != null) {
                        onComplete("ID:$selectedId")
                    } else {
                        android.widget.Toast.makeText(context, "Please select a photo to save", android.widget.Toast.LENGTH_SHORT).show()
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

    photoToDelete?.let { photo ->
        AlertDialog(
            onDismissRequest = { photoToDelete = null },
            title = { Text("Delete Photo") },
            text = { Text("Are you sure you want to delete this saved photo?") },
            confirmButton = {
                TextButton(onClick = {
                    coroutineScope.launch {
                        dao.deletePhoto(photo)
                        try {
                            File(photo.filePath).delete()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        if (selectedId == photo.id) {
                            selectedId = null
                        }
                        photoToDelete = null
                    }
                }) {
                    Text("Delete", color = Color(0xFFFF4E4E))
                }
            },
            dismissButton = {
                TextButton(onClick = { photoToDelete = null }) {
                    Text("Cancel", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                }
            },
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
            titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
            textContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun CameraPreviewView(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onImageCaptureReady: (ImageCapture) -> Unit
) {
    val context = LocalContext.current
    val cameraProviderFuture = remember { androidx.camera.lifecycle.ProcessCameraProvider.getInstance(context) }
    
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { ctx ->
            val previewView = androidx.camera.view.PreviewView(ctx)
            val executor = androidx.core.content.ContextCompat.getMainExecutor(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = androidx.camera.core.Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                
                val imageCapture = ImageCapture.Builder().build()
                onImageCaptureReady(imageCapture)
                
                val cameraSelector = androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA
                
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner, cameraSelector, preview, imageCapture
                    )
                } catch(exc: Exception) {
                    exc.printStackTrace()
                }
            }, executor)
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}
