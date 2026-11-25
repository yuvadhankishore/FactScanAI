package com.simats.factscanai.data.remote

import com.simats.factscanai.data.model.DeleteResponse
import com.simats.factscanai.data.model.FactCheckApiRequest
import com.simats.factscanai.data.model.FactCheckResponse
import com.simats.factscanai.data.model.FeedbackRequest
import com.simats.factscanai.data.model.FeedbackResponse
import com.simats.factscanai.data.model.HistoryResponse
import com.simats.factscanai.data.model.SaveArticleRequest
import com.simats.factscanai.data.model.SaveArticleResponse
import com.simats.factscanai.data.model.SavedArticlesResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ContentApiService {

    @POST("api/analyze.php")
    suspend fun analyzeClaim(
        @Body request: FactCheckApiRequest
    ): Response<FactCheckResponse>

    @GET("api/history.php")
    suspend fun getHistory(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30,
        @Query("search") search: String? = null,
        @Query("verdict") verdict: String? = null
    ): Response<HistoryResponse>

    @DELETE("api/history.php")
    suspend fun deleteHistoryItem(
        @Query("id") id: Int
    ): Response<DeleteResponse>

    @DELETE("api/history.php")
    suspend fun clearAllHistory(
        @Query("action") action: String = "clear_all"
    ): Response<DeleteResponse>

    @GET("api/saved.php")
    suspend fun getSavedArticles(): Response<SavedArticlesResponse>

    @POST("api/saved.php")
    suspend fun saveArticle(
        @Body request: SaveArticleRequest
    ): Response<SaveArticleResponse>

    @DELETE("api/saved.php")
    suspend fun removeSavedArticle(
        @Query("id") verificationId: Int
    ): Response<SaveArticleResponse>

    @POST("api/feedback.php")
    suspend fun submitFeedback(
        @Body request: FeedbackRequest
    ): Response<FeedbackResponse>

    @GET("api/trending.php")
    suspend fun getTrendingClaims(): Response<com.simats.factscanai.data.model.TrendingClaimsResponse>

    @GET("api/personal_analysis.php")
    suspend fun getPersonalAnalysis(
        @Query("period") period: String = "week"
    ): Response<com.simats.factscanai.data.model.PersonalAnalysisResponse>

    @POST("api/chat.php")
    suspend fun sendChatMessage(
        @Body request: com.simats.factscanai.data.model.ChatApiRequest
    ): Response<com.simats.factscanai.data.model.ChatApiResponse>

    @POST("api/save_fcm_token.php")
    suspend fun registerDeviceToken(
        @Body request: Map<String, String>
    ): Response<Map<String, Any>>

    @GET("api/hoax_radar.php")
    suspend fun getHoaxRadar(
        @Query("category") category: String = "All",
        @Query("limit") limit: Int = 20
    ): Response<com.simats.factscanai.data.model.HoaxRadarResponse>

    @POST("api/notifications.php")
    suspend fun markNotificationRead(
        @Body request: Map<String, Int>
    ): Response<Map<String, Any>>
}
