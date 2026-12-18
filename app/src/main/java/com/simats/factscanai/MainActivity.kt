package com.simats.factscanai
import com.simats.factscanai.data.local.SessionManager
import com.simats.factscanai.data.local.NotificationHelper
import android.os.Build
import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.simats.factscanai.model.AnalysisItem
import com.simats.factscanai.ui.apps.GenuineAppsScreen
import com.simats.factscanai.ui.auth.AuthScreen
import com.simats.factscanai.ui.home.HomeScreen
import com.simats.factscanai.ui.onboarding.OnboardingScreen
import com.simats.factscanai.ui.processing.AiProcessingScreen
import com.simats.factscanai.ui.result.AnalysisInconclusiveScreen
import com.simats.factscanai.ui.result.DetailedAnalysisScreen
import com.simats.factscanai.ui.result.NewsAnalysisResultScreen
import com.simats.factscanai.ui.result.RealNewsArticleScreen
import com.simats.factscanai.ui.splash.SplashScreen
import com.simats.factscanai.ui.theme.FactScanAITheme
import com.simats.factscanai.ui.theme.SplashBackground
import com.simats.factscanai.ui.upload.UploadArticleScreen
import com.simats.factscanai.ui.url.CheckUrlScreen
import kotlin.math.abs

enum class AppScreen {
    SPLASH,
    ONBOARDING,
    AUTH,
    HOME,
    CHECK_URL,
    UPLOAD_ARTICLE,
    AI_PROCESSING,
    DETAILED_ANALYSIS,
    REAL_NEWS,
    NEWS_RESULT,
    INCONCLUSIVE_RESULT,
    GENUINE_APPS
}

class MainActivity : ComponentActivity() {

    private val incomingSharedContent = mutableStateOf<String?>(null)

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val session = SessionManager(this)
        session.setNotificationsEnabled(isGranted)
        if (isGranted) {
            NotificationHelper.sendTestNotification(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize notification channels
        NotificationHelper.createNotificationChannels(this)

        // Preload 7.2MB classifier & ONNX model off the main UI thread so Home renders instantly
        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            com.simats.factscanai.data.local.OfflineFactCheckEngine.initialize(applicationContext)
        }

        // Request notification access on Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!NotificationHelper.hasNotificationPermission(this)) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Extract shared content from launching intent if opened via Android Share Sheet
        handleIncomingIntent(intent)

        setContent {
            FactScanAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = com.simats.factscanai.ui.theme.AppTheme.colors.background
                ) {
                    val sessionManager = remember { SessionManager(this@MainActivity) }
                    val initialScreen = if (sessionManager.isLoggedIn()) AppScreen.HOME else AppScreen.SPLASH
                    val screenBackstack = remember { mutableStateListOf(initialScreen) }
                    val currentScreen = screenBackstack.lastOrNull() ?: AppScreen.SPLASH
                    var currentAnalysisItem by remember { mutableStateOf<AnalysisItem?>(null) }
                    val activeSharedContent by incomingSharedContent
                    var isNavigatingBack by remember { mutableStateOf(false) }

                    // Enable Android System Side Back Swipe Gesture Handler
                    BackHandler(enabled = screenBackstack.size > 1) {
                        isNavigatingBack = true
                        screenBackstack.removeAt(screenBackstack.lastIndex)
                    }

                    fun navigateTo(screen: AppScreen, clearStack: Boolean = false) {
                        isNavigatingBack = false
                        if (clearStack) {
                            screenBackstack.clear()
                            screenBackstack.add(screen)
                        } else {
                            if (screenBackstack.lastOrNull() != screen) {
                                screenBackstack.add(screen)
                            }
                        }
                    }

                    fun navigateBack() {
                        if (screenBackstack.size > 1) {
                            isNavigatingBack = true
                            screenBackstack.removeAt(screenBackstack.lastIndex)
                        }
                    }

                    // Bypasses splash directly to HOME if launched via Android Share Sheet
                    LaunchedEffect(activeSharedContent) {
                        if (!activeSharedContent.isNullOrBlank()) {
                            navigateTo(AppScreen.HOME, clearStack = true)
                        }
                    }

                    // Edge Swipe-Right Gesture Handler (Restricted to edge to avoid interfering with child scrolls)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(screenBackstack.size) {
                                if (screenBackstack.size > 1) {
                                    val edgeThresholdPx = 40f * density
                                    awaitEachGesture {
                                        val down = awaitFirstDown(pass = PointerEventPass.Initial)
                                        // Ignore touches not originating from the left edge
                                        if (down.position.x > edgeThresholdPx) return@awaitEachGesture
                                        var accumulatedDragX = 0f
                                        var isHandled = false

                                        while (true) {
                                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                            val change = event.changes.firstOrNull() ?: break
                                            if (!change.pressed) break

                                            val dragAmountX = change.position.x - change.previousPosition.x
                                            val dragAmountY = change.position.y - change.previousPosition.y

                                            if (abs(dragAmountX) > abs(dragAmountY) * 1.2f) {
                                                accumulatedDragX += dragAmountX
                                                if (accumulatedDragX > 75f && !isHandled) {
                                                    isHandled = true
                                                    change.consume()
                                                    navigateBack()
                                                    break
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                    ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                if (isNavigatingBack) {
                                    // Slide Out to Right (Back Motion)
                                    (slideInHorizontally(animationSpec = tween(320)) { width -> -width / 3 } + fadeIn(tween(320)))
                                        .togetherWith(slideOutHorizontally(animationSpec = tween(320)) { width -> width } + fadeOut(tween(320)))
                                } else {
                                    // Slide In from Right (Forward Motion)
                                    (slideInHorizontally(animationSpec = tween(320)) { width -> width } + fadeIn(tween(320)))
                                        .togetherWith(slideOutHorizontally(animationSpec = tween(320)) { width -> -width / 3 } + fadeOut(tween(320)))
                                }
                            },
                            label = "screen_slide_transition"
                        ) { screen ->
                            when (screen) {
                                AppScreen.SPLASH -> {
                                    SplashScreen(
                                        onStartClick = {
                                            if (sessionManager.isLoggedIn()) {
                                                navigateTo(AppScreen.HOME, clearStack = true)
                                            } else {
                                                navigateTo(AppScreen.ONBOARDING)
                                            }
                                        }
                                    )
                                }
                                AppScreen.ONBOARDING -> {
                                    OnboardingScreen(
                                        onFinishOnboarding = {
                                            if (sessionManager.isLoggedIn()) {
                                                navigateTo(AppScreen.HOME, clearStack = true)
                                            } else {
                                                navigateTo(AppScreen.AUTH)
                                            }
                                        }
                                    )
                                }
                                AppScreen.AUTH -> {
                                    AuthScreen(
                                        onAuthSuccess = {
                                            currentAnalysisItem = null
                                            incomingSharedContent.value = null
                                            navigateTo(AppScreen.HOME, clearStack = true)
                                        },
                                        onBackClick = {
                                            navigateBack()
                                        }
                                    )
                                }
                                AppScreen.HOME -> {
                                    val activeUid = SessionManager(applicationContext).getUserId()
                                    androidx.compose.runtime.key(activeUid) {
                                        HomeScreen(
                                            onLogout = {
                                                SessionManager(applicationContext).clearSession()
                                                navigateTo(AppScreen.AUTH, clearStack = true)
                                            },
                                        sharedContent = activeSharedContent,
                                        onClearSharedContent = {
                                            incomingSharedContent.value = null
                                        },
                                        onNavigateToUrl = {
                                            navigateTo(AppScreen.CHECK_URL)
                                        },
                                        onNavigateToUpload = {
                                            navigateTo(AppScreen.UPLOAD_ARTICLE)
                                        },
                                        onNavigateToAnalyze = {
                                            navigateTo(AppScreen.UPLOAD_ARTICLE)
                                        },
                                        onNavigateToGenuineApps = {
                                            navigateTo(AppScreen.GENUINE_APPS)
                                        }
                                        )
                                    }
                                }
                                AppScreen.CHECK_URL -> {
                                    CheckUrlScreen(
                                        onBackClick = {
                                            navigateBack()
                                        },
                                        onAnalysisComplete = { item ->
                                            currentAnalysisItem = item
                                            navigateTo(AppScreen.AI_PROCESSING)
                                        }
                                    )
                                }
                                AppScreen.UPLOAD_ARTICLE -> {
                                    UploadArticleScreen(
                                        onBackClick = {
                                            navigateBack()
                                        },
                                        onAnalysisComplete = { item ->
                                            currentAnalysisItem = item
                                            navigateTo(AppScreen.AI_PROCESSING)
                                        }
                                    )
                                }
                                AppScreen.AI_PROCESSING -> {
                                    AiProcessingScreen(
                                        analysisItem = currentAnalysisItem,
                                        onBackClick = {
                                            navigateBack()
                                        },
                                        onProcessingFinished = { item ->
                                            currentAnalysisItem = item
                                            val nextScreen = if (item.confidence < 50) {
                                                AppScreen.INCONCLUSIVE_RESULT
                                            } else {
                                                AppScreen.DETAILED_ANALYSIS
                                            }
                                            navigateTo(nextScreen)
                                        }
                                    )
                                }
                                AppScreen.DETAILED_ANALYSIS -> {
                                    DetailedAnalysisScreen(
                                        analysisItem = currentAnalysisItem,
                                        onBackClick = {
                                            navigateBack()
                                        },
                                        onViewFactVerification = {
                                            navigateTo(AppScreen.REAL_NEWS)
                                        }
                                    )
                                }
                                AppScreen.REAL_NEWS -> {
                                    RealNewsArticleScreen(
                                        analysisItem = currentAnalysisItem,
                                        onBackClick = {
                                            navigateBack()
                                        },
                                        onViewResult = {
                                            navigateTo(AppScreen.NEWS_RESULT)
                                        }
                                    )
                                }
                                AppScreen.NEWS_RESULT -> {
                                    NewsAnalysisResultScreen(
                                        analysisItem = currentAnalysisItem,
                                        onBackClick = {
                                            navigateBack()
                                        },
                                        onViewDetailedAnalysis = {
                                            navigateTo(AppScreen.HOME, clearStack = true)
                                        }
                                    )
                                }
                                AppScreen.INCONCLUSIVE_RESULT -> {
                                    AnalysisInconclusiveScreen(
                                        analysisItem = currentAnalysisItem,
                                        onBackClick = {
                                            navigateBack()
                                        },
                                        onVerifyManually = {
                                            navigateTo(AppScreen.HOME, clearStack = true)
                                        },
                                        onAnalyzeAgain = {
                                            navigateTo(AppScreen.HOME, clearStack = true)
                                        }
                                    )
                                }
                                AppScreen.GENUINE_APPS -> {
                                    GenuineAppsScreen(
                                        onBackClick = {
                                            navigateBack()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val type = intent.type ?: ""
        if (type.startsWith("text/")) {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra(Intent.EXTRA_SUBJECT)
            if (!text.isNullOrBlank()) {
                incomingSharedContent.value = text
            }
        } else if (type.startsWith("image/")) {
            @Suppress("DEPRECATION")
            val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            if (uri != null) {
                lifecycleScope.launch {
                    val extracted = com.simats.factscanai.data.local.OcrHelper.extractTextFromUri(applicationContext, uri)
                    if (extracted.isNotBlank()) {
                        incomingSharedContent.value = extracted
                    }
                }
            }
        } else if (type == "application/pdf") {
            @Suppress("DEPRECATION")
            val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            if (uri != null) {
                try {
                    contentResolver.openInputStream(uri)?.use { stream ->
                        val bytes = stream.readBytes()
                        val text = String(bytes, Charsets.UTF_8).filter { ch ->
                            ch.isLetterOrDigit() || ch.isWhitespace() || ch in ".,:;?!'\"-()/@#%&+=<>[]"
                        }
                        val clean = text.replace(Regex("\\s+"), " ").trim()
                        if (clean.length > 20) {
                            incomingSharedContent.value = clean.take(3000)
                        }
                    }
                } catch (e: Exception) {}
            }
        }
    }

    private fun String?.isNull_or_blank(): Boolean {
        return this == null || this.trim().isEmpty()
    }
}
