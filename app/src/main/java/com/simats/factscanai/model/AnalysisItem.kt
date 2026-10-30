package com.simats.factscanai.model

data class AnalysisItem(
    val id: String,
    val publisher: String,
    val headline: String,
    val isReal: Boolean,
    val confidence: Int,
    val timestamp: String,
    val isSaved: Boolean = false,
    val summary: String = "",
    val verdict: String = if (isReal) "REAL" else "FAKE",
    val keyFindings: List<String> = emptyList(),
    val warningSignals: List<String> = emptyList()
)
