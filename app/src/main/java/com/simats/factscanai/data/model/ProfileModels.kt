package com.simats.factscanai.data.model

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("profile") val profile: UserProfileDto? = null,
    @SerializedName("message") val message: String? = null
)

data class UserProfileDto(
    @SerializedName("id") val id: Int,
    @SerializedName("fullname") val fullname: String,
    @SerializedName("email") val email: String,
    @SerializedName("language") val language: String? = "English",
    @SerializedName("accent_color") val accentColor: String? = "blue",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("settings") val settings: UserSettingsDto? = null
)

data class UpdateProfileRequest(
    @SerializedName("fullname") val fullname: String,
    @SerializedName("email") val email: String,
    @SerializedName("language") val language: String? = "English",
    @SerializedName("accent_color") val accentColor: String? = "blue"
)

data class SettingsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("settings") val settings: UserSettingsDto? = null,
    @SerializedName("message") val message: String? = null
)

data class UpdateSettingsRequest(
    @SerializedName("strict_verification") val strictVerification: Boolean = true,
    @SerializedName("auto_save_history") val autoSaveHistory: Boolean = true,
    @SerializedName("notifications_enabled") val notificationsEnabled: Boolean = true,
    @SerializedName("custom_gemini_api_key") val customGeminiApiKey: String? = null,
    @SerializedName("custom_openai_api_key") val customOpenAiApiKey: String? = null
)
