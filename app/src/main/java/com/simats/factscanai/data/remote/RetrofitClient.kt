package com.simats.factscanai.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Active ngrok tunnel pointing directly to your local XAMPP Apache
    private const val BASE_URL = "https://luncheon-paternity-zigzagged.ngrok-free.dev/factscanai_backend/"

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
            val requestBuilder = chain.request().newBuilder()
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
            chain.proceed(requestBuilder.build())
        }
        .addInterceptor(loggingInterceptor)
        .connectTimeout(35, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(35, TimeUnit.SECONDS)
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
