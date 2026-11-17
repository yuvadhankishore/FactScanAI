package com.simats.factscanai.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import com.simats.factscanai.model.MultiSourceConsensus
import com.simats.factscanai.ui.theme.AppTheme

@Composable
fun MultiSourceConsensusMeter(
    consensus: MultiSourceConsensus,
    modifier: Modifier = Modifier
) {
    val theme = AppTheme.colors
    val score = consensus.consensusScore.coerceIn(0f, 100f)

    val animatedScore by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "consensusScoreAnim"
    )

    val statusColor = when {
        score >= 70f -> Color(0xFF10B981) // Emerald Green
        score >= 40f -> Color(0xFFF59E0B) // Amber
        else -> Color(0xFFEF4444)         // Crimson Red
    }

    val verdictLabel = when {
        score >= 80f -> "Strong Global Wire Consensus"
        score >= 60f -> "Moderate Publisher Corroboration"
        score >= 40f -> "Mixed / Developing Wire Reports"
        else -> "Disproven / Lacks Credible Corroboration"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = theme.surface),
        border = BorderStroke(1.dp, theme.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Global Source Consensus",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = theme.textPrimary
                        )
                    )
                }

                Text(
                    text = "${score.toInt()}%",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated progress meter
            LinearProgressIndicator(
                progress = animatedScore,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = statusColor,
                trackColor = theme.cardBorder.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = verdictLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Outlet count badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConsensusStatBadge(
                    label = "Corroborating",
                    count = consensus.corroboratingCount,
                    accentColor = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
                ConsensusStatBadge(
                    label = "Refuting",
                    count = consensus.refutingCount,
                    accentColor = Color(0xFFEF4444),
                    modifier = Modifier.weight(1f)
                )
                ConsensusStatBadge(
                    label = "Neutral",
                    count = consensus.neutralCount,
                    accentColor = Color(0xFF6B7280),
                    modifier = Modifier.weight(1f)
                )
            }

            if (consensus.summary.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.background.copy(alpha = 0.6f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = consensus.summary,
                        fontSize = 12.sp,
                        color = theme.textSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsensusStatBadge(
    label: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val theme = AppTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .padding(vertical = 8.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = count.toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = theme.textSecondary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

