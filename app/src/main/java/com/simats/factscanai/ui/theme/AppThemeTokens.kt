package com.simats.factscanai.ui.theme

import androidx.compose.ui.graphics.Color

object AppThemeTokens {

    fun buildDarkThemeColors(palette: AppThemeColor): AppThemeColors {
        return AppThemeColors(
            primary = palette.primary,
            secondary = palette.secondary,
            glow = palette.glow,
            gradient = palette.gradient,
            background = Color(0xFF091424),
            surface = Color(0xFF0F1E33),
            cardBackground = Color(0xFF132238),
            cardBorder = Color(0xFF1E3553),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF94A3B8),
            textTertiary = Color(0xFF64748B),
            divider = Color(0xFF1E293B),
            inputBackground = Color(0xFF0B1728),
            isDark = true,
            mode = ThemeMode.DARK,
            palette = palette
        )
    }

    fun buildLightThemeColors(palette: AppThemeColor): AppThemeColors {
        return AppThemeColors(
            primary = palette.primary,
            secondary = palette.secondary,
            glow = palette.glow,
            gradient = palette.gradient,
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF),
            cardBackground = Color(0xFFFFFFFF),
            cardBorder = Color(0xFFE2E8F0),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF64748B),
            textTertiary = Color(0xFF94A3B8),
            divider = Color(0xFFE2E8F0),
            inputBackground = Color(0xFFF1F5F9),
            isDark = false,
            mode = ThemeMode.LIGHT,
            palette = palette
        )
    }

    fun buildOledBlackThemeColors(palette: AppThemeColor): AppThemeColors {
        return AppThemeColors(
            primary = palette.primary,
            secondary = palette.secondary,
            glow = palette.glow,
            gradient = palette.gradient,
            background = Color(0xFF000000),
            surface = Color(0xFF0A0A0A),
            cardBackground = Color(0xFF121212),
            cardBorder = Color(0xFF262626),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFA3A3A3),
            textTertiary = Color(0xFF737373),
            divider = Color(0xFF262626),
            inputBackground = Color(0xFF080808),
            isDark = true,
            mode = ThemeMode.OLED_BLACK,
            palette = palette
        )
    }
}
