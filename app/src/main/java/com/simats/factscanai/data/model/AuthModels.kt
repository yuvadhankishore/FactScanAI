package com.simats.factscanai.data.model

import com.google.gson.annotations.SerializedName

// --- REQUEST MODELS ---
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class SignupRequest(
    @SerializedName("fullname") val fullname: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("language") val language: String = "English",
    @SerializedName("accent_color") val accentColor: String = "blue"
)

// --- RESPONSE MODELS ---
data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("user") val user: UserDto? = null,
    @SerializedName("settings") val settings: UserSettingsDto? = null
)

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("fullname") val fullname: String,
    @SerializedName("email") val email: String,
    @SerializedName("language") val language: String? = "English",
    @SerializedName("accent_color") val accentColor: String? = "blue",
    @SerializedName("created_at") val createdAt: String? = null
)

data class UserSettingsDto(
    @SerializedName("strict_verification") val strictVerification: Boolean = true,
    @SerializedName("auto_save_history") val autoSaveHistory: Boolean = true,
    @SerializedName("notifications_enabled") val notificationsEnabled: Boolean = true,
    @SerializedName("has_custom_api_key") val hasCustomApiKey: Boolean? = false,
    @SerializedName("custom_gemini_api_key") val customGeminiApiKey: String? = null,
    @SerializedName("custom_openai_api_key") val customOpenAiApiKey: String? = null
)

data class AuthErrorResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null
)

