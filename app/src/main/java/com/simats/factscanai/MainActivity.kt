package com.simats.factscanai

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Extract shared content from launching intent if opened via Android Share Sheet
        val sharedText = extractSharedContent(intent)
        if (!sharedText.isNull_or_blank()) {
            incomingSharedContent.value = sharedText
        }

        setContent {
            FactScanAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SplashBackground
                ) {
                    var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
                    var currentAnalysisItem by remember { mutableStateOf<AnalysisItem?>(null) }
                    val activeSharedContent by incomingSharedContent

                    // Bypasses splash directly to HOME if launched via Android Share Sheet
                    LaunchedEffect(activeSharedContent) {
                        if (!activeSharedContent.isNullOrBlank()) {
                            currentScreen = AppScreen.HOME
                        }
                    }

                    Crossfade(
                        targetState = currentScreen,
                        animationSpec = tween(durationMillis = 400),
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            AppScreen.SPLASH -> {
                                SplashScreen(
                                    onStartClick = {
                                        currentScreen = AppScreen.ONBOARDING
                                    }
                                )
                            }
                            AppScreen.ONBOARDING -> {
                                OnboardingScreen(
                                    onFinishOnboarding = {
                                        currentScreen = AppScreen.AUTH
                                    }
                                )
                            }
                            AppScreen.AUTH -> {
                                AuthScreen(
                                    onAuthSuccess = {
                                        currentScreen = AppScreen.HOME
                                    },
                                    onBackClick = {
                                        currentScreen = AppScreen.ONBOARDING
                                    }
                                )
                            }
                            AppScreen.HOME -> {
                                HomeScreen(
                                    sharedContent = activeSharedContent,
                                    onClearSharedContent = {
                                        incomingSharedContent.value = null
                                    },
                                    onNavigateToUrl = {
                                        currentScreen = AppScreen.CHECK_URL
                                    },
                                    onNavigateToUpload = {
                                        currentScreen = AppScreen.UPLOAD_ARTICLE
                                    },
                                    onNavigateToAnalyze = {
                                        currentScreen = AppScreen.AI_PROCESSING
                                    },
                                    onNavigateToGenuineApps = {
                                        currentScreen = AppScreen.GENUINE_APPS
                                    }
                                )
                            }
                            AppScreen.CHECK_URL -> {
                                CheckUrlScreen(
                                    onBackClick = {
                                        currentScreen = AppScreen.HOME
                                    },
                                    onAnalysisComplete = { item ->
                                        currentAnalysisItem = item
                                        currentScreen = AppScreen.AI_PROCESSING
                                    }
                                )
                            }
                            AppScreen.UPLOAD_ARTICLE -> {
                                UploadArticleScreen(
                                    onBackClick = {
                                        currentScreen = AppScreen.HOME
                                    },
                                    onAnalysisComplete = { item ->
                                        currentAnalysisItem = item
                                        currentScreen = AppScreen.AI_PROCESSING
                                    }
                                )
                            }
                            AppScreen.AI_PROCESSING -> {
                                AiProcessingScreen(
                                    onBackClick = {
                                        currentScreen = AppScreen.HOME
                                    },
                                    onProcessingFinished = { item ->
                                        currentAnalysisItem = item
                                        currentScreen = if (item.confidence <= 60 || item.headline.contains("transit", ignoreCase = true) || item.headline.contains("proposal", ignoreCase = true)) {
                                            AppScreen.INCONCLUSIVE_RESULT
                                        } else {
                                            AppScreen.DETAILED_ANALYSIS
                                        }
                                    }
                                )
                            }
                            AppScreen.DETAILED_ANALYSIS -> {
                                DetailedAnalysisScreen(
                                    analysisItem = currentAnalysisItem,
                                    onBackClick = {
                                        currentScreen = AppScreen.AI_PROCESSING
                                    },
                                    onViewFactVerification = {
                                        currentScreen = AppScreen.REAL_NEWS
                                    }
                                )
                            }
                            AppScreen.REAL_NEWS -> {
                                RealNewsArticleScreen(
                                    analysisItem = currentAnalysisItem,
                                    onBackClick = {
                                        currentScreen = AppScreen.DETAILED_ANALYSIS
                                    },
                                    onViewResult = {
                                        currentScreen = AppScreen.NEWS_RESULT
                                    }
                                )
                            }
                            AppScreen.NEWS_RESULT -> {
                                NewsAnalysisResultScreen(
                                    analysisItem = currentAnalysisItem,
                                    onBackClick = {
                                        currentScreen = AppScreen.REAL_NEWS
                                    },
                                    onViewDetailedAnalysis = {
                                        currentScreen = AppScreen.HOME
                                    }
                                )
                            }
                            AppScreen.INCONCLUSIVE_RESULT -> {
                                AnalysisInconclusiveScreen(
                                    analysisItem = currentAnalysisItem,
                                    onBackClick = {
                                        currentScreen = AppScreen.AI_PROCESSING
                                    },
                                    onVerifyManually = {
                                        currentScreen = AppScreen.HOME
                                    },
                                    onAnalyzeAgain = {
                                        currentScreen = AppScreen.HOME
                                    }
                                )
                            }
                            AppScreen.GENUINE_APPS -> {
                                GenuineAppsScreen(
                                    onBackClick = {
                                        currentScreen = AppScreen.HOME
                                    }
                                )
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
        val newSharedText = extractSharedContent(intent)
        if (!newSharedText.isNullOrBlank()) {
            incomingSharedContent.value = newSharedText
        }
    }

    private fun extractSharedContent(intent: Intent?): String? {
        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            return intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra(Intent.EXTRA_SUBJECT)
        }
        return null
    }

    private fun String?.isNull_or_blank(): Boolean {
        return this == null || this.trim().isEmpty()
    }
}
