package com.simats.factscanai.data.local

import com.simats.factscanai.data.model.AchievementBadge
import com.simats.factscanai.data.model.FactCheckerRank
import com.simats.factscanai.model.AnalysisItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RankAndBadgeCalculator {

    suspend fun calculateAsync(records: List<AnalysisItem>): FactCheckerRank = withContext(Dispatchers.Default) {
        calculate(records)
    }

    fun calculate(records: List<AnalysisItem>): FactCheckerRank {
        val total = records.size
        val hoaxes = records.count { !it.isReal }
        val viralSpots = records.count { it.viralSpreadCount >= 2 || it.isViralHoax }
        val savedCount = records.count { it.isSaved }

        val (title, nextTitle, prevThreshold, nextThreshold) = when {
            total >= 50 -> Quad("Misinformation Guardian", "Max Rank Achieved", 50, 50)
            total >= 20 -> Quad("Senior Fact-Checker", "Misinformation Guardian", 20, 50)
            total >= 5 -> Quad("Truth Seeker", "Senior Fact-Checker", 5, 20)
            else -> Quad("Fact Novice", "Truth Seeker", 0, 5)
        }

        val progress = if (nextThreshold == prevThreshold) {
            1f
        } else {
            ((total - prevThreshold).toFloat() / (nextThreshold - prevThreshold).toFloat()).coerceIn(0.05f, 1f)
        }

        val badges = listOf(
            AchievementBadge("first_check", "First Check", "Verified your first claim", "🔍", total >= 1),
            AchievementBadge("first_debunk", "First Debunk", "Caught your first fake news", "🛡️", hoaxes >= 1),
            AchievementBadge("viral_spotter", "Viral Spotter", "Flagged a trending rumor", "🔥", viralSpots >= 1),
            AchievementBadge("fact_hunter", "10x Hunter", "Checked 10+ stories", "⚡", total >= 10),
            AchievementBadge("archivist", "Archivist", "Saved 3+ verified reports", "📌", savedCount >= 3)
        )

        return FactCheckerRank(
            title = title,
            nextRankTitle = nextTitle,
            totalVerified = total,
            hoaxesCaught = hoaxes,
            viralSpots = viralSpots,
            progress = progress,
            badges = badges
        )
    }

    private data class Quad(val a: String, val b: String, val c: Int, val d: Int)
}

