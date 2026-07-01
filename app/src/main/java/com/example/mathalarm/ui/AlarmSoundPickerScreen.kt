package com.example.mathalarm.ui

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmSoundPickerScreen(
    currentSoundName: String,
    currentSoundUri: String?,
    onSoundSelected: (String, String?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var tempSoundName by remember { mutableStateOf(currentSoundName) }
    var tempSoundUri by remember { mutableStateOf(currentSoundUri) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val categories = listOf("All", "Animal", "Funny", "Morning", "Nature", "War", "Device")

    val ringtoneData = mapOf(
        "Animal" to listOf(
            Pair("Cartoon Kitty Begging Meow", "android.resource://${context.packageName}/raw/animal_cartoon_kitty_begging_meow"),
            Pair("Flock Of Wild Geese", "android.resource://${context.packageName}/raw/animal_flock_of_wild_geese"),
            Pair("Giant Dog Aggressive Growl", "android.resource://${context.packageName}/raw/animal_giant_dog_aggressive_growl"),
            Pair("Horde Of Barking Dogs", "android.resource://${context.packageName}/raw/animal_horde_of_barking_dogs"),
            Pair("Horse Fast Gallop On A Concrete Surface", "android.resource://${context.packageName}/raw/animal_horse_fast_gallop_on_a_concrete_surface"),
            Pair("Little Birds Singing In The Trees", "android.resource://${context.packageName}/raw/animal_little_birds_singing_in_the_trees"),
            Pair("Pig Grunting", "android.resource://${context.packageName}/raw/animal_pig_grunting"),
            Pair("Rooster Crowing In The Morning", "android.resource://${context.packageName}/raw/animal_rooster_crowing_in_the_morning"),
            Pair("Wolf Howling", "android.resource://${context.packageName}/raw/animal_wolf_howling"),
            Pair("Wolves At Scary Forest", "android.resource://${context.packageName}/raw/animal_wolves_at_scary_forest")
        ),
        "Funny" to listOf(
            Pair("Cartoon Failure Piano", "android.resource://${context.packageName}/raw/funny_cartoon_failure_piano"),
            Pair("Cartoon Laugh Voice", "android.resource://${context.packageName}/raw/funny_cartoon_laugh_voice"),
            Pair("Crowd Laugh", "android.resource://${context.packageName}/raw/funny_crowd_laugh"),
            Pair("Falling Male Scream", "android.resource://${context.packageName}/raw/funny_falling_male_scream"),
            Pair("Funny Squeaky Toy Hits", "android.resource://${context.packageName}/raw/funny_funny_squeaky_toy_hits"),
            Pair("Laughing Cartoon Creature", "android.resource://${context.packageName}/raw/funny_laughing_cartoon_creature"),
            Pair("Long Pop", "android.resource://${context.packageName}/raw/funny_long_pop"),
            Pair("Sad Game Over Trombone", "android.resource://${context.packageName}/raw/funny_sad_game_over_trombone"),
            Pair("Small Crowd Laugh And Applause", "android.resource://${context.packageName}/raw/funny_small_crowd_laugh_and_applause")
        ),
        "Morning" to listOf(
            Pair("Birds Chirping Near The River", "android.resource://${context.packageName}/raw/morning_birds_chirping_near_the_river"),
            Pair("Farm Animals In The Morning", "android.resource://${context.packageName}/raw/morning_farm_animals_in_the_morning"),
            Pair("Little Birds Singing In The Trees", "android.resource://${context.packageName}/raw/morning_little_birds_singing_in_the_trees"),
            Pair("Morning Sound In A Garden", "android.resource://${context.packageName}/raw/morning_morning_sound_in_a_garden"),
            Pair("Rooster Crowing In The Morning", "android.resource://${context.packageName}/raw/morning_rooster_crowing_in_the_morning"),
            Pair("Short Rooster Crowing", "android.resource://${context.packageName}/raw/morning_short_rooster_crowing"),
            Pair("Urban Ambient Sound", "android.resource://${context.packageName}/raw/morning_urban_ambient_sound")
        ),
        "Nature" to listOf(
            Pair("Breeze Through The Trees", "android.resource://${context.packageName}/raw/nature_breeze_through_the_trees"),
            Pair("Cockatoo Bird Squawk", "android.resource://${context.packageName}/raw/nature_cockatoo_bird_squawk"),
            Pair("Heavy Rain", "android.resource://${context.packageName}/raw/nature_heavy_rain"),
            Pair("Heavy Rain And Thunder In Background", "android.resource://${context.packageName}/raw/nature_heavy_rain_and_thunder_in_background"),
            Pair("Heavy Rain Drops", "android.resource://${context.packageName}/raw/nature_heavy_rain_drops"),
            Pair("Light Rain Loop", "android.resource://${context.packageName}/raw/nature_light_rain_loop"),
            Pair("Strong Wild Wind In A Storm", "android.resource://${context.packageName}/raw/nature_strong_wild_wind_in_a_storm"),
            Pair("Thunderstorm Background Sound", "android.resource://${context.packageName}/raw/nature_thunderstorm_background_sound"),
            Pair("Thunderstorm In The Forest", "android.resource://${context.packageName}/raw/nature_thunderstorm_in_the_forest"),
            Pair("Wolves At Scary Forest", "android.resource://${context.packageName}/raw/nature_wolves_at_scary_forest")
        ),
        "War" to listOf(
            Pair("Bomb Drop Impact", "android.resource://${context.packageName}/raw/war_bomb_drop_impact"),
            Pair("Cinematic Riser Helicopter Engine", "android.resource://${context.packageName}/raw/war_cinematic_riser_helicopter_engine"),
            Pair("Drums Of War Call", "android.resource://${context.packageName}/raw/war_drums_of_war_call"),
            Pair("Epic Impact Afar Explosion", "android.resource://${context.packageName}/raw/war_epic_impact_afar_explosion"),
            Pair("Explosion In Battle", "android.resource://${context.packageName}/raw/war_explosion_in_battle"),
            Pair("Horn Suspense Transition", "android.resource://${context.packageName}/raw/war_horn_suspense_transition"),
            Pair("Warfare Horn Trailer Hit", "android.resource://${context.packageName}/raw/war_warfare_horn_trailer_hit")
        )
    )

    fun playSound(uriStr: String?) {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        if (uriStr != null) {
            try {
                mediaPlayer = MediaPlayer.create(context, Uri.parse(uriStr))
                mediaPlayer?.start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            // Need to persist permission across reboots if it's a document uri
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // Ignore if not a document uri that supports persistable permissions
            }
            tempSoundName = "Custom Music"
            tempSoundUri = uri.toString()
            playSound(tempSoundUri)
            showBottomSheet = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alarm sound", fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showBottomSheet = true },
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.LibraryMusic, contentDescription = "Add custom sound", tint = androidx.compose.material3.MaterialTheme.colorScheme.background)
            }
        },
        bottomBar = {
            Box(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Button(
                    onClick = { 
                        mediaPlayer?.stop()
                        onSoundSelected(tempSoundName, tempSoundUri) 
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp).background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary)),
                        shape = RoundedCornerShape(24.dp)
                    ),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues()
                ) {
                    Text("Select", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else Color(0xFF2C2C2C))
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.background else Color.LightGray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
            
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                val listToDisplay = if (selectedCategory == "Device") {
                    val customList = mutableListOf(Pair("Default", null as String?))
                    if (currentSoundName == "Custom Music" && currentSoundUri != null) {
                        customList.add(Pair("Custom Music", currentSoundUri))
                    }
                    customList
                } else if (selectedCategory == "All") {
                    ringtoneData.values.flatten()
                } else {
                    ringtoneData[selectedCategory] ?: emptyList()
                }

                items(listToDisplay) { sound ->
                    val isSelected = tempSoundName == sound.first
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                tempSoundName = sound.first
                                tempSoundUri = sound.second
                                playSound(tempSoundUri)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSelected) Color(0xFF2C2C2C) else Color.Transparent)
                            .padding(8.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF29B6F6))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = sound.first,
                            color = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else Color.LightGray,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                    Text("Add my own", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 24.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .background(Color(0xFF2C2C2C))
                            .clickable { filePickerLauncher.launch("audio/*") }
                            .padding(20.dp)
                    ) {
                        Icon(Icons.Filled.Folder, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Select music file", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
                    }
                    
                    Divider(color = Color(0xFF444444), thickness = 1.dp)
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                            .background(Color(0xFF2C2C2C))
                            .clickable { 
                                // Placeholder for record functionality
                                showBottomSheet = false
                            }
                            .padding(20.dp)
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Record (Coming Soon)", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
