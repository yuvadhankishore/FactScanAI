package com.simats.factscanai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.local.VerificationStorage
import com.simats.factscanai.data.model.HistoryItemDto
import com.simats.factscanai.data.repository.ContentRepository
import com.simats.factscanai.data.repository.ContentRepositoryImpl
import com.simats.factscanai.model.AnalysisItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = false,
    val items: List<AnalysisItem> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "All",
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class HistoryViewModel @JvmOverloads constructor(
    private val repository: ContentRepository = ContentRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private var storage: VerificationStorage? = null
    private var inFlightLoad: Boolean = false
    private var lastLoadedAtMs: Long = 0L

    fun setStorage(verificationStorage: VerificationStorage) {
        this.storage = verificationStorage
        // Always sync local records (even if empty, so new accounts don't inherit old state)
        val local = verificationStorage.getAllRecords()
        _uiState.update { it.copy(items = local, errorMessage = null) }
    }

    fun resetForUserSwitch() {
        lastLoadedAtMs = 0L
        _uiState.update { HistoryUiState() }
    }

    fun loadHistory(force: Boolean = true) {
        val now = System.currentTimeMillis()
        if (inFlightLoad || (!force && now - lastLoadedAtMs < 600L)) return
        inFlightLoad = true
        viewModelScope.launch {
            try {
                if (_uiState.value.items.isEmpty()) {
                    _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                }
                val result = repository.getHistory(page = 1, limit = 50)
                result.onSuccess { response ->
                    lastLoadedAtMs = System.currentTimeMillis()
                    val backendItems = response.history.map { it.toAnalysisItem() }
                    storage?.replaceAllRecords(backendItems)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = backendItems,
                            errorMessage = null
                        )
                    }
                }.onFailure { err ->
                    val localItems = storage?.getAllRecords() ?: emptyList()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = localItems,
                            errorMessage = if (localItems.isEmpty()) err.message ?: "Failed to load history" else null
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

    fun deleteItem(itemId: String) {
        storage?.deleteRecord(itemId)
        val idInt = itemId.toIntOrNull() ?: return
        viewModelScope.launch {
            val result = repository.deleteHistoryItem(idInt)
            result.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        items = state.items.filterNot { it.id == itemId },
                        statusMessage = "History item removed"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to delete item") }
            }
        }
    }

    fun clearAllHistory() {
        storage?.clearAll()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.clearAllHistory()
            result.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        items = emptyList(),
                        statusMessage = "All history cleared"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = err.message ?: "Failed to clear history")
                }
            }
        }
    }

    fun toggleBookmark(item: AnalysisItem) {
        storage?.toggleBookmark(item.id)
        val idInt = item.id.toIntOrNull() ?: return
        val newSavedState = !item.isSaved
        viewModelScope.launch {
            val result = if (newSavedState) {
                repository.saveArticle(idInt)
            } else {
                repository.removeSavedArticle(idInt)
            }

            result.onSuccess {
                _uiState.update { state ->
                    val updatedItems = state.items.map {
                        if (it.id == item.id) it.copy(isSaved = newSavedState) else it
                    }
                    state.copy(
                        items = updatedItems,
                        statusMessage = if (newSavedState) "Saved to bookmarks" else "Removed from bookmarks"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to update bookmark") }
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    private fun HistoryItemDto.toAnalysisItem(): AnalysisItem {
        return AnalysisItem(
            id = id.toString(),
            publisher = publisher ?: "FactScan AI",
            headline = headline ?: "News Claim",
            isReal = isReal,
            confidence = confidence,
            timestamp = timestamp ?: "",
            isSaved = isSaved,
            summary = summary ?: "",
            whyThisResult = whyThisResult ?: "",
            verdictJustification = verdictJustification ?: "",
            reasoningSteps = reasoningSteps ?: emptyList()
        )
    }
}
