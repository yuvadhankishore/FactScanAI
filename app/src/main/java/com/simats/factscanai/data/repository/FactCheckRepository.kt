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

    private val _historyFlow = MutableStateFlow<List<FactCheckResult>>(emptyList())
    private val _savedFlow = MutableStateFlow<List<FactCheckResult>>(emptyList())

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
