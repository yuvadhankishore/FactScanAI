package com.simats.factscanai.data.remote

import com.simats.factscanai.data.model.AuthResponse
import com.simats.factscanai.data.model.LoginRequest
import com.simats.factscanai.data.model.ProfileResponse
import com.simats.factscanai.data.model.SettingsResponse
import com.simats.factscanai.data.model.SignupRequest
import com.simats.factscanai.data.model.UpdateProfileRequest
import com.simats.factscanai.data.model.UpdateSettingsRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/login.php")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/signup.php")
    suspend fun signup(@Body request: SignupRequest): Response<AuthResponse>

    @GET("auth/profile.php")
    suspend fun getProfile(): Response<ProfileResponse>

    @POST("auth/profile.php")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ProfileResponse>

    @GET("auth/settings.php")
    suspend fun getSettings(): Response<SettingsResponse>

    @POST("auth/settings.php")
    suspend fun updateSettings(@Body request: UpdateSettingsRequest): Response<SettingsResponse>
}
