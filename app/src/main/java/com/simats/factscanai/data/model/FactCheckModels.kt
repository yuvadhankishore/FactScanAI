package com.simats.factscanai.data.model

import com.simats.factscanai.model.AnalysisItem

enum class FactCheckInputType {
    URL,
    TEXT_CLAIM,
    DOCUMENT_UPLOAD
}

data class FactCheckRequest(
    val input: String,
    val type: FactCheckInputType,
    val apiKey: String? = null
)

data class FactCheckResult(
    val id: String,
    val headline: String,
    val publisher: String,
    val isReal: Boolean,
    val confidence: Int,
    val timestamp: String,
    val summary: String,
    val warningSignals: List<String> = emptyList(),
    val verifiedSources: List<VerifiedSource> = emptyList(),
    val rawResponse: String? = null,
    val whyThisResult: String = "",
    val verdictJustification: String = "",
    val reasoningSteps: List<String> = emptyList()
) {
    fun toAnalysisItem(): AnalysisItem {
        return AnalysisItem(
            id = id,
            publisher = publisher,
            headline = headline,
            isReal = isReal,
            confidence = confidence,
            timestamp = timestamp,
            summary = summary,
            whyThisResult = whyThisResult,
            verdictJustification = verdictJustification,
            reasoningSteps = reasoningSteps
        )
    }
}

data class VerifiedSource(
    val title: String,
    val url: String,
    val description: String
)
