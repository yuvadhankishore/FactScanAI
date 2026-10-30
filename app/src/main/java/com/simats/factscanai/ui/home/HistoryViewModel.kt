package com.simats.factscanai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.model.HistoryItemDto
import com.simats.factscanai.data.repository.ContentRepository
import com.simats.factscanai.data.repository.ContentRepositoryImpl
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

    init {
        loadHistory()
    }

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getHistory(page = 1, limit = 50)
            result.onSuccess { response ->
                val mapped = response.history.map { it.toAnalysisItem() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        items = mapped,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Failed to load history"
                    )
                }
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
            publisher = publisher,
            headline = headline,
            isReal = isReal,
            confidence = confidence,
            timestamp = timestamp,
            isSaved = isSaved,
            summary = summary
        )
    }
}

