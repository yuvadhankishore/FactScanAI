package com.simats.factscanai.data.model

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import java.lang.reflect.Type

/**
 * Flexible deserializer that cleanly converts either:
 * - A list of Strings: ["Source 1", "Source 2"]
 * - A list of Objects: [{"title": "Reuters", "url": "https://...", "description": "..."}]
 * into a clean List<String> of human-readable sources, preventing Expected String but was BEGIN_OBJECT crash.
 */
class FlexibleStringListDeserializer : JsonDeserializer<List<String>> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): List<String> {
        if (json == null || !json.isJsonArray) return emptyList()
        val list = mutableListOf<String>()
        for (elem in json.asJsonArray) {
            if (elem.isJsonPrimitive) {
                list.add(elem.asString)
            } else if (elem.isJsonObject) {
                val obj = elem.asJsonObject
                val title = obj.get("title")?.asString ?: ""
                val url = obj.get("url")?.asString ?: ""
                val desc = obj.get("description")?.asString ?: ""
                val combined = when {
                    title.isNotBlank() && url.isNotBlank() -> "$title ($url)"
                    title.isNotBlank() -> title
                    url.isNotBlank() -> url
                    desc.isNotBlank() -> desc
                    else -> elem.toString()
                }
                list.add(combined)
            }
        }
        return list
    }
}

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
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("warningSignals") val warningSignals: List<String> = emptyList(),
    @JsonAdapter(FlexibleStringListDeserializer::class)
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
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("warningSignals") val warningSignals: List<String> = emptyList(),
    @JsonAdapter(FlexibleStringListDeserializer::class)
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

data class FactCheckApiRequest(
    @SerializedName("input") val input: String,
    @SerializedName("type") val type: String = "TEXT_CLAIM", // "URL", "TEXT_CLAIM", "DOCUMENT_UPLOAD"
    @SerializedName("apiKey") val apiKey: String? = null
)

data class FactCheckResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("result") val result: FactCheckResultDto? = null,
    @SerializedName("message") val message: String? = null
)

data class FactCheckResultDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("headline") val headline: String = "",
    @SerializedName("publisher") val publisher: String = "",
    @SerializedName("verdict") val verdict: String = "REAL",
    @SerializedName("isReal") val isReal: Boolean = false,
    @SerializedName("confidence") val confidence: Int = 0,
    @SerializedName("summary") val summary: String = "",
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("keyFindings") val keyFindings: List<String> = emptyList(),
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("warningSignals") val warningSignals: List<String> = emptyList(),
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("redFlags") val redFlags: List<String> = emptyList(),
    @SerializedName("timestamp") val timestamp: String = "",
    @SerializedName("inputType") val inputType: String? = null,
    @SerializedName("engine") val engine: String? = null,
    @SerializedName("isSaved") val isSaved: Boolean = false
)

data class FeedbackRequest(
    @SerializedName("comment") val comment: String,
    @SerializedName("feedback_type") val feedbackType: String = "OTHER",
    @SerializedName("verification_id") val verificationId: Int? = null
)

data class FeedbackResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null
)
