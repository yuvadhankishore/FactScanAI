package com.simats.factscanai.data.model

import com.google.gson.annotations.SerializedName

data class RadarPreferencesResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("topics") val topics: List<String> = listOf("Health", "Finance", "Politics", "Tech")
)

data class SaveRadarPreferencesRequest(
    @SerializedName("topics") val topics: List<String>
)

data class EngineHealthResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("status") val status: String = "ONLINE",
    @SerializedName("liveWireStatus") val liveWireStatus: String = "LIVE_2026_ACTIVE",
    @SerializedName("dbConnected") val dbConnected: Boolean = true,
    @SerializedName("apiKeysConfigured") val apiKeysConfigured: Int = 1,
    @SerializedName("cacheFileCount") val cacheFileCount: Int = 0,
    @SerializedName("cacheSizeKb") val cacheSizeKb: Double = 0.0,
    @SerializedName("latencyMs") val latencyMs: Double = 0.0
)

data class ClearCacheResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("clearedFiles") val clearedFiles: Int = 0,
    @SerializedName("freedKb") val freedKb: Double = 0.0,
    @SerializedName("message") val message: String = ""
)

