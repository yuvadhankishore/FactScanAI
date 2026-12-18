package com.simats.factscanai.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.simats.factscanai.model.AnalysisItem

/**
 * Manages local persistent storage of authentic user verification records.
 * Optimized with high-speed in-memory caching for 60fps smooth UI rendering.
 */
class VerificationStorage(val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    @Volatile
    private var memoryCache: List<AnalysisItem>? = null

    @Volatile
    private var summaryCache: com.simats.factscanai.data.model.AnalysisSummaryDto? = null

    @Volatile
    private var cachedUserId: Int = Int.MIN_VALUE

    companion object {
        private const val PREF_NAME = "factscan_verifications_db"
        private const val KEY_RECORDS = "user_verification_records"
        private const val KEY_SUMMARY = "user_personal_summary"
    }

    private fun activeUserId(): Int {
        return SessionManager(context).getUserId()
    }

    private fun userRecordsKey(uid: Int = activeUserId()): String {
        return if (uid > 0) "${KEY_RECORDS}_$uid" else KEY_RECORDS
    }

    private fun userSummaryKey(uid: Int = activeUserId()): String {
        return if (uid > 0) "${KEY_SUMMARY}_$uid" else KEY_SUMMARY
    }

    @Synchronized
    fun invalidateCache() {
        memoryCache = null
        summaryCache = null
        cachedUserId = Int.MIN_VALUE
    }

    @Synchronized
    fun getPersonalSummary(): com.simats.factscanai.data.model.AnalysisSummaryDto? {
        val uid = activeUserId()
        if (uid <= 0) {
            summaryCache = null
            return null
        }
        if (cachedUserId != uid) {
            memoryCache = null
            summaryCache = null
            cachedUserId = uid
        }
        summaryCache?.let { return it }

        val json = prefs.getString(userSummaryKey(uid), null)
        if (json.isNullOrBlank()) return null
        return try {
            val parsed = gson.fromJson(json, com.simats.factscanai.data.model.AnalysisSummaryDto::class.java)
            summaryCache = parsed
            parsed
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    fun savePersonalSummary(summary: com.simats.factscanai.data.model.AnalysisSummaryDto) {
        val uid = activeUserId()
        if (uid <= 0) return
        cachedUserId = uid
        summaryCache = summary
        prefs.edit().putString(userSummaryKey(uid), gson.toJson(summary)).apply()
    }

    /**
     * Get all authentic verification records stored locally for the active user.
     * Uses memory cache if available for instant non-blocking access.
     */
    @Synchronized
    fun getAllRecords(): List<AnalysisItem> {
        val uid = activeUserId()
        if (uid <= 0) {
            memoryCache = emptyList()
            cachedUserId = Int.MIN_VALUE
            return emptyList()
        }
        if (cachedUserId != uid) {
            memoryCache = null
            cachedUserId = uid
        }
        memoryCache?.let { return it }

        val json = prefs.getString(userRecordsKey(uid), null)
        if (json.isNullOrBlank()) {
            val empty = emptyList<AnalysisItem>()
            memoryCache = empty
            return empty
        }

        return try {
            val type = object : TypeToken<List<AnalysisItem>>() {}.type
            val rawList: List<AnalysisItem> = gson.fromJson(json, type) ?: emptyList()
            val mapped = rawList.mapNotNull { item ->
                try {
                    AnalysisItem(
                        id = item.id ?: System.currentTimeMillis().toString(),
                        publisher = item.publisher ?: "FactScan AI",
                        headline = item.headline ?: "News Claim",
                        isReal = item.isReal,
                        confidence = item.confidence,
                        timestamp = item.timestamp ?: "",
                        isSaved = item.isSaved,
                        summary = item.summary ?: "",
                        verdict = item.verdict ?: if (item.isReal) "REAL" else "FAKE",
                        keyFindings = item.keyFindings ?: emptyList(),
                        warningSignals = item.warningSignals ?: emptyList(),
                        forensicMetrics = item.forensicMetrics ?: com.simats.factscanai.model.ForensicMetrics(),
                        corroboratedSources = item.corroboratedSources ?: emptyList(),
                        crossSourceArticles = item.crossSourceArticles ?: emptyList(),
                        multiSourceConsensus = item.multiSourceConsensus,
                        atomicClaims = item.atomicClaims ?: emptyList(),
                        publisherRating = item.publisherRating,
                        entityFactAudit = item.entityFactAudit,
                        formatType = item.formatType ?: "TEXT_CLAIM",
                        geminiReasoningEngine = item.geminiReasoningEngine ?: "FactScan Neural Engine",
                        aiReasoningSteps = item.aiReasoningSteps ?: emptyList(),
                        whyThisResult = item.whyThisResult ?: (if (item.isReal) "Corroborated by accredited international news wires and official registries." else "Refuted due to factual contradictions with empirical science or verified hoax archives."),
                        verdictJustification = item.verdictJustification ?: item.summary ?: "",
                        reasoningSteps = item.reasoningSteps ?: emptyList(),
                        isLiveWire = item.isLiveWire,
                        freshness = item.freshness ?: "REAL_TIME_2026",
                        temporalAnchor = item.temporalAnchor ?: "",
                        viralSpreadCount = if (item.viralSpreadCount > 0) item.viralSpreadCount else 1,
                        isViralHoax = item.isViralHoax,
                        clusterWarning = item.clusterWarning ?: "",
                        urlForensics = item.urlForensics
                    )
                } catch (_: Exception) {
                    null
                }
            }
            memoryCache = mapped
            mapped
        } catch (e: Exception) {
            val fallback = emptyList<AnalysisItem>()
            memoryCache = fallback
            fallback
        }
    }

    /**
     * Save a newly verified article or claim into local persistence.
     * Places the latest item at index 0.
     */
    @Synchronized
    fun saveRecord(item: AnalysisItem) {
        val uid = activeUserId()
        val existing = getAllRecords().toMutableList()
        existing.removeAll { it.id == item.id }
        existing.add(0, item)
        memoryCache = existing
        cachedUserId = uid
        val json = gson.toJson(existing)
        prefs.edit().putString(userRecordsKey(uid), json).apply()
    }

    /**
     * Update saved/bookmark status of a record.
     */
    @Synchronized
    fun toggleBookmark(id: String): Boolean {
        val uid = activeUserId()
        val existing = getAllRecords().toMutableList()
        val index = existing.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = existing[index]
            val updated = current.copy(isSaved = !current.isSaved)
            existing[index] = updated
            memoryCache = existing
            cachedUserId = uid
            prefs.edit().putString(userRecordsKey(uid), gson.toJson(existing)).apply()
            return updated.isSaved
        }
        return false
    }

    /**
     * Delete a single record by ID.
     */
    @Synchronized
    fun deleteRecord(id: String) {
        val uid = activeUserId()
        val existing = getAllRecords().toMutableList()
        existing.removeAll { it.id == id }
        memoryCache = existing
        cachedUserId = uid
        prefs.edit().putString(userRecordsKey(uid), gson.toJson(existing)).apply()
    }

    /**
     * Completely clear all user verification records for the active user.
     */
    @Synchronized
    fun clearAll() {
        val uid = activeUserId()
        memoryCache = emptyList()
        summaryCache = null
        cachedUserId = uid
        prefs.edit().remove(userRecordsKey(uid)).remove(userSummaryKey(uid)).remove(KEY_RECORDS).remove(KEY_SUMMARY).commit()
    }

    @Synchronized
    fun replaceAllRecords(items: List<AnalysisItem>) {
        val uid = activeUserId()
        if (uid <= 0) return
        val copy = items.toList()
        memoryCache = copy
        cachedUserId = uid
        prefs.edit().putString(userRecordsKey(uid), gson.toJson(copy)).apply()
    }

    @Synchronized
    fun clearAllAccountsData() {
        memoryCache = emptyList()
        summaryCache = null
        cachedUserId = Int.MIN_VALUE
        prefs.edit().clear().commit()
    }

    /**
     * Computes local cache directory size in KB (call on Dispatchers.IO).
     */
    fun getLocalCacheSizeKb(): Double {
        var bytes = 0L
        context.cacheDir.walkTopDown().forEach { f ->
            if (f.isFile) bytes += f.length()
        }
        return kotlin.math.round((bytes / 1024.0) * 10.0) / 10.0
    }

    /**
     * Clears temporary image/export cache files without deleting saved bookmarks or history.
     */
    fun clearTemporaryCache(): Double {
        val before = getLocalCacheSizeKb()
        context.cacheDir.listFiles()?.forEach { child ->
            if (child.name == "images" || child.name == "exports") {
                child.deleteRecursively()
            }
        }
        return before
    }

    fun prewarmCache() {
        if (memoryCache == null) {
            getAllRecords()
        }
    }
}
