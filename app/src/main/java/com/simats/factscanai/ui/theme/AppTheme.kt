package com.simats.factscanai.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

interface AppThemeController {
    val currentMode: ThemeMode
    val currentPalette: AppThemeColor
    fun setMode(mode: ThemeMode)
    fun setPalette(palette: AppThemeColor)
}

val LocalAppThemeColors = staticCompositionLocalOf<AppThemeColors> {
    error("No AppThemeColors provided! Make sure to wrap with FactScanAITheme.")
}

val LocalAppThemeController = compositionLocalOf<AppThemeController> {
    object : AppThemeController {
        override val currentMode: ThemeMode = ThemeMode.SYSTEM
        override val currentPalette: AppThemeColor = AppThemePalettes.first()
        override fun setMode(mode: ThemeMode) {}
        override fun setPalette(palette: AppThemeColor) {}
    }
}

object AppTheme {
    val colors: AppThemeColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppThemeColors.current

    val controller: AppThemeController
        @Composable
        @ReadOnlyComposable
        get() = LocalAppThemeController.current
}
