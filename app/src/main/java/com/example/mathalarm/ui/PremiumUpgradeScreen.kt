package com.example.mathalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mathalarm.data.PremiumManager

val ScreenBgColor = Color(0xFF070B14)
val RowColor = Color(0xFF0E1420)
val CardColor = Color(0xFF131A2C)
val CardBorderColor = Color(0xFF253046)
val RedHighlight = Color(0xFFFF3366)
val GreenCheck = Color(0xFF6EDD95)
val GreyCross = Color(0xFF8A93A6)
val DividerColor = Color(0xFF1E2A40)
val PillGreenBg = Color(0xFF0A2E20)
val PillGreenText = Color(0xFF6EDD95)
val UnselectedCheckBg = Color(0xFF424B5C)

@Composable
fun PremiumUpgradeScreen(
    premiumManager: PremiumManager,
    isUserSignedIn: Boolean,
    onClose: () -> Unit
) {
    var selectedPlan by remember { mutableStateOf("Lifetime") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ScreenBgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.Gray)
                }
            }
            
            // Top Header Section
            Box(
                modifier = Modifier
                    .background(Color(0xFF0B211E), RoundedCornerShape(24.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = GreenCheck, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Most Popular Choice: Yearly Plan", color = GreenCheck, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Unlock Your Full Potential",
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Choose the plan that fits your journey and\naccess premium features without limits.",
                color = Color.LightGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Stacked Cards
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Free Card
                PlanCard(
                    title = "Free",
                    subtitle = "For comparison",
                    isSubtitlePill = false,
                    price = "₹0",
                    interval = "/month",
                    oldPrice = null,
                    yearlyTotal = "",
                    isSelected = false,
                    isCheckOutline = true,
                    onClick = { /* Non-selectable */ }
                )
                
                // Monthly Card
                PlanCard(
                    title = "Monthly",
                    subtitle = "No free trial included",
                    isSubtitlePill = false,
                    price = "₹160.00",
                    interval = "/month",
                    oldPrice = null,
                    yearlyTotal = "₹1,920 /year",
                    isSelected = selectedPlan == "Monthly",
                    onClick = { selectedPlan = "Monthly" }
                )
                
                // Yearly Card
                PlanCard(
                    title = "Yearly",
                    subtitle = "7-day free trial",
                    isSubtitlePill = true,
                    price = "₹114",
                    interval = "/month",
                    oldPrice = "₹1,920",
                    yearlyTotal = "₹1,360.00 /year",
                    isSelected = selectedPlan == "Yearly",
                    onClick = { selectedPlan = "Yearly" }
                )
                
                // Lifetime Card
                PlanCard(
                    title = "Lifetime",
                    subtitle = "Pay once, use forever",
                    isSubtitlePill = false,
                    price = "₹3,269.00",
                    interval = "",
                    oldPrice = null,
                    yearlyTotal = "",
                    isSelected = selectedPlan == "Lifetime",
                    onClick = { selectedPlan = "Lifetime" }
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Spacer(modifier = Modifier.height(32.dp))
            
            val tableScrollState = rememberScrollState()
            
            // Headers Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Features", 
                    color = Color.LightGray, 
                    fontSize = 16.sp, 
                    fontWeight = FontWeight.Bold, 
                    modifier = Modifier.padding(start = 12.dp).width(168.dp)
                )
                
                // Mapping circles (Scrollable)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(tableScrollState),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.width(290.dp), // 80 + 70 + 70 + 70
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Free Circle (80.dp col)
                        Box(modifier = Modifier.width(80.dp), contentAlignment = Alignment.Center) {
                            Box(modifier = Modifier.size(24.dp).border(1.5.dp, UnselectedCheckBg, CircleShape))
                        }
                        // Monthly Check (70.dp col)
                        Box(modifier = Modifier.width(70.dp), contentAlignment = Alignment.Center) {
                            CheckmarkCircle(isSelected = selectedPlan == "Monthly")
                        }
                        // Yearly Check (70.dp col)
                        Box(modifier = Modifier.width(70.dp), contentAlignment = Alignment.Center) {
                            CheckmarkCircle(isSelected = selectedPlan == "Yearly")
                        }
                        // Lifetime Check (70.dp col)
                        Box(modifier = Modifier.width(70.dp), contentAlignment = Alignment.Center) {
                            CheckmarkCircle(isSelected = selectedPlan == "Lifetime")
                        }
                    }
                }
            }
            
            // Feature Table Body
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, DividerColor, RoundedCornerShape(24.dp))
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    // Column 1: Features (Sticky left side)
                    Column(modifier = Modifier.width(180.dp).background(RowColor)) {
                        FeatureLabelRow("Ads", "Limited (Some ads)", Icons.Filled.Block, Color.Red)
                        FeatureLabelRow("Steps Task", "Limited (5 tasks/day)", Icons.Filled.DirectionsWalk, GreenCheck)
                        FeatureLabelRow("Item Hunt", "Limited (3 hunts/day)", Icons.Filled.Search, Color(0xFF9D4EDD))
                        FeatureLabelRow("Early Access", "Not included", Icons.Filled.FlashOn, Color(0xFF00B4D8))
                        FeatureLabelRow("Custom Ring", "Not included", Icons.Filled.Audiotrack, Color(0xFFFFD166))
                    }
                    
                    // Columns 2-5: Scrollable right side
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(tableScrollState)
                    ) {
                        Row(modifier = Modifier.width(290.dp)) {
                            // Column 2: Free Limits
                            Column(modifier = Modifier.width(80.dp).background(RowColor).border(0.5.dp, DividerColor)) {
                                FreeFeatureCell("Limited")
                                FreeFeatureCell("Limited")
                                FreeFeatureCell("Limited")
                                FreeFeatureCellWithCross()
                                FreeFeatureCellWithCross()
                            }
                            
                            // Column 3: Monthly Checks
                            TableCheckColumn(modifier = Modifier.width(70.dp).background(RowColor).border(0.5.dp, DividerColor), features = listOf(true, true, true, false, false))
                            
                            // Column 4: Yearly Checks
                            TableCheckColumn(modifier = Modifier.width(70.dp).background(RowColor).border(0.5.dp, DividerColor), features = listOf(true, true, true, true, false))
                            
                            // Column 5: Lifetime Checks
                            TableCheckColumn(modifier = Modifier.width(70.dp).background(RowColor).border(0.5.dp, DividerColor), features = listOf(true, true, true, true, true))
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Footer
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Security, contentDescription = "Secure", tint = GreyCross, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Secure payment • Cancel anytime • No hidden fees", color = GreyCross, fontSize = 11.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Checkout Button
            Button(
                onClick = { 
                    if (isUserSignedIn) {
                        premiumManager.setPremiumStatus(true)
                        onClose()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUserSignedIn) RedHighlight else Color.DarkGray,
                    contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                )
            ) {
                if (isUserSignedIn) {
                    Text("Checkout - $selectedPlan", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text("Sign in to Checkout", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PlanCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    isSubtitlePill: Boolean,
    price: String,
    interval: String,
    oldPrice: String?,
    yearlyTotal: String,
    isSelected: Boolean,
    isCheckOutline: Boolean = false,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) RedHighlight else CardBorderColor
    val borderWidth = if (isSelected) 2.dp else 1.dp
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CardColor)
            .border(borderWidth, borderColor, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkmark
            if (isCheckOutline) {
                Box(modifier = Modifier.size(24.dp).border(1.5.dp, UnselectedCheckBg, CircleShape))
            } else {
                CheckmarkCircle(isSelected = isSelected)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Title & Subtitle (Left Side)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    if (isSubtitlePill) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(PillGreenBg, RoundedCornerShape(24.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = subtitle,
                                color = PillGreenText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                if (!isSubtitlePill && subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        color = GreyCross,
                        fontSize = 12.sp
                    )
                }
            }
            
            // Pricing (Right Side)
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = price,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (interval.isNotEmpty()) {
                        Text(
                            text = " $interval",
                            color = GreyCross,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
                
                if (yearlyTotal.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (oldPrice != null) {
                            Text(
                                text = oldPrice,
                                color = GreyCross,
                                fontSize = 12.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = yearlyTotal,
                            color = GreyCross,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CheckmarkCircle(isSelected: Boolean) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (isSelected) RedHighlight else UnselectedCheckBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.onBackground else Color(0xFF2B3344),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun FeatureLabelRow(title: String, subtitle: String, icon: ImageVector, iconTint: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(0.5.dp, DividerColor),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, color = GreyCross, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
fun FreeFeatureCell(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(0.5.dp, DividerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = GreyCross, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun FreeFeatureCellWithCross() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(0.5.dp, DividerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Close, contentDescription = "No", tint = GreyCross, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun TableCheckColumn(modifier: Modifier, features: List<Boolean>) {
    Column(modifier = modifier) {
        features.forEach { hasFeature ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .border(0.5.dp, DividerColor),
                contentAlignment = Alignment.Center
            ) {
                if (hasFeature) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(GreenCheck),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = "Yes", tint = androidx.compose.material3.MaterialTheme.colorScheme.background, modifier = Modifier.size(16.dp))
                    }
                } else {
                    Icon(Icons.Filled.Close, contentDescription = "No", tint = GreyCross, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumUpgradeBottomSheet(
    onDismissRequest: () -> Unit,
    onGoProClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val gradientBrush = androidx.compose.ui.graphics.Brush.linearGradient(
        colors = listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary, androidx.compose.material3.MaterialTheme.colorScheme.secondary)
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // The Premium Accent (Top Edge)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(gradientBrush)
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            // Iconography
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Premium",
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer(alpha = 0.99f)
                        .drawWithCache {
                            onDrawWithContent {
                                drawContent()
                                drawRect(gradientBrush, blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop)
                            }
                        },
                    tint = Color.Unspecified
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Typography
            Text(
                text = "Wake up sharper.",
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Premium members wake up 30% faster using advanced cognitive challenges.",
                color = Color.Gray,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp),
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Call to Action (Buttons)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(56.dp)
                    .clip(CircleShape)
                    .background(gradientBrush)
                    .clickable { onGoProClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Go Pro",
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onDismissRequest,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Maybe Later",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
