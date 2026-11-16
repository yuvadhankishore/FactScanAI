package com.simats.factscanai.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.model.ForensicMetrics
import com.simats.factscanai.ui.theme.AppTheme

@Composable
fun LinguisticScoreMeter(
    metrics: ForensicMetrics,
    modifier: Modifier = Modifier
) {
    val theme = AppTheme.colors

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = theme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, theme.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(theme.primary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI Forensic Linguistic Breakdown",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Sensationalism Bar (Lower is better)
            ForensicMetricRow(
                label = "Sensationalism & Clickbait",
                score = metrics.sensationalism,
                isLowerBetter = true,
                badge = if (metrics.sensationalism > 40) "Sensationalized" else "Objective"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Urgency & Dissemination Pressure (Lower is better)
            ForensicMetricRow(
                label = "Urgency & Panic Framing",
                score = metrics.urgency,
                isLowerBetter = true,
                badge = if (metrics.urgency > 35) "High Pressure" else "Neutral Pace"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Evidence Density & Institutional Credibility (Higher is better)
            ForensicMetricRow(
                label = "Institutional & Evidence Density",
                score = metrics.credibility,
                isLowerBetter = false,
                badge = if (metrics.credibility >= 70) "Corroborated" else "Unverified"
            )

            if (metrics.fearLevel > 20 || metrics.biasLevel > 30) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFEF2F2))
                        .border(1.dp, Color(0xFFFCA5A5), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚠️ Elevated cognitive bias or alarmist phraseology detected.",
                        fontSize = 12.sp,
                        color = Color(0xFF991B1B),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ForensicMetricRow(
    label: String,
    score: Int,
    isLowerBetter: Boolean,
    badge: String
) {
    val theme = AppTheme.colors
    val clampedScore = score.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedScore / 100f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "forensicProgress"
    )

    // Color logic
    val activeColor = if (isLowerBetter) {
        when {
            clampedScore <= 25 -> Color(0xFF10B981) // Green
            clampedScore <= 50 -> Color(0xFFF59E0B) // Amber
            else -> Color(0xFFEF4444) // Red
        }
    } else {
        when {
            clampedScore >= 65 -> Color(0xFF10B981) // Green
            clampedScore >= 35 -> Color(0xFFF59E0B) // Amber
            else -> Color(0xFFEF4444) // Red
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = theme.textSecondary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(activeColor.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = activeColor
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$clampedScore%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.textPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = activeColor,
            trackColor = activeColor.copy(alpha = 0.15f)
        )
    }
}
