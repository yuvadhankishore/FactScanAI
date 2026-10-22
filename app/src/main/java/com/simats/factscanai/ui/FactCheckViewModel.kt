package com.simats.factscanai.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.model.FactCheckInputType
import com.simats.factscanai.data.model.FactCheckResult
import com.simats.factscanai.data.repository.FactCheckRepository
import com.simats.factscanai.data.repository.FactCheckRepositoryImpl
import com.simats.factscanai.model.AnalysisItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class FactCheckUiState {
    object Idle : FactCheckUiState()
    object Loading : FactCheckUiState()
    data class Success(val result: FactCheckResult) : FactCheckUiState()
    data class Error(val message: String) : FactCheckUiState()
}

class FactCheckViewModel(
    private val repository: FactCheckRepository = FactCheckRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<FactCheckUiState>(FactCheckUiState.Idle)
    val uiState: StateFlow<FactCheckUiState> = _uiState.asStateFlow()

    private val _history = MutableStateFlow<List<AnalysisItem>>(emptyList())
    val history: StateFlow<List<AnalysisItem>> = _history.asStateFlow()

    private val _currentAnalysisItem = MutableStateFlow<AnalysisItem?>(null)
    val currentAnalysisItem: StateFlow<AnalysisItem?> = _currentAnalysisItem.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getHistory().collect { results ->
                _history.value = results.map { it.toAnalysisItem() }
            }
        }
    }

    fun analyzeInput(input: String, type: FactCheckInputType, onComplete: (AnalysisItem) -> Unit) {
        if (input.isBlank()) return

        _uiState.value = FactCheckUiState.Loading

        viewModelScope.launch {
            try {
                val result = repository.verifyNews(input, type)
                val analysisItem = result.toAnalysisItem()
                _currentAnalysisItem.value = analysisItem
                _uiState.value = FactCheckUiState.Success(result)
                onComplete(analysisItem)
            } catch (e: Exception) {
                _uiState.value = FactCheckUiState.Error(e.localizedMessage ?: "Analysis failed")
            }
        }
    }

    fun setCurrentAnalysisItem(item: AnalysisItem) {
        _currentAnalysisItem.value = item
    }

    fun resetState() {
        _uiState.value = FactCheckUiState.Idle
    }
}
