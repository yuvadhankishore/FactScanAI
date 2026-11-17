package com.simats.factscanai.ui.components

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
fun SourceCredibilityBadge(
    sources: List<String>,
    isReal: Boolean,
    modifier: Modifier = Modifier
) {
    val theme = AppTheme.colors

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isReal) Color(0xFFF0FDF4) else Color(0xFFFFFBEB)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isReal) Color(0xFFBBF7D0) else Color(0xFFFDE68A)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (isReal) Color(0xFF16A34A) else Color(0xFFD97706)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isReal) "✓" else "!",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (isReal) "Corroborated Authorities" else "Source Verification Advisory",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isReal) Color(0xFF15803D) else Color(0xFF92400E)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isReal) "Accredited Wire" else "Uncorroborated",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isReal) Color(0xFF15803D) else Color(0xFFB45309)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (sources.isNotEmpty()) {
                sources.take(3).forEach { src ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isReal) Color(0xFF22C55E) else Color(0xFFF59E0B))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = src,
                            fontSize = 12.sp,
                            color = if (isReal) Color(0xFF166534) else Color(0xFF78350F),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                Text(
                    text = if (isReal)
                        "Content verified against authenticated wire archives and independent journalistic records."
                    else
                        "No verified records found in Reuters Fact Check, WHO, NASA, or official gazette registries.",
                    fontSize = 12.sp,
                    color = if (isReal) Color(0xFF166534) else Color(0xFF78350F),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

