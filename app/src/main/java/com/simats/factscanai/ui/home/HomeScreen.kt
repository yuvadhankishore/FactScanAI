package com.simats.factscanai.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class HomeTab {
    HOME,
    HISTORY,
    SAVED,
    PROFILE
}

data class AnalysisItem(
    val id: String,
    val publisher: String,
    val headline: String,
    val isReal: Boolean,
    val confidence: Int,
    val timestamp: String,
    val isSaved: Boolean = false,
    val summary: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToUrl: () -> Unit = {},
    onNavigateToUpload: () -> Unit = {},
    onNavigateToAnalyze: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(HomeTab.HOME) }
    var showInsightsFromProfile by remember { mutableStateOf(false) }

    // Analysis Modal Sheet State
    var showAnalyzeSheet by remember { mutableStateOf(false) }
    var selectedAnalysisDetail by remember { mutableStateOf<AnalysisItem?>(null) }

    // Initial recent analysis items
    val recentAnalyses = remember {
        mutableStateOf(
            listOf(
                AnalysisItem(
                    id = "1",
                    publisher = "NASA - science.nasa.gov",
                    headline = "NASA confirms 2024 was the warmest year on record",
                    isReal = true,
                    confidence = 94,
                    timestamp = "Today - 9:32 AM",
                    summary = "Data confirmed by global climate tracking stations. Multiple independent satellite records verify temperature anomalies."
                ),
                AnalysisItem(
                    id = "2",
                    publisher = "Forwarded article - unverified publisher",
                    headline = "NASA confirms Earth will go dark for six days in December",
                    isReal = false,
                    confidence = 91,
                    timestamp = "Today - 9:18 AM",
                    summary = "Hoax story re-circulated online. NASA has issued no such solar blackouts statement."
                )
            )
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { tab -> selectedTab = tab }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(durationMillis = 300),
                label = "home_tab_fade"
            ) { tab ->
                when (tab) {
                    HomeTab.HOME -> HomeMainContent(
                        recentList = recentAnalyses.value,
                        onAnalyzeClick = onNavigateToAnalyze,
                        onUrlClick = onNavigateToUrl,
                        onUploadClick = onNavigateToUpload,
                        onViewAllClick = { selectedTab = HomeTab.HISTORY },
                        onItemClick = { item -> selectedAnalysisDetail = item }
                    )
                    HomeTab.HISTORY -> HistoryTabContent(
                        recentList = recentAnalyses.value,
                        onItemClick = { item -> selectedAnalysisDetail = item }
                    )
                    HomeTab.SAVED -> SavedTabContent(
                        savedList = recentAnalyses.value.filter { it.isReal },
                        onItemClick = { item -> selectedAnalysisDetail = item }
                    )
                    HomeTab.PROFILE -> {
                        if (showInsightsFromProfile) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { showInsightsFromProfile = false },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Text(text = "←", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Back to Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                                }
                                InsightsTabContent()
                            }
                        } else {
                            ProfileTabContent(
                                onInsightsClick = { showInsightsFromProfile = true }
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Sheet for Fact Check Analyzer
    if (showAnalyzeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAnalyzeSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            FactCheckAnalyzerSheet(
                onScanComplete = { newItem ->
                    recentAnalyses.value = listOf(newItem) + recentAnalyses.value
                    showAnalyzeSheet = false
                    selectedAnalysisDetail = newItem
                },
                onClose = { showAnalyzeSheet = false }
            )
        }
    }

    // Modal Sheet for Analysis Detail
    if (selectedAnalysisDetail != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedAnalysisDetail = null },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            AnalysisDetailSheet(
                item = selectedAnalysisDetail!!,
                onClose = { selectedAnalysisDetail = null }
            )
        }
    }
}

@Composable
private fun HomeMainContent(
    recentList: List<AnalysisItem>,
    onAnalyzeClick: () -> Unit,
    onUrlClick: () -> Unit,
    onUploadClick: () -> Unit,
    onViewAllClick: () -> Unit,
    onItemClick: (AnalysisItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Greeting Header
        Text(
            text = "Hello, Alex",
            color = Color(0xFF0F172A),
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "A little checking goes a long way.",
            color = Color(0xFF64748B),
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Featured Clarity Toolkit Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A162B)),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "YOUR CLARITY TOOLKIT",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    // Sparkle Icon ✨
                    SparkleIcon()
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Don't just read it.\nCheck it.",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Get an evidence-led perspective in seconds.",
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onAnalyzeClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        ScanFrameIcon()

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Analyze News",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        ArrowRightIcon(color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Quick Action Cards (3 in a row)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionCard(
                icon = { LinkChainIcon() },
                label = "Enter URL",
                modifier = Modifier.weight(1f),
                onClick = onUrlClick
            )

            QuickActionCard(
                icon = { PasteDocIcon() },
                label = "Paste Text",
                modifier = Modifier.weight(1f),
                onClick = onAnalyzeClick
            )

            QuickActionCard(
                icon = { UploadDocIcon() },
                label = "Upload Article",
                modifier = Modifier.weight(1f),
                onClick = onUploadClick
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Your Activity Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your activity",
                color = Color(0xFF0F172A),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "View insights",
                color = Color(0xFF2563EB),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onViewAllClick() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3 Stat Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActivityStatCard(
                value = "120",
                label = "Analyzed",
                modifier = Modifier.weight(1f)
            )

            ActivityStatCard(
                value = "72",
                label = "Likely real",
                modifier = Modifier.weight(1f)
            )

            ActivityStatCard(
                value = "36",
                label = "Flagged fake",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recent Analyses Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent analyses",
                color = Color(0xFF0F172A),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "View all",
                color = Color(0xFF2563EB),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onViewAllClick() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Recent Analyses Cards
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            recentList.forEach { item ->
                RecentAnalysisCard(item = item, onClick = { onItemClick(item) })
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun QuickActionCard(
    icon: @Composable () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = label,
                color = Color(0xFF1E293B),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ActivityStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value,
                color = Color(0xFF0F172A),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = label,
                color = Color(0xFF64748B),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun RecentAnalysisCard(
    item: AnalysisItem,
    onClick: () -> Unit
) {
    val isUncertain = item.confidence < 80
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.publisher,
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                ChevronRightIcon()
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.headline,
                color = Color(0xFF0F172A),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Real / Fake / Uncertain Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            when {
                                isUncertain -> Color(0xFFFEF3C7)
                                item.isReal -> Color(0xFFDCFCE7)
                                else -> Color(0xFFFEE2E2)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when {
                            isUncertain -> "UNCERTAIN"
                            item.isReal -> "REAL"
                            else -> "FAKE"
                        },
                        color = when {
                            isUncertain -> Color(0xFFB45309)
                            item.isReal -> Color(0xFF166534)
                            else -> Color(0xFF991B1B)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${item.confidence}% confidence",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.timestamp,
                color = Color(0xFF94A3B8),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun BottomNavigationBar(
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(width = 1.dp, color = Color(0xFFF1F5F9))
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = { HomeNavIcon(isSelected = selectedTab == HomeTab.HOME) },
                label = "Home",
                isSelected = selectedTab == HomeTab.HOME,
                onClick = { onTabSelected(HomeTab.HOME) }
            )

            BottomNavItem(
                icon = { HistoryNavIcon(isSelected = selectedTab == HomeTab.HISTORY) },
                label = "History",
                isSelected = selectedTab == HomeTab.HISTORY,
                onClick = { onTabSelected(HomeTab.HISTORY) }
            )

            BottomNavItem(
                icon = { SavedNavIcon(isSelected = selectedTab == HomeTab.SAVED) },
                label = "Saved",
                isSelected = selectedTab == HomeTab.SAVED,
                onClick = { onTabSelected(HomeTab.SAVED) }
            )

            BottomNavItem(
                icon = { ProfileNavIcon(isSelected = selectedTab == HomeTab.PROFILE) },
                label = "Profile",
                isSelected = selectedTab == HomeTab.PROFILE,
                onClick = { onTabSelected(HomeTab.PROFILE) }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: @Composable () -> Unit,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) Color(0xFFEFF6FF) else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = label,
            color = if (isSelected) Color(0xFF2563EB) else Color(0xFF64748B),
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

// Fact Check Analyzer Sheet Composable
@Composable
private fun FactCheckAnalyzerSheet(
    onScanComplete: (AnalysisItem) -> Unit,
    onClose: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var isAnalyzing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AI Fact Check Analyzer",
                color = Color(0xFF0F172A),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "✕",
                color = Color(0xFF64748B),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onClose() }
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Paste a news article URL, headline, or claim to verify with AI evidence matching.",
            color = Color(0xFF64748B),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("https://example.com/news or paste text headline...", color = Color(0xFF94A3B8), fontSize = 14.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF8FAFC),
                unfocusedContainerColor = Color(0xFFF8FAFC),
                focusedBorderColor = Color(0xFF2563EB),
                unfocusedBorderColor = Color(0xFFE2E8F0)
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (isAnalyzing) {
            LaunchedEffect(Unit) {
                delay(1800) // Simulate real-time AI scanning delay
                val isReal = !inputText.contains("fake", ignoreCase = true) && !inputText.contains("dark", ignoreCase = true)
                val newItem = AnalysisItem(
                    id = System.currentTimeMillis().toString(),
                    publisher = if (inputText.contains("http")) "Verified Web Source" else "User Submitted Content",
                    headline = if (inputText.isNotBlank()) inputText.take(65) else "New Fact Check Analysis",
                    isReal = isReal,
                    confidence = if (isReal) 96 else 89,
                    timestamp = "Just now",
                    summary = "Verified against trusted international press registries and knowledge graphs."
                )
                onScanComplete(newItem)
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Analyzing evidence & trusted sources...",
                    color = Color(0xFF2563EB),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDBEAFE))
                )
            }
        } else {
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        isAnalyzing = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                enabled = inputText.isNotBlank()
            ) {
                Text(text = "Start Fact Scan", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AnalysisDetailSheet(
    item: AnalysisItem,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Verification Details",
                color = Color(0xFF0F172A),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (item.isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (item.isReal) "VERIFIED REAL" else "FLAGGED FAKE",
                    color = if (item.isReal) Color(0xFF166534) else Color(0xFF991B1B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = item.headline, color = Color(0xFF0F172A), fontSize = 17.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Source: ${item.publisher}", color = Color(0xFF64748B), fontSize = 13.sp)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "AI Credibility Score", color = Color(0xFF475569), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "${item.confidence}% Match Confidence", color = Color(0xFF2563EB), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = item.summary, color = Color(0xFF64748B), fontSize = 13.sp, lineHeight = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
        ) {
            Text(text = "Close", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// Sub Tab Content Composable Pages
@Composable
private fun HistoryTabContent(
    recentList: List<AnalysisItem>,
    onItemClick: (AnalysisItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val sampleHistory = listOf(
        AnalysisItem("1", "NASA · URL analysis", "NASA confirms 2024 was the warmest year on record", true, 96, "Oct 16, 2024 · 10:15 AM", false, "Direct link verified against official NASA Earth science domain."),
        AnalysisItem("2", "Uploaded PDF · 2 pages", "NASA confirms Earth will go dark for six days in December", false, 91, "Oct 15, 2024 · 9:18 AM", false, "The six-day darkness claim has no supporting NASA announcement."),
        AnalysisItem("3", "Neighborhood Notes · local blog", "City plans free public transit next summer", false, 52, "Oct 15, 2024 · 8:58 AM", false, "We found a transit proposal, but no final approval or funding confirmation."),
        AnalysisItem("4", "WHO · URL analysis", "WHO recommends routine childhood vaccination protocols update", true, 94, "Oct 14, 2024 · 4:45 PM", false, "Verified with official World Health Organization portal."),
        AnalysisItem("5", "News post · Web analysis", "One cup of thin tea cures every type of cancer", false, 91, "Oct 14, 2024 · 11:07 AM", false, "Unfounded medical claim without clinical trial verification.")
    )

    val allItems = (recentList + sampleHistory).distinctBy { it.id }
    val filteredItems = allItems.filter { item ->
        val matchesSearch = item.headline.contains(searchQuery, ignoreCase = true) || item.publisher.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "Real" -> item.isReal && item.confidence >= 80
            "Fake" -> !item.isReal && item.confidence >= 80
            "Uncertain" -> item.confidence < 80
            else -> true
        }
        matchesSearch && matchesFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Row: Title + Filter/Action Icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Analysis History", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Your checks, all in one place", color = Color(0xFF64748B), fontSize = 13.sp)
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    drawLine(color = Color(0xFF334155), start = Offset(2f, 4.dp.toPx()), end = Offset(size.width - 2f, 4.dp.toPx()), strokeWidth = 2f, cap = StrokeCap.Round)
                    drawLine(color = Color(0xFF334155), start = Offset(4.dp.toPx(), 8.dp.toPx()), end = Offset(size.width - 4.dp.toPx(), 8.dp.toPx()), strokeWidth = 2f, cap = StrokeCap.Round)
                    drawLine(color = Color(0xFF334155), start = Offset(6.dp.toPx(), 12.dp.toPx()), end = Offset(size.width - 6.dp.toPx(), 12.dp.toPx()), strokeWidth = 2f, cap = StrokeCap.Round)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search analysis", color = Color(0xFF94A3B8)) },
            leadingIcon = {
                Canvas(modifier = Modifier.size(16.dp)) {
                    drawCircle(color = Color(0xFF94A3B8), radius = 5.dp.toPx(), style = Stroke(width = 2.dp.toPx()))
                    drawLine(color = Color(0xFF94A3B8), start = Offset(11.dp.toPx(), 11.dp.toPx()), end = Offset(size.width, size.height), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF2563EB),
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Chips Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf("All", "Real", "Fake", "Uncertain").forEach { filter ->
                val isSelected = selectedFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF0F172A) else Color(0xFFF1F5F9))
                        .clickable { selectedFilter = filter }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = filter,
                        color = if (isSelected) Color.White else Color(0xFF475569),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // RECENT ACTIVITY header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RECENT ACTIVITY",
                color = Color(0xFF2563EB),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = "${filteredItems.size} analyzed",
                color = Color(0xFF64748B),
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // TODAY · OCT 16 Header
        Text(
            text = "TODAY · OCT 16",
            color = Color(0xFF64748B),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        filteredItems.take(3).forEach { item ->
            RecentAnalysisCard(item = item, onClick = { onItemClick(item) })
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // YESTERDAY · OCT 15 Header
        Text(
            text = "YESTERDAY · OCT 15",
            color = Color(0xFF64748B),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        filteredItems.drop(3).forEach { item ->
            RecentAnalysisCard(item = item, onClick = { onItemClick(item) })
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Load older analyses button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF1F5F9))
                .clickable { }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Load older analyses",
                    color = Color(0xFF334155),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "˅",
                    color = Color(0xFF334155),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun InsightsTabContent() {
    var activityPeriod by remember { mutableStateOf("Week") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Row: Title + Calendar Icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Your Insights", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Your checking habits, at a glance", color = Color(0xFF64748B), fontSize = 13.sp)
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val w = size.width
                    val h = size.height
                    drawRect(color = Color(0xFF334155), topLeft = Offset(2f, 3.dp.toPx()), size = Size(w - 4f, h - 4.dp.toPx()), style = Stroke(width = 1.8.dp.toPx()))
                    drawLine(color = Color(0xFF334155), start = Offset(2f, 7.dp.toPx()), end = Offset(w - 2f, 7.dp.toPx()), strokeWidth = 1.5.dp.toPx())
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 1: Sample Personal Activity Dark Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A162B)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SAMPLE PERSONAL ACTIVITY · ALL TIME",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "120",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "articles analyzed",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        drawRect(color = Color(0xFF60A5FA), topLeft = Offset(2f, h * 0.6f), size = Size(4.dp.toPx(), h * 0.4f))
                        drawRect(color = Color(0xFF60A5FA), topLeft = Offset(9.dp.toPx(), h * 0.2f), size = Size(4.dp.toPx(), h * 0.8f))
                        drawRect(color = Color(0xFF60A5FA), topLeft = Offset(16.dp.toPx(), h * 0.4f), size = Size(4.dp.toPx(), h * 0.6f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Your Result Breakdown (Donut Chart)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Your result breakdown",
                    color = Color(0xFF0F172A),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(110.dp)) {
                            val strokeW = 14.dp.toPx()
                            val radius = size.width / 2f - strokeW / 2f
                            drawCircle(color = Color(0xFFF1F5F9), radius = radius, style = Stroke(width = strokeW))

                            drawArc(color = Color(0xFF166534), startAngle = -90f, sweepAngle = 216f, useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            drawArc(color = Color(0xFFDC2626), startAngle = 126f, sweepAngle = 108f, useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            drawArc(color = Color(0xFF92400E), startAngle = 234f, sweepAngle = 36f, useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "120", color = Color(0xFF0F172A), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LegendItem(color = Color(0xFF166534), label = "Real", percentage = "60%", count = "72")
                        LegendItem(color = Color(0xFFDC2626), label = "Fake", percentage = "30%", count = "36")
                        LegendItem(color = Color(0xFF92400E), label = "Uncertain", percentage = "10%", count = "12")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Distribution of AI labels, not a measure of model accuracy.",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 3: Checking Activity Bar Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Checking activity",
                            color = Color(0xFF0F172A),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "36 checks · Oct 9-15",
                            color = Color(0xFF64748B),
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(3.dp)
                    ) {
                        listOf("Week", "Month").forEach { period ->
                            val isSel = activityPeriod == period
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) Color.White else Color.Transparent)
                                    .clickable { activityPeriod = period }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = period,
                                    color = if (isSel) Color(0xFF0F172A) else Color(0xFF64748B),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    BarChartItem(day = "F", count = 3, heightFraction = 0.35f, isHighlighted = false)
                    BarChartItem(day = "S", count = 5, heightFraction = 0.55f, isHighlighted = false)
                    BarChartItem(day = "S", count = 4, heightFraction = 0.45f, isHighlighted = false)
                    BarChartItem(day = "M", count = 7, heightFraction = 0.75f, isHighlighted = false)
                    BarChartItem(day = "T", count = 8, heightFraction = 0.90f, isHighlighted = false)
                    BarChartItem(day = "W", count = 4, heightFraction = 0.45f, isHighlighted = false)
                    BarChartItem(day = "T", count = 5, heightFraction = 0.60f, isHighlighted = true)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 4: Common Suspicious Patterns
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Common suspicious patterns",
                    color = Color(0xFF0F172A),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "In your 36 flagged-fake analyses. Signals may overlap.",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                PatternProgressRow(title = "Missing primary sources", count = "18 checks", progress = 0.75f)
                Spacer(modifier = Modifier.height(14.dp))
                PatternProgressRow(title = "Sensational headlines", count = "11 checks", progress = 0.45f)
                Spacer(modifier = Modifier.height(14.dp))
                PatternProgressRow(title = "Urgent sharing requests", count = "7 checks", progress = 0.30f)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Footer Info Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFEFF6FF))
                .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                InfoIconBlue()
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Illustrative account data. These insights describe personal activity, not measured model performance.",
                    color = Color(0xFF1E40AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun LegendItem(color: Color, label: String, percentage: String, count: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, color = Color(0xFF334155), fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }

        Row {
            Text(text = percentage, color = Color(0xFF0F172A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = count, color = Color(0xFF64748B), fontSize = 13.sp)
        }
    }
}

@Composable
private fun BarChartItem(day: String, count: Int, heightFraction: Float, isHighlighted: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.height(140.dp)
    ) {
        Text(
            text = count.toString(),
            color = Color(0xFF64748B),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(28.dp)
                .height((100 * heightFraction).dp)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(if (isHighlighted) Color(0xFF2563EB) else Color(0xFFDBEAFE))
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = day,
            color = Color(0xFF64748B),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PatternProgressRow(title: String, count: String, progress: Float) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, color = Color(0xFF0F172A), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = count, color = Color(0xFF2563EB), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color(0xFFF1F5F9))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2563EB))
            )
        }
    }
}

@Composable
private fun InfoIconBlue() {
    Canvas(modifier = Modifier.size(16.dp)) {
        val cx = size.width / 2f
        drawCircle(
            color = Color(0xFF1E40AF),
            radius = size.width / 2f - 1.dp.toPx(),
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF1E40AF),
            radius = 1.dp.toPx(),
            center = Offset(cx, 5.dp.toPx())
        )
        drawLine(
            color = Color(0xFF1E40AF),
            start = Offset(cx, 8.dp.toPx()),
            end = Offset(cx, size.height - 4.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun SavedTabContent(
    savedList: List<AnalysisItem>,
    onItemClick: (AnalysisItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val sampleSaved = listOf(
        AnalysisItem("s1", "NASA · science.nasa.gov", "NASA confirms 2024 was the warmest year on record", true, 94, "Saved Oct 17, 2024", true, "Direct link verified against official NASA Earth science domain."),
        AnalysisItem("s2", "Uploaded PDF/docx · archived published", "NASA confirms Earth will go dark for six days in December", false, 91, "Saved Oct 16, 2024", true, "The six-day darkness claim has no supporting NASA announcement."),
        AnalysisItem("s3", "Neighborhood Notes · local blog", "City plans free public transit next summer", false, 52, "Saved Oct 15, 2024", true, "We found a transit proposal, but no final approval or funding confirmation.")
    )

    val allSaved = (savedList + sampleSaved).distinctBy { it.id }
    val filteredSaved = allSaved.filter { item ->
        val matchesSearch = item.headline.contains(searchQuery, ignoreCase = true) || item.publisher.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "Real" -> item.isReal && item.confidence >= 80
            "Fake" -> !item.isReal && item.confidence >= 80
            "Uncertain" -> item.confidence < 80
            else -> true
        }
        matchesSearch && matchesFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Row: Title + Bookmark Collection Icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Saved Articles", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Keep the truth in focus", color = Color(0xFF64748B), fontSize = 13.sp)
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    val w = size.width
                    val h = size.height
                    drawRect(color = Color(0xFF334155), topLeft = Offset(2f, 2f), size = Size(w - 4f, h - 4f), style = Stroke(width = 1.8.dp.toPx()))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search saved articles", color = Color(0xFF94A3B8)) },
            leadingIcon = {
                Canvas(modifier = Modifier.size(16.dp)) {
                    drawCircle(color = Color(0xFF94A3B8), radius = 5.dp.toPx(), style = Stroke(width = 2.dp.toPx()))
                    drawLine(color = Color(0xFF94A3B8), start = Offset(11.dp.toPx(), 11.dp.toPx()), end = Offset(size.width, size.height), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF2563EB),
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Chips Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf("All", "Real", "Fake", "Uncertain").forEach { filter ->
                val isSelected = selectedFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF0F172A) else Color(0xFFF1F5F9))
                        .clickable { selectedFilter = filter }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = filter,
                        color = if (isSelected) Color.White else Color(0xFF475569),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reading Shortlist Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val w = size.width
                        val h = size.height
                        val path = Path().apply {
                            moveTo(3.dp.toPx(), 2.dp.toPx())
                            lineTo(w - 3.dp.toPx(), 2.dp.toPx())
                            lineTo(w - 3.dp.toPx(), h - 2.dp.toPx())
                            lineTo(cx(w), h - 5.dp.toPx())
                            lineTo(3.dp.toPx(), h - 2.dp.toPx())
                            close()
                        }
                        drawPath(path = path, color = Color(0xFF2563EB), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Your reading shortlist",
                        color = Color(0xFF1E3A8A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "2 articles saved · available in your account",
                        color = Color(0xFF3B82F6),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ALL SAVED ARTICLES header
        Text(
            text = "ALL SAVED ARTICLES",
            color = Color(0xFF2563EB),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        filteredSaved.forEach { item ->
            SavedArticleCard(item = item, onClick = { onItemClick(item) })
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Empty Collection Folder Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        drawRect(color = Color(0xFF64748B), topLeft = Offset(2f, 6.dp.toPx()), size = Size(w - 4f, h - 8.dp.toPx()), style = Stroke(width = 1.8.dp.toPx()))
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Health Collection is empty",
                        color = Color(0xFF0F172A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Add a saved article to organize it here",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Footer Note
        Text(
            text = "Saved articles sync with your account on mobile and web connection.",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SavedArticleCard(
    item: AnalysisItem,
    onClick: () -> Unit
) {
    val isUncertain = item.confidence < 80
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.publisher,
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                // Bookmark filled icon
                Canvas(modifier = Modifier.size(16.dp)) {
                    val w = size.width
                    val h = size.height
                    val path = Path().apply {
                        moveTo(2.dp.toPx(), 1.dp.toPx())
                        lineTo(w - 2.dp.toPx(), 1.dp.toPx())
                        lineTo(w - 2.dp.toPx(), h - 1.dp.toPx())
                        lineTo(cx(w), h - 4.dp.toPx())
                        lineTo(2.dp.toPx(), h - 1.dp.toPx())
                        close()
                    }
                    drawPath(path = path, color = Color(0xFF2563EB))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.headline,
                color = Color(0xFF0F172A),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            when {
                                isUncertain -> Color(0xFFFEF3C7)
                                item.isReal -> Color(0xFFDCFCE7)
                                else -> Color(0xFFFEE2E2)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when {
                            isUncertain -> "UNCERTAIN"
                            item.isReal -> "REAL"
                            else -> "FAKE"
                        },
                        color = when {
                            isUncertain -> Color(0xFFB45309)
                            item.isReal -> Color(0xFF166534)
                            else -> Color(0xFF991B1B)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${item.confidence}% confidence",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.timestamp,
                color = Color(0xFF94A3B8),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ProfileTabContent(
    onInsightsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Profile & Settings", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(16.dp))

        // Top Dark Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A162B)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "AM", color = Color(0xFF60A5FA), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(text = "Alex Morgan", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "alex.morgan@example.com", color = Color(0xFF94A3B8), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "Personal account", color = Color(0xFF60A5FA), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Your checks. Your control.",
            color = Color(0xFF64748B),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section: YOUR PREFERENCES
        Text(
            text = "YOUR PREFERENCES",
            color = Color(0xFF2563EB),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ProfileMenuItem(title = "Account settings", subtitle = null, trailingText = null) {}
                ProfileMenuItem(title = "Notification settings", subtitle = null, trailingText = "On") {}
                ProfileMenuItem(title = "Language", subtitle = null, trailingText = "English") {}
                ProfileMenuItem(title = "Privacy & Security", subtitle = null, trailingText = null) {}
                ProfileMenuItem(title = "Your Insights", subtitle = "View checking activity graphs", trailingText = "→", onClick = onInsightsClick)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section: WE'RE HERE TO HELP
        Text(
            text = "WE'RE HERE TO HELP",
            color = Color(0xFF2563EB),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ProfileMenuItem(title = "Help & Support", subtitle = null, trailingText = null) {}
                ProfileMenuItem(title = "About FactScan AI", subtitle = null, trailingText = null) {}
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout Button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { },
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
            border = BorderStroke(1.dp, Color(0xFFFECACA)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🚪  Logout",
                    color = Color(0xFF991B1B),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Version Footer
        Text(
            text = "FactScan AI · Version 2.0.1\nInstant Fake News Detection",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ProfileMenuItem(
    title: String,
    subtitle: String?,
    trailingText: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color(0xFF0F172A),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    color = Color(0xFF64748B),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = "›",
                color = Color(0xFF94A3B8),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun cx(w: Float): Float = w / 2f

// Canvas Icons
@Composable
private fun SparkleIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val path = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx, cy, size.width, cy)
            quadraticTo(cx, cy, cx, size.height)
            quadraticTo(cx, cy, 0f, cy)
            quadraticTo(cx, cy, cx, 0f)
        }
        drawPath(path = path, color = Color(0xFF60A5FA))
    }
}

@Composable
private fun ScanFrameIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val corner = 5.dp.toPx()

        drawPath(
            path = Path().apply {
                moveTo(0f, corner); lineTo(0f, 0f); lineTo(corner, 0f)
                moveTo(w - corner, 0f); lineTo(w, 0f); lineTo(w, corner)
                moveTo(w, h - corner); lineTo(w, h); lineTo(w - corner, h)
                moveTo(corner, h); lineTo(0f, h); lineTo(0f, h - corner)
            },
            color = Color.White,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun ArrowRightIcon(color: Color = Color(0xFF2563EB)) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val path = Path().apply {
            moveTo(2.dp.toPx(), size.height / 2f)
            lineTo(size.width - 2.dp.toPx(), size.height / 2f)
            moveTo(size.width - 6.dp.toPx(), 2.dp.toPx())
            lineTo(size.width - 2.dp.toPx(), size.height / 2f)
            lineTo(size.width - 6.dp.toPx(), size.height - 2.dp.toPx())
        }
        drawPath(path = path, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun LinkChainIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val path = Path().apply {
            moveTo(6.dp.toPx(), 12.dp.toPx())
            lineTo(18.dp.toPx(), 12.dp.toPx())
        }
        drawPath(path = path, color = Color(0xFF2563EB), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun PasteDocIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        drawRoundRect(
            color = Color(0xFF2563EB),
            topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
            size = Size(16.dp.toPx(), 16.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
private fun UploadDocIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val path = Path().apply {
            moveTo(12.dp.toPx(), 18.dp.toPx())
            lineTo(12.dp.toPx(), 6.dp.toPx())
            moveTo(7.dp.toPx(), 10.dp.toPx())
            lineTo(12.dp.toPx(), 5.dp.toPx())
            lineTo(17.dp.toPx(), 10.dp.toPx())
        }
        drawPath(path = path, color = Color(0xFF2563EB), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun ChevronRightIcon() {
    Canvas(modifier = Modifier.size(14.dp)) {
        val path = Path().apply {
            moveTo(4.dp.toPx(), 2.dp.toPx())
            lineTo(10.dp.toPx(), size.height / 2f)
            lineTo(4.dp.toPx(), size.height - 2.dp.toPx())
        }
        drawPath(path = path, color = Color(0xFF94A3B8), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun HomeNavIcon(isSelected: Boolean) {
    val color = if (isSelected) Color(0xFF2563EB) else Color(0xFF64748B)
    Canvas(modifier = Modifier.size(22.dp)) {
        val path = Path().apply {
            moveTo(2.dp.toPx(), 10.dp.toPx())
            lineTo(size.width / 2f, 2.dp.toPx())
            lineTo(size.width - 2.dp.toPx(), 10.dp.toPx())
            lineTo(size.width - 2.dp.toPx(), size.height - 2.dp.toPx())
            lineTo(2.dp.toPx(), size.height - 2.dp.toPx())
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
private fun HistoryNavIcon(isSelected: Boolean) {
    val color = if (isSelected) Color(0xFF2563EB) else Color(0xFF64748B)
    Canvas(modifier = Modifier.size(22.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = color, radius = 9.dp.toPx(), center = center, style = Stroke(width = 2.dp.toPx()))
        drawLine(color = color, start = center, end = Offset(center.x, center.y - 5.dp.toPx()), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color = color, start = center, end = Offset(center.x + 4.dp.toPx(), center.y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
    }
}



@Composable
private fun SavedNavIcon(isSelected: Boolean) {
    val color = if (isSelected) Color(0xFF2563EB) else Color(0xFF64748B)
    Canvas(modifier = Modifier.size(22.dp)) {
        val path = Path().apply {
            moveTo(4.dp.toPx(), 2.dp.toPx())
            lineTo(size.width - 4.dp.toPx(), 2.dp.toPx())
            lineTo(size.width - 4.dp.toPx(), size.height - 2.dp.toPx())
            lineTo(size.width / 2f, size.height - 8.dp.toPx())
            lineTo(4.dp.toPx(), size.height - 2.dp.toPx())
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
private fun ProfileNavIcon(isSelected: Boolean) {
    val color = if (isSelected) Color(0xFF2563EB) else Color(0xFF64748B)
    Canvas(modifier = Modifier.size(22.dp)) {
        val cx = size.width / 2f
        drawCircle(color = color, radius = 4.dp.toPx(), center = Offset(cx, 6.dp.toPx()), style = Stroke(width = 2.dp.toPx()))
        val bodyPath = Path().apply {
            moveTo(2.dp.toPx(), size.height - 2.dp.toPx())
            cubicTo(
                2.dp.toPx(), 13.dp.toPx(),
                size.width - 2.dp.toPx(), 13.dp.toPx(),
                size.width - 2.dp.toPx(), size.height - 2.dp.toPx()
            )
        }
        drawPath(path = bodyPath, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
