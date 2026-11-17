package com.simats.factscanai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.model.PublisherRating

@Composable
fun PublisherTrustBadge(
    rating: PublisherRating,
    modifier: Modifier = Modifier
) {
    val (label, accentColor, icon) = when (rating.tier.uppercase()) {
        "WIRE_SERVICE", "TIER_1_WIRE" -> Triple(
            "Tier 1 Wire Service",
            Color(0xFF0284C7), // Light Blue
            Icons.Default.CheckCircle
        )
        "FACT_CHECKER" -> Triple(
            "Accredited Fact Checker",
            Color(0xFF10B981), // Emerald
            Icons.Default.CheckCircle
        )
        "GOVERNMENT_OFFICIAL" -> Triple(
            "Official Institutional Registry",
            Color(0xFF6366F1), // Indigo
            Icons.Default.CheckCircle
        )
        "HIGH_FACTUALITY" -> Triple(
            "High Factuality Publisher",
            Color(0xFF059669), // Green
            Icons.Default.CheckCircle
        )
        "MIXED_TABLOID" -> Triple(
            "Mixed Reliability / Tabloid",
            Color(0xFFF59E0B), // Amber
            Icons.Default.Warning
        )
        "SATIRE" -> Triple(
            "Satirical Publication",
            Color(0xFF8B5CF6), // Purple
            Icons.Default.Info
        )
        "DISINFORMATION_FLAGGED" -> Triple(
            "Flagged Disinformation Portal",
            Color(0xFFEF4444), // Red
            Icons.Default.Warning
        )
        else -> Triple(
            "Independent Web Source",
            Color(0xFF6B7280), // Gray
            Icons.Default.Info
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
        }
    }
}

