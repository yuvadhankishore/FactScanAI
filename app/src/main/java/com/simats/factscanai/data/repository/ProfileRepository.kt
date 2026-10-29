package com.simats.factscanai.data.repository

import com.google.gson.Gson
import com.simats.factscanai.data.model.AuthErrorResponse
import com.simats.factscanai.data.model.ProfileResponse
import com.simats.factscanai.data.model.SettingsResponse
import com.simats.factscanai.data.model.UpdateProfileRequest
import com.simats.factscanai.data.model.UpdateSettingsRequest
import com.simats.factscanai.data.remote.AuthApiService
import com.simats.factscanai.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

interface ProfileRepository {
    suspend fun getProfile(): Result<ProfileResponse>
    suspend fun updateProfile(request: UpdateProfileRequest): Result<ProfileResponse>
    suspend fun getSettings(): Result<SettingsResponse>
    suspend fun updateSettings(request: UpdateSettingsRequest): Result<SettingsResponse>
}

class ProfileRepositoryImpl(
    private val api: AuthApiService = RetrofitClient.authService,
    private val gson: Gson = Gson()
) : ProfileRepository {

    override suspend fun getProfile(): Result<ProfileResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.getProfile() }
    }

    override suspend fun updateProfile(request: UpdateProfileRequest): Result<ProfileResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.updateProfile(request) }
    }

    override suspend fun getSettings(): Result<SettingsResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.getSettings() }
    }

    override suspend fun updateSettings(request: UpdateSettingsRequest): Result<SettingsResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.updateSettings(request) }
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
                    gson.fromJson(errorBody, AuthErrorResponse::class.java)?.message
                } catch (e: Exception) {
                    null
                }
                Result.failure(Exception(parsedError ?: "Request failed with HTTP status ${response.code()}"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Unable to connect to local server. Please ensure XAMPP Apache is running."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "An unexpected error occurred."))
        }
    }
}

