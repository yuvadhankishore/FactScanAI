package com.simats.factscanai.model

data class ForensicMetrics(
    val sensationalism: Int = 0,
    val urgency: Int = 0,
    val credibility: Int = 0,
    val evidenceDensity: Int = 0,
    val fearLevel: Int = 0,
    val biasLevel: Int = 0
)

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
    val warningSignals: List<String> = emptyList(),
    val forensicMetrics: ForensicMetrics = ForensicMetrics(),
    val corroboratedSources: List<String> = emptyList()
)
