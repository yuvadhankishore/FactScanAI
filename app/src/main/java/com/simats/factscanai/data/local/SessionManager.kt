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
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        private const val KEY_TRUSTED_DOMAINS = "trusted_domains_set"
        private const val KEY_FLAGGED_DOMAINS = "flagged_domains_set"
        private const val KEY_RADAR_TOPICS = "radar_alert_topics"
    }

    init {
        val userId = getUserId()
        if (isLoggedIn() && userId > 0) {
            RetrofitClient.setUserId(userId)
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
            commit()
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

    private fun scopedKey(base: String): String {
        val uid = getUserId()
        return if (uid > 0) "${base}_$uid" else base
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_IS_LOGGED_IN)
            .remove(KEY_USER_ID)
            .remove(KEY_FULLNAME)
            .remove(KEY_EMAIL)
            .remove(KEY_LANGUAGE)
            .remove(KEY_ACCENT_COLOR)
            .commit()
        RetrofitClient.setUserId(null)
    }

    fun normalizeDomain(raw: String): String {
        return raw.trim().lowercase()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
            .substringBefore(":")
            .trim()
    }

    fun getTrustedDomains(): Set<String> {
        return prefs.getStringSet(scopedKey(KEY_TRUSTED_DOMAINS), setOf("reuters.com", "apnews.com", "who.int")) ?: emptySet()
    }

    fun getFlaggedDomains(): Set<String> {
        return prefs.getStringSet(scopedKey(KEY_FLAGGED_DOMAINS), emptySet()) ?: emptySet()
    }

    fun saveDomainWatchlist(trusted: Set<String>, flagged: Set<String>) {
        prefs.edit()
            .putStringSet(scopedKey(KEY_TRUSTED_DOMAINS), trusted)
            .putStringSet(scopedKey(KEY_FLAGGED_DOMAINS), flagged)
            .apply()
    }

    fun checkDomainTrust(urlOrDomain: String): com.simats.factscanai.data.model.UserDomainTrust {
        val domain = normalizeDomain(urlOrDomain)
        if (domain.isBlank()) return com.simats.factscanai.data.model.UserDomainTrust.NEUTRAL
        if (getFlaggedDomains().contains(domain)) return com.simats.factscanai.data.model.UserDomainTrust.USER_FLAGGED
        if (getTrustedDomains().contains(domain)) return com.simats.factscanai.data.model.UserDomainTrust.USER_TRUSTED
        return com.simats.factscanai.data.model.UserDomainTrust.NEUTRAL
    }

    fun getRadarAlertTopics(): Set<String> {
        return prefs.getStringSet(scopedKey(KEY_RADAR_TOPICS), setOf("Health", "Finance", "Politics", "Tech")) ?: emptySet()
    }

    fun saveRadarAlertTopics(topics: Set<String>) {
        prefs.edit().putStringSet(scopedKey(KEY_RADAR_TOPICS), topics).apply()
    }
}
