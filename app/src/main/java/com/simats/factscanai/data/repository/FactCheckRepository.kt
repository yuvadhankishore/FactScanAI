package com.simats.factscanai.data.repository

import com.simats.factscanai.data.model.FactCheckInputType
import com.simats.factscanai.data.model.FactCheckRequest
import com.simats.factscanai.data.model.FactCheckResult
import com.simats.factscanai.data.remote.GeminiFactCheckService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface FactCheckRepository {
    fun getHistory(): Flow<List<FactCheckResult>>
    fun getSavedArticles(): Flow<List<FactCheckResult>>
    suspend fun verifyNews(input: String, type: FactCheckInputType): FactCheckResult
    suspend fun toggleSaveArticle(result: FactCheckResult)
}

class FactCheckRepositoryImpl(
    private val service: GeminiFactCheckService = GeminiFactCheckService()
) : FactCheckRepository {

    private val defaultHistory = listOf(
        FactCheckResult(
            id = "1",
            headline = "NASA confirms 2024 was the warmest year on record",
            publisher = "NASA · science.nasa.gov",
            isReal = true,
            confidence = 94,
            timestamp = "Today - 9:32 AM",
            summary = "Data confirmed by global climate tracking stations. Multiple independent satellite records verify temperature anomalies.",
            warningSignals = listOf("Identifiable source", "Independently corroborated"),
            verifiedSources = emptyList()
        ),
        FactCheckResult(
            id = "2",
            headline = "NASA confirms Earth will go dark for six days in December",
            publisher = "Forwarded article - unverified publisher",
            isReal = false,
            confidence = 91,
            timestamp = "Today - 9:18 AM",
            summary = "Hoax story re-circulated online. NASA has issued no such solar blackouts statement.",
            warningSignals = listOf("No traceable release", "Sensational language"),
            verifiedSources = emptyList()
        )
    )

    private val _historyFlow = MutableStateFlow(defaultHistory)
    private val _savedFlow = MutableStateFlow(defaultHistory.filter { it.isReal })

    override fun getHistory(): Flow<List<FactCheckResult>> = _historyFlow.asStateFlow()

    override fun getSavedArticles(): Flow<List<FactCheckResult>> = _savedFlow.asStateFlow()

    override suspend fun verifyNews(input: String, type: FactCheckInputType): FactCheckResult {
        val request = FactCheckRequest(input = input, type = type)
        val result = service.analyzeClaim(request)

        val updatedHistory = listOf(result) + _historyFlow.value
        _historyFlow.value = updatedHistory

        return result
    }

    override suspend fun toggleSaveArticle(result: FactCheckResult) {
        val currentSaved = _savedFlow.value.toMutableList()
        val exists = currentSaved.any { it.id == result.id }
        if (exists) {
            currentSaved.removeAll { it.id == result.id }
        } else {
            currentSaved.add(0, result)
        }
        _savedFlow.value = currentSaved
    }
}
