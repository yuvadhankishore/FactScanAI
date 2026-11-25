package com.simats.factscanai.ui.radar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.model.HoaxRadarAlertDto
import com.simats.factscanai.data.repository.HoaxRadarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HoaxRadarUiState(
    val isLoading: Boolean = false,
    val selectedCategory: String = "All",
    val alerts: List<HoaxRadarAlertDto> = emptyList(),
    val unreadCount: Int = 0,
    val errorMessage: String? = null
)

class HoaxRadarViewModel(
    private val repository: HoaxRadarRepository = HoaxRadarRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HoaxRadarUiState())
    val uiState: StateFlow<HoaxRadarUiState> = _uiState.asStateFlow()

    fun loadAlerts(
        category: String = _uiState.value.selectedCategory,
        forceRefresh: Boolean = false,
        preferredTopics: Set<String>? = null
    ) {
        _uiState.update { it.copy(isLoading = true, selectedCategory = category, errorMessage = null) }
        viewModelScope.launch {
            repository.fetchRadarAlerts(category, forceRefresh)
                .onSuccess { list ->
                    val filtered = if (category == "All" && !preferredTopics.isNullOrEmpty()) {
                        list.filter { alert ->
                            preferredTopics.any { it.equals(alert.category, ignoreCase = true) } || alert.category.equals("General", ignoreCase = true)
                        }.ifEmpty { list }
                    } else {
                        list
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            alerts = filtered,
                            unreadCount = if (category == "All") filtered.size else it.unreadCount,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.localizedMessage ?: "Unable to reach Live Hoax Radar"
                        )
                    }
                }
        }
    }

    fun markAllSeen() {
        _uiState.update { it.copy(unreadCount = 0) }
    }
}

