package com.example.mathalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mathalarm.R
import com.example.mathalarm.data.HouseholdItemsRegistry

val householdItems = HouseholdItemsRegistry.getAllItems()

@Composable
fun ItemHuntSetupScreen(
    initialTargetData: String?,
    onComplete: (String?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedIds by remember(initialTargetData) { 
        mutableStateOf(
            initialTargetData?.split(",")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
        )
    }
    
    var showGrid by remember { mutableStateOf(false) }

    if (showGrid) {
        val categoryListState = androidx.compose.foundation.lazy.rememberLazyListState()
        val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
        val coroutineScope = rememberCoroutineScope()
        var isProgrammaticScroll by remember { mutableStateOf(false) }
        
        val filteredCategories = remember { HouseholdItemsRegistry.categories.filter { it.id != "all" } }
        val categoryIndices = remember(filteredCategories) {
            val indices = mutableMapOf<String, Int>()
            var currentIndex = 0
            filteredCategories.forEach { category ->
                indices[category.name] = currentIndex
                currentIndex += 1 + category.items.size
            }
            indices
        }

        var selectedCategory by remember { mutableStateOf(filteredCategories.firstOrNull()?.name ?: "") }

        LaunchedEffect(gridState.firstVisibleItemIndex) {
            if (!isProgrammaticScroll) {
                var cat = filteredCategories.firstOrNull()?.name ?: ""
                for ((name, index) in categoryIndices) {
                    if (gridState.firstVisibleItemIndex >= index) {
                        cat = name
                    }
                }
                selectedCategory = cat
            }
        }

        LaunchedEffect(selectedCategory) {
            val index = filteredCategories.indexOfFirst { it.name == selectedCategory }
            if (index >= 0) {
                categoryListState.animateScrollToItem(index)
            }
        }
        
        Column(modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp), 
                horizontalArrangement = Arrangement.SpaceBetween, 
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Cancel", 
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, 
                    fontSize = 16.sp, 
                    modifier = Modifier.clickable { showGrid = false }.padding(8.dp)
                )
                Text("Select items", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                Text(
                    "OK", 
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, 
                    fontSize = 16.sp, 
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { showGrid = false }.padding(8.dp)
                )
            }

            androidx.compose.foundation.lazy.LazyRow(
                state = categoryListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    count = filteredCategories.size
                ) { index ->
                    val category = filteredCategories[index]
                    val isChipSelected = selectedCategory == category.name
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isChipSelected) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else androidx.compose.material3.MaterialTheme.colorScheme.surface)
                            .clickable { 
                                selectedCategory = category.name 
                                coroutineScope.launch {
                                    try {
                                        isProgrammaticScroll = true
                                        categoryIndices[category.name]?.let { idx ->
                                            gridState.animateScrollToItem(idx)
                                        }
                                    } finally {
                                        isProgrammaticScroll = false
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            category.name,
                            color = if (isChipSelected) androidx.compose.material3.MaterialTheme.colorScheme.background else androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            val allItems = HouseholdItemsRegistry.categories.find { it.id == "all" }?.items ?: emptyList()
            val isAllSelected = selectedIds.size == allItems.size && allItems.isNotEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (isAllSelected) {
                            selectedIds = emptySet()
                        } else {
                            selectedIds = allItems.map { it.id }.toSet()
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(if (isAllSelected) 0.dp else 1.dp, Color.Gray, RoundedCornerShape(4.dp))
                        .background(if (isAllSelected) Color(0xFF00C4FF) else Color.Transparent, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAllSelected) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.background, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("All (${allItems.size})", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                state = gridState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                HouseholdItemsRegistry.categories.filter { it.id != "all" }.forEach { category ->
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                        Text(
                            category.name,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                    }
                    items(category.items) { item ->
                        val isSelected = selectedIds.contains(item.id)
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    val newSet = selectedIds.toMutableSet()
                                    if (isSelected) newSet.remove(item.id) else newSet.add(item.id)
                                    selectedIds = newSet
                                }
                                .padding(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .size(18.dp)
                                    .border(if (isSelected) 0.dp else 1.dp, Color.Gray, RoundedCornerShape(4.dp))
                                    .background(if (isSelected) Color(0xFF00C4FF) else Color.Transparent, RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.background, modifier = Modifier.size(14.dp))
                                }
                            }
                            
                            Box(modifier = Modifier.align(Alignment.Center).padding(bottom = 12.dp)) {
                                if (item.emoji.isNotEmpty()) {
                                    Text(item.emoji, fontSize = 40.sp, textAlign = TextAlign.Center)
                                } else if (item.iconResId != null) {
                                    androidx.compose.foundation.Image(
                                        painter = painterResource(id = item.iconResId),
                                        contentDescription = item.name,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }
                            
                            Text(
                                item.name,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
        return
    }

    // Intro Screen
    Column(modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = 24.dp, vertical = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(28.dp))
            }
            Text("Household Item Hunt", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            "Find the item on screen to turn off\nthe alarm",
            color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            AndroidView(
                factory = { ctx ->
                    android.widget.VideoView(ctx).apply {
                        setVideoURI(android.net.Uri.parse("android.resource://${ctx.packageName}/${R.raw.sample_loop}"))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                },
                modifier = Modifier.size(200.dp)
            )
        }

        Text(
            "Don't have it? Pick again for a new item!",
            color = Color.Gray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF1E1E1E))
                .clickable { showGrid = true }
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Select items", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${selectedIds.size} items", 
                    color = Color(0xFF00C4FF), 
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Filled.ChevronRight, contentDescription = "Edit", tint = Color(0xFF00C4FF))
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 32.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = {
                    if (selectedIds.isNotEmpty()) {
                        val tempConfig = com.example.mathalarm.data.MissionConfig(
                            type = com.example.mathalarm.data.ChallengeType.ITEM_HUNT,
                            repeatCount = 1,
                            targetData = selectedIds.joinToString(",")
                        )
                        val intent = android.content.Intent(context, com.example.mathalarm.MathActivity::class.java).apply {
                            putExtra("MISSIONS", com.example.mathalarm.data.Converters().fromMissionList(listOf(tempConfig)))
                            putExtra("IS_PREVIEW", true)
                        }
                        context.startActivity(intent)
                    } else {
                        android.widget.Toast.makeText(context, "Please select at least one item to preview", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(32.dp)
            ) {
                Text("Preview", color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
            }
            Button(
                onClick = {
                    if (selectedIds.isNotEmpty()) {
                        onComplete(selectedIds.joinToString(","))
                    } else {
                        android.widget.Toast.makeText(context, "Please select at least one item to save", android.widget.Toast.LENGTH_SHORT).show()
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
