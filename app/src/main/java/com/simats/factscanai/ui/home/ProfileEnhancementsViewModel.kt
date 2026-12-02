package com.simats.factscanai.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.local.LocalExposureCalculator
import com.simats.factscanai.data.local.RankAndBadgeCalculator
import com.simats.factscanai.data.local.SessionManager
import com.simats.factscanai.data.local.VerificationStorage
import com.simats.factscanai.data.model.EngineHealthResponse
import com.simats.factscanai.data.model.FactCheckerRank
import com.simats.factscanai.data.model.LocalExposureReport
import com.simats.factscanai.data.repository.ProfileEnhancementsRepository
import com.simats.factscanai.ui.components.HistoryExportHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ProfileEnhancementsUiState(
    val rank: FactCheckerRank? = null,
    val exposure: LocalExposureReport? = null,
    val trustedDomains: List<String> = emptyList(),
    val flaggedDomains: List<String> = emptyList(),
    val radarTopics: Set<String> = setOf("Health", "Finance", "Politics", "Tech"),
    val engineHealth: EngineHealthResponse? = null,
    val isEngineOnline: Boolean = true,
    val localRecordCount: Int = 0,
    val localCacheKb: Double = 0.0,
    val isClearingCache: Boolean = false,
    val isExporting: Boolean = false,
    val statusBanner: String? = null
)

class ProfileEnhancementsViewModel(
    private val repository: ProfileEnhancementsRepository = ProfileEnhancementsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileEnhancementsUiState())
    val uiState: StateFlow<ProfileEnhancementsUiState> = _uiState.asStateFlow()

    fun refreshAll(sessionManager: SessionManager?, storage: VerificationStorage?) {
        viewModelScope.launch {
            // Fast local computation off main thread
            val records = withContext(Dispatchers.IO) { storage?.getAllRecords().orEmpty() }
            val cacheKb = withContext(Dispatchers.IO) { storage?.getLocalCacheSizeKb() ?: 0.0 }
            val rank = RankAndBadgeCalculator.calculateAsync(records)
            val exposure = LocalExposureCalculator.computeAsync(records)

            val trusted = sessionManager?.getTrustedDomains()?.sorted().orEmpty()
            val flagged = sessionManager?.getFlaggedDomains()?.sorted().orEmpty()
            val topics = sessionManager?.getRadarAlertTopics() ?: setOf("Health", "Finance", "Politics", "Tech")

            _uiState.update {
                it.copy(
                    rank = rank,
                    exposure = exposure,
                    trustedDomains = trusted,
                    flaggedDomains = flagged,
                    radarTopics = topics,
                    localRecordCount = records.size,
                    localCacheKb = cacheKb
                )
            }

            // Background sync with backend
            repository.fetchEngineHealth()
                .onSuccess { health ->
                    _uiState.update { it.copy(engineHealth = health, isEngineOnline = true) }
                }
                .onFailure {
                    _uiState.update { it.copy(isEngineOnline = false) }
                }

            repository.fetchWatchlist()
                .onSuccess { wl ->
                    sessionManager?.saveDomainWatchlist(wl.trusted.toSet(), wl.flagged.toSet())
                    _uiState.update {
                        it.copy(
                            trustedDomains = wl.trusted.sorted(),
                            flaggedDomains = wl.flagged.sorted()
                        )
                    }
                }
        }
    }

    fun addDomainRule(rawDomain: String, ruleType: String, sessionManager: SessionManager?) {
        val clean = sessionManager?.normalizeDomain(rawDomain) ?: rawDomain.trim().lowercase()
        if (clean.isBlank() || !clean.contains(".")) {
            _uiState.update { it.copy(statusBanner = "Please enter a valid domain (e.g. reuters.com)") }
            return
        }

        val currentTrusted = _uiState.value.trustedDomains.toMutableSet()
        val currentFlagged = _uiState.value.flaggedDomains.toMutableSet()
        currentTrusted.remove(clean)
        currentFlagged.remove(clean)
        if (ruleType == "FLAGGED") currentFlagged.add(clean) else currentTrusted.add(clean)

        sessionManager?.saveDomainWatchlist(currentTrusted, currentFlagged)
        _uiState.update {
            it.copy(
                trustedDomains = currentTrusted.sorted(),
                flaggedDomains = currentFlagged.sorted(),
                statusBanner = "$clean added to ${ruleType.lowercase()} list"
            )
        }

        viewModelScope.launch {
            repository.mutateWatchlist(clean, ruleType, "add")
        }
    }

    fun removeDomainRule(domain: String, sessionManager: SessionManager?) {
        val currentTrusted = _uiState.value.trustedDomains.toMutableSet()
        val currentFlagged = _uiState.value.flaggedDomains.toMutableSet()
        currentTrusted.remove(domain)
        currentFlagged.remove(domain)
        sessionManager?.saveDomainWatchlist(currentTrusted, currentFlagged)
        _uiState.update {
            it.copy(
                trustedDomains = currentTrusted.sorted(),
                flaggedDomains = currentFlagged.sorted(),
                statusBanner = "$domain removed from watchlist"
            )
        }
        viewModelScope.launch {
            repository.mutateWatchlist(domain, "TRUSTED", "remove")
        }
    }

    fun toggleRadarTopic(topic: String, sessionManager: SessionManager?) {
        val updated = _uiState.value.radarTopics.toMutableSet()
        if (updated.contains(topic)) {
            if (updated.size > 1) updated.remove(topic)
        } else {
            updated.add(topic)
        }
        sessionManager?.saveRadarAlertTopics(updated)
        _uiState.update { it.copy(radarTopics = updated) }
        viewModelScope.launch {
            repository.syncRadarTopics(updated.toList())
        }
    }

    fun clearCaches(storage: VerificationStorage?) {
        if (_uiState.value.isClearingCache) return
        _uiState.update { it.copy(isClearingCache = true) }
        viewModelScope.launch {
            val freedLocal = withContext(Dispatchers.IO) { storage?.clearTemporaryCache() ?: 0.0 }
            val afterLocal = withContext(Dispatchers.IO) { storage?.getLocalCacheSizeKb() ?: 0.0 }
            var backendMsg = ""
            repository.clearBackendCache().onSuccess { res ->
                backendMsg = " + ${res.clearedFiles} server cache files"
            }
            _uiState.update {
                it.copy(
                    isClearingCache = false,
                    localCacheKb = afterLocal,
                    statusBanner = "Cleared ${freedLocal} KB local cache$backendMsg (bookmarks preserved)."
                )
            }
        }
    }

    fun exportHistory(
        context: Context,
        storage: VerificationStorage?,
        fallbackRecords: List<com.simats.factscanai.model.AnalysisItem> = emptyList()
    ) {
        if (_uiState.value.isExporting) return
        _uiState.update { it.copy(isExporting = true) }
        viewModelScope.launch {
            val localRecords = withContext(Dispatchers.IO) { storage?.getAllRecords().orEmpty() }
            val records = (localRecords + fallbackRecords).distinctBy { it.id }
            if (records.isEmpty()) {
                withContext(Dispatchers.Main) {
                    android.widget.Toast.makeText(context, "No verification history to export yet.", android.widget.Toast.LENGTH_SHORT).show()
                }
                _uiState.update { it.copy(isExporting = false, statusBanner = "No verification history to export yet.") }
                return@launch
            }
            HistoryExportHelper.exportToCsvAndShare(context, records)
                .onSuccess { fileName ->
                    _uiState.update { it.copy(isExporting = false, statusBanner = "Saved $fileName to Downloads (${records.size} records).") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isExporting = false, statusBanner = err.localizedMessage ?: "Export failed.") }
                }
        }
    }

    fun exportHistoryJson(
        context: Context,
        storage: VerificationStorage?,
        fallbackRecords: List<com.simats.factscanai.model.AnalysisItem> = emptyList()
    ) {
        if (_uiState.value.isExporting) return
        _uiState.update { it.copy(isExporting = true) }
        viewModelScope.launch {
            val localRecords = withContext(Dispatchers.IO) { storage?.getAllRecords().orEmpty() }
            val records = (localRecords + fallbackRecords).distinctBy { it.id }
            if (records.isEmpty()) {
                withContext(Dispatchers.Main) {
                    android.widget.Toast.makeText(context, "No verification history to export yet.", android.widget.Toast.LENGTH_SHORT).show()
                }
                _uiState.update { it.copy(isExporting = false, statusBanner = "No verification history to export yet.") }
                return@launch
            }
            HistoryExportHelper.exportToJsonAndShare(context, records)
                .onSuccess { fileName ->
                    _uiState.update { it.copy(isExporting = false, statusBanner = "Saved $fileName to Downloads (${records.size} records).") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isExporting = false, statusBanner = err.localizedMessage ?: "JSON export failed.") }
                }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }
}
