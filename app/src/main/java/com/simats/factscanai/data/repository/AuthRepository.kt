package com.simats.factscanai.data.repository

import com.google.gson.Gson
import com.simats.factscanai.data.model.AuthErrorResponse
import com.simats.factscanai.data.model.AuthResponse
import com.simats.factscanai.data.model.LoginRequest
import com.simats.factscanai.data.model.SignupRequest
import com.simats.factscanai.data.remote.AuthApiService
import com.simats.factscanai.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

interface AuthRepository {
    suspend fun login(request: LoginRequest): Result<AuthResponse>
    suspend fun signup(request: SignupRequest): Result<AuthResponse>
}

class AuthRepositoryImpl(
    private val api: AuthApiService = RetrofitClient.authService,
    private val gson: Gson = Gson()
) : AuthRepository {

    override suspend fun login(request: LoginRequest): Result<AuthResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.login(request) }
    }

    override suspend fun signup(request: SignupRequest): Result<AuthResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.signup(request) }
    }

    private suspend fun safeApiCall(call: suspend () -> Response<AuthResponse>): Result<AuthResponse> {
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
