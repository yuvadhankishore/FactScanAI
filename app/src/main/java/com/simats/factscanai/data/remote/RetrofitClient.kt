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

    private val discoveryLock = Any()

    fun setUserId(id: Int?) {
        currentUserId = id
    }

    private fun tryCandidateHosts(
        chain: okhttp3.Interceptor.Chain,
        request: okhttp3.Request,
        initialActiveHost: String?
    ): okhttp3.Response {
        val originalUrl = request.url
        val candidateHosts = buildList {
            initialActiveHost?.let { add(it) }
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

                // Fail fast (850ms) on dead LAN hosts during discovery so UI loads immediately
                val scopedChain = if (targetHost != initialActiveHost && !isHttps) {
                    chain.withConnectTimeout(850, TimeUnit.MILLISECONDS)
                } else {
                    chain
                }

                val response = scopedChain.proceed(candidateRequest)
                if (response.isSuccessful || response.code < 500 || targetHost == initialActiveHost) {
                    lastWorkingHost = targetHost
                    return response
                }
                response.close()
            } catch (e: java.io.IOException) {
                if (targetHost == initialActiveHost) {
                    lastWorkingHost = null
                }
                lastException = e
            }
        }

        if (lastException != null) {
            throw lastException
        } else {
            return chain.proceed(request)
        }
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
            val activeHost = lastWorkingHost ?: synchronized(discoveryLock) {
                lastWorkingHost
            }
            if (activeHost != null) {
                tryCandidateHosts(chain, request, activeHost)
            } else {
                // Serialize only initial host discovery so concurrent startup calls reuse one discovery pass
                synchronized(discoveryLock) {
                    tryCandidateHosts(chain, request, lastWorkingHost)
                }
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
