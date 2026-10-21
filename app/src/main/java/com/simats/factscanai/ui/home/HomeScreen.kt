package com.simats.factscanai.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
                    HomeTab.PROFILE -> ProfileTabContent()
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
                // Real / Fake Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (item.isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (item.isReal) "REAL" else "FAKE",
                        color = if (item.isReal) Color(0xFF166534) else Color(0xFF991B1B),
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Analysis History", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "All your previous fact checks and verification records.", color = Color(0xFF64748B), fontSize = 13.sp)
        Spacer(modifier = Modifier.height(20.dp))

        recentList.forEach { item ->
            RecentAnalysisCard(item = item, onClick = { onItemClick(item) })
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SavedTabContent(
    savedList: List<AnalysisItem>,
    onItemClick: (AnalysisItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Saved Fact Checks", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Articles and news items you bookmarked for reference.", color = Color(0xFF64748B), fontSize = 13.sp)
        Spacer(modifier = Modifier.height(20.dp))

        if (savedList.isEmpty()) {
            Text(text = "No saved items yet.", color = Color(0xFF94A3B8), fontSize = 14.sp)
        } else {
            savedList.forEach { item ->
                RecentAnalysisCard(item = item, onClick = { onItemClick(item) })
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ProfileTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Profile & Settings", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDBEAFE)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "AM", color = Color(0xFF2563EB), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(text = "Alex Morgan", color = Color(0xFF0F172A), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "alex.morgan@example.com", color = Color(0xFF64748B), fontSize = 13.sp)
                }
            }
        }
    }
}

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
