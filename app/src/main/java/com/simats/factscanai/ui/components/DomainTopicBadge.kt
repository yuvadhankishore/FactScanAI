package com.simats.factscanai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.ui.theme.AppTheme

@Composable
fun DomainTopicBadge(
    headlineText: String,
    modifier: Modifier = Modifier
) {
    val theme = AppTheme.colors
    val textLower = headlineText.lowercase()

    val (domainLabel, domainIcon, domainColor, domainBg) = when {
        textLower.contains(Regex("\\b(nasa|space|telescope|astronomy|planet|moon|mars|asteroid|orbit|satellite|cosmos|isro|jwst)\\b")) ->
            Quadruple("Space & Astronomy", "🔭", Color(0xFF6366F1), Color(0xFFEEF2FF))

        textLower.contains(Regex("\\b(health|cancer|vaccine|disease|virus|hospital|clinical|doctor|medicine|who|cdc|fda|fda|nih|icmr)\\b")) ->
            Quadruple("Medicine & Health", "🏥", Color(0xFF0EA5E9), Color(0xFFF0F9FF))

        textLower.contains(Regex("\\b(rbi|bank|fed|interest|inflation|gst|tax|rupee|dollar|economy|imf|finance|sebi)\\b")) ->
            Quadruple("Finance & Economy", "📈", Color(0xFF10B981), Color(0xFFECFDF5))

        textLower.contains(Regex("\\b(ai|artificial intelligence|robot|cybersecurity|software|chip|5g|tech|semiconductor|cisa|nist)\\b")) ->
            Quadruple("Technology & AI", "💻", Color(0xFF8B5CF6), Color(0xFFF5F3FF))

        textLower.contains(Regex("\\b(un|united nations|treaty|court|election|parliament|government|minister|supreme court|geopolitics)\\b")) ->
            Quadruple("Geopolitics & Law", "🏛️", Color(0xFFF59E0B), Color(0xFFFFFBEB))

        else ->
            Quadruple("General News Analysis", "📰", theme.primary, theme.primary.copy(alpha = 0.1f))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(domainBg)
            .border(1.dp, domainColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = domainIcon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = domainLabel,
                color = domainColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

