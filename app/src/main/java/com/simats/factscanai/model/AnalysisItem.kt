package com.simats.factscanai.model

data class ForensicMetrics(
    val sensationalism: Int = 0,
    val urgency: Int = 0,
    val credibility: Int = 0,
    val evidenceDensity: Int = 0,
    val fearLevel: Int = 0,
    val biasLevel: Int = 0
)

data class CrossSourceArticle(
    val publisher: String,
    val domain: String = "",
    val title: String,
    val url: String = "",
    val snippet: String = "",
    val stance: String = "CORROBORATES", // CORROBORATES, REFUTES, NEUTRAL_COVERAGE
    val similarity: Float = 0.8f,
    val tier: String = "HIGH_FACTUALITY",
    val credibility: Float = 90f
)

data class MultiSourceConsensus(
    val consensusScore: Float = 0f,
    val corroboratingCount: Int = 0,
    val refutingCount: Int = 0,
    val neutralCount: Int = 0,
    val consensusVerdict: String = "HIGH_GLOBAL_CONSENSUS",
    val summary: String = ""
)

data class AtomicClaim(
    val claimText: String,
    val isSensational: Boolean = false,
    val complexity: String = "Atomic",
    val status: String = "VERIFIED"
)

data class PublisherRating(
    val domain: String = "",
    val tier: String = "WIRE_SERVICE",
    val factuality: String = "High",
    val credibilityScore: Float = 95f
)

data class EntityFactAudit(
    val isContradiction: Boolean = false,
    val entity: String? = null,
    val canonicalType: String? = null,
    val claimedAs: String? = null,
    val auditStatus: String = "CONSISTENT_WITH_FACTS",
    val explanation: String? = null
)

data class UrlForensics(
    val domain: String = "",
    val domainAge: String = "Unavailable",
    val domainAgeDays: Int? = null,
    val publisherStatus: String = "UNVERIFIED_DOMAIN",
    val httpsSecure: Boolean = false,
    val scrapeStatus: String = "",
    val clickbaitRisk: String = "LOW",
    val crossSourceMatch: String = ""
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
    val corroboratedSources: List<String> = emptyList(),
    val crossSourceArticles: List<CrossSourceArticle> = emptyList(),
    val multiSourceConsensus: MultiSourceConsensus? = null,
    val atomicClaims: List<AtomicClaim> = emptyList(),
    val publisherRating: PublisherRating? = null,
    val entityFactAudit: EntityFactAudit? = null,
    val formatType: String = "TEXT_CLAIM",
    val geminiReasoningEngine: String = "FactScan Neural Engine",
    val aiReasoningSteps: List<String> = emptyList(),
    val whyThisResult: String = "",
    val verdictJustification: String = "",
    val reasoningSteps: List<String> = emptyList(),
    val isLiveWire: Boolean = true,
    val freshness: String = "REAL_TIME_2026",
    val temporalAnchor: String = "",
    val viralSpreadCount: Int = 1,
    val isViralHoax: Boolean = false,
    val clusterWarning: String = "",
    val urlForensics: UrlForensics? = null
)
