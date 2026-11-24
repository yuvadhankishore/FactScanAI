package com.simats.factscanai.ui.result

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.model.AnalysisItem
import com.simats.factscanai.ui.components.CrossSourceArticleCard
import com.simats.factscanai.ui.components.EntityFactVerificationCard
import com.simats.factscanai.ui.components.LinguisticScoreMeter
import com.simats.factscanai.ui.components.PublisherTrustBadge
import com.simats.factscanai.ui.components.SourceCredibilityBadge
import com.simats.factscanai.ui.components.SparkleIcon

@Composable
fun RealNewsArticleScreen(
    analysisItem: AnalysisItem? = null,
    onBackClick: () -> Unit = {},
    onViewResult: () -> Unit = {}
) {
    val headline = analysisItem?.headline?.ifBlank { null } ?: "Verified News Article Analysis"
    val publisher = analysisItem?.publisher?.ifBlank { null } ?: "Verified Wire Source"
    val timestamp = analysisItem?.timestamp?.ifBlank { null } ?: "Just now"
    val summary = analysisItem?.summary?.ifBlank { null } ?: "The assertions in this report have been corroborated by independent news wires, authenticated government gazettes, and official institutional announcements."
    val confidence = analysisItem?.confidence ?: 94
    val isReal = analysisItem?.isReal ?: true
    val findings = analysisItem?.keyFindings?.filter { it.isNotBlank() } ?: emptyList()
    val signals = analysisItem?.warningSignals?.filter { it.isNotBlank() } ?: emptyList()

    val theme = com.simats.factscanai.ui.theme.AppTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(com.simats.factscanai.ui.theme.AppTheme.colors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Top Bar: Back Button + Title + Verified Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val path = Path().apply {
                                moveTo(size.width, size.height / 2f)
                                lineTo(2.dp.toPx(), size.height / 2f)
                                moveTo(8.dp.toPx(), 2.dp.toPx())
                                lineTo(2.dp.toPx(), size.height / 2f)
                                lineTo(8.dp.toPx(), size.height - 2.dp.toPx())
                            }
                            drawPath(
                                path = path,
                                color = Color(0xFF334155),
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = if (isReal) "Verified News Reader" else "Fact-Check Evaluation",
                        color = Color(0xFF1E293B),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Verified Badge Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isReal) "✓ REAL · $confidence%" else "⚠ FAKE · $confidence%",
                        color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Article Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFEFF6FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            VerifiedGlobeIcon()
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = publisher,
                                    color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                analysisItem?.publisherRating?.let { pubRating ->
                                    Spacer(modifier = Modifier.width(8.dp))
                                    PublisherTrustBadge(rating = pubRating)
                                }
                            }
                            Spacer(modifier = Modifier.height(1.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = timestamp,
                                    color = Color(0xFF64748B),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "• Live Grounded 2026",
                                    color = Color(0xFF2563EB),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = headline,
                        color = Color(0xFF0F172A),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 28.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Full Article Content Card (Dynamic Findings)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Executive Summary",
                        color = Color(0xFF0F172A),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = summary,
                        color = Color(0xFF334155),
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isReal) "Key Factual Evidence" else "Disinformation Indicators",
                        color = Color(0xFF0F172A),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val activeFindings = if (findings.isNotEmpty()) findings else if (isReal) {
                        listOf(
                            "Reporting conforms to official press releases and accredited wire standards.",
                            "Claims are supported by traceable attribution and balanced institutional citations."
                        )
                    } else {
                        listOf(
                            "Claims lack verification in accredited international news registries.",
                            "Linguistic patterns match unverified viral rumors or known hoax archives."
                        )
                    }

                    activeFindings.forEach { finding ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = if (isReal) "• " else "⚠ ",
                                color = if (isReal) Color(0xFF166534) else Color(0xFFDC2626),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = finding,
                                color = Color(0xFF334155),
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }

                    if (signals.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Credibility & Verification Signals",
                            color = Color(0xFF0F172A),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        signals.forEach { signal ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Text(
                                    text = "→ ",
                                    color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = signal,
                                    color = Color(0xFF475569),
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Institutional Source Credibility Badge
            SourceCredibilityBadge(
                sources = analysisItem?.corroboratedSources ?: emptyList(),
                isReal = isReal
            )

            if (!analysisItem?.crossSourceArticles.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (isReal) "Corroborating Wire Reports" else "Fact-Check Debunking Articles",
                    color = Color(0xFF0F172A),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                analysisItem?.crossSourceArticles?.forEach { article ->
                    CrossSourceArticleCard(article = article)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Forensic Linguistic Score Breakdown
            LinguisticScoreMeter(
                metrics = analysisItem?.forensicMetrics ?: com.simats.factscanai.model.ForensicMetrics(
                    sensationalism = if (isReal) 8 else 72,
                    urgency = if (isReal) 5 else 65,
                    credibility = if (isReal) 92 else 18,
                    evidenceDensity = if (isReal) 68 else 12,
                    fearLevel = if (isReal) 4 else 58,
                    biasLevel = if (isReal) 6 else 70
                )
            )

            // Entity Fact Verification Audit
            analysisItem?.entityFactAudit?.let { audit ->
                Spacer(modifier = Modifier.height(14.dp))
                EntityFactVerificationCard(audit = audit)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Verification Success Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isReal) Color(0xFFF0FDF4) else Color(0xFFFEF2F2))
                    .border(1.dp, if (isReal) Color(0xFFBBF7D0) else Color(0xFFFECACA), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GreenCheckmarkIcon()

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (isReal) "Verified authentic by FactScan AI cross-reference engine." else "Flagged for unverified or manipulated claims by FactScan AI.",
                        color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // View News Analysis Result Button
            Button(
                onClick = onViewResult,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                    contentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    SparkleIcon()

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "View News Analysis Result",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun VerifiedGlobeIcon(color: androidx.compose.ui.graphics.Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary) {
    Canvas(modifier = Modifier.size(20.dp)) {
        drawCircle(
            color = color,
            radius = size.width / 2f - 1.dp.toPx(),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawLine(
            color = color,
            start = Offset(2.dp.toPx(), size.height / 2f),
            end = Offset(size.width - 2.dp.toPx(), size.height / 2f),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

@Composable
private fun GreenCheckmarkIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(
            color = Color(0xFF166534),
            radius = size.width / 2f - 1.dp.toPx(),
            style = Stroke(width = 1.8.dp.toPx())
        )
        val path = Path().apply {
            moveTo(cx - 4.dp.toPx(), cy)
            lineTo(cx - 1.dp.toPx(), cy + 3.dp.toPx())
            lineTo(cx + 4.dp.toPx(), cy - 3.dp.toPx())
        }
        drawPath(
            path = path,
            color = Color(0xFF166534),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RealNewsArticleScreenPreview() {
    RealNewsArticleScreen()
}
