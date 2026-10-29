package com.simats.factscanai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.model.UpdateProfileRequest
import com.simats.factscanai.data.model.UpdateSettingsRequest
import com.simats.factscanai.data.repository.ProfileRepository
import com.simats.factscanai.data.repository.ProfileRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val fullname: String = "",
    val email: String = "",
    val language: String = "English",
    val strictMode: Boolean = true,
    val autoSave: Boolean = true,
    val notifications: Boolean = true,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class ProfileViewModel @JvmOverloads constructor(
    private val repository: ProfileRepository = ProfileRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileAndSettings()
    }

    fun loadProfileAndSettings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val profileResult = repository.getProfile()
            profileResult.fold(
                onSuccess = { res ->
                    val p = res.profile
                    if (p != null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                fullname = p.fullname,
                                email = p.email,
                                language = p.language ?: "English",
                                strictMode = p.settings?.strictVerification ?: it.strictMode,
                                autoSave = p.settings?.autoSaveHistory ?: it.autoSave,
                                notifications = p.settings?.notificationsEnabled ?: it.notifications,
                                errorMessage = null
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun updateSettings(strictMode: Boolean, autoSave: Boolean, notifications: Boolean) {
        _uiState.update {
            it.copy(
                strictMode = strictMode,
                autoSave = autoSave,
                notifications = notifications
            )
        }

        viewModelScope.launch {
            val result = repository.updateSettings(
                UpdateSettingsRequest(
                    strictVerification = strictMode,
                    autoSaveHistory = autoSave,
                    notificationsEnabled = notifications
                )
            )
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(statusMessage = "Settings saved to cloud", errorMessage = null) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
            )
        }
    }

    fun updateProfile(fullname: String, email: String, language: String = "English", onComplete: (Boolean) -> Unit = {}) {
        val trimmedName = fullname.trim()
        val trimmedEmail = email.trim()

        if (trimmedName.isEmpty() || trimmedEmail.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Name and email cannot be empty") }
            onComplete(false)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.updateProfile(
                UpdateProfileRequest(
                    fullname = trimmedName,
                    email = trimmedEmail,
                    language = language
                )
            )
            result.fold(
                onSuccess = { res ->
                    val updated = res.profile
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            fullname = updated?.fullname ?: trimmedName,
                            email = updated?.email ?: trimmedEmail,
                            language = updated?.language ?: language,
                            statusMessage = "Profile updated successfully",
                            errorMessage = null
                        )
                    }
                    onComplete(true)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                    onComplete(false)
                }
            )
        }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }
}

