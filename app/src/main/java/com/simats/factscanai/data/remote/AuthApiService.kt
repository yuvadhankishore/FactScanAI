package com.simats.factscanai.data.remote

import com.simats.factscanai.data.model.AuthResponse
import com.simats.factscanai.data.model.LoginRequest
import com.simats.factscanai.data.model.SignupRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("login.php")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("signup.php")
    suspend fun signup(@Body request: SignupRequest): Response<AuthResponse>
}

