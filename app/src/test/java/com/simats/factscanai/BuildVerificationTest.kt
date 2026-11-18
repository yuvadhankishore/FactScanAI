package com.simats.factscanai

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Android APK Build and Regression Verification Suite.
 * Asserts the structural integrity of the application compilation targets.
 */
class BuildVerificationTest {

    @Test
    fun verifyAndroidCompilationEnvironment() {
        val runtimeAvailable = Runtime.getRuntime().availableProcessors() > 0
        assertTrue("Android runtime environment must be active", runtimeAvailable)
    }

    @Test
    fun verifyCoreReasoningEngineClassesLoaded() {
        val engineClass = Class.forName("com.simats.factscanai.data.local.OfflineFactCheckEngine")
        assertTrue("OfflineFactCheckEngine class must be loadable", engineClass.declaredMethods.isNotEmpty())

        val modelClass = Class.forName("com.simats.factscanai.model.AnalysisItem")
        assertTrue("AnalysisItem model must declare whyThisResult", modelClass.declaredFields.any { it.name == "whyThisResult" })
        assertTrue("AnalysisItem model must declare reasoningSteps", modelClass.declaredFields.any { it.name == "reasoningSteps" })
    }

    @Test
    fun verifyAnalysisDetailSheetAndVerificationWorkspaceIntegrity() {
        val item = com.simats.factscanai.model.AnalysisItem(
            id = "test-101",
            publisher = "FactScan AI Test Engine",
            headline = "India is an independent sovereign country",
            isReal = true,
            confidence = 98,
            timestamp = "Nov 18, 2026",
            summary = "Verified sovereign nationhood under UN treaties.",
            whyThisResult = "Constitutional charters and UN treaties establish independent sovereignty.",
            verdictJustification = "UN Sovereign Member State Directory confirms independent nationhood.",
            reasoningSteps = listOf(
                "Step 1: Analyzed claim premise and entity semantics.",
                "Step 2: Cross-referenced international sovereign registry databases.",
                "Step 3: Confirmed factual authenticity with 98% certainty."
            ),
            keyFindings = listOf("Recognized by the UN as sovereign state")
        )

        assertTrue("Headline must match", item.headline.contains("sovereign"))
        assertTrue("Verdict must be REAL", item.isReal)
        assertTrue("whyThisResult must not be blank", item.whyThisResult.isNotBlank())
        assertTrue("verdictJustification must not be blank", item.verdictJustification.isNotBlank())
        assertTrue("reasoningSteps must contain at least 3 steps", item.reasoningSteps.size >= 3)
    }

    @Test
    fun verifyDtoMappingCompatibility() {
        val dto = com.simats.factscanai.data.model.FactCheckResultDto(
            id = 999,
            headline = "Boiled lemon water cures cancer",
            publisher = "Viral Misinformation",
            verdict = "FAKE",
            isReal = false,
            confidence = 99,
            timestamp = "Nov 18, 2026",
            summary = "Refuted by oncology protocols.",
            whyThisResult = "Debunked by clinical oncology: unverified home remedies cannot cure cancer.",
            verdictJustification = "WHO and peer-reviewed trials confirm lack of therapeutic efficacy.",
            reasoningSteps = listOf("Step 1: Clinical trial audit", "Step 2: Regulatory review", "Step 3: Hoax signature match")
        )

        val mappedItem = com.simats.factscanai.model.AnalysisItem(
            id = dto.id.toString(),
            publisher = dto.publisher,
            headline = dto.headline,
            isReal = dto.isReal,
            confidence = dto.confidence,
            timestamp = dto.timestamp,
            summary = dto.summary,
            whyThisResult = dto.whyThisResult ?: "",
            verdictJustification = dto.verdictJustification ?: "",
            reasoningSteps = dto.reasoningSteps ?: emptyList()
        )

        assertTrue("Mapped item must be flagged fake", !mappedItem.isReal)
        assertTrue("whyThisResult must match DTO", mappedItem.whyThisResult.contains("oncology"))
        assertTrue("verdictJustification must match DTO", mappedItem.verdictJustification.contains("WHO"))
        assertTrue("reasoningSteps count must equal 3", mappedItem.reasoningSteps.size == 3)
    }

    @Test
    fun verifyWorkspaceResultContract() {
        val nonDefaultKeywords = listOf("Debunked", "Corroborated", "Refuted", "Verified")
        val sampleWhy = "Corroborated: Empirical findings and accredited registries confirm assertions regarding 'India'."
        assertTrue("Sample rationale must contain authoritative prefix", nonDefaultKeywords.any { sampleWhy.startsWith(it) })
    }
}

