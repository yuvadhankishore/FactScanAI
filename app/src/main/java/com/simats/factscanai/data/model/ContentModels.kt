package com.simats.factscanai.data.model

import com.google.gson.annotations.SerializedName

data class HistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("page") val page: Int = 1,
    @SerializedName("limit") val limit: Int = 20,
    @SerializedName("history") val history: List<HistoryItemDto> = emptyList(),
    @SerializedName("message") val message: String? = null
)

data class HistoryItemDto(
    @SerializedName("id") val id: Int,
    @SerializedName("headline") val headline: String,
    @SerializedName("publisher") val publisher: String,
    @SerializedName("isReal") val isReal: Boolean,
    @SerializedName("confidence") val confidence: Int,
    @SerializedName("summary") val summary: String,
    @SerializedName("timestamp") val timestamp: String,
    @SerializedName("inputType") val inputType: String? = null,
    @SerializedName("claimInput") val claimInput: String? = null,
    @SerializedName("warningSignals") val warningSignals: List<String> = emptyList(),
    @SerializedName("verifiedSources") val verifiedSources: List<String> = emptyList(),
    @SerializedName("isSaved") val isSaved: Boolean = false
)

data class SavedArticlesResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("savedArticles") val savedArticles: List<SavedArticleDto> = emptyList(),
    @SerializedName("message") val message: String? = null
)

data class SavedArticleDto(
    @SerializedName("bookmarkId") val bookmarkId: Int? = null,
    @SerializedName("id") val id: Int,
    @SerializedName("headline") val headline: String,
    @SerializedName("publisher") val publisher: String,
    @SerializedName("isReal") val isReal: Boolean,
    @SerializedName("confidence") val confidence: Int,
    @SerializedName("summary") val summary: String,
    @SerializedName("timestamp") val timestamp: String,
    @SerializedName("savedAt") val savedAt: String? = null,
    @SerializedName("inputType") val inputType: String? = null,
    @SerializedName("warningSignals") val warningSignals: List<String> = emptyList(),
    @SerializedName("verifiedSources") val verifiedSources: List<String> = emptyList(),
    @SerializedName("isSaved") val isSaved: Boolean = true
)

data class SaveArticleRequest(
    @SerializedName("verification_id") val verificationId: Int
)

data class SaveArticleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("verification_id") val verificationId: Int? = null,
    @SerializedName("isSaved") val isSaved: Boolean? = null
)

data class DeleteResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null
)
