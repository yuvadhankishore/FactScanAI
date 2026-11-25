package com.simats.factscanai.data.local

import com.simats.factscanai.data.model.CategoryExposureItem
import com.simats.factscanai.data.model.LocalExposureReport
import com.simats.factscanai.model.AnalysisItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LocalExposureCalculator {

    suspend fun computeAsync(records: List<AnalysisItem>): LocalExposureReport = withContext(Dispatchers.Default) {
        compute(records)
    }

    fun compute(records: List<AnalysisItem>): LocalExposureReport {
        val total = records.size
        val realCount = records.count { it.isReal }
        val fakeCount = total - realCount
        val realPct = if (total > 0) (realCount * 100) / total else 0
        val fakePct = if (total > 0) 100 - realPct else 0

        val counts = mutableMapOf("Health" to 0, "Finance" to 0, "Politics" to 0, "Tech" to 0)
        for (r in records) {
            val text = "${r.headline} ${r.summary}".lowercase()
            when {
                text.contains("cancer") || text.contains("cure") || text.contains("vaccine") || text.contains("health") || text.contains("virus") ->
                    counts["Health"] = (counts["Health"] ?: 0) + 1
                text.contains("bank") || text.contains("crypto") || text.contains("scam") || text.contains("money") || text.contains("upi") ->
                    counts["Finance"] = (counts["Finance"] ?: 0) + 1
                text.contains("election") || text.contains("government") || text.contains("minister") || text.contains("vote") ->
                    counts["Politics"] = (counts["Politics"] ?: 0) + 1
                else ->
                    counts["Tech"] = (counts["Tech"] ?: 0) + 1
            }
        }

        val maxCat = counts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val breakdown = counts.entries.map { (cat, cnt) ->
            CategoryExposureItem(
                category = cat,
                count = cnt,
                ratio = (cnt.toFloat() / maxCat.toFloat()).coerceIn(0f, 1f)
            )
        }.sortedByDescending { it.count }

        val topCat = breakdown.firstOrNull()?.category ?: "General"
        val tip = when {
            total == 0 -> "Tip: Verify your first headline or WhatsApp forward to unlock your personal Media Diet report."
            fakePct >= 50 -> "High Alert: $fakePct% of your checks were unverified or false. Double-check $topCat claims before sharing."
            else -> "Great vigilance! You keep a $realPct% authentic verification rate across $topCat & breaking news."
        }

        return LocalExposureReport(
            totalChecked = total,
            realCount = realCount,
            fakeCount = fakeCount,
            realPct = realPct,
            fakePct = fakePct,
            categoryBreakdown = breakdown,
            literacyTip = tip
        )
    }
}

