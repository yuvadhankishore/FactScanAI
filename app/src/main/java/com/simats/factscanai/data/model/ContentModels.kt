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
    @SerializedName("id") val id: Int = 0,
    @SerializedName("headline") val headline: String? = "",
    @SerializedName("publisher") val publisher: String? = "",
    @SerializedName("isReal") val isReal: Boolean = false,
    @SerializedName("confidence") val confidence: Int = 0,
    @SerializedName("summary") val summary: String? = "",
    @SerializedName("timestamp") val timestamp: String? = "",
    @SerializedName("inputType") val inputType: String? = null,
    @SerializedName("claimInput") val claimInput: String? = null,
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("warningSignals") val warningSignals: List<String>? = emptyList(),
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("verifiedSources") val verifiedSources: List<String>? = emptyList(),
    @SerializedName("whyThisResult") val whyThisResult: String? = null,
    @SerializedName("verdictJustification") val verdictJustification: String? = null,
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("reasoningSteps") val reasoningSteps: List<String>? = emptyList(),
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
    @SerializedName("id") val id: Int = 0,
    @SerializedName("headline") val headline: String? = "",
    @SerializedName("publisher") val publisher: String? = "",
    @SerializedName("isReal") val isReal: Boolean = false,
    @SerializedName("confidence") val confidence: Int = 0,
    @SerializedName("summary") val summary: String? = "",
    @SerializedName("timestamp") val timestamp: String? = "",
    @SerializedName("savedAt") val savedAt: String? = null,
    @SerializedName("inputType") val inputType: String? = null,
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("warningSignals") val warningSignals: List<String>? = emptyList(),
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("verifiedSources") val verifiedSources: List<String>? = emptyList(),
    @SerializedName("whyThisResult") val whyThisResult: String? = null,
    @SerializedName("verdictJustification") val verdictJustification: String? = null,
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("reasoningSteps") val reasoningSteps: List<String>? = emptyList(),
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
    @SerializedName("type") val type: String = "TEXT_CLAIM" // "URL", "TEXT_CLAIM", "DOCUMENT_UPLOAD"
)

data class FactCheckResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("result") val result: FactCheckResultDto? = null,
    @SerializedName("message") val message: String? = null
)

data class UrlForensicsDto(
    @SerializedName("domain") val domain: String = "",
    @SerializedName("domain_age") val domainAge: String = "Unavailable",
    @SerializedName("domain_age_days") val domainAgeDays: Int? = null,
    @SerializedName("publisher_status") val publisherStatus: String = "UNVERIFIED_DOMAIN",
    @SerializedName("https_secure") val httpsSecure: Boolean = false,
    @SerializedName("scrape_status") val scrapeStatus: String = "",
    @SerializedName("clickbait_risk") val clickbaitRisk: String = "LOW",
    @SerializedName("cross_source_match") val crossSourceMatch: String = ""
)

data class ForensicMetricsDto(
    @SerializedName("sensationalism") val sensationalism: Int = 0,
    @SerializedName("urgency") val urgency: Int = 0,
    @SerializedName("credibility") val credibility: Int = 0,
    @SerializedName("evidenceDensity") val evidenceDensity: Int = 0,
    @SerializedName("fearLevel") val fearLevel: Int = 0,
    @SerializedName("biasLevel") val biasLevel: Int = 0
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
    @SerializedName("verifiedSources") val verifiedSources: List<String> = emptyList(),
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("redFlags") val redFlags: List<String> = emptyList(),
    @SerializedName("forensicMetrics") val forensicMetrics: ForensicMetricsDto? = null,
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("corroboratedSources") val corroboratedSources: List<String> = emptyList(),
    @SerializedName("crossSourceArticles") val crossSourceArticles: List<CrossSourceArticleDto> = emptyList(),
    @SerializedName("multiSourceConsensus") val multiSourceConsensus: MultiSourceConsensusDto? = null,
    @SerializedName("atomicClaims") val atomicClaims: List<AtomicClaimDto> = emptyList(),
    @SerializedName("publisherRating") val publisherRating: PublisherRatingDto? = null,
    @SerializedName("entityAudit") val entityAudit: EntityFactAuditDto? = null,
    @SerializedName("timestamp") val timestamp: String = "",
    @SerializedName("inputType") val inputType: String? = null,
    @SerializedName("engine") val engine: String? = null,
    @SerializedName("formatType") val formatType: String? = null,
    @SerializedName("reasoningEngine", alternate = ["geminiReasoningEngine"]) val reasoningEngine: String? = null,
    @SerializedName("aiReasoningSteps") val aiReasoningSteps: List<String> = emptyList(),
    @SerializedName("whyThisResult") val whyThisResult: String? = "",
    @SerializedName("verdictJustification") val verdictJustification: String? = "",
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("reasoningSteps") val reasoningSteps: List<String>? = emptyList(),
    @SerializedName("isLiveWire") val isLiveWire: Boolean = true,
    @SerializedName("freshness") val freshness: String? = "REAL_TIME_2026",
    @SerializedName("temporalAnchor") val temporalAnchor: String? = "",
    @SerializedName("viralSpreadCount") val viralSpreadCount: Int = 1,
    @SerializedName("isViralHoax") val isViralHoax: Boolean = false,
    @SerializedName("clusterWarning") val clusterWarning: String? = "",
    @SerializedName("isSaved") val isSaved: Boolean = false,
    @SerializedName("url_forensics") val urlForensics: UrlForensicsDto? = null
) {
    val geminiReasoningEngine: String? get() = reasoningEngine
}

data class MultimodalFactCheckRequest(
    @SerializedName("input") val input: String,
    @SerializedName("type") val type: String = "TEXT_CLAIM",
    @SerializedName("format") val format: String = "TEXT_CLAIM",
    @SerializedName("image_data") val imageData: String? = null,
    @SerializedName("media_base64") val mediaBase64: String? = null,
    @SerializedName("mime_type") val mimeType: String? = null
)

data class CrossSourceArticleDto(
    @SerializedName("publisher") val publisher: String = "",
    @SerializedName("domain") val domain: String = "",
    @SerializedName("title") val title: String = "",
    @SerializedName("url") val url: String = "",
    @SerializedName("snippet") val snippet: String = "",
    @SerializedName("stance") val stance: String = "CORROBORATES", // CORROBORATES, REFUTES, NEUTRAL_COVERAGE
    @SerializedName("similarity") val similarity: Float = 0.8f,
    @SerializedName("tier") val tier: String? = null,
    @SerializedName("credibility") val credibility: Float? = null
)

data class MultiSourceConsensusDto(
    @SerializedName("consensusScore") val consensusScore: Float = 0f,
    @SerializedName("corroboratingCount") val corroboratingCount: Int = 0,
    @SerializedName("refutingCount") val refutingCount: Int = 0,
    @SerializedName("neutralCount") val neutralCount: Int = 0,
    @SerializedName("consensusVerdict") val consensusVerdict: String = "HIGH_GLOBAL_CONSENSUS",
    @SerializedName("summary") val summary: String = ""
)

data class AtomicClaimDto(
    @SerializedName("claimText") val claimText: String = "",
    @SerializedName("isSensational") val isSensational: Boolean = false,
    @SerializedName("complexity") val complexity: String = "Atomic",
    @SerializedName("status") val status: String = "VERIFIED"
)

data class PublisherRatingDto(
    @SerializedName("domain") val domain: String = "",
    @SerializedName("tier") val tier: String = "WIRE_SERVICE",
    @SerializedName("factuality") val factuality: String = "High",
    @SerializedName("credibilityScore") val credibilityScore: Float = 95f
)

data class EntityFactAuditDto(
    @SerializedName("isContradiction") val isContradiction: Boolean = false,
    @SerializedName("entity") val entity: String? = null,
    @SerializedName("canonicalType") val canonicalType: String? = null,
    @SerializedName("claimedAs") val claimedAs: String? = null,
    @SerializedName("auditStatus") val auditStatus: String = "CONSISTENT_WITH_FACTS",
    @SerializedName("explanation") val explanation: String? = null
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

data class TrendingClaimsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("count") val count: Int = 0,
    @SerializedName("trending") val trending: List<TrendingClaimDto> = emptyList(),
    @SerializedName("message") val message: String? = null
)

data class TrendingClaimDto(
    @SerializedName("id") val id: Int,
    @SerializedName("headline") val headline: String,
    @SerializedName("publisher") val publisher: String,
    @SerializedName("verdict") val verdict: String,
    @SerializedName("isReal") val isReal: Boolean,
    @SerializedName("confidence") val confidence: Int,
    @SerializedName("summary") val summary: String,
    @SerializedName("category") val category: String? = null,
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("keyFindings") val keyFindings: List<String> = emptyList(),
    @SerializedName("timestamp") val timestamp: String = "",
    @SerializedName("corroboratingCount") val corroboratingCount: Int? = null,
    @SerializedName("refutingCount") val refutingCount: Int? = null,
    @SerializedName("consensusScore") val consensusScore: Float? = null,
    @SerializedName("consensusVerdict") val consensusVerdict: String? = null,
    @SerializedName("multiSourceSummary") val multiSourceSummary: String? = null
)

data class PersonalAnalysisResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("summary") val summary: AnalysisSummaryDto? = null,
    @SerializedName("period") val period: String? = "week",
    @SerializedName("activity") val activity: ActivityDataDto? = null,
    @SerializedName("suspiciousPatterns") val suspiciousPatterns: List<SuspiciousPatternDto> = emptyList(),
    @SerializedName("aiHabitInsight") val aiHabitInsight: String? = null,
    @SerializedName("categories") val categories: Map<String, Int> = emptyMap(),
    @SerializedName("trustIndex") val trustIndex: Int = 85,
    @SerializedName("message") val message: String? = null
)

data class SuspiciousPatternDto(
    @SerializedName("title") val title: String = "",
    @SerializedName("count") val count: Int = 0,
    @SerializedName("label") val label: String = "",
    @SerializedName("progress") val progress: Float = 0f
)

data class AnalysisSummaryDto(
    @SerializedName("totalAnalyzed") val totalAnalyzed: Int = 0,
    @SerializedName("realCount") val realCount: Int = 0,
    @SerializedName("fakeCount") val fakeCount: Int = 0,
    @SerializedName("uncertainCount") val uncertainCount: Int = 0,
    @SerializedName("realPct", alternate = ["realPercentage"]) val realPct: Int = 0,
    @SerializedName("fakePct", alternate = ["fakePercentage"]) val fakePct: Int = 0,
    @SerializedName("uncertainPct", alternate = ["uncertainPercentage"]) val uncertainPct: Int = 0,
    @SerializedName("savedCount", alternate = ["savedArticlesCount"]) val savedCount: Int = 0
)

data class ActivityDataDto(
    @SerializedName("days") val days: List<ActivityDayDto> = emptyList(),
    @SerializedName("total", alternate = ["periodTotal"]) val total: Int = 0,
    @SerializedName("periodLabel") val periodLabel: String? = null
)

data class ActivityDayDto(
    @SerializedName("day") val day: String = "",
    @SerializedName("date") val date: String = "",
    @SerializedName("count") val count: Int = 0,
    @SerializedName("isToday") val isToday: Boolean = false,
    @SerializedName("heightFraction") val heightFraction: Float = 0.1f
)

// --- Conversational AI Fact-Checking Models ---

enum class ChatSender {
    USER,
    AI
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: ChatSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isReal: Boolean? = null,
    val confidence: Int? = null,
    val warningSignals: List<String> = emptyList(),
    val isStreaming: Boolean = false
)

data class ChatApiMessage(
    @SerializedName("role") val role: String, // "user" or "assistant"
    @SerializedName("content") val content: String
)

data class ChatContextDto(
    @SerializedName("type") val type: String? = null, // "URL", "DOCUMENT", "TEXT"
    @SerializedName("url") val url: String? = null,
    @SerializedName("text") val text: String? = null
)

data class ChatArticleMetaDto(
    @SerializedName("title") val title: String? = null,
    @SerializedName("publisher") val publisher: String? = null,
    @SerializedName("domain") val domain: String? = null,
    @SerializedName("url") val url: String? = null
)

data class ChatApiRequest(
    @SerializedName("message") val message: String,
    @SerializedName("history") val history: List<ChatApiMessage> = emptyList(),
    @SerializedName("context") val context: ChatContextDto? = null
)

data class ChatApiResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("reply") val reply: String? = null,
    @SerializedName("isReal") val isReal: Boolean? = null,
    @SerializedName("confidence") val confidence: Int? = null,
    @JsonAdapter(FlexibleStringListDeserializer::class)
    @SerializedName("warningSignals") val warningSignals: List<String> = emptyList(),
    @SerializedName("engine") val engine: String? = null,
    @SerializedName("articleMeta") val articleMeta: ChatArticleMetaDto? = null,
    @SerializedName("message") val message: String? = null
)


