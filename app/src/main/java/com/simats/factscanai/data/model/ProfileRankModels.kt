package com.simats.factscanai.data.model

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val isUnlocked: Boolean
)

data class FactCheckerRank(
    val title: String,
    val nextRankTitle: String,
    val totalVerified: Int,
    val hoaxesCaught: Int,
    val viralSpots: Int,
    val progress: Float,
    val badges: List<AchievementBadge>
)

data class CategoryExposureItem(
    val category: String,
    val count: Int,
    val ratio: Float
)

data class LocalExposureReport(
    val totalChecked: Int,
    val realCount: Int,
    val fakeCount: Int,
    val realPct: Int,
    val fakePct: Int,
    val categoryBreakdown: List<CategoryExposureItem>,
    val literacyTip: String
)

