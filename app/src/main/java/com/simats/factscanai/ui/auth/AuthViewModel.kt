package com.simats.factscanai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.factscanai.data.model.LoginRequest
import com.simats.factscanai.data.model.SignupRequest
import com.simats.factscanai.data.model.UserDto
import com.simats.factscanai.data.repository.AuthRepository
import com.simats.factscanai.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val user: UserDto? = null,
    val errorMessage: String? = null
)

class AuthViewModel @JvmOverloads constructor(
    private val repository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onLogin(email: String, pass: String) {
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedEmail.isEmpty() || trimmedPass.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email and password cannot be empty") }
            return
        }

        val blockedDomains = setOf("example.com", "example.org", "example.net", "test.com", "invalid.com", "sample.com")
        val domain = trimmedEmail.substringAfter("@", "").lowercase()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() || blockedDomains.contains(domain)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address (e.g. @gmail.com)") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.login(LoginRequest(email = trimmedEmail, password = trimmedPass))
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            user = res.user,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = false,
                            errorMessage = err.message ?: "Login failed"
                        )
                    }
                }
            )
        }
    }

    fun onSignup(fullName: String, email: String, pass: String, confirmPass: String, agreeToTerms: Boolean) {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedName.isEmpty() || trimmedEmail.isEmpty() || trimmedPass.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "All fields are required") }
            return
        }

        if (trimmedName.length > 100) {
            _uiState.update { it.copy(errorMessage = "Full name cannot exceed 100 characters") }
            return
        }

        val blockedDomains = setOf("example.com", "example.org", "example.net", "test.com", "invalid.com", "sample.com")
        val domain = trimmedEmail.substringAfter("@", "").lowercase()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() || blockedDomains.contains(domain)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address (e.g. @gmail.com)") }
            return
        }

        if (trimmedPass.length < 8) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 8 characters") }
            return
        }

        if (trimmedPass != confirmPass.trim()) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match") }
            return
        }

        if (!agreeToTerms) {
            _uiState.update { it.copy(errorMessage = "Please agree to the Terms of Service to continue") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.signup(
                SignupRequest(
                    fullname = trimmedName,
                    email = trimmedEmail,
                    password = trimmedPass
                )
            )
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            user = res.user,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = false,
                            errorMessage = err.message ?: "Signup failed"
                        )
                    }
                }
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}
