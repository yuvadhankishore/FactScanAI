package com.simats.factscanai.ui.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.local.VerificationStorage
import com.simats.factscanai.data.repository.ContentRepository
import com.simats.factscanai.data.repository.ContentRepositoryImpl
import com.simats.factscanai.model.AnalysisItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShareVerifyUiState(
    val isExtracting: Boolean = false,
    val isAnalyzing: Boolean = false,
    val extractedPreview: String = "",
    val result: AnalysisItem? = null,
    val errorMessage: String? = null
)

class ShareVerifyViewModel(
    private val repository: ContentRepository = ContentRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShareVerifyUiState())
    val uiState: StateFlow<ShareVerifyUiState> = _uiState.asStateFlow()

    fun setExtracting(extracting: Boolean, preview: String = "") {
        _uiState.update { it.copy(isExtracting = extracting, extractedPreview = preview, errorMessage = null) }
    }

    fun verifySharedContent(content: String, storage: VerificationStorage? = null) {
        val trimmed = content.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(isExtracting = false, isAnalyzing = false, errorMessage = "No readable text found in shared item.") }
            return
        }

        val isUrl = trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("www.", ignoreCase = true) ||
            trimmed.matches(Regex("^(?:[a-z0-9-]+\\.)+[a-z]{2,}(?:[/?#]\\S*)?$", RegexOption.IGNORE_CASE))
        val type = if (isUrl) "URL" else "TEXT_CLAIM"
        val normalizedInput = if (isUrl && !trimmed.startsWith("http://", ignoreCase = true) && !trimmed.startsWith("https://", ignoreCase = true)) {
            "https://$trimmed"
        } else {
            trimmed
        }

        _uiState.update {
            it.copy(
                isExtracting = false,
                isAnalyzing = true,
                extractedPreview = trimmed.take(180),
                errorMessage = null
            )
        }

        viewModelScope.launch {
            repository.analyzeClaim(normalizedInput, type)
                .onSuccess { res ->
                    val dto = res.result
                    if (dto != null) {
                        val item = AnalysisItem(
                            id = dto.id.toString(),
                            publisher = dto.publisher.ifBlank { "FactScan AI Engine" },
                            headline = dto.headline.ifBlank { trimmed.take(70) },
                            isReal = dto.isReal,
                            confidence = dto.confidence,
                            timestamp = dto.timestamp.ifBlank { "Just now" },
                            summary = dto.summary,
                            verdict = dto.verdict.ifBlank { if (dto.isReal) "REAL" else "FAKE" },
                            keyFindings = if (dto.keyFindings.isNotEmpty()) dto.keyFindings else dto.warningSignals,
                            warningSignals = dto.warningSignals,
                            corroboratedSources = dto.corroboratedSources,
                            whyThisResult = dto.whyThisResult ?: dto.summary,
                            verdictJustification = dto.verdictJustification ?: dto.summary,
                            reasoningSteps = dto.reasoningSteps ?: emptyList(),
                            isLiveWire = dto.isLiveWire,
                            freshness = dto.freshness ?: "REAL_TIME_2026",
                            viralSpreadCount = if (dto.viralSpreadCount > 0) dto.viralSpreadCount else 1,
                            isViralHoax = dto.isViralHoax,
                            clusterWarning = dto.clusterWarning ?: ""
                        )
                        storage?.saveRecord(item)
                        _uiState.update { it.copy(isAnalyzing = false, result = item, errorMessage = null) }
                    } else {
                        _uiState.update { it.copy(isAnalyzing = false, errorMessage = res.message ?: "Verification returned empty result.") }
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isAnalyzing = false, errorMessage = err.localizedMessage ?: "Network error during verification.") }
                }
        }
    }
}

