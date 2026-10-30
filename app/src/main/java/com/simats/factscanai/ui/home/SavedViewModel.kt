package com.simats.factscanai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.model.SavedArticleDto
import com.simats.factscanai.data.repository.ContentRepository
import com.simats.factscanai.data.repository.ContentRepositoryImpl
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

    init {
        loadSavedArticles()
    }

    fun loadSavedArticles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getSavedArticles()
            result.onSuccess { response ->
                val mapped = response.savedArticles.map { it.toAnalysisItem() }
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
                        errorMessage = err.message ?: "Failed to load saved articles"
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

    fun removeSavedArticle(itemId: String) {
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
            publisher = publisher,
            headline = headline,
            isReal = isReal,
            confidence = confidence,
            timestamp = timestamp,
            isSaved = true,
            summary = summary
        )
    }
}

