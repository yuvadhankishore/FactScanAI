package com.simats.factscanai.data.repository

import com.google.gson.Gson
import com.simats.factscanai.data.model.DeleteResponse
import com.simats.factscanai.data.model.FactCheckApiRequest
import com.simats.factscanai.data.model.FactCheckResponse
import com.simats.factscanai.data.model.HistoryResponse
import com.simats.factscanai.data.model.SaveArticleRequest
import com.simats.factscanai.data.model.SaveArticleResponse
import com.simats.factscanai.data.model.SavedArticlesResponse
import com.simats.factscanai.data.remote.ContentApiService
import com.simats.factscanai.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

interface ContentRepository {
    suspend fun analyzeClaim(input: String, type: String): Result<FactCheckResponse>
    suspend fun getHistory(page: Int = 1, limit: Int = 30, search: String? = null, verdict: String? = null): Result<HistoryResponse>
    suspend fun deleteHistoryItem(id: Int): Result<DeleteResponse>
    suspend fun clearAllHistory(): Result<DeleteResponse>
    suspend fun getSavedArticles(): Result<SavedArticlesResponse>
    suspend fun saveArticle(verificationId: Int): Result<SaveArticleResponse>
    suspend fun removeSavedArticle(verificationId: Int): Result<SaveArticleResponse>
}

class ContentRepositoryImpl(
    private val api: ContentApiService = RetrofitClient.contentService,
    private val gson: Gson = Gson()
) : ContentRepository {

    override suspend fun analyzeClaim(input: String, type: String): Result<FactCheckResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.analyzeClaim(FactCheckApiRequest(input = input, type = type)) }
    }

    override suspend fun getHistory(
        page: Int,
        limit: Int,
        search: String?,
        verdict: String?
    ): Result<HistoryResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.getHistory(page = page, limit = limit, search = search, verdict = verdict) }
    }

    override suspend fun deleteHistoryItem(id: Int): Result<DeleteResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.deleteHistoryItem(id) }
    }

    override suspend fun clearAllHistory(): Result<DeleteResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.clearAllHistory() }
    }

    override suspend fun getSavedArticles(): Result<SavedArticlesResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.getSavedArticles() }
    }

    override suspend fun saveArticle(verificationId: Int): Result<SaveArticleResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.saveArticle(SaveArticleRequest(verificationId)) }
    }

    override suspend fun removeSavedArticle(verificationId: Int): Result<SaveArticleResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.removeSavedArticle(verificationId) }
    }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Result<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                val errorBody = response.errorBody()?.string()
                val parsedError = try {
                    if (!errorBody.isNullOrBlank()) {
                        val json = JSONObject(errorBody)
                        if (json.has("message")) json.getString("message") else null
                    } else null
                } catch (e: Exception) {
                    null
                }
                Result.failure(Exception(parsedError ?: "Request failed with HTTP status ${response.code()}"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Unable to connect to server. Check your network or server status."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred."))
        }
    }
}
