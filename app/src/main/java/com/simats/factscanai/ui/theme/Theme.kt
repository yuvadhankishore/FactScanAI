package com.simats.factscanai.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.simats.factscanai.data.local.SessionManager

@Composable
fun FactScanAITheme(
    mode: ThemeMode? = null,
    palette: AppThemeColor? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val systemInDark = isSystemInDarkTheme()

    var activeMode by remember {
        mutableStateOf(mode ?: sessionManager.getThemeMode())
    }
    var activePalette by remember {
        mutableStateOf(palette ?: getAppThemeColorByName(sessionManager.getThemeName()))
    }

    val isDarkEffective = when (activeMode) {
        ThemeMode.SYSTEM -> systemInDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.OLED_BLACK -> true
    }

    val appThemeColors = remember(activeMode, activePalette, isDarkEffective) {
        when (activeMode) {
            ThemeMode.LIGHT -> AppThemeTokens.buildLightThemeColors(activePalette)
            ThemeMode.OLED_BLACK -> AppThemeTokens.buildOledBlackThemeColors(activePalette)
            ThemeMode.DARK -> AppThemeTokens.buildDarkThemeColors(activePalette)
            ThemeMode.SYSTEM -> {
                if (systemInDark) AppThemeTokens.buildDarkThemeColors(activePalette)
                else AppThemeTokens.buildLightThemeColors(activePalette)
            }
        }
    }

    val controller = remember(activeMode, activePalette) {
        object : AppThemeController {
            override val currentMode: ThemeMode
                get() = activeMode
            override val currentPalette: AppThemeColor
                get() = activePalette

            override fun setMode(mode: ThemeMode) {
                activeMode = mode
                sessionManager.saveThemeMode(mode)
            }

            override fun setPalette(palette: AppThemeColor) {
                activePalette = palette
                sessionManager.saveThemeName(palette.name)
                sessionManager.saveAccentColor(palette.hex)
            }
        }
    }

    val materialColorScheme = remember(appThemeColors, isDarkEffective) {
        if (isDarkEffective) {
            darkColorScheme(
                primary = appThemeColors.primary,
                secondary = appThemeColors.secondary,
                tertiary = appThemeColors.glow,
                background = appThemeColors.background,
                surface = appThemeColors.surface,
                onPrimary = androidx.compose.ui.graphics.Color.White,
                onSecondary = androidx.compose.ui.graphics.Color.White,
                onTertiary = androidx.compose.ui.graphics.Color.White,
                onBackground = appThemeColors.textPrimary,
                onSurface = appThemeColors.textPrimary
            )
        } else {
            lightColorScheme(
                primary = appThemeColors.primary,
                secondary = appThemeColors.secondary,
                tertiary = appThemeColors.glow,
                background = appThemeColors.background,
                surface = appThemeColors.surface,
                onPrimary = androidx.compose.ui.graphics.Color.White,
                onSecondary = androidx.compose.ui.graphics.Color.White,
                onTertiary = androidx.compose.ui.graphics.Color.White,
                onBackground = appThemeColors.textPrimary,
                onSurface = appThemeColors.textPrimary
            )
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = appThemeColors.background.toArgb()
                window.navigationBarColor = appThemeColors.background.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDarkEffective
                insetsController.isAppearanceLightNavigationBars = !isDarkEffective
            }
        }
    }

    CompositionLocalProvider(
        LocalAppThemeColors provides appThemeColors,
        LocalAppThemeController provides controller
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = Typography,
            content = content
        )
    }
}
