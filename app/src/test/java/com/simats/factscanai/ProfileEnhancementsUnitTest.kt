package com.simats.factscanai

import com.simats.factscanai.data.local.LocalExposureCalculator
import com.simats.factscanai.data.local.RankAndBadgeCalculator
import com.simats.factscanai.model.AnalysisItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileEnhancementsUnitTest {

    private fun sampleItem(id: String, headline: String, isReal: Boolean, viral: Int = 1, saved: Boolean = false) =
        AnalysisItem(
            id = id,
            publisher = "Test Wire",
            headline = headline,
            isReal = isReal,
            confidence = 92,
            timestamp = "Just now",
            isSaved = saved,
            viralSpreadCount = viral
        )

    @Test
    fun `rank calculator assigns correct tier and unlocks badges`() {
        val items = listOf(
            sampleItem("1", "Vaccine study published", true, saved = true),
            sampleItem("2", "Lemon water cures cancer", false, viral = 3, saved = true),
            sampleItem("3", "RBI UPI scam alert", false, saved = true),
            sampleItem("4", "NASA Europa update", true),
            sampleItem("5", "Election policy bill", true)
        )
        val rank = RankAndBadgeCalculator.calculate(items)
        assertEquals("Truth Seeker", rank.title)
        assertEquals(5, rank.totalVerified)
        assertEquals(2, rank.hoaxesCaught)
        assertEquals(1, rank.viralSpots)
        assertTrue(rank.badges.first { it.id == "first_debunk" }.isUnlocked)
        assertTrue(rank.badges.first { it.id == "viral_spotter" }.isUnlocked)
        assertTrue(rank.badges.first { it.id == "archivist" }.isUnlocked)
    }

    @Test
    fun `exposure calculator computes real vs fake ratios and categories`() {
        val items = listOf(
            sampleItem("1", "Cancer cure hoax", false),
            sampleItem("2", "Bank UPI fraud warning", false),
            sampleItem("3", "Official health bulletin", true)
        )
        val report = LocalExposureCalculator.compute(items)
        assertEquals(3, report.totalChecked)
        assertEquals(1, report.realCount)
        assertEquals(2, report.fakeCount)
        assertTrue(report.categoryBreakdown.any { it.category == "Health" && it.count >= 1 })
    }

    @Test
    fun `rank calculator handles empty, 20, and 50 tier boundaries`() {
        assertEquals("Fact Novice", RankAndBadgeCalculator.calculate(emptyList()).title)

        val twenty = (1..20).map { sampleItem(it.toString(), "Claim $it", true) }
        assertEquals("Senior Fact-Checker", RankAndBadgeCalculator.calculate(twenty).title)

        val fifty = (1..50).map { sampleItem(it.toString(), "Claim $it", false) }
        val maxRank = RankAndBadgeCalculator.calculate(fifty)
        assertEquals("Misinformation Guardian", maxRank.title)
        assertEquals(1f, maxRank.progress)
    }

    @Test
    fun `exposure calculator handles empty list gracefully`() {
        val report = LocalExposureCalculator.compute(emptyList())
        assertEquals(0, report.totalChecked)
        assertEquals(0, report.realPct)
    }

    @Test
    fun `viral spots counter tracks multi-spread claims`() {
        val items = listOf(
            sampleItem("1", "Viral claim A", false, viral = 5),
            sampleItem("2", "Viral claim B", true, viral = 2)
        )
        val rank = RankAndBadgeCalculator.calculate(items)
        assertEquals(2, rank.viralSpots)
    }
}
