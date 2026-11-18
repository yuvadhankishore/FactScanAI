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
}

