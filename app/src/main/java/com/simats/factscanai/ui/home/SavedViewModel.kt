package com.simats.factscanai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.local.VerificationStorage
import com.simats.factscanai.data.model.SavedArticleDto
import com.simats.factscanai.data.repository.ContentRepository
import com.simats.factscanai.data.repository.ContentRepositoryImpl
import com.simats.factscanai.model.AnalysisItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SavedUiState(
    val isLoading: Boolean = false,
    val items: List<AnalysisItem> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "All",
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class SavedViewModel @JvmOverloads constructor(
    private val repository: ContentRepository = ContentRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    private var storage: VerificationStorage? = null
    private var inFlightLoad: Boolean = false
    private var lastLoadedAtMs: Long = 0L

    fun setStorage(verificationStorage: VerificationStorage) {
        this.storage = verificationStorage
        val localSaved = verificationStorage.getAllRecords().filter { it.isSaved }
        _uiState.update { it.copy(items = localSaved, errorMessage = null) }
    }

    fun resetForUserSwitch() {
        lastLoadedAtMs = 0L
        _uiState.update { SavedUiState() }
    }

    fun loadSavedArticles(force: Boolean = true) {
        val now = System.currentTimeMillis()
        if (inFlightLoad || (!force && now - lastLoadedAtMs < 600L)) return
        inFlightLoad = true
        viewModelScope.launch {
            try {
                if (_uiState.value.items.isEmpty()) {
                    _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                }
                val result = repository.getSavedArticles()
                result.onSuccess { response ->
                    lastLoadedAtMs = System.currentTimeMillis()
                    val backendItems = response.savedArticles.map { it.toAnalysisItem() }
                    val localSaved = storage?.getAllRecords()?.filter { it.isSaved } ?: emptyList()
                    val merged = (backendItems + localSaved).distinctBy { it.id }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = merged,
                            errorMessage = null
                        )
                    }
                }.onFailure { err ->
                    val localSaved = storage?.getAllRecords()?.filter { it.isSaved } ?: emptyList()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = localSaved,
                            errorMessage = if (localSaved.isEmpty()) err.message ?: "Failed to load saved articles" else null
                        )
                    }
                }
            } finally {
                inFlightLoad = false
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterChange(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun removeSavedArticle(itemId: String) {
        storage?.toggleBookmark(itemId)
        val idInt = itemId.toIntOrNull() ?: return
        viewModelScope.launch {
            val result = repository.removeSavedArticle(idInt)
            result.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        items = state.items.filterNot { it.id == itemId },
                        statusMessage = "Bookmark removed"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to remove bookmark") }
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    private fun SavedArticleDto.toAnalysisItem(): AnalysisItem {
        return AnalysisItem(
            id = id.toString(),
            publisher = publisher ?: "FactScan AI",
            headline = headline ?: "News Claim",
            isReal = isReal,
            confidence = confidence,
            timestamp = timestamp ?: "",
            isSaved = true,
            summary = summary ?: "",
            whyThisResult = whyThisResult ?: "",
            verdictJustification = verdictJustification ?: "",
            reasoningSteps = reasoningSteps ?: emptyList()
        )
    }
}
