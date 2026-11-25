package com.simats.factscanai.data.model

import com.google.gson.annotations.SerializedName

data class DomainWatchlistResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("trusted") val trusted: List<String> = emptyList(),
    @SerializedName("flagged") val flagged: List<String> = emptyList()
)

data class DomainRuleRequest(
    @SerializedName("domain") val domain: String,
    @SerializedName("rule_type") val ruleType: String = "TRUSTED",
    @SerializedName("action") val action: String = "add"
)

data class DomainRuleMutationResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("error") val error: String? = null,
    @SerializedName("watchlist") val watchlist: DomainWatchlistResponse? = null
)

enum class UserDomainTrust {
    USER_TRUSTED,
    USER_FLAGGED,
    NEUTRAL
}

