package com.example.mathalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mathalarm.data.PremiumManager
import com.example.mathalarm.viewmodel.AccountViewModel
import com.example.mathalarm.viewmodel.SettingsViewModel

private val AccountDividerColor = Color(0xFF333333)
private val TextGray = Color(0xFFAAAAAA)
private val MutedRed = Color(0xFFCF6679)

@Composable
fun AccountScreen(
    viewModel: AccountViewModel,
    settingsViewModel: SettingsViewModel,
    premiumManager: PremiumManager,
    isPremium: Boolean
) {
    
    val userProfile by viewModel.userProfile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val context = LocalContext.current
    var showPremiumUpgrade by remember { mutableStateOf(false) }

    // Settings States
    val defaultRingtone by settingsViewModel.defaultRingtone.collectAsState()
    val defaultRingtoneUri by settingsViewModel.defaultRingtoneUri.collectAsState()
    val defaultSnoozeDuration by settingsViewModel.defaultSnoozeDuration.collectAsState()
    val defaultDifficulty by settingsViewModel.defaultDifficulty.collectAsState()


    // Dialog States
    var showRingtoneSheet by remember { mutableStateOf(false) }
    var showMathDifficultySheet by remember { mutableStateOf(false) }
    if (showPremiumUpgrade) {
        PremiumUpgradeScreen(
            premiumManager = premiumManager,
            isUserSignedIn = userProfile != null,
            onClose = { showPremiumUpgrade = false }
        )
        return
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = androidx.compose.material3.MaterialTheme.colorScheme.background // Pure black background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Profile Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = userProfile == null && !isLoading) {
                        viewModel.signInWithGoogle(context)
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (userProfile?.profilePictureUri != null) {
                        AsyncImage(
                            model = userProfile?.profilePictureUri,
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Colored circle avatar with initial
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFB0A2F2)), // Light purple avatar
                            contentAlignment = Alignment.Center
                        ) {
                            if (userProfile != null) {
                                Text(
                                    text = userProfile?.displayName?.firstOrNull()?.toString() ?: "U",
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.background,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = "Sign In",
                                    tint = androidx.compose.material3.MaterialTheme.colorScheme.background,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        if (userProfile != null) {
                            Text(
                                text = userProfile?.displayName ?: "User",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "1 days since I met MathAlarm❤️",
                                color = TextGray,
                                fontSize = 12.sp
                            )
                        } else {
                            Text(
                                text = "Sign in to your account",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Sync your alarms and data",
                                color = TextGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                    
                    if (isLoading && userProfile == null) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = TextGray
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = if (userProfile != null) "Edit Profile" else "Sign In",
                            tint = TextGray
                        )
                    }
                }
            }
            
            if (error != null && userProfile == null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Premium Upgrade Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF3F1D64), Color(0xFF1E2866))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Premium",
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Premium",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // White pill-shaped Upgrade button
                    Surface(
                        shape = CircleShape,
                        color = if (isPremium) Color.DarkGray else androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.clickable(enabled = !isPremium) { showPremiumUpgrade = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (isPremium) "Active" else "Upgrade",
                                color = if (isPremium) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else androidx.compose.material3.MaterialTheme.colorScheme.background,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (!isPremium) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = "Upgrade",
                                    tint = androidx.compose.material3.MaterialTheme.colorScheme.background,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // ALARM DEFAULTS
            SettingsSection(
                title = "ALARM DEFAULTS",
                items = listOf(
                    SettingsItemData(Icons.Filled.Notifications, "Default Ringtone", subtext = defaultRingtone, onClick = { showRingtoneSheet = true }),
                    SettingsItemData(Icons.Filled.Calculate, "Default Difficulty Level", subtext = defaultDifficulty, onClick = { showMathDifficultySheet = true })
                )
            )
            
            if (userProfile != null) {
                Spacer(modifier = Modifier.height(32.dp))
                
                // Sign Out Button
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(
                        onClick = { viewModel.signOut() },
                        modifier = Modifier.padding(bottom = 32.dp)
                    ) {
                        Text("Sign Out", color = MutedRed, fontSize = 16.sp)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Dialogs & BottomSheets
    if (showRingtoneSheet) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showRingtoneSheet = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            AlarmSoundPickerScreen(
                currentSoundName = defaultRingtone,
                currentSoundUri = defaultRingtoneUri,
                onSoundSelected = { name, uri ->
                    settingsViewModel.updateDefaultRingtone(name, uri)
                    showRingtoneSheet = false
                },
                onBack = { showRingtoneSheet = false }
            )
        }
    }

    if (showMathDifficultySheet) {
        MathDifficultyBottomSheet(
            currentSelection = defaultDifficulty,
            onSelect = { settingsViewModel.updateDefaultDifficulty(it) },
            onDismiss = { showMathDifficultySheet = false }
        )
    }

}

data class SettingsItemData(
    val icon: ImageVector,
    val title: String,
    val subtext: String? = null,
    val isToggle: Boolean = false,
    val toggleState: Boolean = false,
    val onClick: () -> Unit = {},
    val onToggle: (Boolean) -> Unit = {}
)

@Composable
fun SettingsSection(title: String, items: List<SettingsItemData>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = TextGray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    SettingsItem(item = item)
                    if (index < items.size - 1) {
                        Divider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = AccountDividerColor,
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsItem(item: SettingsItemData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { 
                if (item.isToggle) item.onToggle(!item.toggleState) else item.onClick() 
            }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = TextGray,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                fontSize = 16.sp
            )
            if (item.subtext != null) {
                Text(
                    text = item.subtext,
                    color = TextGray,
                    fontSize = 12.sp
                )
            }
        }
        
        if (item.isToggle) {
            Switch(
                checked = item.toggleState,
                onCheckedChange = { item.onToggle(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFFB0A2F2),
                    checkedTrackColor = Color(0xFF3F1D64)
                )
            )
        } else {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = TextGray
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RingtoneBottomSheet(
    currentSelection: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var ringtonePlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    
    val ringtones = listOf("System Default", "Gentle Chimes", "Digital Beeps")
    
    ModalBottomSheet(onDismissRequest = { 
        ringtonePlayer?.release()
        onDismiss() 
    }, containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Select Ringtone", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            ringtones.forEach { ringtone ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { 
                            onSelect(ringtone)
                            try {
                                ringtonePlayer?.release()
                                val uri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
                                ringtonePlayer = android.media.MediaPlayer.create(context, uri)
                                ringtonePlayer?.start()
                            } catch(e: Exception) {}
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = currentSelection == ringtone,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFB0A2F2))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(ringtone, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathDifficultyBottomSheet(
    currentSelection: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Default Difficulty Level", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            val difficulties = listOf(
                "Very Easy" to "Simplest challenges",
                "Easy" to "Beginner level challenges",
                "Normal" to "Standard challenges",
                "Hard" to "Tough challenges",
                "Very Hard" to "Expert level challenges",
                "Extreme" to "The hardest challenges"
            )
            
            difficulties.forEach { (level, example) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(level); onDismiss() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = currentSelection == level,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFB0A2F2))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(level, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                        Text(example, color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SnoozeDurationDialog(
    currentDuration: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedPreset by remember { mutableStateOf(if (currentDuration in listOf(5, 10, 15)) currentDuration else -1) }
    var customInput by remember { mutableStateOf(if (selectedPreset == -1) currentDuration.toString() else "") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        title = { Text("Snooze Duration", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground) },
        text = {
            Column {
                listOf(5, 10, 15).forEach { min ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { 
                                selectedPreset = min
                                customInput = "" 
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPreset == min,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFB0A2F2))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("$min minutes", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedPreset == -1,
                        onClick = { selectedPreset = -1 },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFB0A2F2))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Custom:", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { 
                            if (it.length <= 2 && it.all { char -> char.isDigit() }) {
                                customInput = it
                                selectedPreset = -1
                            }
                        },
                        modifier = Modifier.width(80.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("min", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (selectedPreset != -1) {
                    onSelect(selectedPreset)
                } else {
                    val custom = customInput.toIntOrNull()
                    if (custom != null && custom in 1..60) {
                        onSelect(custom)
                    }
                }
                onDismiss()
            }) {
                Text("Save", color = Color(0xFFB0A2F2))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}


