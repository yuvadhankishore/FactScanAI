package com.simats.factscanai.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, errorMessage = null) }
            val result = repository.analyzeClaim(input = trimmed, type = type)
            result.onSuccess { response ->
                val dto = response.result
                if (dto != null) {
                    val analysisItem = AnalysisItem(
                        id = dto.id.toString(),
                        publisher = dto.publisher.ifBlank { if (type == "URL") "Verified URL Source" else "AI FactCheck Engine" },
                        headline = dto.headline.ifBlank { trimmed.take(65) },
                        isReal = dto.isReal,
                        confidence = dto.confidence,
                        timestamp = dto.timestamp.ifBlank { "Just now" },
                        isSaved = dto.isSaved,
                        summary = dto.summary
                    )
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

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetState() {
        _uiState.update { FactCheckUiState() }
    }
}
