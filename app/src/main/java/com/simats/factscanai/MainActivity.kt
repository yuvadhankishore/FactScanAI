package com.simats.factscanai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.simats.factscanai.ui.auth.AuthScreen
import com.simats.factscanai.ui.home.HomeScreen
import com.simats.factscanai.ui.onboarding.OnboardingScreen
import com.simats.factscanai.ui.processing.AiProcessingScreen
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
    AI_PROCESSING
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FactScanAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SplashBackground
                ) {
                    var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }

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
                                    onNavigateToUrl = {
                                        currentScreen = AppScreen.CHECK_URL
                                    },
                                    onNavigateToUpload = {
                                        currentScreen = AppScreen.UPLOAD_ARTICLE
                                    },
                                    onNavigateToAnalyze = {
                                        currentScreen = AppScreen.AI_PROCESSING
                                    }
                                )
                            }
                            AppScreen.CHECK_URL -> {
                                CheckUrlScreen(
                                    onBackClick = {
                                        currentScreen = AppScreen.HOME
                                    },
                                    onAnalysisComplete = { _ ->
                                        currentScreen = AppScreen.AI_PROCESSING
                                    }
                                )
                            }
                            AppScreen.UPLOAD_ARTICLE -> {
                                UploadArticleScreen(
                                    onBackClick = {
                                        currentScreen = AppScreen.HOME
                                    },
                                    onAnalysisComplete = { _ ->
                                        currentScreen = AppScreen.AI_PROCESSING
                                    }
                                )
                            }
                            AppScreen.AI_PROCESSING -> {
                                AiProcessingScreen(
                                    onBackClick = {
                                        currentScreen = AppScreen.HOME
                                    },
                                    onProcessingFinished = { _ ->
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
}
