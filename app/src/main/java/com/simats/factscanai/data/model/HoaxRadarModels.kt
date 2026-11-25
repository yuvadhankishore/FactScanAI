package com.simats.factscanai.data.model

import com.google.gson.annotations.SerializedName

data class HoaxRadarAlertDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("summary") val summary: String = "",
    @SerializedName("category") val category: String = "General",
    @SerializedName("verdict") val verdict: String = "FAKE",
    @SerializedName("severity") val severity: String = "HIGH",
    @SerializedName("sourceName") val sourceName: String = "FactScan Radar",
    @SerializedName("spreadCount") val spreadCount: Int = 1,
    @SerializedName("timestamp") val timestamp: String = ""
)

data class HoaxRadarResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("category") val category: String = "All",
    @SerializedName("count") val count: Int = 0,
    @SerializedName("unreadCount") val unreadCount: Int = 0,
    @SerializedName("alerts") val alerts: List<HoaxRadarAlertDto> = emptyList(),
    @SerializedName("timestamp") val timestamp: String = ""
)

