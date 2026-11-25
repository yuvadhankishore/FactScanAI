package com.simats.factscanai.ui.components.profile

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.data.model.AchievementBadge
import com.simats.factscanai.data.model.FactCheckerRank

@Composable
fun FactCheckerRankCard(
    rank: FactCheckerRank,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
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
                Column {
                    Text(
                        text = "FACT-CHECKER RANK",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = rank.title,
                        color = Color(0xFF0F172A),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                val ctx = androidx.compose.ui.platform.LocalContext.current
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.1f))
                        .clickable {
                            com.simats.factscanai.ui.components.DebunkCardGenerator.generateAndShareRankCard(
                                context = ctx,
                                rank = rank
                            )
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Next: ${rank.nextRankTitle}",
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val animatedProgress = animateFloatAsState(
                targetValue = rank.progress,
                animationSpec = tween(durationMillis = 550),
                label = "rankProgress"
            ).value

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accentColor,
                trackColor = Color(0xFFE2E8F0)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RankStatPill("Verified", rank.totalVerified.toString(), Color(0xFF2563EB), Modifier.weight(1f))
                RankStatPill("Hoaxes Caught", rank.hoaxesCaught.toString(), Color(0xFFDC2626), Modifier.weight(1f))
                RankStatPill("Viral Spots", rank.viralSpots.toString(), Color(0xFFD97706), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "ACHIEVEMENT BADGES",
                color = Color(0xFF64748B),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(rank.badges, key = { it.id }) { badge ->
                    AchievementBadgeChip(badge = badge)
                }
            }
        }
    }
}

@Composable
private fun RankStatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, color = color, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = label, color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun AchievementBadgeChip(badge: AchievementBadge) {
    val bg = if (badge.isUnlocked) Color(0xFFEFF6FF) else Color(0xFFF8FAFC)
    val border = if (badge.isUnlocked) Color(0xFFBFDBFE) else Color(0xFFE2E8F0)

    Row(
        modifier = Modifier
            .alpha(if (badge.isUnlocked) 1f else 0.5f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(text = badge.emoji, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = badge.title,
                color = Color(0xFF0F172A),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (badge.isUnlocked) "Unlocked" else "Locked",
                color = if (badge.isUnlocked) Color(0xFF2563EB) else Color(0xFF94A3B8),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
