package com.simats.factscanai

import com.simats.factscanai.data.local.OfflineFactCheckEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineFactCheckEngineTest {

    @Test
    fun testIndiaIsAStateClaimIsFake() {
        val result = OfflineFactCheckEngine.evaluateOffline("India is a state")
        assertFalse("India is a state should be classified as FAKE", result.isReal)
        assertTrue("Confidence should be high (>= 90)", result.confidence >= 90)
        assertNotNull(result.whyThisResult)
        assertTrue(
            "Justification should mention sovereign nation status",
            result.whyThisResult!!.contains("India", ignoreCase = true) &&
                    (result.whyThisResult!!.contains("sovereign", ignoreCase = true) ||
                            result.whyThisResult!!.contains("country", ignoreCase = true))
        )
        assertTrue("Reasoning steps should not be empty", !result.reasoningSteps.isNullOrEmpty())
    }

    @Test
    fun testIndiaIsSovereignCountryIsReal() {
        val result = OfflineFactCheckEngine.evaluateOffline("India is an independent sovereign country")
        assertTrue("Affirmation of sovereign nation should be classified as REAL", result.isReal)
        assertTrue("Confidence should be high (>= 90)", result.confidence >= 90)
        assertNotNull(result.whyThisResult)
        assertTrue(
            "Justification should confirm sovereign recognition",
            result.whyThisResult!!.contains("India", ignoreCase = true)
        )
    }

    @Test
    fun testEarthRotatesEastwardIsReal() {
        val result = OfflineFactCheckEngine.evaluateOffline("Earth rotates eastward on its axis every 24 hours")
        assertTrue("Planetary rotation fact should be classified as REAL", result.isReal)
        assertTrue("Confidence should be high (>= 90)", result.confidence >= 90)
        assertNotNull(result.whyThisResult)
        assertTrue(
            "Justification should reference planetary physics",
            result.whyThisResult!!.contains("planetary", ignoreCase = true) ||
                    result.whyThisResult!!.contains("rotat", ignoreCase = true)
        )
    }

    @Test
    fun testLemonCuresCancerIsFake() {
        val result = OfflineFactCheckEngine.evaluateOffline("Drinking hot lemon water kills cancer cells 10000 times better than chemo")
        assertFalse("Cancer miracle claim should be classified as FAKE", result.isReal)
        assertTrue("Confidence should be high (>= 90)", result.confidence >= 90)
        assertNotNull(result.whyThisResult)
        assertTrue(
            "Should cite medical or oncology evidence",
            result.whyThisResult!!.contains("medical", ignoreCase = true) ||
                    result.whyThisResult!!.contains("cancer", ignoreCase = true)
        )
    }

    @Test
    fun testSixDaysOfDarknessIsFake() {
        val result = OfflineFactCheckEngine.evaluateOffline("NASA confirms Earth will experience six days of total darkness in December")
        assertFalse("Six days of darkness hoax should be classified as FAKE", result.isReal)
        assertTrue("Confidence should be high (>= 90)", result.confidence >= 90)
        assertNotNull(result.whyThisResult)
        assertTrue(
            "Should mention astronomical hoax",
            result.whyThisResult!!.contains("astronomy", ignoreCase = true) ||
                    result.whyThisResult!!.contains("darkness", ignoreCase = true) ||
                    result.whyThisResult!!.contains("hoax", ignoreCase = true)
        )
    }

    @Test
    fun testCapitalMismatchIsFake() {
        val result = OfflineFactCheckEngine.evaluateOffline("Paris is the capital of Germany")
        assertFalse("Capital mismatch claim should be classified as FAKE", result.isReal)
        assertTrue("Confidence should be high (>= 90)", result.confidence >= 90)
        assertNotNull(result.whyThisResult)
    }

    @Test
    fun testNanoGpsChipIsFake() {
        val result = OfflineFactCheckEngine.evaluateOffline("New 2000 rupee note has an embedded nano GPS chip for satellite tracking")
        assertFalse("GPS chip currency claim should be classified as FAKE", result.isReal)
        assertTrue("Confidence should be high (>= 90)", result.confidence >= 90)
        assertNotNull(result.whyThisResult)
    }

    @Test
    fun testReasoningStepsAndWhyThisResultAlwaysPopulated() {
        val testClaims = listOf(
            "The sun rises in the east",
            "5G towers cause coronavirus transmission",
            "UNESCO declared Jana Gana Mana as best national anthem",
            "United States is a sovereign country"
        )
        for (claim in testClaims) {
            val result = OfflineFactCheckEngine.evaluateOffline(claim)
            assertNotNull("whyThisResult must not be null for claim: $claim", result.whyThisResult)
            assertTrue("whyThisResult must not be empty for claim: $claim", result.whyThisResult!!.isNotBlank())
            assertTrue("reasoningSteps must not be empty for claim: $claim", !result.reasoningSteps.isNullOrEmpty())
        }
    }
}

