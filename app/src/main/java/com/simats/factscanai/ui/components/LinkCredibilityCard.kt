package com.simats.factscanai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.model.UrlForensics

@Composable
fun LinkCredibilityCard(
    forensics: UrlForensics,
    modifier: Modifier = Modifier
) {
    val isTrusted = forensics.publisherStatus in listOf("TRUSTED_WIRE", "GOVERNMENT_OFFICIAL", "USER_TRUSTED")
    val isSuspicious = forensics.publisherStatus in listOf(
        "TYPOSQUAT_SUSPECT", "USER_FLAGGED", "SATIRE_PARODY", "NEW_DOMAIN_HIGH_RISK", "HIGH_RISK_TLD"
    )

    val badgeBg = when {
        isTrusted -> Color(0xFFDCFCE7)
        isSuspicious -> Color(0xFFFEE2E2)
        else -> Color(0xFFFEF3C7)
    }
    val badgeFg = when {
        isTrusted -> Color(0xFF166534)
        isSuspicious -> Color(0xFF991B1B)
        else -> Color(0xFF92400E)
    }

    val trustLabel = when (forensics.publisherStatus) {
        "TRUSTED_WIRE" -> "Accredited Wire"
        "GOVERNMENT_OFFICIAL" -> "Official Registry"
        "USER_TRUSTED" -> "User Trusted"
        "USER_FLAGGED" -> "User Flagged"
        "TYPOSQUAT_SUSPECT" -> "Lookalike / Typosquat Risk"
        "NEW_DOMAIN_HIGH_RISK" -> "Newly Registered (< 90d)"
        "HIGH_RISK_TLD" -> "High-Risk Extension"
        "SATIRE_PARODY" -> "Satire / Parody"
        else -> "Unverified Domain"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEFF6FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Link Credibility",
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LINK CREDIBILITY & FORENSICS",
                        color = Color(0xFF0F172A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = trustLabel,
                        color = badgeFg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9))
            Spacer(modifier = Modifier.height(12.dp))

            ForensicsRow(
                label = "Domain Host",
                value = forensics.domain.ifBlank { "Unknown" },
                valueColor = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(8.dp))

            ForensicsRow(
                label = "Domain Age (RDAP)",
                value = forensics.domainAge.ifBlank { "Unavailable" },
                valueColor = if ((forensics.domainAgeDays ?: 999) < 90) Color(0xFFB91C1C) else Color(0xFF1E293B)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HTTPS Encryption",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (forensics.httpsSecure) Icons.Default.Lock else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (forensics.httpsSecure) Color(0xFF16A34A) else Color(0xFFDC2626),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (forensics.httpsSecure) "Secure HTTPS" else "Insecure HTTP",
                        color = if (forensics.httpsSecure) Color(0xFF166534) else Color(0xFF991B1B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            ForensicsRow(
                label = "Cross-Source Match",
                value = forensics.crossSourceMatch.ifBlank { "Checked" },
                valueColor = when {
                    forensics.crossSourceMatch.startsWith("CORROBORATED") -> Color(0xFF166534)
                    forensics.crossSourceMatch.startsWith("DEBUNKED") -> Color(0xFF991B1B)
                    else -> Color(0xFF334155)
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            ForensicsRow(
                label = "Clickbait Risk",
                value = "${forensics.clickbaitRisk} (${forensics.scrapeStatus.replace('_', ' ')})",
                valueColor = when (forensics.clickbaitRisk.uppercase()) {
                    "HIGH" -> Color(0xFF991B1B)
                    "MEDIUM" -> Color(0xFF92400E)
                    else -> Color(0xFF166534)
                }
            )
        }
    }
}

@Composable
private fun ForensicsRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color(0xFF64748B),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
