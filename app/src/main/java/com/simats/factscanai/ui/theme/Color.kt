package com.simats.factscanai.ui.theme

import androidx.compose.ui.graphics.Color

val SplashBackground = Color(0xFF091424)
val CyanAccent = Color(0xFF00E5FF)
val CyanGlow = Color(0xFF00A8FF)
val LimeStartButton = Color(0xFFC6F432)
val DarkNavyButtonIcon = Color(0xFF1E1742)
val TextPrimaryWhite = Color(0xFFFFFFFF)
val TextSecondarySub = Color(0xFF94A3B8)
val DotDim = Color(0xFF162A45)
val DotActive = Color(0xFF00E5FF)
val FooterText = Color(0xFF64748B)

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// --- Color Feature: Dynamic App Theme Color Palettes ---

data class AppThemeColor(
    val name: String,
    val hex: String,
    val primary: Color,
    val secondary: Color,
    val glow: Color,
    val gradient: List<Color>
)

val AppThemePalettes = listOf(
    AppThemeColor(
        name = "Cyber Cyan",
        hex = "#00E5FF",
        primary = Color(0xFF00E5FF),
        secondary = Color(0xFF0284C7),
        glow = Color(0xFF38BDF8),
        gradient = listOf(Color(0xFF00E5FF), Color(0xFF0284C7))
    ),
    AppThemeColor(
        name = "Electric Blue",
        hex = "#2563EB",
        primary = Color(0xFF2563EB),
        secondary = Color(0xFF1D4ED8),
        glow = Color(0xFF60A5FA),
        gradient = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))
    ),
    AppThemeColor(
        name = "Emerald Green",
        hex = "#10B981",
        primary = Color(0xFF10B981),
        secondary = Color(0xFF059669),
        glow = Color(0xFF34D399),
        gradient = listOf(Color(0xFF10B981), Color(0xFF047857))
    ),
    AppThemeColor(
        name = "Neon Purple",
        hex = "#8B5CF6",
        primary = Color(0xFF8B5CF6),
        secondary = Color(0xFF6D28D9),
        glow = Color(0xFFA78BFA),
        gradient = listOf(Color(0xFF8B5CF6), Color(0xFF5B21B6))
    ),
    AppThemeColor(
        name = "Sunset Amber",
        hex = "#F59E0B",
        primary = Color(0xFFF59E0B),
        secondary = Color(0xFFD97706),
        glow = Color(0xFFFBBF24),
        gradient = listOf(Color(0xFFF59E0B), Color(0xFFB45309))
    ),
    AppThemeColor(
        name = "Crimson Rose",
        hex = "#F43F5E",
        primary = Color(0xFFF43F5E),
        secondary = Color(0xFFE11D48),
        glow = Color(0xFFFB7185),
        gradient = listOf(Color(0xFFF43F5E), Color(0xFFBE123C))
    )
)
