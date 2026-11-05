package com.simats.factscanai.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Semantic Design Tokens for FactScan AI.
 * Adapts seamlessly across Light, Dark Navy, and OLED Pitch Black.
 */
@Immutable
data class AppThemeColors(
    val primary: Color,
    val secondary: Color,
    val glow: Color,
    val gradient: List<Color>,
    val background: Color,
    val surface: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val divider: Color,
    val inputBackground: Color,
    val isDark: Boolean,
    val mode: ThemeMode,
    val palette: AppThemeColor
)
