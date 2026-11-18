package com.simats.factscanai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.VerifiedUser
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

@Composable
fun WhyThisResultSection(
    whyThisResult: String,
    verdictJustification: String,
    isReal: Boolean,
    modifier: Modifier = Modifier
) {
    if (whyThisResult.isBlank() && verdictJustification.isBlank()) return

    val accentColor = if (isReal) Color(0xFF10B981) else Color(0xFFEF4444)
    val bgColor = if (isReal) Color(0xFF06281E) else Color(0xFF2C1014)
    val borderColor = if (isReal) Color(0xFF0D5E46) else Color(0xFF6B1D25)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isReal) Icons.Default.VerifiedUser else Icons.Default.Warning,
                    contentDescription = "Why This Result",
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isReal) "Why This Was Verified as Authentic" else "Why This Was Identified as Fake / Unverified",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (whyThisResult.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = whyThisResult,
                    color = Color(0xFFF1F5F9),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 20.sp
                )
            }

            if (verdictJustification.isNotBlank() && verdictJustification != whyThisResult) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = verdictJustification,
                    color = Color(0xFFCBD5E1),
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

