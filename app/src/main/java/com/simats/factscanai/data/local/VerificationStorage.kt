package com.simats.factscanai.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simats.factscanai.model.AnalysisItem

/**
 * Manages local persistent storage of authentic user verification records.
 * Ensures zero dummy data and complete clean-slate persistence across app restarts.
 */
class VerificationStorage(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREF_NAME = "factscan_verifications_db"
        private const val KEY_RECORDS = "user_verification_records"
    }

    /**
     * Get all authentic verification records stored locally.
     * Guaranteed to return an empty list on fresh installs.
     */
    fun getAllRecords(): List<AnalysisItem> {
        val json = prefs.getString(KEY_RECORDS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<AnalysisItem>>() {}.type
            gson.fromJson<List<AnalysisItem>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Save a newly verified article or claim into local persistence.
     * Places the latest item at index 0.
     */
    @Synchronized
    fun saveRecord(item: AnalysisItem) {
        val existing = getAllRecords().toMutableList()
        // Deduplicate if identical ID already exists
        existing.removeAll { it.id == item.id }
        existing.add(0, item)
        val json = gson.toJson(existing)
        prefs.edit().putString(KEY_RECORDS, json).apply()
    }

    /**
     * Update saved/bookmark status of a record.
     */
    @Synchronized
    fun toggleBookmark(id: String): Boolean {
        val existing = getAllRecords().toMutableList()
        val index = existing.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = existing[index]
            val updated = current.copy(isSaved = !current.isSaved)
            existing[index] = updated
            prefs.edit().putString(KEY_RECORDS, gson.toJson(existing)).apply()
            return updated.isSaved
        }
        return false
    }

    /**
     * Delete a single record by ID.
     */
    @Synchronized
    fun deleteRecord(id: String) {
        val existing = getAllRecords().toMutableList()
        existing.removeAll { it.id == id }
        prefs.edit().putString(KEY_RECORDS, gson.toJson(existing)).apply()
    }

    /**
     * Completely clear all user verification records.
     */
    @Synchronized
    fun clearAll() {
        prefs.edit().remove(KEY_RECORDS).apply()
    }
}

