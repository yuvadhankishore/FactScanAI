package com.simats.factscanai.ui.theme

/**
 * Supported Theme Modes for FactScan AI.
 * - SYSTEM: Automatically adheres to system-wide dark/light settings.
 * - DARK: Standard dark navy theme optimized for low-light reading.
 * - LIGHT: Clean, crisp high-legibility theme for daytime usage.
 * - OLED_BLACK: Deep pure-black theme (#000000) for OLED battery conservation and ultra contrast.
 */
enum class ThemeMode(val title: String, val subtitle: String, val icon: String) {
    SYSTEM("System Default", "Matches system appearance", "⚙️"),
    DARK("Dark Navy", "Dim lighting & reduced eye strain", "🌙"),
    LIGHT("Bright Light", "Crisp clarity for bright environments", "☀️"),
    OLED_BLACK("OLED Pitch Black", "Pure black with maximum contrast", "🖤");

    companion object {
        fun fromString(value: String?): ThemeMode {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
        }
    }
}
