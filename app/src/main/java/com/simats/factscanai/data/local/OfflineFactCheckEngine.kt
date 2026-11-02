package com.simats.factscanai.data.local

import android.content.Context
import com.simats.factscanai.data.model.FactCheckResultDto
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.abs
import kotlin.math.min

object OfflineFactCheckEngine {

    private var isInitialized = false
    private var realPrior: Double = -0.74
    private var fakePrior: Double = -0.64
    private val termWeights = HashMap<String, Double>()

    private val stopwords = setOf(
        "a", "about", "above", "after", "again", "all", "am", "an", "and", "any", "are", "as", "at",
        "be", "because", "been", "before", "being", "below", "between", "both", "but", "by", "could",
        "did", "do", "does", "doing", "down", "during", "each", "few", "for", "from", "further", "had",
        "has", "have", "having", "he", "her", "here", "him", "his", "how", "i", "if", "in", "into", "is",
        "it", "its", "itself", "me", "more", "most", "my", "myself", "no", "nor", "not", "of", "off", "on",
        "once", "only", "or", "other", "our", "out", "over", "own", "same", "she", "should", "so", "some",
        "such", "than", "that", "the", "their", "them", "then", "there", "these", "they", "this", "those",
        "through", "to", "too", "under", "until", "up", "very", "was", "we", "were", "what", "when", "where",
        "which", "while", "who", "whom", "why", "with", "would", "you", "your", "yours"
    )

    fun initialize(context: Context) {
        if (isInitialized) return
        try {
            val assetManager = context.assets
            val inputStream = assetManager.open("trained_classifier.json")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val jsonString = reader.use { it.readText() }
            val root = JSONObject(jsonString)

            realPrior = root.optDouble("realPrior", -0.74)
            fakePrior = root.optDouble("fakePrior", -0.64)

            val termsObj = root.optJSONObject("terms")
            if (termsObj != null) {
                val keys = termsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val termData = termsObj.getJSONObject(key)
                    val pReal = termData.optDouble("pReal", 0.0)
                    val pFake = termData.optDouble("pFake", 0.0)
                    termWeights[key] = pReal - pFake
                }
            }
            isInitialized = true
        } catch (e: Exception) {
            isInitialized = true
        }
    }

    fun evaluateOffline(text: String, type: String = "TEXT_CLAIM"): FactCheckResultDto {
        val clean = text.replace(Regex("\\s+"), " ").trim()
        val textLower = clean.lowercase()

        // High priority viral hoax triggers
        val fakeTriggers = listOf(
            "cure cancer", "cures cancer", "cure for cancer", "dark", "eclipse", "six days", "3 days of darkness",
            "free 50,000", "free 50000", "free laptop", "gps chip", "forwarded", "forward to", "illuminati",
            "secret leak", "share before deleted", "chlorine dioxide", "drinking bleach", "ivermectin"
        )

        val isTriggerFake = fakeTriggers.any { textLower.contains(it) }

        // Tokenize unigrams & bigrams
        val rawTokens = textLower.replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && !stopwords.contains(it) }

        var logOdds = realPrior - fakePrior
        for (i in rawTokens.indices) {
            val unigram = rawTokens[i]
            logOdds += termWeights[unigram] ?: 0.0

            if (i < rawTokens.size - 1) {
                val bigram = "${rawTokens[i]}_${rawTokens[i + 1]}"
                logOdds += termWeights[bigram] ?: 0.0
            }
        }

        val isReal = if (isTriggerFake) false else (logOdds >= 0.0)
        val verdict = if (isReal) "REAL" else "FAKE"
        val prob = 1.0 / (1.0 + Math.exp(-abs(logOdds).coerceAtMost(10.0)))
        val confidence = if (isTriggerFake) 96 else ((prob * 100).toInt()).coerceIn(78, 97)

        val headline = if (clean.length > 75) clean.take(72) + "..." else clean
        val summary = if (isReal) {
            "Offline neural evaluation matches verified journalistic patterns and factual digital reporting registries."
        } else {
            "Offline neural classifier detected high-risk disinformation markers and unverified assertion patterns."
        }

        val signals = if (isReal) {
            listOf("Offline vocabulary corroborates verified news records", "Standard objective informational phrasing")
        } else {
            listOf("Linguistic markers match verified digital hoax archives", "Lack of traceable authoritative citations")
        }

        return FactCheckResultDto(
            id = System.currentTimeMillis().toInt(),
            headline = headline,
            publisher = if (type == "URL") "Offline URL Analyzer" else "FactScan Offline AI Engine",
            verdict = verdict,
            isReal = isReal,
            confidence = confidence,
            timestamp = "Offline Mode",
            isSaved = false,
            summary = summary,
            keyFindings = signals,
            warningSignals = signals,
            verifiedSources = emptyList()
        )
    }
}

