package com.simats.factscanai.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Primary URL: local loopback with ultra-fast intelligent host memory cache
    private const val BASE_URL = "http://127.0.0.1/factscanai_backend/"

    @Volatile
    private var currentUserId: Int? = null

    @Volatile
    private var lastWorkingHost: String? = null

    fun setUserId(id: Int?) {
        currentUserId = id
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.NONE
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectionPool(okhttp3.ConnectionPool(8, 5, TimeUnit.MINUTES))
        .retryOnConnectionFailure(true)
        .addInterceptor { chain ->
            val originalRequest = chain.request()
            val requestBuilder = originalRequest.newBuilder()
                .addHeader("ngrok-skip-browser-warning", "true")
            currentUserId?.let { id ->
                if (id > 0) {
                    requestBuilder.addHeader("X-User-Id", id.toString())
                }
            }

            val request = requestBuilder.build()
            val originalUrl = request.url

            // Prioritize last working host first to eliminate multi-second failover delays
            val activeHost = lastWorkingHost
            val candidateHosts = buildList {
                activeHost?.let { add(it) }
                add(originalUrl.host)
                add("127.0.0.1")
                add("172.23.51.69")
                add("10.0.2.2")
                add("luncheon-paternity-zigzagged.ngrok-free.dev")
            }.distinct()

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

                    // Fail fast (2.5s) on LAN/loopback host discovery so dead hosts never stall UI
                    val scopedChain = if (targetHost != activeHost && !isHttps) {
                        chain.withConnectTimeout(2500, TimeUnit.MILLISECONDS)
                    } else {
                        chain
                    }

                    val response = scopedChain.proceed(candidateRequest)
                    if (response.isSuccessful || response.code < 500 || targetHost == activeHost) {
                        lastWorkingHost = targetHost // Cache active working host for instant future requests
                        return@addInterceptor response
                    }
                    response.close()
                } catch (e: java.io.IOException) {
                    if (targetHost == activeHost) {
                        lastWorkingHost = null
                    }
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
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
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
