package com.simats.factscanai.data.local

import android.content.Context
import android.content.SharedPreferences
import com.simats.factscanai.data.model.UserDto
import com.simats.factscanai.data.remote.RetrofitClient

class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "factscan_user_prefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_FULLNAME = "fullname"
        private const val KEY_EMAIL = "email"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_ACCENT_COLOR = "accent_color"
        private const val KEY_CUSTOM_GEMINI_KEY = "custom_gemini_api_key"
        private const val KEY_CUSTOM_OPENAI_KEY = "custom_openai_api_key"
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
    }

    init {
        val userId = getUserId()
        if (isLoggedIn() && userId > 0) {
            RetrofitClient.setUserId(userId)
        }
        val customKey = getCustomGeminiApiKey()
        if (customKey.isNotBlank()) {
            RetrofitClient.setCustomGeminiApiKey(customKey)
        }
        val customOpenAiKey = getCustomOpenAiApiKey()
        if (customOpenAiKey.isNotBlank()) {
            RetrofitClient.setCustomOpenAiApiKey(customOpenAiKey)
        }
    }

    fun saveSession(user: UserDto) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, user.id)
            putString(KEY_FULLNAME, user.fullname)
            putString(KEY_EMAIL, user.email)
            putString(KEY_LANGUAGE, user.language ?: "English")
            putString(KEY_ACCENT_COLOR, user.accentColor ?: "blue")
            apply()
        }
        RetrofitClient.setUserId(user.id)
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    fun getFullName(): String {
        return prefs.getString(KEY_FULLNAME, "") ?: ""
    }

    fun getEmail(): String {
        return prefs.getString(KEY_EMAIL, "") ?: ""
    }

    fun saveCustomGeminiApiKey(key: String) {
        val trimmed = key.trim()
        prefs.edit().putString(KEY_CUSTOM_GEMINI_KEY, trimmed).apply()
        RetrofitClient.setCustomGeminiApiKey(trimmed)
    }

    fun getCustomGeminiApiKey(): String {
        return prefs.getString(KEY_CUSTOM_GEMINI_KEY, "") ?: ""
    }

    fun clearCustomGeminiApiKey() {
        prefs.edit().remove(KEY_CUSTOM_GEMINI_KEY).apply()
        RetrofitClient.setCustomGeminiApiKey(null)
    }

    fun saveCustomOpenAiApiKey(key: String) {
        val trimmed = key.trim()
        prefs.edit().putString(KEY_CUSTOM_OPENAI_KEY, trimmed).apply()
        RetrofitClient.setCustomOpenAiApiKey(trimmed)
    }

    fun getCustomOpenAiApiKey(): String {
        return prefs.getString(KEY_CUSTOM_OPENAI_KEY, "") ?: ""
    }

    fun clearCustomOpenAiApiKey() {
        prefs.edit().remove(KEY_CUSTOM_OPENAI_KEY).apply()
        RetrofitClient.setCustomOpenAiApiKey(null)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
    }

    fun isNotificationsEnabled(): Boolean {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
    }

    fun saveAccentColor(colorHex: String) {
        prefs.edit().putString(KEY_ACCENT_COLOR, colorHex).apply()
    }

    fun getAccentColor(): String {
        return prefs.getString(KEY_ACCENT_COLOR, "#00E5FF") ?: "#00E5FF"
    }

    fun saveThemeName(name: String) {
        prefs.edit().putString("theme_name", name).apply()
    }

    fun getThemeName(): String {
        return prefs.getString("theme_name", "Cyber Cyan") ?: "Cyber Cyan"
    }

    fun saveThemeMode(mode: com.simats.factscanai.ui.theme.ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun getThemeMode(): com.simats.factscanai.ui.theme.ThemeMode {
        val saved = prefs.getString("theme_mode", com.simats.factscanai.ui.theme.ThemeMode.SYSTEM.name)
        return com.simats.factscanai.ui.theme.ThemeMode.fromString(saved)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
        RetrofitClient.setUserId(null)
    }
}
