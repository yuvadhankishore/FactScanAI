package com.simats.factscanai.data.repository

import com.simats.factscanai.data.model.ClearCacheResponse
import com.simats.factscanai.data.model.DomainRuleRequest
import com.simats.factscanai.data.model.DomainWatchlistResponse
import com.simats.factscanai.data.model.EngineHealthResponse
import com.simats.factscanai.data.model.SaveRadarPreferencesRequest
import com.simats.factscanai.data.remote.ContentApiService
import com.simats.factscanai.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProfileEnhancementsRepository(
    private val api: ContentApiService = RetrofitClient.contentService
) {
    suspend fun fetchEngineHealth(): Result<EngineHealthResponse> = withContext(Dispatchers.IO) {
        try {
            val res = api.getEngineHealth()
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(Exception("Health check HTTP ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearBackendCache(): Result<ClearCacheResponse> = withContext(Dispatchers.IO) {
        try {
            val res = api.clearBackendCache()
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(Exception("Clear cache HTTP ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchWatchlist(): Result<DomainWatchlistResponse> = withContext(Dispatchers.IO) {
        try {
            val res = api.getDomainWatchlist()
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(Exception("Watchlist HTTP ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun mutateWatchlist(domain: String, ruleType: String, action: String): Result<DomainWatchlistResponse?> = withContext(Dispatchers.IO) {
        try {
            val res = api.mutateDomainWatchlist(DomainRuleRequest(domain, ruleType, action))
            if (res.isSuccessful && res.body()?.success == true) {
                Result.success(res.body()?.watchlist)
            } else {
                Result.failure(Exception(res.body()?.error ?: "Mutation failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncRadarTopics(topics: List<String>): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val res = api.saveRadarPreferences(SaveRadarPreferencesRequest(topics))
            if (res.isSuccessful && res.body()?.success == true) {
                Result.success(res.body()?.topics.orEmpty())
            } else {
                Result.failure(Exception("Topics sync HTTP ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

