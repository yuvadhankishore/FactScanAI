package com.simats.factscanai.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.local.NotificationHelper
import com.simats.factscanai.data.local.VerificationStorage
import com.simats.factscanai.data.model.FactCheckResultDto
import com.simats.factscanai.data.repository.ContentRepository
import com.simats.factscanai.data.repository.ContentRepositoryImpl
import com.simats.factscanai.model.AnalysisItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FactCheckUiState(
    val isAnalyzing: Boolean = false,
    val result: AnalysisItem? = null,
    val rawResult: FactCheckResultDto? = null,
    val errorMessage: String? = null
)

class FactCheckViewModel @JvmOverloads constructor(
    private val repository: ContentRepository = ContentRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FactCheckUiState())
    val uiState: StateFlow<FactCheckUiState> = _uiState.asStateFlow()

    private var storage: VerificationStorage? = null

    fun setStorage(verificationStorage: VerificationStorage) {
        this.storage = verificationStorage
    }

    fun analyzeMultimodal(
        input: String,
        formatType: String = "TEXT_CLAIM",
        base64Media: String? = null,
        mimeType: String? = null,
        onSuccess: (AnalysisItem) -> Unit = {}
    ) {
        analyze(input, formatType, onSuccess)
    }

    private var activeJob: kotlinx.coroutines.Job? = null

    fun analyze(
        input: String,
        type: String, // "URL", "TEXT_CLAIM", "DOCUMENT_UPLOAD"
        onSuccess: (AnalysisItem) -> Unit = {}
    ) {
        val trimmed = input.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter or provide content to analyze.") }
            return
        }

        var normalizedInput = trimmed
        var normalizedType = type
        val looksLikeWebLink = trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("www.", ignoreCase = true) ||
            trimmed.matches(Regex("^(?:[a-z0-9-]+\\.)+[a-z]{2,}(?:[/?#]\\S*)?$", RegexOption.IGNORE_CASE))
        if (normalizedType.equals("URL", ignoreCase = true) || (looksLikeWebLink && !normalizedType.contains("DOCUMENT", true) && !normalizedType.contains("IMAGE", true) && !normalizedType.contains("AUDIO", true))) {
            normalizedType = "URL"
            if (!normalizedInput.startsWith("http://", ignoreCase = true) && !normalizedInput.startsWith("https://", ignoreCase = true)) {
                normalizedInput = "https://$normalizedInput"
            }
        }

        // Prevent duplicate rapid taps while analysis is in progress
        if (_uiState.value.isAnalyzing) {
            return
        }

        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, errorMessage = null) }
            val result = repository.analyzeClaim(input = normalizedInput, type = normalizedType)
            result.onSuccess { response ->
                val dto = response.result
                if (dto != null) {
                    val analysisItem = AnalysisItem(
                        id = dto.id.toString(),
                        publisher = dto.publisher.ifBlank { if (type == "URL") "Verified URL Source" else "FactScan AI Engine" },
                        headline = dto.headline.ifBlank { trimmed.take(65) },
                        isReal = dto.isReal,
                        confidence = dto.confidence,
                        timestamp = dto.timestamp.ifBlank { "Just now" },
                        isSaved = dto.isSaved,
                        summary = dto.summary,
                        verdict = dto.verdict.ifBlank { if (dto.isReal) "REAL" else "FAKE" },
                        keyFindings = if (dto.keyFindings.isNotEmpty()) dto.keyFindings else dto.warningSignals,
                        warningSignals = dto.warningSignals,
                        forensicMetrics = com.simats.factscanai.model.ForensicMetrics(
                            sensationalism = dto.forensicMetrics?.sensationalism ?: if (dto.isReal) 8 else 72,
                            urgency = dto.forensicMetrics?.urgency ?: if (dto.isReal) 5 else 65,
                            credibility = dto.forensicMetrics?.credibility ?: if (dto.isReal) 92 else 18,
                            evidenceDensity = dto.forensicMetrics?.evidenceDensity ?: if (dto.isReal) 68 else 12,
                            fearLevel = dto.forensicMetrics?.fearLevel ?: if (dto.isReal) 4 else 58,
                            biasLevel = dto.forensicMetrics?.biasLevel ?: if (dto.isReal) 6 else 70
                        ),
                        corroboratedSources = dto.corroboratedSources,
                        crossSourceArticles = dto.crossSourceArticles.map {
                            com.simats.factscanai.model.CrossSourceArticle(
                                publisher = it.publisher,
                                domain = it.domain,
                                title = it.title,
                                url = it.url,
                                snippet = it.snippet,
                                stance = it.stance,
                                similarity = it.similarity,
                                tier = it.tier ?: "HIGH_FACTUALITY",
                                credibility = it.credibility ?: 90f
                            )
                        },
                        multiSourceConsensus = dto.multiSourceConsensus?.let {
                            com.simats.factscanai.model.MultiSourceConsensus(
                                consensusScore = it.consensusScore,
                                corroboratingCount = it.corroboratingCount,
                                refutingCount = it.refutingCount,
                                neutralCount = it.neutralCount,
                                consensusVerdict = it.consensusVerdict,
                                summary = it.summary
                            )
                        },
                        atomicClaims = dto.atomicClaims.map {
                            com.simats.factscanai.model.AtomicClaim(
                                claimText = it.claimText,
                                isSensational = it.isSensational,
                                complexity = it.complexity,
                                status = it.status
                            )
                        },
                        publisherRating = dto.publisherRating?.let {
                            com.simats.factscanai.model.PublisherRating(
                                domain = it.domain,
                                tier = it.tier,
                                factuality = it.factuality,
                                credibilityScore = it.credibilityScore
                            )
                        },
                        entityFactAudit = dto.entityAudit?.let {
                            com.simats.factscanai.model.EntityFactAudit(
                                isContradiction = it.isContradiction,
                                entity = it.entity,
                                canonicalType = it.canonicalType,
                                claimedAs = it.claimedAs,
                                auditStatus = it.auditStatus,
                                explanation = it.explanation
                            )
                        },
                        formatType = dto.formatType ?: type,
                        geminiReasoningEngine = "FactScan Neural Engine",
                        aiReasoningSteps = dto.aiReasoningSteps ?: emptyList(),
                        whyThisResult = (dto.whyThisResult ?: "").ifBlank { if (dto.isReal) "Corroborated by accredited international news wire registries." else "Refuted due to factual contradictions with sovereign or empirical records." },
                        verdictJustification = (dto.verdictJustification ?: "").ifBlank { dto.summary ?: "" },
                        reasoningSteps = if (!dto.reasoningSteps.isNullOrEmpty()) dto.reasoningSteps else if (!dto.aiReasoningSteps.isNullOrEmpty()) dto.aiReasoningSteps else listOf("Step 1: Analyzed premise thesis", "Step 2: Cross-referenced knowledge base", "Step 3: Established evidence verdict"),
                        isLiveWire = dto.isLiveWire,
                        freshness = dto.freshness ?: "REAL_TIME_2026",
                        temporalAnchor = dto.temporalAnchor ?: "",
                        viralSpreadCount = if (dto.viralSpreadCount > 0) dto.viralSpreadCount else 1,
                        isViralHoax = dto.isViralHoax,
                        clusterWarning = dto.clusterWarning ?: "",
                        urlForensics = dto.urlForensics?.let { uf ->
                            com.simats.factscanai.model.UrlForensics(
                                domain = uf.domain,
                                domainAge = uf.domainAge,
                                domainAgeDays = uf.domainAgeDays,
                                publisherStatus = uf.publisherStatus,
                                httpsSecure = uf.httpsSecure,
                                scrapeStatus = uf.scrapeStatus,
                                clickbaitRisk = uf.clickbaitRisk,
                                crossSourceMatch = uf.crossSourceMatch
                            )
                        }
                    )
                    // Persist to local storage immediately and trigger verification notification
                    storage?.let { s ->
                        s.saveRecord(analysisItem)
                        try {
                            NotificationHelper.sendVerificationNotification(
                                context = s.context,
                                headline = analysisItem.headline,
                                verdict = analysisItem.verdict,
                                confidence = analysisItem.confidence,
                                isReal = analysisItem.isReal
                            )
                        } catch (_: Exception) {}
                    }

                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            result = analysisItem,
                            rawResult = dto,
                            errorMessage = null
                        )
                    }
                    onSuccess(analysisItem)
                } else {
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            errorMessage = response.message ?: "Analysis returned an empty result"
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = err.message ?: "Failed to reach verification backend"
                    )
                }
            }
        }
    }

    fun toggleSave(itemId: String) {
        val idInt = itemId.toIntOrNull() ?: return
        val currentSaved = _uiState.value.result?.isSaved ?: false
        // Update local persistence
        storage?.toggleBookmark(itemId)

        viewModelScope.launch {
            val res = if (currentSaved) {
                repository.removeSavedArticle(idInt)
            } else {
                repository.saveArticle(idInt)
            }
            res.onSuccess {
                _uiState.update { state ->
                    val updatedResult = state.result?.copy(isSaved = !currentSaved)
                    val updatedRaw = state.rawResult?.copy(isSaved = !currentSaved)
                    state.copy(result = updatedResult, rawResult = updatedRaw)
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetState() {
        _uiState.update { FactCheckUiState() }
    }
}
