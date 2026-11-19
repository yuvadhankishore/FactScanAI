package com.simats.factscanai.ui.home
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.simats.factscanai.model.AnalysisItem
import com.simats.factscanai.ui.theme.AppThemePalettes
import com.simats.factscanai.ui.theme.AppThemeColor
import com.simats.factscanai.ui.components.CredibilityColorHighlightCard
import com.simats.factscanai.ui.components.WhyThisResultSection
import com.simats.factscanai.ui.components.ReasoningChainCard
import com.simats.factscanai.data.local.SessionManager
import com.simats.factscanai.data.local.NotificationHelper
import android.os.Build
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalClipboardManager
import com.simats.factscanai.ui.analysis.FactCheckViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import com.simats.factscanai.data.model.TrendingClaimDto
import com.simats.factscanai.data.model.PersonalAnalysisResponse

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.simats.factscanai.ui.apps.GenuineAppsScreen
import com.simats.factscanai.ui.components.GlassmorphicCard
import com.simats.factscanai.ui.components.ShimmerFactCheckPlaceholder
import com.simats.factscanai.ui.components.SplitScreenFakeNewsAnimation
import com.simats.factscanai.ui.components.triggerScanCompletedHaptic
import com.simats.factscanai.ui.components.triggerSliderDragHaptic
import kotlinx.coroutines.delay

enum class HomeTab {
    HOME,
    AI,
    HISTORY,
    SAVED,
    PROFILE
}

// Using shared com.simats.factscanai.model.AnalysisItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    sharedContent: String? = null,
    onClearSharedContent: () -> Unit = {},
    onNavigateToUrl: () -> Unit = {},
    onNavigateToUpload: () -> Unit = {},
    onNavigateToAnalyze: () -> Unit = {},
    onNavigateToGenuineApps: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val verificationStorage = remember { com.simats.factscanai.data.local.VerificationStorage(context) }
    var activeThemeName by remember { mutableStateOf(sessionManager.getThemeName()) }
    var activeAccentColor by remember {
        mutableStateOf(
            try {
                Color(android.graphics.Color.parseColor(sessionManager.getAccentColor()))
            } catch (e: Exception) {
                Color(0xFF00E5FF)
            }
        )
    }
    val currentUserName = remember { sessionManager.getFullName().ifBlank { "Alex Morgan" } }
    val currentUserEmail = remember { sessionManager.getEmail().ifBlank { "alex.morgan@example.com" } }
    val historyViewModel: HistoryViewModel = viewModel()
    val savedViewModel: SavedViewModel = viewModel()
    val factCheckViewModel: com.simats.factscanai.ui.analysis.FactCheckViewModel = viewModel()

    LaunchedEffect(Unit) {
        historyViewModel.setStorage(verificationStorage)
        savedViewModel.setStorage(verificationStorage)
        factCheckViewModel.setStorage(verificationStorage)
    }
    var selectedTab by remember { mutableStateOf(HomeTab.HOME) }
    var showInsightsFromProfile by remember { mutableStateOf(false) }
    var showActivitySlide by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == HomeTab.HISTORY) {
            historyViewModel.loadHistory()
        } else if (selectedTab == HomeTab.SAVED) {
            savedViewModel.loadSavedArticles()
        }
    }

    // Analysis Modal Sheet State
    var showAnalyzeSheet by remember { mutableStateOf(false) }
    var showUrlSheet by remember { mutableStateOf(false) }
    var prefilledSheetText by remember { mutableStateOf("") }
    var selectedAnalysisDetail by remember { mutableStateOf<AnalysisItem?>(null) }

    // Authentic user verification records loaded directly from local storage
    val recentAnalyses = remember {
        mutableStateOf(verificationStorage.getAllRecords())
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var trendingClaims by remember { mutableStateOf<List<com.simats.factscanai.data.model.TrendingClaimDto>>(emptyList()) }
    val contentRepository = remember { com.simats.factscanai.data.repository.ContentRepositoryImpl() }

    LaunchedEffect(Unit) {
        val trendRes = contentRepository.getTrendingClaims()
        trendRes.onSuccess { resp ->
            trendingClaims = resp.trending
        }
    }

    val tabsList = remember { listOf(HomeTab.HOME, HomeTab.HISTORY, HomeTab.AI, HomeTab.SAVED, HomeTab.PROFILE) }

    fun swipeToNextTab() {
        val currentIndex = tabsList.indexOf(selectedTab)
        if (currentIndex < tabsList.lastIndex) {
            selectedTab = tabsList[currentIndex + 1]
            showActivitySlide = false
        }
    }

    fun swipeToPrevTab() {
        val currentIndex = tabsList.indexOf(selectedTab)
        if (currentIndex > 0) {
            selectedTab = tabsList[currentIndex - 1]
            showActivitySlide = false
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                    showActivitySlide = false
                }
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
                    HomeTab.HOME -> {
                        if (showActivitySlide) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { showActivitySlide = false },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Text(text = "←", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Back to Home", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                                }
                                InsightsTabContent()
                            }
                        } else {
                            HomeMainContent(
                                userName = currentUserName,
                                sharedContent = sharedContent,
                                onClearSharedContent = onClearSharedContent,
                                recentList = recentAnalyses.value,
                                trendingList = trendingClaims,
                                onAnalyzeClick = onNavigateToAnalyze,
                                onUrlClick = { showUrlSheet = true },
                                onPasteTextClick = {
                                    prefilledSheetText = ""
                                    showAnalyzeSheet = true
                                },
                                onPasteTextWithContent = { content ->
                                    prefilledSheetText = content
                                    showAnalyzeSheet = true
                                },
                                onUploadClick = onNavigateToUpload,
                                onViewAllClick = { selectedTab = HomeTab.HISTORY },
                                onViewActivitySlide = { showActivitySlide = true },
                                onNavigateToGenuineApps = onNavigateToGenuineApps,
                                onItemClick = { item -> selectedAnalysisDetail = item }
                            )
                        }
                    }
                    HomeTab.AI -> {
                        var aiViewMode by remember { mutableStateOf("CHAT") }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF070A11))
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Top Segmented Switch Pill
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(30.dp))
                                            .background(Color(0xFF0F172A))
                                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(30.dp))
                                            .padding(3.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(24.dp))
                                                    .background(if (aiViewMode == "CHAT") Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF0284C7))) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                                                    .clickable { aiViewMode = "CHAT" }
                                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    AiSparkleIcon(modifier = Modifier.size(13.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "AI Chat (Gemini)",
                                                        color = if (aiViewMode == "CHAT") Color(0xFF070A11) else Color(0xFF94A3B8),
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(4.dp))

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(24.dp))
                                                    .background(if (aiViewMode == "SCAN") Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF0284C7))) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                                                    .clickable { aiViewMode = "SCAN" }
                                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "⚡ Quick Verify",
                                                    color = if (aiViewMode == "SCAN") Color(0xFF070A11) else Color(0xFF94A3B8),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                if (aiViewMode == "CHAT") {
                                    FactScanAiChatView(
                                        onClose = { selectedTab = HomeTab.HOME },
                                        onSwitchToScanner = { aiViewMode = "SCAN" }
                                    )
                                } else {
                                    FactCheckAnalyzerSheet(
                                        initialInputText = prefilledSheetText,
                                        onScanComplete = { item ->
                                            verificationStorage.saveRecord(item)
                                            recentAnalyses.value = verificationStorage.getAllRecords()
                                            selectedAnalysisDetail = item
                                            if (sessionManager?.isNotificationsEnabled() != false) {
                                                NotificationHelper.sendVerificationNotification(
                                                    context = context,
                                                    headline = item.headline,
                                                    verdict = if (item.isReal) "REAL" else "FAKE",
                                                    confidence = item.confidence,
                                                    isReal = item.isReal
                                                )
                                            }
                                        },
                                        onClose = { selectedTab = HomeTab.HOME }
                                    )
                                }
                            }
                        }
                    }
                    HomeTab.HISTORY -> HistoryTabContent(
                        historyViewModel = historyViewModel,
                        onItemClick = { item -> selectedAnalysisDetail = item }
                    )
                    HomeTab.SAVED -> SavedTabContent(
                        savedViewModel = savedViewModel,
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
                                currentUserName = currentUserName,
                                currentUserEmail = currentUserEmail,
                                sessionManager = sessionManager,
                                verificationStorage = verificationStorage,
                                historyViewModel = historyViewModel,
                                onHistoryCleared = {
                                    recentAnalyses.value = emptyList()
                                },
                                onInsightsClick = { showInsightsFromProfile = true },
                                onLogoutClick = {
                                    sessionManager.clearSession()
                                    onLogout()
                                }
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
            containerColor = Color(0xFF0F172A),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            FactCheckAnalyzerSheet(
                initialInputText = prefilledSheetText,
                onScanComplete = { newItem ->
                    verificationStorage.saveRecord(newItem)
                    recentAnalyses.value = verificationStorage.getAllRecords()
                    showAnalyzeSheet = false
                    selectedAnalysisDetail = newItem
                },
                onClose = { showAnalyzeSheet = false }
            )
        }
    }

    // Modal Sheet for URL Fact Check
    if (showUrlSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showUrlSheet = false
                factCheckViewModel.resetState()
            },
            sheetState = sheetState,
            containerColor = Color(0xFF0F172A),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            com.simats.factscanai.ui.url.UrlFactCheckModalSheet(
                factCheckViewModel = factCheckViewModel,
                onScanComplete = { newItem ->
                    val mapped = AnalysisItem(
                        id = newItem.id,
                        publisher = newItem.publisher,
                        headline = newItem.headline,
                        isReal = newItem.isReal,
                        confidence = newItem.confidence,
                        timestamp = newItem.timestamp,
                        isSaved = newItem.isSaved,
                        summary = newItem.summary,
                        verdict = newItem.verdict,
                        keyFindings = newItem.keyFindings,
                        warningSignals = newItem.warningSignals
                    )
                    verificationStorage.saveRecord(mapped)
                    recentAnalyses.value = verificationStorage.getAllRecords()
                },
                onClose = {
                    showUrlSheet = false
                    factCheckViewModel.resetState()
                }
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
                onClose = { selectedAnalysisDetail = null },
                onToggleBookmark = {
                    val current = selectedAnalysisDetail!!
                    verificationStorage.toggleBookmark(current.id)
                    historyViewModel.toggleBookmark(current)
                    savedViewModel.loadSavedArticles()
                    recentAnalyses.value = verificationStorage.getAllRecords()
                    selectedAnalysisDetail = current.copy(isSaved = !current.isSaved)
                }
            )
        }
    }
}

@Composable
private fun HomeMainContent(
    userName: String = "Alex",
    sharedContent: String? = null,
    onClearSharedContent: () -> Unit = {},
    recentList: List<AnalysisItem>,
    trendingList: List<TrendingClaimDto> = emptyList(),
    onAnalyzeClick: () -> Unit,
    onUrlClick: () -> Unit,
    onPasteTextClick: () -> Unit,
    onPasteTextWithContent: (String) -> Unit = {},
    onUploadClick: () -> Unit,
    onViewAllClick: () -> Unit,
    onViewActivitySlide: () -> Unit = {},
    onNavigateToGenuineApps: () -> Unit = {},
    onItemClick: (AnalysisItem) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Camera launcher to open the camera application for document scanning with live ML Kit OCR
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            coroutineScope.launch {
                try {
                    val ocrText = com.simats.factscanai.data.local.OcrHelper.extractTextFromBitmap(bitmap)
                    if (ocrText.isNotBlank()) {
                        onPasteTextWithContent(ocrText)
                    } else {
                        onAnalyzeClick()
                    }
                } catch (e: Exception) {
                    onAnalyzeClick()
                }
            }
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        }
    }

    val launchCameraScanner: () -> Unit = {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Shared Content Banner Card (from Android System Share Sheet)
        if (!sharedContent.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF2563EB))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF2563EB))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "📲 SHARED VIA SYSTEM SHARE SHEET",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        }

                        Text(
                            text = "✕ Dismiss",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onClearSharedContent() }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "\"$sharedContent\"",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            onPasteTextWithContent(sharedContent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary)
                    ) {
                        Text(
                            text = "Proceed to Fact-Check Shared Claim →",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Greeting Header with Avatar Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (userName.isNotBlank()) "Hello, ${userName.substringBefore(' ')}" else "Hello, Alex",
                        color = Color(0xFF0F172A),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "👋", fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "A little checking goes a long way.",
                    color = Color(0xFF64748B),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // User Profile Avatar Badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
                        )
                    )
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AM",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Featured Clarity Toolkit Hero Card with Rich Gradient & Glow
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0B192C),
                                Color(0xFF1E293B),
                                Color(0xFF0F172A)
                            )
                        )
                    )
                    .padding(22.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF1E293B))
                                .border(1.dp, Color(0xFF334155), RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF38BDF8))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CLARITY TOOLKIT",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Sparkle Icon ✨
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            SparkleIcon()
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Don't just read it.\nCheck it.",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 31.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Get an evidence-led perspective in seconds.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { launchCameraScanner() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            ScanFrameIcon()

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "Scan & Analyze Document 📷",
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
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Action Cards (3 in a row with refined icon containers)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionCard(
                icon = { LinkChainIcon() },
                iconBgColor = Color(0xFFEFF6FF),
                label = "Enter URL",
                badgeText = "Live Check",
                modifier = Modifier.weight(1f),
                onClick = onUrlClick
            )

            QuickActionCard(
                icon = { PasteDocIcon() },
                iconBgColor = Color(0xFFF0FDF4),
                label = "Paste Text",
                badgeText = "AI Fast",
                modifier = Modifier.weight(1f),
                onClick = onPasteTextClick
            )

            QuickActionCard(
                icon = { UploadDocIcon() },
                iconBgColor = Color(0xFFFAF5FF),
                label = "Upload Article",
                badgeText = "Doc / OCR",
                modifier = Modifier.weight(1f),
                onClick = onUploadClick
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Genuine App Directory Feature Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable { onNavigateToGenuineApps() },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡️", fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Genuine App Directory",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF065F46))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(text = "Verified", color = Color(0xFFA7F3D0), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Download official news apps & avoid fake APK clones",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }

                Text(
                    text = "Open →",
                    color = Color(0xFF38BDF8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Split-Screen AI Detection Animation Section (Reflects latest authentic verification if available)
        if (recentList.isNotEmpty()) {
            val latest = recentList.first()
            SplitScreenFakeNewsAnimation(
                headlineText = latest.headline,
                isFakeNews = !latest.isReal,
                confidenceScore = latest.confidence
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Trending Debunked Claims Feed Carousel
        if (trendingList.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = "Trending",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Trending Debunked Claims",
                        color = Color(0xFF0F172A),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFEF2F2))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LIVE HOAX FEED",
                        color = Color(0xFFDC2626),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                trendingList.forEach { claim ->
                    TrendingClaimCard(
                        claim = claim,
                        onClick = {
                            val item = AnalysisItem(
                                id = claim.id.toString(),
                                headline = claim.headline,
                                publisher = claim.publisher,
                                isReal = claim.isReal,
                                confidence = claim.confidence,
                                summary = claim.summary,
                                timestamp = claim.timestamp,
                                warningSignals = claim.keyFindings,
                                multiSourceConsensus = com.simats.factscanai.model.MultiSourceConsensus(
                                    consensusScore = claim.consensusScore ?: if (claim.isReal) 92f else 10f,
                                    corroboratingCount = claim.corroboratingCount ?: if (claim.isReal) 4 else 0,
                                    refutingCount = claim.refutingCount ?: if (claim.isReal) 0 else 3,
                                    neutralCount = 0,
                                    consensusVerdict = claim.consensusVerdict ?: if (claim.isReal) "HIGH_GLOBAL_CONSENSUS" else "DISPROVEN_BY_CONSENSUS",
                                    summary = claim.multiSourceSummary ?: claim.summary
                                )
                            )
                            onItemClick(item)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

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
                text = "View insights →",
                color = Color(0xFF2563EB),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onViewActivitySlide() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3 Stat Cards with subtle status indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val totalAnalyzed = remember(recentList) { recentList.size }
            val realCount = remember(recentList) { recentList.count { it.isReal } }
            val fakeCount = remember(recentList) { recentList.count { !it.isReal } }

            ActivityStatCard(
                value = totalAnalyzed.toString(),
                label = "Analyzed",
                accentColor = Color(0xFF2563EB),
                accentBg = Color(0xFFEFF6FF),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onViewActivitySlide() }
            )

            ActivityStatCard(
                value = realCount.toString(),
                label = "Likely real",
                accentColor = Color(0xFF166534),
                accentBg = Color(0xFFDCFCE7),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onViewActivitySlide() }
            )

            ActivityStatCard(
                value = fakeCount.toString(),
                label = "Flagged fake",
                accentColor = Color(0xFF991B1B),
                accentBg = Color(0xFFFEE2E2),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onViewActivitySlide() }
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

        // Recent Analyses Cards or Empty State
        if (recentList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEFF6FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡️", fontSize = 24.sp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "No verified articles yet",
                        color = Color(0xFF0F172A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Paste a link or upload content above to get started with instant AI verification.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                recentList.take(6).forEach { item ->
                    RecentAnalysisCard(item = item, onClick = { onItemClick(item) })
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun TrendingClaimCard(
    claim: TrendingClaimDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (claim.isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (claim.isReal) "REAL [${claim.confidence}%]" else "FAKE [${claim.confidence}%]",
                        color = if (claim.isReal) Color(0xFF166534) else Color(0xFF991B1B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = claim.category ?: "Viral Claim",
                    color = Color(0xFF64748B),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = claim.headline,
                color = Color(0xFF0F172A),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = claim.summary,
                color = Color(0xFF64748B),
                fontSize = 11.sp,
                maxLines = 2,
                lineHeight = 15.sp
            )

            if (claim.consensusScore != null || claim.corroboratingCount != null) {
                Spacer(modifier = Modifier.height(6.dp))
                val score = claim.consensusScore ?: if (claim.isReal) 92f else 10f
                val corrob = claim.corroboratingCount ?: if (claim.isReal) 4 else 0
                val chipBg = if (claim.isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                val chipFg = if (claim.isReal) Color(0xFF166534) else Color(0xFF991B1B)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(chipBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "🌐 Consensus: ${score.toInt()}% ($corrob wire sources)",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = chipFg
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = claim.publisher,
                    color = Color(0xFF94A3B8),
                    fontSize = 10.sp,
                    maxLines = 1
                )

                Text(
                    text = "Inspect  ",
                    color = Color(0xFF2563EB),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: @Composable () -> Unit,
    iconBgColor: Color,
    label: String,
    badgeText: String? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = label,
                color = Color(0xFF0F172A),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            if (!badgeText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color(0xFF475569),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}





@Composable
private fun ActivityStatCard(
    value: String,
    label: String,
    accentColor: Color,
    accentBg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    color = Color(0xFF0F172A),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = label,
                color = Color(0xFF64748B),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun RecentAnalysisCard(
    item: AnalysisItem,
    onClick: () -> Unit,
    onBookmarkClick: (() -> Unit)? = null
) {
    val isUncertain = item.confidence < 80
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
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
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBookmarkClick != null) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onBookmarkClick() }
                                .padding(5.dp),
                            contentAlignment = Alignment.Center
                        ) {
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
                                if (item.isSaved) {
                                    drawPath(path = path, color = Color(0xFF2563EB))
                                } else {
                                    drawPath(path = path, color = Color(0xFF94A3B8), style = Stroke(width = 1.6.dp.toPx()))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    ChevronRightIcon()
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

            if (!item.whyThisResult.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "💡 " + item.whyThisResult!!,
                        color = Color(0xFF334155),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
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
    onTabSelected: (HomeTab) -> Unit,
    onAiClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .height(78.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Curved Glassmorphic Dark Capsule with Glowing Top Stroke Wave
        CurvedNavBackground(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
        )

        // 5 Navigation Tabs Row (with center AI elevated glowing orb)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Home
            BottomNavItem(
                icon = { HomeNavIcon(isSelected = selectedTab == HomeTab.HOME) },
                label = "Home",
                isSelected = selectedTab == HomeTab.HOME,
                onClick = { onTabSelected(HomeTab.HOME) }
            )

            // 2. Files (History)
            BottomNavItem(
                icon = { FilesFolderNavIcon(isSelected = selectedTab == HomeTab.HISTORY) },
                label = "Files",
                isSelected = selectedTab == HomeTab.HISTORY,
                onClick = { onTabSelected(HomeTab.HISTORY) }
            )

            // 3. AI Center Elevated Glowing Orb Button
            AiCenterOrbNavItem(
                isSelected = selectedTab == HomeTab.AI,
                onClick = {
                    onTabSelected(HomeTab.AI)
                    onAiClick()
                }
            )

            // 4. Saved
            BottomNavItem(
                icon = { SavedNavIcon(isSelected = selectedTab == HomeTab.SAVED) },
                label = "Saved",
                isSelected = selectedTab == HomeTab.SAVED,
                onClick = { onTabSelected(HomeTab.SAVED) }
            )

            // 5. Profile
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
private fun CurvedNavBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cornerRadius = 30.dp.toPx()
        val waveW = 68.dp.toPx()
        val waveH = 15.dp.toPx()

        val navPath = Path().apply {
            moveTo(cornerRadius, 0f)

            // Top line to left wave shoulder
            lineTo(cx - waveW, 0f)

            // Smooth wave curve over center AI orb button
            cubicTo(
                cx - waveW * 0.5f, 0f,
                cx - waveW * 0.5f, -waveH,
                cx, -waveH
            )
            cubicTo(
                cx + waveW * 0.5f, -waveH,
                cx + waveW * 0.5f, 0f,
                cx + waveW, 0f
            )

            // Line to top-right corner
            lineTo(w - cornerRadius, 0f)

            // Top-right corner
            quadraticTo(w, 0f, w, cornerRadius)

            // Down right side
            lineTo(w, h - cornerRadius)

            // Bottom-right corner
            quadraticTo(w, h, w - cornerRadius, h)

            // Across bottom
            lineTo(cornerRadius, h)

            // Bottom-left corner
            quadraticTo(0f, h, 0f, h - cornerRadius)

            // Up left side
            lineTo(0f, cornerRadius)

            // Top-left corner
            quadraticTo(0f, 0f, cornerRadius, 0f)

            close()
        }

        // Dark Glassmorphic Container Fill
        drawPath(
            path = navPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0B1C38),
                    Color(0xFF060E1D)
                )
            )
        )

        // Glowing Cyan Top Border Stroke
        drawPath(
            path = navPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF0284C7).copy(alpha = 0.4f),
                    Color(0xFF00E5FF).copy(alpha = 0.85f),
                    Color(0xFF0284C7).copy(alpha = 0.4f)
                )
            ),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Composable
private fun AiCenterOrbNavItem(
    isSelected: Boolean,
    accentColor: Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ai_orb_anim")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .offset(y = (-14).dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        // Glowing Orb Container
        Box(
            modifier = Modifier.size(58.dp),
            contentAlignment = Alignment.Center
        ) {
            // Ethereal Radial Glow Aura
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = glowAlpha * 0.75f),
                            accentColor.copy(alpha = glowAlpha * 0.35f),
                            Color.Transparent
                        )
                    )
                )
            }

            // 3D Organic Glowing Orb Surface
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor,
                                accentColor.copy(alpha = 0.85f),
                                Color(0xFF0B192E)
                            ),
                            center = Offset(20f, 20f)
                        )
                    )
                    .border(
                        1.5.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFECFEFF),
                                Color(0xFF00E5FF),
                                Color(0xFF10B981)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AiSparkleIcon(modifier = Modifier.size(24.dp))
            }
        }

        Spacer(modifier = Modifier.height(1.dp))

        Text(
            text = "AI",
            color = if (isSelected) Color(0xFF00E5FF) else Color(0xFF67E8F9),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BottomNavItem(
    icon: @Composable () -> Unit,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val theme = com.simats.factscanai.ui.theme.AppTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier.size(22.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = label,
            color = if (isSelected) theme.primary else Color(0xFF818CF8),
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

// Fact Check Analyzer Sheet Composable
@Composable
private fun FactCheckAnalyzerSheet(
    initialInputText: String = "",
    factCheckViewModel: FactCheckViewModel = viewModel(),
    onScanComplete: (AnalysisItem) -> Unit,
    onClose: () -> Unit
) {
    val uiState by factCheckViewModel.uiState.collectAsState()
    var inputText by remember(initialInputText) { mutableStateOf(initialInputText) }
    var inSheetResult by remember { mutableStateOf<AnalysisItem?>(null) }
    val speechLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { actRes ->
        if (actRes.resultCode == android.app.Activity.RESULT_OK) {
            val matches = actRes.data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                inputText = matches[0]
            }
        }
    }

    if (inSheetResult != null) {
        val resultItem = inSheetResult!!
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0284C7).copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AiSparkleIcon(modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Verification Workspace",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (resultItem.isReal) Color(0xFF064E3B) else Color(0xFF7F1D1D))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (resultItem.isReal) "VERIFIED REAL" else "FLAGGED FAKE",
                        color = if (resultItem.isReal) Color(0xFF34D399) else Color(0xFFFCA5A5),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = resultItem.headline,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Publisher: ${resultItem.publisher} • Match: ${resultItem.confidence}%",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (resultItem.whyThisResult.isNotBlank() || resultItem.verdictJustification.isNotBlank()) {
                WhyThisResultSection(
                    whyThisResult = resultItem.whyThisResult,
                    verdictJustification = resultItem.verdictJustification,
                    isReal = resultItem.isReal
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            val sheetSteps = when {
                resultItem.reasoningSteps.isNotEmpty() -> resultItem.reasoningSteps
                resultItem.aiReasoningSteps.isNotEmpty() -> resultItem.aiReasoningSteps
                else -> emptyList()
            }
            if (sheetSteps.isNotEmpty()) {
                ReasoningChainCard(
                    reasoningSteps = sheetSteps,
                    engineName = "Gemini Fact Verification Ensemble"
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (resultItem.keyFindings.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (resultItem.isReal) "Corroborated Evidence:" else "Identified Deception Signals:",
                            color = if (resultItem.isReal) Color(0xFF34D399) else Color(0xFFFCA5A5),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        resultItem.keyFindings.take(3).forEach { finding ->
                            Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                                Text(
                                    text = if (resultItem.isReal) "✓ " else "⚠ ",
                                    color = if (resultItem.isReal) Color(0xFF34D399) else Color(0xFFEF4444),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = finding,
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        inSheetResult = null
                        inputText = ""
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8))
                ) {
                    Text("Verify Another", color = Color(0xFF38BDF8), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        onScanComplete(resultItem)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("Open Full Report", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
        return
    }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0284C7).copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    AiSparkleIcon(modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Gemini Fact Analyzer",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF00E5FF))))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "✦ Powered by Gemini 2.0 AI",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = "✕",
                color = Color(0xFF94A3B8),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onClose() }
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Analyze news in any format with Gemini 2.0 reasoning and multi-source consensus.",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        var selectedFormat by remember { mutableStateOf("TEXT") }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val formats = listOf(
                "TEXT" to "📝 Text Claim",
                "URL" to "🔗 Web URL",
                "DOCUMENT" to "📄 Document",
                "IMAGE" to "📷 Photo / OCR",
                "VOICE" to "🎙️ Voice Claim"
            )
            formats.forEach { (fmtKey, fmtLabel) ->
                val isSelected = selectedFormat == fmtKey
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) Color(0xFF0284C7) else Color(0xFF1E293B))
                        .border(1.dp, if (isSelected) Color(0xFF38BDF8) else Color(0xFF334155), RoundedCornerShape(10.dp))
                        .clickable { selectedFormat = fmtKey }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = fmtLabel,
                        color = if (isSelected) Color.White else Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Controls: Voice Input & Clear Text
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E293B))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                    .clickable {
                        try {
                            val intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Speak a news claim to verify with Gemini...")
                            }
                            speechLauncher.launch(intent)
                        } catch (e: Exception) {}
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎙️", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Speak Claim", color = Color(0xFF38BDF8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (inputText.isNotBlank()) {
                Text(
                    text = "Clear text ✕",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { inputText = "" }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("Paste article URL or text claim here...", color = Color(0xFF64748B), fontSize = 14.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF1E293B),
                unfocusedContainerColor = Color(0xFF0F172A),
                focusedBorderColor = Color(0xFF00E5FF),
                unfocusedBorderColor = Color(0xFF334155),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "${inputText.length} chars",
                color = Color(0xFF64748B),
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Geopolitical & Empirical Fact Chips
        Text(
            text = "TRY COMMON CLAIMS:",
            color = Color(0xFF64748B),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("India a state", "Lemon cures cancer in 48 hours", "Earth is flat", "Greenland is a continent").forEach { sampleClaim ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                        .clickable { inputText = sampleClaim }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = sampleClaim,
                        color = Color(0xFF38BDF8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Error banner if analysis fails
        if (uiState.errorMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                border = BorderStroke(1.dp, Color(0xFFFECACA)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = Color(0xFF991B1B),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { factCheckViewModel.clearError() }) {
                        Text("Dismiss", color = Color(0xFFDC2626), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (uiState.isAnalyzing) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Analyzing evidence & corroborating with FactScan AI backend...",
                    color = Color(0xFF00E5FF),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))
                ShimmerFactCheckPlaceholder()
            }
        } else {
            Button(
                onClick = {
                    val textToAnalyze = inputText.trim()
                    if (textToAnalyze.isBlank()) {
                        return@Button
                    }
                    val type = when (selectedFormat) {
                        "URL" -> "URL"
                        "DOCUMENT" -> "DOCUMENT_UPLOAD"
                        "IMAGE" -> "IMAGE_OCR"
                        "VOICE" -> "AUDIO_TRANSCRIPT"
                        else -> if (textToAnalyze.startsWith("http://", ignoreCase = true) || textToAnalyze.startsWith("https://", ignoreCase = true)) "URL" else "TEXT_CLAIM"
                    }
                    factCheckViewModel.analyze(textToAnalyze, type) { item ->
                        inSheetResult = item
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF2563EB),
                                    Color(0xFF0284C7),
                                    Color(0xFF00E5FF)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (inputText.isNotBlank()) "Proceed with AI Analysis ⚡" else "Proceed with Sample Claim ⚡",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun FactScanAiChatView(
    onClose: () -> Unit,
    onSwitchToScanner: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val contentRepository = remember { com.simats.factscanai.data.repository.ContentRepositoryImpl() }

    var messages by remember {
        mutableStateOf(
            listOf(
                com.simats.factscanai.data.model.ChatMessage(
                    sender = com.simats.factscanai.data.model.ChatSender.AI,
                    text = "Hello! 👋 I'm **FactScan AI**, your intelligent conversational assistant powered by Gemini 2.0 & deep learning models.\n\nYou can chat with me naturally, ask questions, or ask me to verify any breaking news, viral WhatsApp rumors, or claims.\n\nHow can I help you today?"
                )
            )
        )
    }

    var inputText by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val suggestionChips = remember {
        listOf(
            "Is India an independent country or a state?",
            "Explain how to spot fake news",
            "Does lemon water cure cancer in 48 hours?",
            "Did NASA confirm 6 days of total darkness?",
            "Summarize recent space discoveries",
            "What makes deepfakes convincing?"
        )
    }

    val sendMessage: (String) -> Unit = { textToSend ->
        val cleanMsg = textToSend.trim()
        if (cleanMsg.isNotBlank() && !isThinking) {
            val userMsg = com.simats.factscanai.data.model.ChatMessage(
                sender = com.simats.factscanai.data.model.ChatSender.USER,
                text = cleanMsg
            )
            messages = messages + userMsg
            inputText = ""
            isThinking = true

            coroutineScope.launch {
                val apiHistory = messages.dropLast(1).takeLast(10).map { m ->
                    com.simats.factscanai.data.model.ChatApiMessage(
                        role = if (m.sender == com.simats.factscanai.data.model.ChatSender.USER) "user" else "assistant",
                        content = m.text
                    )
                }

                val result = contentRepository.sendChatMessage(cleanMsg, apiHistory)
                isThinking = false
                result.fold(
                    onSuccess = { res ->
                        val replyText = res.reply ?: "I received your message and processed it successfully."
                        val aiMsg = com.simats.factscanai.data.model.ChatMessage(
                            sender = com.simats.factscanai.data.model.ChatSender.AI,
                            text = replyText,
                            isReal = res.isReal,
                            confidence = res.confidence,
                            warningSignals = res.warningSignals
                        )
                        messages = messages + aiMsg
                    },
                    onFailure = { err ->
                        val errorMsg = com.simats.factscanai.data.model.ChatMessage(
                            sender = com.simats.factscanai.data.model.ChatSender.AI,
                            text = "⚠️ I encountered an issue connecting to the AI service: ${err.localizedMessage ?: "Unknown error"}. Please check your connection or try again."
                        )
                        messages = messages + errorMsg
                    }
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A11))
    ) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0284C7).copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    AiSparkleIcon(modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "FactScan AI CoPilot",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Online • Gemini 2.0 & Python ML",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Clear",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            messages = listOf(
                                com.simats.factscanai.data.model.ChatMessage(
                                    sender = com.simats.factscanai.data.model.ChatSender.AI,
                                    text = "Chat history cleared. How can I assist you now?"
                                )
                            )
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "✕",
                    color = Color(0xFF94A3B8),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onClose() }
                        .padding(6.dp)
                )
            }
        }

        // Suggestions row if only greeting exists
        if (messages.size <= 1) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Suggested Prompts:",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestionChips.forEach { chipText ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
                                .clickable { sendMessage(chipText) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = chipText,
                                color = Color(0xFF00E5FF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Chat Message Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                if (msg.sender == com.simats.factscanai.data.model.ChatSender.USER) {
                    // User Message (Right-aligned, cyan/blue gradient)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF0284C7))))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = Color(0xFF070A11),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    // AI Message (Left-aligned, dark glassmorphism card)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0284C7).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            AiSparkleIcon(modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                                .padding(14.dp)
                        ) {
                            Column {
                                // Claim Verification Badge if present
                                if (msg.isReal != null) {
                                    val isReal = msg.isReal
                                    val conf = msg.confidence ?: 90
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isReal) Color(0xFF065F46).copy(alpha = 0.4f) else Color(0xFF7F1D1D).copy(alpha = 0.4f))
                                            .border(1.dp, if (isReal) Color(0xFF10B981) else Color(0xFFEF4444), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isReal) "✅ VERIFIED AUTHENTIC ($conf%)" else "⚠️ UNVERIFIED HOAX ($conf%)",
                                            color = if (isReal) Color(0xFF34D399) else Color(0xFFF87171),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                Text(
                                    text = msg.text,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                )
                            }
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0284C7).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            AiSparkleIcon(modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = Color(0xFF00E5FF),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "FactScan AI is thinking...",
                                    color = Color(0xFF00E5FF),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Input Row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF0F172A))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(26.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = "Ask FactScan AI anything...",
                            color = Color(0xFF64748B),
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (inputText.isNotBlank() && !isThinking)
                                Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF0284C7)))
                            else
                                Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF334155)))
                        )
                        .clickable(enabled = inputText.isNotBlank() && !isThinking) {
                            sendMessage(inputText)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "➤",
                        color = if (inputText.isNotBlank() && !isThinking) Color(0xFF070A11) else Color(0xFF64748B),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalysisDetailSheet(
    item: AnalysisItem,
    onClose: () -> Unit,
    onToggleBookmark: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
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

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (item.formatType.isNotBlank() && item.formatType != "TEXT_CLAIM") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFE0F2FE))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = item.formatType.replace("_", " "),
                            color = Color(0xFF0369A1),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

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

                if (item.keyFindings.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Key Findings:", color = Color(0xFF334155), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    item.keyFindings.take(3).forEach { finding ->
                        Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                            Text(text = "• ", color = Color(0xFF2563EB), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = finding, color = Color(0xFF475569), fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }

        if (item.whyThisResult.isNotBlank() || item.verdictJustification.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            WhyThisResultSection(
                whyThisResult = item.whyThisResult,
                verdictJustification = item.verdictJustification,
                isReal = item.isReal
            )
        }

        val detailSteps = when {
            item.reasoningSteps.isNotEmpty() -> item.reasoningSteps
            item.aiReasoningSteps.isNotEmpty() -> item.aiReasoningSteps
            else -> emptyList()
        }
        if (detailSteps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            ReasoningChainCard(
                reasoningSteps = detailSteps,
                engineName = if (item.geminiReasoningEngine.isNotBlank()) item.geminiReasoningEngine else "FactScan AI Evidentiary Reasoning"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onToggleBookmark != null) {
                OutlinedButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF2563EB))
                ) {
                    Text(
                        text = if (item.isSaved) "â˜… Bookmarked" else "â˜† Bookmark",
                        color = Color(0xFF2563EB),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Button(
                onClick = onClose,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                Text(text = "Close", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Sub Tab Content Composable Pages - Real Backend History (Option B)
@Composable
private fun HistoryTabContent(
    historyViewModel: HistoryViewModel = viewModel(),
    onItemClick: (AnalysisItem) -> Unit
) {
    val uiState by historyViewModel.uiState.collectAsState()
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val filteredItems = uiState.items.filter { item ->
        val matchesSearch = item.headline.contains(uiState.searchQuery, ignoreCase = true) ||
                item.publisher.contains(uiState.searchQuery, ignoreCase = true)
        val matchesFilter = when (uiState.selectedFilter) {
            "Real" -> item.isReal && item.confidence >= 80
            "Fake" -> !item.isReal && item.confidence >= 80
            "Uncertain" -> item.confidence < 80
            else -> true
        }
        matchesSearch && matchesFilter
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text(text = "Clear All History", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A)) },
            text = { Text("Are you sure you want to remove all your past fact checks? This cannot be undone.", color = Color(0xFF64748B)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirmDialog = false
                        historyViewModel.clearAllHistory()
                    }
                ) {
                    Text("Clear All", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Row: Title + Refresh/Clear Icon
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Refresh Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .clickable { historyViewModel.loadHistory() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "↻", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                }

                // Clear All Button (if items exist)
                if (uiState.items.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEE2E2))
                            .clickable { showClearConfirmDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🗑️", fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Error Banner
        if (uiState.errorMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                border = BorderStroke(1.dp, Color(0xFFFECACA)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = Color(0xFF991B1B),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { historyViewModel.loadHistory() }) {
                        Text("Retry", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Status Message Banner
        if (uiState.statusMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.statusMessage ?: "",
                        color = Color(0xFF166534),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { historyViewModel.clearStatusMessage() }) {
                        Text("Dismiss", color = Color(0xFF16A34A), fontSize = 12.sp)
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { historyViewModel.onSearchQueryChange(it) },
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
                val isSelected = uiState.selectedFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF0F172A) else Color(0xFFF1F5F9))
                        .clickable { historyViewModel.onFilterChange(filter) }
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

        if (uiState.isLoading && uiState.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2563EB))
            }
        } else if (filteredItems.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (uiState.searchQuery.isNotBlank()) "No Matching Checks" else "No Verification History",
                        color = Color(0xFF0F172A),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (uiState.searchQuery.isNotBlank()) "Try searching for a different keyword or filter." else "Fact checks you submit in FactScan AI will appear here automatically.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { historyViewModel.loadHistory() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Refresh History", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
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
                    text = " checks found",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            filteredItems.forEach { item ->
                RecentAnalysisCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onBookmarkClick = { historyViewModel.toggleBookmark(item) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun InsightsTabContent() {
    val theme = com.simats.factscanai.ui.theme.AppTheme.colors
    val coroutineScope = rememberCoroutineScope()
    val contentRepository = remember { com.simats.factscanai.data.repository.ContentRepositoryImpl() }
    var activityPeriod by remember { mutableStateOf("week") }
    var personalAnalysis by remember { mutableStateOf<PersonalAnalysisResponse?>(null) }
    var isLoadingAnalysis by remember { mutableStateOf(true) }

    LaunchedEffect(activityPeriod) {
        isLoadingAnalysis = true
        val res = withContext(Dispatchers.IO) {
            contentRepository.getPersonalAnalysis(activityPeriod.lowercase())
        }
        res.onSuccess { data ->
            personalAnalysis = data
        }
        isLoadingAnalysis = false
    }

    val summary = personalAnalysis?.summary
    val activity = personalAnalysis?.activity
    val totalAnalyzed = summary?.totalAnalyzed ?: 0
    val realCount = summary?.realCount ?: 0
    val fakeCount = summary?.fakeCount ?: 0
    val uncertainCount = summary?.uncertainCount ?: 0
    val realPct = if (summary?.realPct != 0) summary?.realPct ?: 0 else if (totalAnalyzed > 0) (realCount * 100 / totalAnalyzed) else 0
    val fakePct = if (summary?.fakePct != 0) summary?.fakePct ?: 0 else if (totalAnalyzed > 0) (fakeCount * 100 / totalAnalyzed) else 0
    val uncertainPct = if (summary?.uncertainPct != 0) summary?.uncertainPct ?: 0 else if (totalAnalyzed > 0) (uncertainCount * 100 / totalAnalyzed) else 0

    // Gamified Literacy Shield Tier
    val (shieldTitle, shieldDesc, shieldColor, shieldBg) = when {
        totalAnalyzed >= 15 -> listOf("Master Misinformation Sleuth", "Top 5% accuracy. Exceptional critical evaluation habits across all domains.", Color(0xFFD97706), Color(0xFFFEF3C7))
        totalAnalyzed >= 5 -> listOf("Vigilant Fact Checker", "Active news verifier. Routinely validates breaking claims before sharing.", Color(0xFF2563EB), Color(0xFFEFF6FF))
        else -> listOf("Truth Seeker", "Getting started with critical literacy. Check more breaking claims to level up.", Color(0xFF166534), Color(0xFFDCFCE7))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Row: Title + Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Your Insights", color = Color(0xFF0F172A), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Personal analytics & digital literacy score", color = Color(0xFF64748B), fontSize = 13.sp)
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(3.dp)
            ) {
                listOf("Week", "Month").forEach { period ->
                    val isSel = activityPeriod.equals(period, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) Color.White else Color.Transparent)
                            .clickable { activityPeriod = period.lowercase() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = period,
                            color = if (isSel) Color(0xFF0F172A) else Color(0xFF64748B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 1: Authentic Personal Activity & Gamified Shield
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A162B)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AUTHENTIC PERSONAL ACTIVITY",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = totalAnalyzed.toString(),
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "claims & articles verified",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(shieldBg as Color),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = "Shield Badge",
                            tint = shieldColor as Color,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Rank: ${shieldTitle as String}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Result Breakdown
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

                            val rSweep = if (totalAnalyzed > 0) (realPct * 3.6f) else 0f
                            val fSweep = if (totalAnalyzed > 0) (fakePct * 3.6f) else 0f

                            if (rSweep > 0) {
                                drawArc(color = Color(0xFF166534), startAngle = -90f, sweepAngle = rSweep, useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            }
                            if (fSweep > 0) {
                                drawArc(color = Color(0xFFDC2626), startAngle = -90f + rSweep, sweepAngle = fSweep, useCenter = false, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = totalAnalyzed.toString(), color = Color(0xFF0F172A), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Text(text = "Total", color = Color(0xFF64748B), fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LegendItem(color = Color(0xFF166534), label = "Real", percentage = "$realPct%", count = realCount.toString())
                        LegendItem(color = Color(0xFFDC2626), label = "Fake", percentage = "$fakePct%", count = fakeCount.toString())
                        LegendItem(color = Color(0xFF92400E), label = "Uncertain", percentage = "$uncertainPct%", count = uncertainCount.toString())
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 3: 7-Day Activity Bar Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Weekly Scan Activity",
                    color = Color(0xFF0F172A),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = activity?.periodLabel ?: "$totalAnalyzed checks in past week",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                val daysList = activity?.days ?: emptyList()
                if (daysList.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        daysList.forEach { d ->
                            BarChartItem(
                                day = d.day.take(1),
                                count = d.count,
                                heightFraction = d.heightFraction.coerceIn(0.1f, 1f),
                                isHighlighted = d.isToday
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No scan activity in selected period", color = Color(0xFF94A3B8), fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 4: Common Suspicious Patterns
        val patterns = personalAnalysis?.suspiciousPatterns ?: emptyList()
        if (patterns.isNotEmpty()) {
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

                    Spacer(modifier = Modifier.height(14.dp))

                    patterns.forEach { p ->
                        PatternProgressRow(
                            title = p.title,
                            count = p.label,
                            progress = p.progress
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Card 5: AI Habit Insight
        val habitInsight = personalAnalysis?.aiHabitInsight
        if (!habitInsight.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFEFF6FF))
                    .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Insight",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AI Literacy Assessment",
                            color = Color(0xFF1E40AF),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = habitInsight,
                            color = Color(0xFF1E3A8A),
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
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

// Sub Tab Content Composable Pages - Real Backend Saved Articles (Option C)
@Composable
private fun SavedTabContent(
    savedViewModel: SavedViewModel = viewModel(),
    onItemClick: (AnalysisItem) -> Unit
) {
    val uiState by savedViewModel.uiState.collectAsState()

    val filteredSaved = uiState.items.filter { item ->
        val matchesSearch = item.headline.contains(uiState.searchQuery, ignoreCase = true) ||
                item.publisher.contains(uiState.searchQuery, ignoreCase = true)
        val matchesFilter = when (uiState.selectedFilter) {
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

        // Top Row: Title + Refresh Button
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
                    .background(Color(0xFFF1F5F9))
                    .clickable { savedViewModel.loadSavedArticles() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Bookmarks",
                    tint = Color(0xFF334155),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Error Banner
        if (uiState.errorMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                border = BorderStroke(1.dp, Color(0xFFFECACA)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = Color(0xFF991B1B),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { savedViewModel.loadSavedArticles() }) {
                        Text("Retry", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Status Message Banner
        if (uiState.statusMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.statusMessage ?: "",
                        color = Color(0xFF166534),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { savedViewModel.clearStatusMessage() }) {
                        Text("Dismiss", color = Color(0xFF16A34A), fontSize = 12.sp)
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { savedViewModel.onSearchQueryChange(it) },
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
                val isSelected = uiState.selectedFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF0F172A) else Color(0xFFF1F5F9))
                        .clickable { savedViewModel.onFilterChange(filter) }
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

        if (uiState.isLoading && uiState.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2563EB))
            }
        } else if (filteredSaved.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (uiState.searchQuery.isNotBlank()) "No Matching Bookmarks" else "No Saved Articles",
                        color = Color(0xFF0F172A),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (uiState.searchQuery.isNotBlank()) "No bookmarked articles match your search." else "Bookmark important fact checks from History or Recent Checks to review them anytime.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { savedViewModel.loadSavedArticles() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Refresh Bookmarks", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // ALL SAVED ARTICLES header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ALL SAVED ARTICLES",
                    color = Color(0xFF2563EB),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = " saved",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            filteredSaved.forEach { item ->
                SavedArticleCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onRemoveBookmarkClick = { savedViewModel.removeSavedArticle(item.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SavedArticleCard(
    item: AnalysisItem,
    onClick: () -> Unit,
    onRemoveBookmarkClick: (() -> Unit)? = null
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
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (onRemoveBookmarkClick != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onRemoveBookmarkClick() }
                            .padding(5.dp),
                        contentAlignment = Alignment.Center
                    ) {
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
                } else {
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

            if (!item.whyThisResult.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "💡 " + item.whyThisResult!!,
                        color = Color(0xFF334155),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileTabContent(
    currentUserName: String = "Alex Morgan",
    currentUserEmail: String = "alex.morgan@example.com",
    sessionManager: com.simats.factscanai.data.local.SessionManager? = null,
    verificationStorage: com.simats.factscanai.data.local.VerificationStorage? = null,
    historyViewModel: HistoryViewModel? = null,
    onHistoryCleared: () -> Unit = {},
    onInsightsClick: () -> Unit,
    onLogoutClick: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val contentRepository = remember { com.simats.factscanai.data.repository.ContentRepositoryImpl() }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showHelpSupportDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var supportInquiryText by remember { mutableStateOf("") }
    var supportInquiryType by remember { mutableStateOf("INACCURATE_SOURCE") }
    var isSubmittingSupport by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var statusMessage by remember { mutableStateOf<String?>(null) }
    val savedNotif = remember { sessionManager?.isNotificationsEnabled() ?: true }
    var notificationsEnabled by remember {
        mutableStateOf(savedNotif && NotificationHelper.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationsEnabled = isGranted
        sessionManager?.setNotificationsEnabled(isGranted)
        if (isGranted) {
            NotificationHelper.sendTestNotification(context)
            statusMessage = "Notification access granted! Test alert sent."
        } else {
            statusMessage = "Notification access denied in device settings."
        }
    }
    var selectedLanguage by remember { mutableStateOf("English") }
    var strictModeEnabled by remember { mutableStateOf(true) }
    var autoSaveEnabled by remember { mutableStateOf(true) }
    var accountType by remember { mutableStateOf("Personal account") }
    var userName by remember { mutableStateOf(currentUserName) }
    var userEmail by remember { mutableStateOf(currentUserEmail) }
    var showAccountSheet by remember { mutableStateOf(false) }

    var selectedThemeName by remember { mutableStateOf("Electric Blue") }
    var activeAccentColor by remember { mutableStateOf(Color(0xFF2563EB)) }

    val accountSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Profile & Settings",
            color = Color(0xFF0F172A),
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Top Dark Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showAccountSheet = true },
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
                    Text(text = "AM", color = activeAccentColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = userName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = userEmail, color = Color(0xFF94A3B8), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = accountType, color = activeAccentColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E293B))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = "Manage ⚙️", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "✓", color = Color(0xFF166534), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = statusMessage!!, color = Color(0xFF166534), fontSize = 13.sp, fontWeight = FontWeight.Medium)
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
            color = activeAccentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Comprehensive Theme Customization Suite
        val themeController = com.simats.factscanai.ui.theme.AppTheme.controller
        var activeThemeMode by remember { mutableStateOf(themeController.currentMode) }
        var currentPalette by remember { mutableStateOf(themeController.currentPalette) }

        com.simats.factscanai.ui.components.ThemeModeSelector(
            selectedMode = activeThemeMode,
            onModeSelected = { mode ->
                activeThemeMode = mode
                themeController.setMode(mode)
                sessionManager?.saveThemeMode(mode)
                statusMessage = "Display mode updated to ${mode.title}"
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        com.simats.factscanai.ui.components.ThemePaletteGrid(
            selectedPalette = currentPalette,
            onPaletteSelected = { palette ->
                currentPalette = palette
                selectedThemeName = palette.name
                activeAccentColor = palette.primary
                themeController.setPalette(palette)
                sessionManager?.saveThemeName(palette.name)
                sessionManager?.saveAccentColor(palette.hex)
                statusMessage = "Theme accent set to ${palette.name}"
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        com.simats.factscanai.ui.components.ThemePreviewCard()

        Spacer(modifier = Modifier.height(24.dp))

        // Section: API KEYS & ACCESS CONTROLS
        Text(
            text = "API KEYS & ACCESS CONTROLS",
            color = activeAccentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        val initialSavedKey = remember { sessionManager?.getCustomGeminiApiKey() ?: "" }
        var userApiKey by remember { mutableStateOf(initialSavedKey) }
        var isKeySaved by remember { mutableStateOf(initialSavedKey.isNotBlank()) }
        var isSavingKey by remember { mutableStateOf(false) }

        val initialSavedOpenAiKey = remember { sessionManager?.getCustomOpenAiApiKey() ?: "" }
        var userOpenAiKey by remember { mutableStateOf(initialSavedOpenAiKey) }
        var isOpenAiKeySaved by remember { mutableStateOf(initialSavedOpenAiKey.isNotBlank()) }
        var isSavingOpenAiKey by remember { mutableStateOf(false) }

        // Fetch cloud settings if local key is not yet populated
        LaunchedEffect(Unit) {
            val profileRepo = com.simats.factscanai.data.repository.ProfileRepositoryImpl()
            withContext(Dispatchers.IO) {
                profileRepo.getSettings().onSuccess { resp ->
                    val cloudKey = resp.settings?.customGeminiApiKey
                    if (!cloudKey.isNullOrBlank() && userApiKey.isBlank()) {
                        userApiKey = cloudKey
                        isKeySaved = true
                        sessionManager?.saveCustomGeminiApiKey(cloudKey)
                        com.simats.factscanai.data.remote.RetrofitClient.setCustomGeminiApiKey(cloudKey)
                    }
                    val cloudOpenAiKey = resp.settings?.customOpenAiApiKey
                    if (!cloudOpenAiKey.isNullOrBlank() && userOpenAiKey.isBlank()) {
                        userOpenAiKey = cloudOpenAiKey
                        isOpenAiKeySaved = true
                        sessionManager?.saveCustomOpenAiApiKey(cloudOpenAiKey)
                        com.simats.factscanai.data.remote.RetrofitClient.setCustomOpenAiApiKey(cloudOpenAiKey)
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "\uD83D\uDD11", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Google Gemini API Key",
                            color = Color(0xFF0F172A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isKeySaved) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "\u2714 Live AI Active",
                                color = Color(0xFF166534),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Offline ML Fallback",
                                color = Color(0xFF64748B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Provide your Gemini API key to grant full live fact-checking, URL parsing, and web corroboration.",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = userApiKey,
                    onValueChange = {
                        userApiKey = it
                        isKeySaved = (it.trim().isNotBlank() && it.trim() == initialSavedKey)
                    },
                    placeholder = { Text("Paste AIzaSy... key from Google AI Studio", color = Color(0xFF94A3B8), fontSize = 12.sp) },
                    trailingIcon = {
                        if (userApiKey.isNotBlank()) {
                            TextButton(onClick = {
                                userApiKey = ""
                                isKeySaved = false
                            }) {
                                Text("Clear", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            TextButton(onClick = {
                                val clip = clipboardManager.getText()?.text ?: ""
                                if (clip.isNotBlank()) {
                                    userApiKey = clip.trim()
                                    isKeySaved = false
                                }
                            }) {
                                Text("PASTE", color = activeAccentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedBorderColor = activeAccentColor,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Get key at aistudio.google.com \u2197",
                        color = activeAccentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/app/apikey"))
                                context.startActivity(intent)
                            } catch (e: Exception) {}
                        }
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isKeySaved) {
                            TextButton(
                                onClick = {
                                    userApiKey = ""
                                    isKeySaved = false
                                    sessionManager?.clearCustomGeminiApiKey()
                                    com.simats.factscanai.data.remote.RetrofitClient.setCustomGeminiApiKey(null)
                                    coroutineScope.launch {
                                        val profileRepo = com.simats.factscanai.data.repository.ProfileRepositoryImpl()
                                        withContext(Dispatchers.IO) {
                                            profileRepo.updateSettings(
                                                com.simats.factscanai.data.model.UpdateSettingsRequest(
                                                    strictVerification = strictModeEnabled,
                                                    autoSaveHistory = autoSaveEnabled,
                                                    notificationsEnabled = notificationsEnabled,
                                                    customGeminiApiKey = ""
                                                )
                                            )
                                        }
                                    }
                                    statusMessage = "Gemini key disconnected. Using local ML engine."
                                },
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("Disconnect", color = Color(0xFFDC2626), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        Button(
                            onClick = {
                                var trimmedKey = userApiKey.trim()
                                if (trimmedKey.isBlank()) {
                                    val clip = clipboardManager.getText()?.text?.trim() ?: ""
                                    if (clip.isNotBlank()) {
                                        trimmedKey = clip
                                        userApiKey = clip
                                    } else {
                                        statusMessage = "Please paste your Gemini API key from Google AI Studio."
                                        return@Button
                                    }
                                }

                                isSavingKey = true
                                // 1. Save locally in SessionManager
                                sessionManager?.saveCustomGeminiApiKey(trimmedKey)
                                // 2. Immediately inject into RetrofitClient for all outgoing fact-check calls
                                com.simats.factscanai.data.remote.RetrofitClient.setCustomGeminiApiKey(trimmedKey)
                                isKeySaved = true

                                // 3. Sync to backend settings table
                                coroutineScope.launch {
                                    val profileRepo = com.simats.factscanai.data.repository.ProfileRepositoryImpl()
                                    withContext(Dispatchers.IO) {
                                        profileRepo.updateSettings(
                                            com.simats.factscanai.data.model.UpdateSettingsRequest(
                                                strictVerification = strictModeEnabled,
                                                autoSaveHistory = autoSaveEnabled,
                                                notificationsEnabled = notificationsEnabled,
                                                customGeminiApiKey = trimmedKey
                                            )
                                        )
                                    }
                                    isSavingKey = false
                                    statusMessage = "Gemini API Key activated for live URL & text analysis!"
                                }
                            },
                            modifier = Modifier.height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isKeySaved) Color(0xFF166534) else activeAccentColor,
                                contentColor = Color.White
                            ),
                            enabled = !isSavingKey
                        ) {
                            Text(
                                text = if (isSavingKey) "Activating..." else if (isKeySaved) "\u2714 Connected" else if (userApiKey.isBlank()) "Paste & Connect" else "Connect Key",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Card: OpenAI ChatGPT API Key
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "\uD83E\uDD16", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "OpenAI ChatGPT API Key",
                            color = Color(0xFF0F172A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (isOpenAiKeySaved) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "\u2714 ChatGPT Active",
                                color = Color(0xFF166534),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Optional Agent",
                                color = Color(0xFF64748B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Provide your OpenAI key to empower verification with GPT-4o reasoning, deep fake debunking, and instant cross-validation.",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = userOpenAiKey,
                    onValueChange = {
                        userOpenAiKey = it
                        isOpenAiKeySaved = (it.trim().isNotBlank() && it.trim() == initialSavedOpenAiKey)
                    },
                    placeholder = { Text("Paste sk-proj-... key from OpenAI Platform", color = Color(0xFF94A3B8), fontSize = 12.sp) },
                    trailingIcon = {
                        if (userOpenAiKey.isNotBlank()) {
                            TextButton(onClick = {
                                userOpenAiKey = ""
                                isOpenAiKeySaved = false
                            }) {
                                Text("Clear", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            TextButton(onClick = {
                                val clip = clipboardManager.getText()?.text ?: ""
                                if (clip.isNotBlank()) {
                                    userOpenAiKey = clip.trim()
                                    isOpenAiKeySaved = false
                                }
                            }) {
                                Text("PASTE", color = activeAccentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedBorderColor = activeAccentColor,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Get key at platform.openai.com \u2197",
                        color = activeAccentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://platform.openai.com/api-keys"))
                                context.startActivity(intent)
                            } catch (e: Exception) {}
                        }
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isOpenAiKeySaved) {
                            TextButton(
                                onClick = {
                                    userOpenAiKey = ""
                                    isOpenAiKeySaved = false
                                    sessionManager?.clearCustomOpenAiApiKey()
                                    com.simats.factscanai.data.remote.RetrofitClient.setCustomOpenAiApiKey(null)
                                    coroutineScope.launch {
                                        val profileRepo = com.simats.factscanai.data.repository.ProfileRepositoryImpl()
                                        withContext(Dispatchers.IO) {
                                            profileRepo.updateSettings(
                                                com.simats.factscanai.data.model.UpdateSettingsRequest(
                                                    strictVerification = strictModeEnabled,
                                                    autoSaveHistory = autoSaveEnabled,
                                                    notificationsEnabled = notificationsEnabled,
                                                    customGeminiApiKey = userApiKey.trim().takeIf { it.isNotBlank() },
                                                    customOpenAiApiKey = ""
                                                )
                                            )
                                        }
                                    }
                                    statusMessage = "OpenAI ChatGPT key disconnected."
                                },
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("Disconnect", color = Color(0xFFDC2626), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        Button(
                            onClick = {
                                var trimmedKey = userOpenAiKey.trim()
                                if (trimmedKey.isBlank()) {
                                    val clip = clipboardManager.getText()?.text?.trim() ?: ""
                                    if (clip.isNotBlank()) {
                                        trimmedKey = clip
                                        userOpenAiKey = clip
                                    } else {
                                        statusMessage = "Please paste your OpenAI API key from platform.openai.com."
                                        return@Button
                                    }
                                }

                                isSavingOpenAiKey = true
                                sessionManager?.saveCustomOpenAiApiKey(trimmedKey)
                                com.simats.factscanai.data.remote.RetrofitClient.setCustomOpenAiApiKey(trimmedKey)
                                isOpenAiKeySaved = true

                                coroutineScope.launch {
                                    val profileRepo = com.simats.factscanai.data.repository.ProfileRepositoryImpl()
                                    withContext(Dispatchers.IO) {
                                        profileRepo.updateSettings(
                                            com.simats.factscanai.data.model.UpdateSettingsRequest(
                                                strictVerification = strictModeEnabled,
                                                autoSaveHistory = autoSaveEnabled,
                                                notificationsEnabled = notificationsEnabled,
                                                customGeminiApiKey = userApiKey.trim().takeIf { it.isNotBlank() },
                                                customOpenAiApiKey = trimmedKey
                                            )
                                        )
                                    }
                                    isSavingOpenAiKey = false
                                    statusMessage = "OpenAI ChatGPT API Key activated for live analysis!"
                                }
                            },
                            modifier = Modifier.height(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOpenAiKeySaved) Color(0xFF166534) else activeAccentColor,
                                contentColor = Color.White
                            ),
                            enabled = !isSavingOpenAiKey
                        ) {
                            Text(
                                text = if (isSavingOpenAiKey) "Activating..." else if (isOpenAiKeySaved) "\u2714 Connected" else if (userOpenAiKey.isBlank()) "Paste & Connect" else "Connect Key",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section: SUPPORT & DATA CONTROL
        Text(
            text = "SUPPORT & DATA CONTROL",
            color = activeAccentColor,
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
                ProfileMenuItem(
                    title = "Clear Local Check History",
                    subtitle = "Remove all cached verification logs",
                    trailingText = "Clear",
                    onClick = {
                        showClearHistoryDialog = true
                    }
                )
                ProfileMenuItem(
                    title = "Help & Support",
                    subtitle = "Get assistance or report inaccurate analysis",
                    trailingText = null,
                    onClick = {
                        showHelpSupportDialog = true
                    }
                )
                ProfileMenuItem(
                    title = "About FactScan AI",
                    subtitle = "Version 2.0.1 · Enterprise Fact Engine",
                    trailingText = null,
                    onClick = {
                        showAboutDialog = true
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout Button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                    statusMessage = "Logged out of profile session"
                    onLogoutClick()
                },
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
                    text = "🚪  Logout / Reset Session",
                    color = Color(0xFF991B1B),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 1. Clear Local Check History Dialog
        if (showClearHistoryDialog) {
            AlertDialog(
                onDismissRequest = { showClearHistoryDialog = false },
                title = {
                    Text(
                        text = "Clear Local History?",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        fontSize = 18.sp
                    )
                },
                text = {
                    Text(
                        text = "This will remove all cached verification records and reset your local analysis feed. This action cannot be undone.",
                        color = Color(0xFF64748B),
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showClearHistoryDialog = false
                            verificationStorage?.clearAll()
                            historyViewModel?.clearAllHistory()
                            onHistoryCleared()
                            statusMessage = "Local history and verification cache cleared successfully!"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Clear All", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearHistoryDialog = false }) {
                        Text(text = "Cancel", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }

        // 2. Help & Support Dialog (Interactive Ticket & Feedback Submission)
        if (showHelpSupportDialog) {
            AlertDialog(
                onDismissRequest = { if (!isSubmittingSupport) showHelpSupportDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🎧", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Help & Support",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            fontSize = 18.sp
                        )
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Submit an inquiry or report an inaccurate verification analysis directly to the FactScan AI engineering team.",
                            color = Color(0xFF64748B),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Issue Type:",
                            color = Color(0xFF334155),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Report Inaccuracy" to "INACCURATE_SOURCE", "General Help" to "OTHER").forEach { (label, key) ->
                                val isSelected = supportInquiryType == key
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) activeAccentColor else Color(0xFFF1F5F9))
                                        .clickable { supportInquiryType = key }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.White else Color(0xFF475569),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = supportInquiryText,
                            onValueChange = { supportInquiryText = it },
                            placeholder = { Text("Describe the issue or feedback...", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedBorderColor = activeAccentColor,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (supportInquiryText.isNotBlank()) {
                                isSubmittingSupport = true
                                coroutineScope.launch {
                                    val res = withContext(Dispatchers.IO) {
                                        contentRepository.submitFeedback(
                                            comment = supportInquiryText.trim(),
                                            type = supportInquiryType
                                        )
                                    }
                                    isSubmittingSupport = false
                                    showHelpSupportDialog = false
                                    supportInquiryText = ""
                                    res.onSuccess {
                                        statusMessage = "Thank you! Support ticket submitted successfully."
                                    }.onFailure { err ->
                                        statusMessage = "Support request logged locally: ${err.message}"
                                    }
                                }
                            }
                        },
                        enabled = !isSubmittingSupport && supportInquiryText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = activeAccentColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isSubmittingSupport) "Submitting..." else "Submit Ticket",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showHelpSupportDialog = false },
                        enabled = !isSubmittingSupport
                    ) {
                        Text(text = "Close", color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }

        // 3. About FactScan AI Dialog
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🛡️", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "About FactScan AI",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            fontSize = 18.sp
                        )
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "FactScan AI Enterprise Fact Engine",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Version 2.0.1 (Build 2026.10)",
                            color = activeAccentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "FactScan AI combines real-time natural language processing, web scraping, and multi-source journalistic corroboration to detect misinformation across URLs, pasted claims, and documents.",
                            color = Color(0xFF475569),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(text = "• Local Storage: Active", color = Color(0xFF334155), fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "• Backend Engine: Connected", color = Color(0xFF166534), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "• AI Verification: Real / Fake / Misleading", color = Color(0xFF334155), fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showAboutDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = activeAccentColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Done", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Version Footer
        Text(
            text = "FactScan AI · Version 2.0.1\nInstant Fake News Detection Engine",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showAccountSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSheet = false },
            sheetState = accountSheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            AccountSettingsSheet(
                userName = userName,
                userEmail = userEmail,
                accountType = accountType,
                onSave = { newName, newEmail, newType ->
                    userName = newName
                    userEmail = newEmail
                    accountType = newType
                    showAccountSheet = false
                    statusMessage = "Account settings updated & security assessed (95% Health Rating)"
                },
                onClose = { showAccountSheet = false }
            )
        }
    }
}

@Composable
private fun AccountSettingsSheet(
    userName: String,
    userEmail: String,
    accountType: String,
    onSave: (newName: String, newEmail: String, newType: String) -> Unit,
    onClose: () -> Unit
) {
    var nameInput by remember { mutableStateOf(userName) }
    var emailInput by remember { mutableStateOf(userEmail) }
    var typeInput by remember { mutableStateOf(accountType) }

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
                text = "Account Settings & Health",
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

        Spacer(modifier = Modifier.height(14.dp))

        // Account Assessment Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A162B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACCOUNT SECURITY ASSESSMENT",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF065F46))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(text = "95% Excellent", color = Color(0xFFA7F3D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "42 / 500 Checks", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Daily Quota Used", color = Color(0xFF94A3B8), fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "✓ 2FA Active", color = Color(0xFF60A5FA), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Email & API Verified", color = Color(0xFF94A3B8), fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Full Name",
            color = Color(0xFF0F172A),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF8FAFC),
                unfocusedContainerColor = Color(0xFFF8FAFC),
                focusedBorderColor = Color(0xFF2563EB),
                unfocusedBorderColor = Color(0xFFE2E8F0)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Email Address",
            color = Color(0xFF0F172A),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = emailInput,
            onValueChange = { emailInput = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF8FAFC),
                unfocusedContainerColor = Color(0xFFF8FAFC),
                focusedBorderColor = Color(0xFF2563EB),
                unfocusedBorderColor = Color(0xFFE2E8F0)
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Account Role & Access Tier",
            color = Color(0xFF0F172A),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (typeInput == "Personal account") Color(0xFF2563EB) else Color(0xFFF1F5F9))
                    .clickable { typeInput = "Personal account" }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Personal Account",
                    color = if (typeInput == "Personal account") Color.White else Color(0xFF334155),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (typeInput == "Verified Fact Analyst") Color(0xFF2563EB) else Color(0xFFF1F5F9))
                    .clickable { typeInput = "Verified Fact Analyst" }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Fact Analyst",
                    color = if (typeInput == "Verified Fact Analyst") Color.White else Color(0xFF334155),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                onSave(nameInput, emailInput, typeInput)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
        ) {
            Text(text = "Save Account Settings", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ProfileToggleItem(
    title: String,
    subtitle: String,
    isChecked: Boolean,
    activeAccentColor: Color = Color(0xFF2563EB),
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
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
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Color(0xFF64748B),
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 26.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (isChecked) activeAccentColor else Color(0xFFCBD5E1))
                .clickable { onCheckedChange(!isChecked) },
            contentAlignment = if (isChecked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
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
        drawPath(path = path, color = Color(0xFF38BDF8))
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
    Canvas(modifier = Modifier.size(20.dp)) {
        val path1 = Path().apply {
            moveTo(14.dp.toPx(), 6.dp.toPx())
            lineTo(10.dp.toPx(), 10.dp.toPx())
        }
        drawPath(path = path1, color = Color(0xFF2563EB), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

        drawRoundRect(
            color = Color(0xFF2563EB),
            topLeft = Offset(2.dp.toPx(), 8.dp.toPx()),
            size = Size(10.dp.toPx(), 10.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )

        drawRoundRect(
            color = Color(0xFF2563EB),
            topLeft = Offset(8.dp.toPx(), 2.dp.toPx()),
            size = Size(10.dp.toPx(), 10.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
private fun PasteDocIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        drawRoundRect(
            color = Color(0xFF166534),
            topLeft = Offset(3.dp.toPx(), 5.dp.toPx()),
            size = Size(14.dp.toPx(), 13.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF166534),
            topLeft = Offset(7.dp.toPx(), 2.dp.toPx()),
            size = Size(6.dp.toPx(), 4.dp.toPx()),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawLine(
            color = Color(0xFF166534),
            start = Offset(6.dp.toPx(), 10.dp.toPx()),
            end = Offset(14.dp.toPx(), 10.dp.toPx()),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF166534),
            start = Offset(6.dp.toPx(), 13.dp.toPx()),
            end = Offset(11.dp.toPx(), 13.dp.toPx()),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun UploadDocIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        drawRoundRect(
            color = Color(0xFF7E22CE),
            topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
            size = Size(14.dp.toPx(), 15.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
        val path = Path().apply {
            moveTo(10.dp.toPx(), 14.dp.toPx())
            lineTo(10.dp.toPx(), 7.dp.toPx())
            moveTo(7.dp.toPx(), 9.5.dp.toPx())
            lineTo(10.dp.toPx(), 6.5.dp.toPx())
            lineTo(13.dp.toPx(), 9.5.dp.toPx())
        }
        drawPath(path = path, color = Color(0xFF7E22CE), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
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
    val color = if (isSelected) com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color(0xFF818CF8)
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(2.dp.toPx(), h * 0.45f)
            lineTo(w / 2f, 2.dp.toPx())
            lineTo(w - 2.dp.toPx(), h * 0.45f)
            lineTo(w - 2.dp.toPx(), h - 2.dp.toPx())
            lineTo(2.dp.toPx(), h - 2.dp.toPx())
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

        val doorPath = Path().apply {
            moveTo(w * 0.38f, h - 2.dp.toPx())
            lineTo(w * 0.38f, h * 0.58f)
            lineTo(w * 0.62f, h * 0.58f)
            lineTo(w * 0.62f, h - 2.dp.toPx())
        }
        drawPath(path = doorPath, color = color, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun FilesFolderNavIcon(isSelected: Boolean) {
    val color = if (isSelected) com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color(0xFF818CF8)
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val folderPath = Path().apply {
            moveTo(2.dp.toPx(), 4.dp.toPx())
            lineTo(w * 0.4f, 4.dp.toPx())
            lineTo(w * 0.52f, 7.dp.toPx())
            lineTo(w - 2.dp.toPx(), 7.dp.toPx())
            lineTo(w - 2.dp.toPx(), h - 3.dp.toPx())
            lineTo(2.dp.toPx(), h - 3.dp.toPx())
            close()
        }
        drawPath(path = folderPath, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun SavedNavIcon(isSelected: Boolean) {
    val color = if (isSelected) com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color(0xFF818CF8)
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(4.dp.toPx(), 2.dp.toPx())
            lineTo(w - 4.dp.toPx(), 2.dp.toPx())
            lineTo(w - 4.dp.toPx(), h - 2.dp.toPx())
            lineTo(w / 2f, h - 7.dp.toPx())
            lineTo(4.dp.toPx(), h - 2.dp.toPx())
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun ProfileNavIcon(isSelected: Boolean) {
    val color = if (isSelected) com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color(0xFF818CF8)
    Canvas(modifier = Modifier.size(22.dp)) {
        val cx = size.width / 2f
        drawCircle(color = color, radius = 4.5.dp.toPx(), center = Offset(cx, 6.5.dp.toPx()), style = Stroke(width = 2.dp.toPx()))
        val bodyPath = Path().apply {
            moveTo(2.5.dp.toPx(), size.height - 2.dp.toPx())
            cubicTo(
                2.5.dp.toPx(), 13.5.dp.toPx(),
                size.width - 2.5.dp.toPx(), 13.5.dp.toPx(),
                size.width - 2.5.dp.toPx(), size.height - 2.dp.toPx()
            )
        }
        drawPath(path = bodyPath, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun AiSparkleIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.width * 0.42f

        // Central large 4-point sparkle star
        val starPath = Path().apply {
            moveTo(cx, cy - radius)
            quadraticTo(cx, cy, cx + radius, cy)
            quadraticTo(cx, cy, cx, cy + radius)
            quadraticTo(cx, cy, cx - radius, cy)
            quadraticTo(cx, cy, cx, cy - radius)
            close()
        }

        drawPath(path = starPath, color = Color.White)

        // Top right small 4-point sparkle star
        val s2R = radius * 0.42f
        val s2X = cx + radius * 0.68f
        val s2Y = cy - radius * 0.6f

        val star2Path = Path().apply {
            moveTo(s2X, s2Y - s2R)
            quadraticTo(s2X, s2Y, s2X + s2R, s2Y)
            quadraticTo(s2X, s2Y, s2X, s2Y + s2R)
            quadraticTo(s2X, s2Y, s2X - s2R, s2Y)
            quadraticTo(s2X, s2Y, s2X, s2Y - s2R)
            close()
        }

        drawPath(path = star2Path, color = Color(0xFFECFEFF))

        // Bottom left tiny sparkle star
        val s3R = radius * 0.28f
        val s3X = cx - radius * 0.62f
        val s3Y = cy + radius * 0.55f

        val star3Path = Path().apply {
            moveTo(s3X, s3Y - s3R)
            quadraticTo(s3X, s3Y, s3X + s3R, s3Y)
            quadraticTo(s3X, s3Y, s3X, s3Y + s3R)
            quadraticTo(s3X, s3Y, s3X - s3R, s3Y)
            quadraticTo(s3X, s3Y, s3X, s3Y - s3R)
            close()
        }

        drawPath(path = star3Path, color = Color(0xFF67E8F9))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
