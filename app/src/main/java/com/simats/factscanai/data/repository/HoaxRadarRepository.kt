package com.simats.factscanai.data.repository

import com.simats.factscanai.data.model.HoaxRadarAlertDto
import com.simats.factscanai.data.remote.ContentApiService
import com.simats.factscanai.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HoaxRadarRepository(
    private val api: ContentApiService = RetrofitClient.contentService
) {
    private val memoryCache = mutableMapOf<String, List<HoaxRadarAlertDto>>()

    suspend fun fetchRadarAlerts(category: String = "All", forceRefresh: Boolean = false): Result<List<HoaxRadarAlertDto>> {
        if (!forceRefresh && memoryCache.containsKey(category)) {
            return Result.success(memoryCache[category].orEmpty())
        }

        return withContext(Dispatchers.IO) {
            try {
                val response = api.getHoaxRadar(category = category, limit = 20)
                if (response.isSuccessful && response.body()?.success == true) {
                    val list = response.body()?.alerts.orEmpty()
                    memoryCache[category] = list
                    Result.success(list)
                } else {
                    Result.success(memoryCache[category].orEmpty())
                }
            } catch (e: Exception) {
                if (memoryCache.containsKey(category)) {
                    Result.success(memoryCache[category].orEmpty())
                } else {
                    Result.failure(e)
                }
            }
        }
    }
}

