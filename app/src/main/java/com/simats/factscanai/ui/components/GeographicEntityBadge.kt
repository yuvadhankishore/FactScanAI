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
import androidx.compose.material.icons.filled.Info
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

@Composable
fun GeographicEntityBadge(
    text: String = "",
    audit: com.simats.factscanai.model.EntityFactAudit? = null,
    modifier: Modifier = Modifier
) {
    val fallback = if (text.contains("india", ignoreCase = true) || text.contains("country", ignoreCase = true) || text.contains("nation", ignoreCase = true)) {
        "Sovereign Country"
    } else {
        "Canonical World Entity"
    }
    val type = audit?.canonicalType?.ifBlank { null } ?: fallback
    GeographicEntityBadge(entityType = type, modifier = modifier)
}

@Composable
fun GeographicEntityBadge(
    entityType: String,
    modifier: Modifier = Modifier
) {
    val (label, accentColor) = when {
        entityType.contains("Country", ignoreCase = true) || entityType.contains("Nation", ignoreCase = true) ->
            Pair("Sovereign Country", Color(0xFF0284C7)) // Blue
        entityType.contains("State", ignoreCase = true) || entityType.contains("Province", ignoreCase = true) ->
            Pair("Federal State / Province", Color(0xFF8B5CF6)) // Purple
        entityType.contains("City", ignoreCase = true) || entityType.contains("Capital", ignoreCase = true) ->
            Pair("Capital / Metropolitan City", Color(0xFF10B981)) // Green
        entityType.contains("Continent", ignoreCase = true) ->
            Pair("Geographic Continent", Color(0xFFF59E0B)) // Amber
        else ->
            Pair("Canonical World Entity", Color(0xFF6B7280)) // Gray
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
        }
    }
}

