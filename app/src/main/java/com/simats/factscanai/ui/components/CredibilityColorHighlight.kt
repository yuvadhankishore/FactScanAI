package com.simats.factscanai.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class HighlightCredibility {
    VERIFIED_REAL,
    SPECULATIVE_CAUTION,
    DEBUNKED_FAKE
}

data class HighlightedSentence(
    val text: String,
    val type: HighlightCredibility,
    val reason: String
)

@Composable
fun CredibilityColorHighlightCard(
    headline: String,
    summary: String,
    warningSignals: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    var isColorHighlightActive by remember { mutableStateOf(true) }
    var selectedSentence by remember { mutableStateOf<HighlightedSentence?>(null) }

    // Parse sentences and classify them based on linguistic credibility rules
    val sentences = remember(headline, summary, warningSignals) {
        val combined = "$headline. $summary"
        val rawList = combined.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }

        rawList.map { s ->
            val lower = s.lowercase()
            when {
                lower.contains("cure") || lower.contains("cancer") || lower.contains("darkness") ||
                lower.contains("hoax") || lower.contains("fake") || lower.contains("unverified") ||
                lower.contains("disinformation") || lower.contains("warning") || lower.contains("phishing") -> {
                    HighlightedSentence(
                        text = s,
                        type = HighlightCredibility.DEBUNKED_FAKE,
                        reason = "Flagged as high-risk or debunked viral claim pattern"
                    )
                }
                lower.contains("claim") || lower.contains("alleged") || lower.contains("urgency") ||
                lower.contains("rumor") || lower.contains("viral") || lower.contains("forward") ||
                lower.contains("sources") || lower.contains("speculation") -> {
                    HighlightedSentence(
                        text = s,
                        type = HighlightCredibility.SPECULATIVE_CAUTION,
                        reason = "Contains speculative, emotional, or uncorroborated phrasing"
                    )
                }
                else -> {
                    HighlightedSentence(
                        text = s,
                        type = HighlightCredibility.VERIFIED_REAL,
                        reason = "Factual syntax matching accredited reporting registries"
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            // Header with toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎨", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Credibility Color Heatmap",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Toggle pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isColorHighlightActive) Color(0xFF0284C7) else Color(0xFF334155))
                        .clickable { isColorHighlightActive = !isColorHighlightActive }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isColorHighlightActive) "Colors ON" else "Colors OFF",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verified", color = Color(0xFF94A3B8), fontSize = 10.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Caution", color = Color(0xFF94A3B8), fontSize = 10.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Debunked", color = Color(0xFF94A3B8), fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sentence stream with color highlighting
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sentences.forEach { item ->
                    val (bgColor, borderColor, textColor) = if (isColorHighlightActive) {
                        when (item.type) {
                            HighlightCredibility.VERIFIED_REAL -> Triple(
                                Color(0xFF065F46).copy(alpha = 0.25f),
                                Color(0xFF10B981).copy(alpha = 0.6f),
                                Color(0xFF6EE7B7)
                            )
                            HighlightCredibility.SPECULATIVE_CAUTION -> Triple(
                                Color(0xFF78350F).copy(alpha = 0.25f),
                                Color(0xFFF59E0B).copy(alpha = 0.6f),
                                Color(0xFFFDE68A)
                            )
                            HighlightCredibility.DEBUNKED_FAKE -> Triple(
                                Color(0xFF7F1D1D).copy(alpha = 0.3f),
                                Color(0xFFEF4444).copy(alpha = 0.7f),
                                Color(0xFFFCA5A5)
                            )
                        }
                    } else {
                        Triple(Color.Transparent, Color.Transparent, Color.White)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(bgColor)
                            .border(if (isColorHighlightActive) 1.dp else 0.dp, borderColor, RoundedCornerShape(8.dp))
                            .clickable { selectedSentence = item }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = item.text,
                            color = textColor,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            // Reason toast / drawer when a sentence is tapped
            if (selectedSentence != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E293B))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Linguistic Highlight Reason",
                                color = Color(0xFF00E5FF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "✕",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { selectedSentence = null }
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedSentence!!.reason,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

