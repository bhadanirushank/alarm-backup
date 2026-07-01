package com.example.mathalarm

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.animation.Crossfade
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.mathalarm.ui.AlarmScreenContent
import com.example.mathalarm.ui.StopwatchScreen
import com.example.mathalarm.ui.TimerScreen
import com.example.mathalarm.ui.WorldClockScreen
import com.example.mathalarm.ui.AccountScreen
import com.example.mathalarm.ui.theme.MathAlarmTheme
import com.example.mathalarm.viewmodel.AlarmViewModel
import com.example.mathalarm.viewmodel.StopwatchViewModel
import com.example.mathalarm.viewmodel.TimerViewModel
import com.example.mathalarm.viewmodel.AccountViewModel
import com.example.mathalarm.viewmodel.SettingsViewModel
import com.example.mathalarm.ui.components.BannerAd
import com.google.android.gms.ads.MobileAds
import com.example.mathalarm.util.InterstitialAdManager
import com.example.mathalarm.data.PremiumManager

class MainActivity : ComponentActivity() {

    private val alarmViewModel: AlarmViewModel by viewModels()
    private val stopwatchViewModel: StopwatchViewModel by viewModels()
    private val timerViewModel: TimerViewModel by viewModels()
    private val worldClockViewModel: com.example.mathalarm.viewmodel.WorldClockViewModel by viewModels()
    private val accountViewModel: AccountViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val postNotificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.POST_NOTIFICATIONS] ?: false
        } else true
        
        if (!postNotificationsGranted) {
            Toast.makeText(this, "Notification permission is required for alarms", Toast.LENGTH_SHORT).show()
        }
    }

    private lateinit var premiumManager: PremiumManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        MobileAds.initialize(this) {}
        val interstitialAdManager = InterstitialAdManager(this)
        premiumManager = PremiumManager(this)
        
        requestPermissions()

        setContent {
            val isPremium by premiumManager.isPremium.collectAsState()
            val userProfile by accountViewModel.userProfile.collectAsState()


            LaunchedEffect(userProfile) {
                if (userProfile == null && isPremium) {
                    premiumManager.setPremiumStatus(false)
                }
            }

            MathAlarmTheme {
                MainScreen(
                    alarmViewModel = alarmViewModel, 
                    stopwatchViewModel = stopwatchViewModel, 
                    timerViewModel = timerViewModel, 
                    worldClockViewModel = worldClockViewModel, 
                    accountViewModel = accountViewModel,
                    settingsViewModel = settingsViewModel,
                    premiumManager = premiumManager,
                    isPremium = isPremium,
                    onShowInterstitial = { 
                        // Interstitial ad temporarily removed
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (com.example.mathalarm.service.AlarmService.isRunning) {
            val intent = if (com.example.mathalarm.service.AlarmService.isTimerRing) {
                android.content.Intent(this, com.example.mathalarm.TimerRingActivity::class.java)
            } else {
                android.content.Intent(this, com.example.mathalarm.MathActivity::class.java).apply {
                    putExtra("ALARM_ID", com.example.mathalarm.service.AlarmService.currentAlarmId)
                    putExtra("MISSIONS", com.example.mathalarm.service.AlarmService.currentMissions)
                }
            }
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
        }
    }

    private fun requestPermissions() {
        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SCHEDULE_EXACT_ALARM) != PackageManager.PERMISSION_GRANTED) {
                // Not requesting runtime as users must allow in settings manually, but keeping logic
            }
        }
        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    alarmViewModel: AlarmViewModel,
    stopwatchViewModel: StopwatchViewModel,
    timerViewModel: TimerViewModel,
    worldClockViewModel: com.example.mathalarm.viewmodel.WorldClockViewModel,
    accountViewModel: AccountViewModel,
    settingsViewModel: SettingsViewModel,
    premiumManager: PremiumManager,
    isPremium: Boolean,
    onShowInterstitial: () -> Unit = {}
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showAddSheet by remember { mutableStateOf(false) }
    var alarmSelectionMode by remember { mutableStateOf(false) }
    
    val navItems = listOf(
        Triple("Alarms", Icons.Filled.Alarm, Icons.Outlined.Alarm),
        Triple("Timer", Icons.Filled.HourglassBottom, Icons.Outlined.HourglassBottom),
        Triple("Stopwatch", Icons.Filled.Timer, Icons.Outlined.Timer),
        Triple("Settings", Icons.Filled.Person, Icons.Outlined.Person)
    )

    val gradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(Color(0xFF6200EA), Color(0xFF2962FF))
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(com.example.mathalarm.ui.theme.MatteCharcoalBackground)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 90.dp) // Leave space for floating nav bar
            ) {
                when (selectedTabIndex) {
                    0 -> AlarmScreenContent(
                        viewModel = alarmViewModel, 
                        premiumManager = premiumManager, 
                        accountViewModel = accountViewModel, 
                        onAlarmSaved = onShowInterstitial,
                        externalShowAddSheet = showAddSheet,
                        onExternalAddSheetDismiss = { showAddSheet = false },
                        onSelectionModeChange = { alarmSelectionMode = it }
                    )
                    1 -> TimerScreen(timerViewModel)
                    2 -> StopwatchScreen(stopwatchViewModel)
                    3 -> AccountScreen(accountViewModel, settingsViewModel, premiumManager, isPremium)
                }
            }

            // Custom Floating Navigation Pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .height(64.dp)
                    .graphicsLayer {
                        shadowElevation = 24f
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp)
                        spotShadowColor = Color(0x66000000)
                        ambientShadowColor = Color(0x66000000)
                        clip = true
                    }
                    .background(com.example.mathalarm.ui.theme.GlassmorphicNav)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEachIndexed { index, item ->
                        val isSelected = selectedTabIndex == index
                        val color = if (isSelected) com.example.mathalarm.ui.theme.PlayfulMint else com.example.mathalarm.ui.theme.PlayfulTextMuted
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                    indication = null
                                ) { selectedTabIndex = index },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.second else item.third,
                                contentDescription = item.first,
                                tint = color,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.first,
                                fontSize = 10.sp,
                                color = color,
                                fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Central Overlapping FAB
            if (selectedTabIndex == 0 && !alarmSelectionMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 56.dp) // Aligns perfectly to overlap the top center of the nav pill
                        .size(64.dp)
                        .graphicsLayer {
                            shadowElevation = 32f
                            shape = androidx.compose.foundation.shape.CircleShape
                            spotShadowColor = com.example.mathalarm.ui.theme.NeonMintGreen
                            ambientShadowColor = com.example.mathalarm.ui.theme.NeonMintGreen
                            clip = false
                        }
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(com.example.mathalarm.ui.theme.NeonMintGreen)
                        .clickable { showAddSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Add, 
                        contentDescription = "Add Alarm", 
                        tint = com.example.mathalarm.ui.theme.MatteCharcoalBackground,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}
