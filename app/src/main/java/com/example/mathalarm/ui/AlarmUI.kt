package com.example.mathalarm.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.foundation.combinedClickable
import com.example.mathalarm.data.AlarmEntity
import com.example.mathalarm.data.ChallengeType
import com.example.mathalarm.viewmodel.AlarmViewModel
import java.util.Calendar
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.os.Build
import androidx.compose.ui.graphics.toArgb
import com.example.mathalarm.data.PremiumManager
import com.example.mathalarm.viewmodel.AccountViewModel
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.BlurMaskFilter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreenContent(
    viewModel: AlarmViewModel, 
    premiumManager: PremiumManager, 
    accountViewModel: AccountViewModel, 
    onAlarmSaved: () -> Unit = {},
    externalShowAddSheet: Boolean = false,
    onExternalAddSheetDismiss: () -> Unit = {},
    onSelectionModeChange: (Boolean) -> Unit = {}
) {
    val alarms by viewModel.alarms.collectAsState()
    val isPremium by premiumManager.isPremium.collectAsState()
    val userProfile by accountViewModel.userProfile.collectAsState()
    var showPremiumUpgrade by remember { mutableStateOf(false) }
    var localShowAddSheet by remember { mutableStateOf(false) }
    var editingAlarm by remember { mutableStateOf<AlarmEntity?>(null) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedAlarms by remember { mutableStateOf(setOf<AlarmEntity>()) }

    LaunchedEffect(selectionMode) {
        onSelectionModeChange(selectionMode)
    }

    val showAddSheet = localShowAddSheet || externalShowAddSheet

    Scaffold(
        floatingActionButton = {
            if (selectionMode) {
                FloatingActionButton(
                    onClick = { 
                        selectedAlarms.forEach { viewModel.delete(it) }
                        selectionMode = false
                        selectedAlarms = emptySet()
                    },
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Delete")
                    }
                }
            }
        },
        containerColor = Color.Black
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            if (selectionMode) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectionMode = false; selectedAlarms = emptySet() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                    }
                    Text("${selectedAlarms.size} items selected", fontSize = 20.sp, color = Color.White)
                    IconButton(onClick = { 
                        if (selectedAlarms.size == alarms.size) {
                            selectedAlarms = emptySet()
                        } else {
                            selectedAlarms = alarms.toSet()
                        }
                    }) {
                        Icon(Icons.Filled.DoneAll, contentDescription = "Select All", tint = Color.White)
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.Center) {
                    LiveClockHeader()
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Alarms", fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (alarms.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No alarms", fontSize = 20.sp, color = Color.Gray)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val activeCount = alarms.count { it.isEnabled }
                    if (activeCount > 0) {
                        var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
                        LaunchedEffect(Unit) {
                            while (true) {
                                kotlinx.coroutines.delay(10000)
                                currentTime = System.currentTimeMillis()
                            }
                        }
                        
                        val closestAlarm = alarms.filter { it.isEnabled }.minByOrNull { it.getNextAlarmTimeMillis() }
                        if (closestAlarm != null) {
                            val diffMillis = closestAlarm.getNextAlarmTimeMillis() - currentTime
                            val diffMinutes = (diffMillis / (1000 * 60)) % 60
                            val diffHours = (diffMillis / (1000 * 60 * 60))
                            
                            val statusText = if (diffHours > 0) {
                                "Alarm in $diffHours hours $diffMinutes minutes"
                            } else if (diffMinutes > 0) {
                                "Alarm in $diffMinutes minutes"
                            } else if (diffMillis > 0) {
                                "Alarm in less than a minute"
                            } else {
                                "Alarm ringing soon"
                            }
                            Text(statusText, fontSize = 16.sp, color = Color.White)
                        }
                    } else {
                        Text("All alarms are off", fontSize = 16.sp, color = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(alarms) { alarm ->
                        AlarmItem(
                            alarm = alarm,
                            selectionMode = selectionMode,
                            isSelected = selectedAlarms.contains(alarm),
                            onToggle = { viewModel.toggleAlarm(alarm) },
                            onClick = { 
                                if (selectionMode) {
                                    if (selectedAlarms.contains(alarm)) {
                                        selectedAlarms = selectedAlarms - alarm
                                    } else {
                                        selectedAlarms = selectedAlarms + alarm
                                    }
                                } else {
                                    editingAlarm = alarm
                                }
                            },
                            onLongClick = {
                                if (!selectionMode) {
                                    selectionMode = true
                                    selectedAlarms = setOf(alarm)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showAddSheet || editingAlarm != null) {
        ModalBottomSheet(
            onDismissRequest = { 
                localShowAddSheet = false
                onExternalAddSheetDismiss()
                editingAlarm = null
            },
            sheetState = sheetState,
            containerColor = Color.Black,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxHeight()) {
                AddEditAlarmScreen(
                    initialAlarm = editingAlarm,
                    viewModel = viewModel,
                    isPremium = isPremium,
                    onPremiumClick = {
                        showPremiumUpgrade = true
                    },
                    onSave = { alarm ->
                        if (editingAlarm != null) {
                            viewModel.update(alarm)
                        } else {
                            viewModel.insert(alarm)
                        }
                        localShowAddSheet = false
                        onExternalAddSheetDismiss()
                        editingAlarm = null
                        onAlarmSaved()
                    },
                    onCancel = { 
                        localShowAddSheet = false
                        onExternalAddSheetDismiss()
                        editingAlarm = null
                    }
                )
            }
        }
    }

    if (showPremiumUpgrade) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showPremiumUpgrade = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            PremiumUpgradeScreen(
                premiumManager = premiumManager,
                isUserSignedIn = userProfile != null,
                onClose = { showPremiumUpgrade = false }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlarmItem(
    alarm: AlarmEntity,
    selectionMode: Boolean,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val backgroundColor = Color(0xFF1E1E1E) // Dark grey
    
    val timeColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (alarm.isEnabled) Color.White else Color(0xFF666666) // Dim grey
    )
    val amPmColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (alarm.isEnabled) Color.LightGray else Color(0xFF555555)
    )
    
    Surface(
        modifier = Modifier.fillMaxWidth().combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        ),
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        alarm.formatTime(), 
                        fontSize = 36.sp, 
                        fontWeight = FontWeight.Bold,
                        color = timeColor
                    )
                    Text(
                        alarm.getAmPm(), 
                        fontSize = 16.sp, 
                        fontWeight = FontWeight.Bold,
                        color = amPmColor, 
                        modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                    )
                }
                val repeatText = when (alarm.repeatMode) {
                    com.example.mathalarm.data.RepeatMode.ONCE -> if (alarm.label.isNotEmpty()) alarm.label else "Once"
                    com.example.mathalarm.data.RepeatMode.DAILY -> if (alarm.label.isNotEmpty()) "${alarm.label} • Daily" else "Daily"
                    com.example.mathalarm.data.RepeatMode.MON_TO_FRI -> if (alarm.label.isNotEmpty()) "${alarm.label} • Mon to Fri" else "Mon to Fri"
                    com.example.mathalarm.data.RepeatMode.CUSTOM -> {
                        val days = alarm.customDays.joinToString(" ") { 
                            when(it) { 1->"Sun"; 2->"Mon"; 3->"Tue"; 4->"Wed"; 5->"Thu"; 6->"Fri"; 7->"Sat"; else->"" } 
                        }
                        if (alarm.label.isNotEmpty()) "${alarm.label} • $days" else days.ifEmpty { "Never" }
                    }
                }
                Text(repeatText, fontSize = 14.sp, color = Color.Gray)
                if (alarm.missions.isNotEmpty()) {
                    Text("Challenge: ${alarm.missions.joinToString { it.type.name }}", fontSize = 12.sp, color = Color(0xFFAAAAAA))
                }
            }
            if (selectionMode) {
                if (isSelected) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = Color(0xFF6200EA))
                } else {
                    Icon(Icons.Filled.RadioButtonUnchecked, contentDescription = "Unselected", tint = Color.Gray)
                }
            } else {
                GradientSwitch(
                    checked = alarm.isEnabled,
                    onCheckedChange = { onToggle() }
                )
            }
        }
    }
}

@Composable
fun GradientSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val thumbOffset by androidx.compose.animation.core.animateFloatAsState(targetValue = if (checked) 24f else 0f)
    val trackGradient = if (checked) {
        androidx.compose.ui.graphics.Brush.linearGradient(colors = listOf(Color(0xFF6200EA), Color(0xFF2962FF)))
    } else {
        androidx.compose.ui.graphics.SolidColor(Color(0xFF333333)) // Standard dark inactive state
    }
    
    val thumbGradient = if (checked) {
        androidx.compose.ui.graphics.SolidColor(Color.White)
    } else {
        androidx.compose.ui.graphics.SolidColor(Color(0xFF888888))
    }

    Box(
        modifier = modifier
            .width(52.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(brush = trackGradient)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) { onCheckedChange?.invoke(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(brush = thumbGradient)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAlarmScreen(
    initialAlarm: AlarmEntity? = null,
    viewModel: AlarmViewModel,
    isPremium: Boolean,
    onPremiumClick: () -> Unit,
    onSave: (AlarmEntity) -> Unit, 
    onCancel: () -> Unit
) {
    val stepPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* We just request it, if they deny, steps won't work well */ }
    )
    var selectedHour by remember(initialAlarm) { mutableIntStateOf(initialAlarm?.hour ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember(initialAlarm) { mutableIntStateOf(initialAlarm?.minute ?: Calendar.getInstance().get(Calendar.MINUTE)) }
    
    var vibrate by remember(initialAlarm) { mutableStateOf(initialAlarm?.vibrate ?: true) }
    var deleteAfter by remember(initialAlarm) { mutableStateOf(initialAlarm?.deleteAfterGoesOff ?: false) }
    var missions by remember(initialAlarm) { mutableStateOf(initialAlarm?.missions ?: emptyList<com.example.mathalarm.data.MissionConfig>()) }
    var repeatMode by remember(initialAlarm) { mutableStateOf(initialAlarm?.repeatMode ?: com.example.mathalarm.data.RepeatMode.ONCE) }
    var customDays by remember(initialAlarm) { mutableStateOf(initialAlarm?.customDays ?: emptyList()) }
    var soundName by remember(initialAlarm) { mutableStateOf(initialAlarm?.soundName ?: "Default") }
    var soundUri by remember(initialAlarm) { mutableStateOf(initialAlarm?.soundUri) }
    var showChallengeDialog by remember { mutableStateOf(false) }
    var showSoundDialog by remember { mutableStateOf(false) }
    var editingMissionIndex by remember { mutableStateOf<Int?>(null) }
    var draftMission by remember { mutableStateOf<com.example.mathalarm.data.MissionConfig?>(null) }
    var showPremiumPrompt by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCancel) {
                Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = Color.White)
            }
            Text(if (initialAlarm != null) "Edit alarm" else "Add alarm", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            val context = androidx.compose.ui.platform.LocalContext.current
            IconButton(onClick = { 
                val hasInvalidQR = missions.any { it.type == ChallengeType.QR && it.targetData.isNullOrBlank() }
                if (hasInvalidQR) {
                    android.widget.Toast.makeText(context, "Please set up the QR/Barcode mission", android.widget.Toast.LENGTH_SHORT).show()
                    return@IconButton
                }

                val updatedAlarm = (initialAlarm ?: com.example.mathalarm.data.AlarmEntity(
                    hour = selectedHour, minute = selectedMinute
                )).copy(
                    hour = selectedHour,
                    minute = selectedMinute,
                    label = initialAlarm?.label ?: "",
                    vibrate = vibrate,
                    deleteAfterGoesOff = deleteAfter,
                    repeatMode = repeatMode,
                    customDays = customDays,
                    soundName = soundName,
                    soundUri = soundUri,
                    missions = missions,
                    isEnabled = true
                )
                onSave(updatedAlarm)
            }) {
                Icon(Icons.Filled.Check, contentDescription = "Save", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        CustomWheelTimePicker(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            onTimeChange = { h, m ->
                selectedHour = h
                selectedMinute = m
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Days of Week & Options Card
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            color = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                val daysOfWeek = listOf(
                    1 to "S", 2 to "M", 3 to "T", 4 to "W", 5 to "T", 6 to "F", 7 to "S"
                )
                val isDaily = customDays.size == 7
                val selectedDaysText = if (isDaily) "Daily" else if (customDays.isEmpty()) "Once" else customDays.joinToString(", ") { 
                    when(it) { 1->"Sun"; 2->"Mon"; 3->"Tue"; 4->"Wed"; 5->"Thu"; 6->"Fri"; 7->"Sat"; else->"" } 
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp), 
                    horizontalArrangement = Arrangement.SpaceBetween, 
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedDaysText, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    
                    // Toggle for Daily vs Once
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!isDaily) {
                            customDays = listOf(1,2,3,4,5,6,7)
                            repeatMode = com.example.mathalarm.data.RepeatMode.DAILY
                        } else {
                            customDays = emptyList()
                            repeatMode = com.example.mathalarm.data.RepeatMode.ONCE
                        }
                    }) {
                        Text(if (isDaily) "Daily" else "Once", color = Color.LightGray, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        GradientSwitch(
                            checked = isDaily,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    customDays = listOf(1,2,3,4,5,6,7)
                                    repeatMode = com.example.mathalarm.data.RepeatMode.DAILY
                                } else {
                                    customDays = emptyList()
                                    repeatMode = com.example.mathalarm.data.RepeatMode.ONCE
                                }
                            }
                        )
                    }
                }
                
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    daysOfWeek.forEach { (dayVal, dayChar) ->
                        val isSelected = customDays.contains(dayVal)
                        
                        val bgModifier = if (isSelected) {
                            Modifier.background(
                                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(Color(0xFF6200EA), Color(0xFF2962FF))
                                )
                            )
                        } else {
                            Modifier.background(Color(0xFF2A2A2A))
                        }
                        
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .then(bgModifier)
                                .clickable {
                                    customDays = if (isSelected) customDays - dayVal else (customDays + dayVal).sorted()
                                    repeatMode = if (customDays.size == 7) com.example.mathalarm.data.RepeatMode.DAILY else if (customDays.isEmpty()) com.example.mathalarm.data.RepeatMode.ONCE else com.example.mathalarm.data.RepeatMode.CUSTOM
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(dayChar, color = if (isSelected) Color.White else Color.Gray, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Divider(color = Color.Black, thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showSoundDialog = true }.padding(vertical = 24.dp, horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sound", color = Color.White, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(soundName, color = Color.LightGray, fontSize = 14.sp, modifier = Modifier.padding(end = 8.dp))
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Mission Card
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            color = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (missions.isEmpty()) {
                            showChallengeDialog = true
                        } else {
                            editingMissionIndex = 0
                            draftMission = missions.first()
                        }
                    }
                    .padding(24.dp)
            ) {
                Text("Wake-up mission", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                if (missions.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2A2A2A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                            colors = listOf(Color(0xFF6200EA), Color(0xFF2962FF))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Add a mission", color = Color.Gray, fontSize = 16.sp)
                    }
                } else {
                    val mission = missions.first()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val iconResId = when(mission.type) {
                                ChallengeType.MATH -> com.example.mathalarm.R.drawable.math
                                ChallengeType.TEXT -> com.example.mathalarm.R.drawable.typing
                                ChallengeType.MEMORY -> com.example.mathalarm.R.drawable.memory
                                ChallengeType.SYMBOL -> com.example.mathalarm.R.drawable.guess_symbol
                                ChallengeType.STEP -> com.example.mathalarm.R.drawable.step
                                ChallengeType.QR -> com.example.mathalarm.R.drawable.qr_barcode
                                ChallengeType.SHAKE -> com.example.mathalarm.R.drawable.shake
                                ChallengeType.PHOTO -> com.example.mathalarm.R.drawable.photo
                                ChallengeType.ITEM_HUNT -> com.example.mathalarm.R.drawable.item_hunt
                                else -> com.example.mathalarm.R.drawable.math
                            }
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF2A2A2A)),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(id = iconResId), contentDescription = null, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(mission.type.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                val diffName = when(mission.difficulty) { 0->"Very easy"; 1->"Easy"; 2->"Normal"; 3->"Hard"; 4->"Very hard"; else->"Extreme" }
                                val missionDesc = when (mission.type) {
                                    ChallengeType.STEP -> "${mission.repeatCount} steps"
                                    ChallengeType.SHAKE -> "${mission.repeatCount} shakes"
                                    ChallengeType.QR, ChallengeType.PHOTO -> "1 time"
                                    ChallengeType.ITEM_HUNT -> "Find items"
                                    else -> "$diffName • ${mission.repeatCount} times"
                                }
                                Text(missionDesc, color = Color.LightGray, fontSize = 14.sp)
                            }
                        }
                        IconButton(onClick = { missions = emptyList() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove Mission", tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    val challengeSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { false })
    val soundSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showSoundDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showSoundDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            AlarmSoundPickerScreen(
                currentSoundName = soundName,
                currentSoundUri = soundUri,
                onSoundSelected = { name, uri ->
                    soundName = name
                    soundUri = uri
                    showSoundDialog = false
                },
                onBack = { showSoundDialog = false }
            )
        }
    }

    if (showChallengeDialog || draftMission != null) {
        ModalBottomSheet(
            onDismissRequest = { 
                showChallengeDialog = false
                draftMission = null
                editingMissionIndex = null 
            },
            sheetState = challengeSheetState,
            containerColor = Color.Black,
            contentColor = Color.White,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            if (showChallengeDialog) {
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight().background(Color.Black)) {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text("Mission", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(16.dp))
                        IconButton(onClick = { showChallengeDialog = false }, modifier = Modifier.align(Alignment.CenterEnd)) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            Text("Wake your brain", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp))
                        }
                        item {
                            MissionItemRow(
                                title = "Math",
                                iconResId = com.example.mathalarm.R.drawable.math,
                                onClick = { 
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.MATH, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        item {
                            MissionItemRow(
                                title = "Typing",
                                iconResId = com.example.mathalarm.R.drawable.typing,
                                onClick = { 
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.TEXT, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        item {
                            MissionItemRow(
                                title = "Memory",
                                iconResId = com.example.mathalarm.R.drawable.memory,
                                onClick = { 
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.MEMORY, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        item {
                            MissionItemRow(
                                title = "Guess Symbol",
                                iconResId = com.example.mathalarm.R.drawable.guess_symbol,
                                onClick = { 
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.SYMBOL, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        
                        item {
                            Text("Wake your body", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp))
                        }
                        item {
                            MissionItemRow(
                                title = "Step",
                                iconResId = com.example.mathalarm.R.drawable.step,
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        stepPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                    }
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.STEP, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        item {
                            MissionItemRow(
                                title = "QR/Barcode",
                                iconResId = com.example.mathalarm.R.drawable.qr_barcode,
                                onClick = { 
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.QR, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        item {
                            MissionItemRow(
                                title = "Shake",
                                iconResId = com.example.mathalarm.R.drawable.shake,
                                onClick = { 
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.SHAKE, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        item {
                            MissionItemRow(
                                title = "Photo",
                                iconResId = com.example.mathalarm.R.drawable.photo,
                                onClick = { 
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.PHOTO, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        item {
                            MissionItemRow(
                                title = "Item Hunt",
                                iconResId = com.example.mathalarm.R.drawable.item_hunt,
                                onClick = { 
                                    draftMission = com.example.mathalarm.data.MissionConfig(type = ChallengeType.ITEM_HUNT, repeatCount = 1)
                                    showChallengeDialog = false
                                }
                            )
                        }
                        
                        item {
                            Text("None", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp))
                        }
                        item {
                            val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()
                            val bgColor = if (isPressed) Color(0xFF6200EA).copy(alpha = 0.15f) else Color.Transparent
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(bgColor)
                                    .clickable(interactionSource = interactionSource, indication = null) { 
                                        missions = emptyList()
                                        showChallengeDialog = false 
                                    }
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF2A2A2A)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, tint = Color(0xFF8C52FF), modifier = Modifier.size(24.dp))
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("No Mission", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (draftMission != null) {
                val mission = draftMission!!
                if (mission.type == ChallengeType.QR) {
                    QRBarcodeSetupScreen(
                        viewModel = viewModel,
                        initialTargetData = mission.targetData,
                        onComplete = { targetData ->
                            val updatedMission = mission.copy(targetData = targetData)
                            if (editingMissionIndex != null) {
                                missions = missions.toMutableList().apply {
                                    set(editingMissionIndex!!, updatedMission)
                                }
                            } else {
                                missions = listOf(updatedMission)
                            }
                            draftMission = null
                            editingMissionIndex = null
                        },
                        onBack = { 
                            draftMission = null
                            editingMissionIndex = null
                            showChallengeDialog = true
                        },
                        onClose = {
                            draftMission = null
                            editingMissionIndex = null
                        }
                    )
                } else if (mission.type == ChallengeType.PHOTO) {
                    PhotoSetupScreen(
                        initialTargetData = mission.targetData,
                        onComplete = { targetData ->
                            val updatedMission = mission.copy(targetData = targetData)
                            if (editingMissionIndex != null) {
                                missions = missions.toMutableList().apply {
                                    set(editingMissionIndex!!, updatedMission)
                                }
                            } else {
                                missions = listOf(updatedMission)
                            }
                            draftMission = null
                            editingMissionIndex = null
                        },
                        onBack = { 
                            draftMission = null
                            editingMissionIndex = null
                            showChallengeDialog = true
                        }
                    )
                } else if (mission.type == ChallengeType.ITEM_HUNT) {
                    ItemHuntSetupScreen(
                        initialTargetData = mission.targetData,
                        onComplete = { targetData ->
                            val updatedMission = mission.copy(targetData = targetData)
                            if (editingMissionIndex != null) {
                                missions = missions.toMutableList().apply {
                                    set(editingMissionIndex!!, updatedMission)
                                }
                            } else {
                                missions = listOf(updatedMission)
                            }
                            draftMission = null
                            editingMissionIndex = null
                        },
                        onBack = { 
                            draftMission = null
                            editingMissionIndex = null
                            showChallengeDialog = true
                        }
                    )
                } else {
                    var difficulty by remember(mission) { mutableIntStateOf(mission.difficulty) }
                var repeatCount by remember(mission) { mutableIntStateOf(mission.repeatCount) }
                val context = androidx.compose.ui.platform.LocalContext.current
                val view = androidx.compose.ui.platform.LocalView.current
                
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = 24.dp, vertical = 16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { draftMission = null; editingMissionIndex = null }) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    val title = when (mission.type) {
                        ChallengeType.MATH -> "Math Problem"
                        ChallengeType.TEXT -> "Typing Text"
                        ChallengeType.MEMORY -> "Find Color Tiles"
                        ChallengeType.SYMBOL -> "Guess Symbol"
                        ChallengeType.STEP -> "Step Challenge"
                        else -> "Mission"
                    }
                    Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { draftMission = null; editingMissionIndex = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primary).padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Text("Example", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                    MissionExampleView(mission.type, difficulty, repeatCount)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                if (mission.type in listOf(ChallengeType.MATH, ChallengeType.TEXT, ChallengeType.MEMORY, ChallengeType.SYMBOL)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF1E1E1E),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                when (difficulty) {
                                    0 -> "Very easy"
                                    1 -> "Easy"
                                    2 -> "Normal"
                                    3 -> "Hard"
                                    4 -> "Very hard"
                                    else -> "Extreme"
                                },
                                fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Slider(
                                value = difficulty.toFloat(),
                                onValueChange = { 
                                    val rounded = it.roundToInt()
                                    if (difficulty != rounded) {
                                        difficulty = rounded
                                        view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                                    }
                                },
                                valueRange = 0f..5f,
                                steps = 4,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = Color(0xFF4A4A4A),
                                    activeTickColor = Color.White,
                                    inactiveTickColor = Color.White
                                )
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Easy", color = Color.Gray, fontSize = 14.sp)
                                Text("Hard", color = Color.Gray, fontSize = 14.sp)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                if (mission.type !in listOf(ChallengeType.QR, ChallengeType.PHOTO, ChallengeType.ITEM_HUNT)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF1E1E1E),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        val isStep = mission.type == ChallengeType.STEP
                        val isShake = mission.type == ChallengeType.SHAKE
                        
                        if (isStep || isShake) {
                            val options = when {
                                isStep -> (10..200 step 10).toList()
                                isShake -> (10..100 step 10).toList()
                                else -> (5..50 step 5).toList()
                            }
                            val suffix = when {
                                isStep -> "steps"
                                isShake -> "shakes"
                                else -> ""
                            }
                            
                            val currentVal = if (options.contains(repeatCount)) repeatCount else options.first()
                            val initialIdx = options.indexOf(currentVal).coerceAtLeast(0)
                            
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.height(100.dp).width(80.dp), contentAlignment = Alignment.Center) {
                                    WheelPicker(
                                        items = options.map { it.toString() },
                                        initialIndex = initialIdx,
                                        onItemSelected = { repeatCount = options[it] },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(32.dp))
                                Text(suffix, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.height(100.dp).width(60.dp), contentAlignment = Alignment.Center) {
                                    WheelPicker(
                                        items = (1..10).map { it.toString() },
                                        initialIndex = (repeatCount - 1).coerceIn(0, 9),
                                        onItemSelected = { repeatCount = it + 1 },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(32.dp))
                                Text("times", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = {
                            val tempConfig = com.example.mathalarm.data.MissionConfig(type = mission.type, difficulty = difficulty, repeatCount = repeatCount)
                            val intent = android.content.Intent(context, com.example.mathalarm.MathActivity::class.java).apply {
                                putExtra("MISSIONS", com.example.mathalarm.data.Converters().fromMissionList(listOf(tempConfig)))
                                putExtra("IS_PREVIEW", true)
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Preview", color = Color.White, fontSize = 16.sp)
                    }
                    Button(
                        onClick = {
                            if (editingMissionIndex != null) {
                                missions = missions.toMutableList().apply {
                                    set(editingMissionIndex!!, mission.copy(difficulty = difficulty, repeatCount = repeatCount))
                                }
                            } else {
                                missions = listOf(mission.copy(difficulty = difficulty, repeatCount = repeatCount))
                            }
                            draftMission = null
                            editingMissionIndex = null
                        },
                        modifier = Modifier.weight(2f).height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Complete", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                } // End of Column
            } // End of else block
            } // End of else if (draftMission != null)
        } // End of ModalBottomSheet
    } // End of if (showChallengeDialog || draftMission != null)

    if (showPremiumPrompt) {
        com.example.mathalarm.ui.PremiumUpgradeBottomSheet(
            onDismissRequest = { showPremiumPrompt = false },
            onGoProClick = {
                showPremiumPrompt = false
                onPremiumClick()
            }
        )
    }
}


@Composable
fun MissionExampleView(type: ChallengeType, difficulty: Int, repeatCount: Int = 1) {
    if (type == ChallengeType.MATH) {
        val mathProblem = remember(difficulty) { com.example.mathalarm.util.MathProblemGenerator.generateMathProblem(difficulty) }
        Text(mathProblem.first, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    } else if (type == ChallengeType.TEXT) {
        val textProblem = remember(difficulty) { com.example.mathalarm.util.MathProblemGenerator.generateTextProblem(difficulty) }
        Text(textProblem, color = Color.White, fontSize = 18.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 16.dp))
    } else if (type == ChallengeType.SYMBOL) {
        val symbolProblem = remember(difficulty) { com.example.mathalarm.util.MathProblemGenerator.generateSymbolProblem(difficulty) }
        Text(symbolProblem.first, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    } else if (type == ChallengeType.STEP) {
        val stepsRequired = if (repeatCount >= 10 && repeatCount % 10 == 0) repeatCount else 20
        Text("$stepsRequired steps", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    } else if (type == ChallengeType.MEMORY) {
        val gridCols = when (difficulty) {
            0 -> 5
            1 -> 5
            2 -> 6
            3 -> 6
            4 -> 7
            else -> 7
        }
        val gridRows = when (difficulty) {
            0 -> 5
            1 -> 6
            2 -> 6
            3 -> 7
            4 -> 7
            else -> 8
        }
        val tileSize = when (gridCols) {
            5 -> 24.dp
            6 -> 20.dp
            else -> 16.dp
        }
        
        val litTiles = remember(difficulty) {
            val totalTiles = gridCols * gridRows
            val random = kotlin.random.Random(difficulty)
            val lit = mutableSetOf<Int>()
            while (lit.size < (5 + difficulty * 2)) {
                lit.add(random.nextInt(totalTiles))
            }
            lit
        }

        Column {
            for (row in 0 until gridRows) {
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until gridCols) {
                        val index = row * gridCols + col
                        val isLit = litTiles.contains(index)
                        Box(
                            modifier = Modifier
                                .padding(2.dp)
                                .size(tileSize)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isLit) MaterialTheme.colorScheme.primary else Color(0xFF333333))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingRowSwitch(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, fontSize = 16.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = Color(0xFFC4C4C4),
                uncheckedTrackColor = Color(0xFF4A4A4A),
                uncheckedBorderColor = Color.Transparent
            ),
            modifier = Modifier.height(24.dp)
        )
    }
}

@Composable
fun CustomWheelTimePicker(
    initialHour: Int,
    initialMinute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit
) {
    var isPm by remember(initialHour) { mutableStateOf(initialHour >= 12) }
    var hour12 by remember(initialHour) { mutableStateOf(if (initialHour % 12 == 0) 12 else initialHour % 12) }
    var minute by remember(initialMinute) { mutableStateOf(initialMinute) }

    LaunchedEffect(isPm, hour12, minute) {
        val finalHour = when {
            isPm && hour12 < 12 -> hour12 + 12
            !isPm && hour12 == 12 -> 0
            else -> hour12
        }
        onTimeChange(finalHour, minute)
    }

    val amPmItems = listOf("AM", "PM")
    val hourItems = (1..12).map { it.toString().padStart(2, '0') }
    val minuteItems = (0..59).map { it.toString().padStart(2, '0') }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WheelPicker(
            items = amPmItems,
            initialIndex = if (isPm) 1 else 0,
            onItemSelected = { isPm = (it == 1) },
            modifier = Modifier.weight(1f)
        )
        
        WheelPicker(
            items = hourItems,
            initialIndex = hour12 - 1,
            onItemSelected = { hour12 = it + 1 },
            modifier = Modifier.weight(1f)
        )
        
        WheelPicker(
            items = minuteItems,
            initialIndex = minute,
            onItemSelected = { minute = it },
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    items: List<String>,
    initialIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    
    val selectedIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) return@derivedStateOf initialIndex
            
            val center = layoutInfo.viewportStartOffset + (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 2
            val centerItem = visibleItems.minByOrNull { Math.abs((it.offset + it.size / 2) - center) }
            centerItem?.index ?: initialIndex 
        }
    }
    
    LaunchedEffect(selectedIndex, listState.isScrollInProgress) {
        if (!listState.isScrollInProgress && selectedIndex in items.indices) {
            onItemSelected(selectedIndex)
        }
    }

    val density = androidx.compose.ui.platform.LocalDensity.current
    val itemHeightPx = remember(density) { with(density) { 40.dp.toPx() } }

    LaunchedEffect(initialIndex) {
        if (initialIndex != selectedIndex) {
            val pixelDiff = (initialIndex - selectedIndex) * itemHeightPx
            listState.animateScrollBy(
                pixelDiff,
                androidx.compose.animation.core.tween(durationMillis = 800, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            )
            listState.animateScrollToItem(initialIndex)
        }
    }

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior,
        modifier = modifier.height(180.dp),
        contentPadding = PaddingValues(vertical = 70.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(items.size) { index ->
            Box(
                modifier = Modifier.height(40.dp).fillMaxWidth().graphicsLayer {
                    val layoutInfo = listState.layoutInfo
                    val visibleItems = layoutInfo.visibleItemsInfo
                    val center = layoutInfo.viewportStartOffset + (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 2
                    val itemInfo = visibleItems.find { it.index == index }
                    if (itemInfo != null) {
                        val itemCenter = itemInfo.offset + itemInfo.size / 2f
                        val distance = Math.abs(itemCenter - center)
                        val normalized = (1f - (distance / 120f)).coerceIn(0f, 1f)
                        scaleX = 0.8f + (normalized * 0.2f)
                        scaleY = 0.8f + (normalized * 0.2f)
                        alpha = 0.4f + (normalized * 0.6f)
                    } else {
                        alpha = 0f
                    }
                },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = items[index],
                    fontSize = 36.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun MissionItemRow(
    title: String,
    iconResId: Int,
    onClick: () -> Unit,
    isPremium: Boolean = false,
    onPremiumClick: (() -> Unit)? = null
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bgColor = if (isPressed) Color(0xFF6200EA).copy(alpha = 0.15f) else Color.Transparent
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .clickable(interactionSource = interactionSource, indication = null) {
                if (isPremium && onPremiumClick != null) {
                    onPremiumClick()
                } else {
                    onClick()
                }
            }
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF2A2A2A)),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = iconResId),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.weight(1f))
        if (isPremium) {
            val gradientBrush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Color(0xFF6200EA), Color(0xFF2962FF))
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF2A2A2A))
                    .border(1.dp, gradientBrush, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PRO",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        } else {
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color(0xFF444444))
        }
    }
}

@Composable
fun LiveClockHeader() {
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTime = System.currentTimeMillis()
        }
    }
    
    val timeFormat = SimpleDateFormat("hh:mm", Locale.getDefault())
    val amPmFormat = SimpleDateFormat("a", Locale.getDefault())
    val dateFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    
    val dateObj = Date(currentTime)
    val timeStr = timeFormat.format(dateObj)
    val amPmStr = amPmFormat.format(dateObj)
    val dateStr = dateFormat.format(dateObj)

    val neonOrange = com.example.mathalarm.ui.theme.NeonOrange
    val neonMint = com.example.mathalarm.ui.theme.NeonMintGreen

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.drawBehind {
                val radius = size.height * 0.6f
                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        color = neonOrange.copy(alpha = 0.5f).toArgb()
                        maskFilter = BlurMaskFilter(100f, BlurMaskFilter.Blur.NORMAL)
                    }
                    drawCircle(size.width * 0.25f, size.height / 2, radius, paint)
                }
                
                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        color = neonMint.copy(alpha = 0.5f).toArgb()
                        maskFilter = BlurMaskFilter(100f, BlurMaskFilter.Blur.NORMAL)
                    }
                    drawCircle(size.width * 0.75f, size.height / 2, radius, paint)
                }
            }
        ) {
            Text(
                text = timeStr,
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = amPmStr,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = dateStr,
            fontSize = 16.sp,
            color = Color.LightGray
        )
    }
}
