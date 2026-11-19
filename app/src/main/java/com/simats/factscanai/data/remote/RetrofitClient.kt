package com.simats.factscanai.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Primary URL: local loopback (works seamlessly via USB adb reverse and emulator)
    // with automatic resilient failover to LAN Wi-Fi (172.23.49.178) and ngrok tunnel
    private const val BASE_URL = "http://127.0.0.1/factscanai_backend/"

    @Volatile
    private var currentUserId: Int? = null

    @Volatile
    private var customGeminiApiKey: String? = null

    @Volatile
    private var customOpenAiApiKey: String? = null

    fun setUserId(id: Int?) {
        currentUserId = id
    }

    fun setCustomGeminiApiKey(key: String?) {
        customGeminiApiKey = key?.trim()?.ifBlank { null }
    }

    fun getCustomGeminiApiKey(): String? = customGeminiApiKey

    fun setCustomOpenAiApiKey(key: String?) {
        customOpenAiApiKey = key?.trim()?.ifBlank { null }
    }

    fun getCustomOpenAiApiKey(): String? = customOpenAiApiKey

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val originalRequest = chain.request()
            val requestBuilder = originalRequest.newBuilder()
                .addHeader("ngrok-skip-browser-warning", "true")
            currentUserId?.let { id ->
                if (id > 0) {
                    requestBuilder.addHeader("X-User-Id", id.toString())
                }
            }
            customGeminiApiKey?.let { key ->
                if (key.isNotBlank()) {
                    requestBuilder.addHeader("X-Gemini-Api-Key", key)
                }
            }
            customOpenAiApiKey?.let { key ->
                if (key.isNotBlank()) {
                    requestBuilder.addHeader("X-OpenAI-Api-Key", key)
                }
            }

            val request = requestBuilder.build()
            val originalUrl = request.url

            val candidateHosts = listOf(
                originalUrl.host,
                "127.0.0.1",
                "10.0.2.2",
                "172.23.49.178",
                "luncheon-paternity-zigzagged.ngrok-free.dev"
            ).distinct()

            var lastException: java.io.IOException? = null

            for (targetHost in candidateHosts) {
                try {
                    val isHttps = targetHost.contains("ngrok")
                    val newUrl = originalUrl.newBuilder()
                        .scheme(if (isHttps) "https" else "http")
                        .host(targetHost)
                        .port(if (isHttps) 443 else 80)
                        .build()
                    val candidateRequest = request.newBuilder().url(newUrl).build()
                    val response = chain.proceed(candidateRequest)
                    if (response.isSuccessful || response.code < 500) {
                        return@addInterceptor response
                    }
                    response.close()
                } catch (e: java.io.IOException) {
                    lastException = e
                }
            }

            if (lastException != null) {
                throw lastException
            } else {
                chain.proceed(request)
            }
        }
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }

    val contentService: ContentApiService by lazy {
        retrofit.create(ContentApiService::class.java)
    }
}
