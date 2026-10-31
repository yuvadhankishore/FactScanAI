package com.simats.factscanai.ui.result

import android.content.Intent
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import com.simats.factscanai.ui.components.ShareableBadgeHelper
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.model.AnalysisItem
import com.simats.factscanai.ui.components.SparkleIcon
import com.simats.factscanai.ui.components.SplitScreenFakeNewsAnimation

@Composable
fun DetailedAnalysisScreen(
    analysisItem: AnalysisItem? = null,
    onBackClick: () -> Unit = {},
    onViewFactVerification: () -> Unit = {}
) {
    val isReal = analysisItem?.isReal ?: false
    val headline = analysisItem?.headline ?: "Verified Claim Analysis"
    val publisher = analysisItem?.publisher ?: "forwarded-space-claim.pdf"
    val timestamp = analysisItem?.timestamp ?: "Checked today · 9:18 AM"
    val confidence = analysisItem?.confidence ?: 91
    val summary = analysisItem?.summary ?: "The prediction combines missing attribution, sensational phrasing and a lack of corroboration. Solar eclipses affect a narrow path for minutes, not the whole Earth for days."
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Top Bar: Back Button + Title + Share Icon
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
                        text = "Detailed Analysis",
                        color = Color(0xFF1E293B),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Share Icon (Invokes Android System Share Sheet)
                val context = LocalContext.current
                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "🔍 FactScan AI Verification Report:\n\"$headline\"\n\nVerdict: ${if (isReal) "Likely Reliable (Real News)" else "Potentially Misleading (Fake News)"}\nModel Confidence: $confidence%\n\nVerified via FactScan AI App"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Fact-Check Report"))
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val w = size.width
                        val h = size.height
                        drawCircle(color = Color(0xFF64748B), radius = 2.dp.toPx(), center = Offset(w * 0.7f, h * 0.3f))
                        drawCircle(color = Color(0xFF64748B), radius = 2.dp.toPx(), center = Offset(w * 0.3f, h * 0.5f))
                        drawCircle(color = Color(0xFF64748B), radius = 2.dp.toPx(), center = Offset(w * 0.7f, h * 0.7f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Article Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (isReal) "ARTIFACT · URL ANALYSIS" else "ARTIFACT · DOCUMENT ANALYSIS",
                        color = Color(0xFF2563EB),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = headline,
                        color = Color(0xFF0F172A),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "$timestamp · $publisher",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Prediction & Confidence Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Prediction Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(95.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isReal) Color(0xFFF0FDF4) else Color(0xFFFEF2F2)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isReal) Color(0xFFBBF7D0) else Color(0xFFFECACA))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Prediction",
                            color = Color(0xFF64748B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isReal) "REAL" else "FAKE",
                            color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isReal) "Likely reliable" else "Potentially misleading",
                            color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                            fontSize = 10.sp
                        )
                    }
                }

                // Confidence Score Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(95.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Confidence score",
                            color = Color(0xFF64748B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$confidence%",
                            color = Color(0xFF0F172A),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Model confidence",
                            color = Color(0xFF64748B),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Split Screen AI Detection Animation Card
            SplitScreenFakeNewsAnimation(
                headlineText = headline,
                isFakeNews = !isReal,
                confidenceScore = confidence
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Metric Card 1: Headline analysis
            MetricCard(
                title = "Headline analysis",
                status = if (isReal) "VERIFIED" else "FLAGGED",
                statusColor = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                statusBg = if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                description = if (isReal) {
                    "The headline accurately reflects scientific data from official research repositories and study scope."
                } else {
                    "The headline invokes NASA's authority but makes no announcement. \"Six days\" is an extraordinary, unsupported claim."
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metric Card 2: Content analysis
            MetricCard(
                title = "Content analysis",
                status = if (isReal) "CORROBORATED" else "SUSPICIOUS",
                statusColor = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                statusBg = if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                description = if (isReal) {
                    "Content contains verifiable metrics, named experts, and independent institutional corroboration."
                } else {
                    "The document provides no study, author or primary citation. Its explanation conflicts with realistic descriptions of solar eclipses."
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metric Card 3: Emotional language detection
            MetricCard(
                title = "Emotional language detection",
                status = if (isReal) "SECURE" else "RISK",
                statusColor = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                statusBg = if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                description = if (isReal) {
                    "Tone is objective, professional, and grounded in empirical climate research."
                } else {
                    "False alarmism invokes fear; \"share now\" uses pressure to act before checking the source."
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metric Card 4: Clickbait detection
            MetricCard(
                title = "Clickbait detection",
                status = if (isReal) "PASSED" else "MITIGATED",
                statusColor = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                statusBg = if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                description = if (isReal) {
                    "Framing is consistent with scientific publishing standards without exaggerated hooks."
                } else {
                    "An alarming power predictor and an unnamed authority are used to attract attention. This signal lowers trust profile."
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metric Card 5: Suspicious keywords
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Suspicious keywords",
                        color = Color(0xFF0F172A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val tags = if (isReal) listOf("climate anomaly", "global temperature", "noaa nasa data") else listOf("total darkness", "solar total", "6 days joint")
                        tags.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = tag,
                                    color = Color(0xFFB45309),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isReal) {
                            "Terms are scientifically grounded and cross-referenced with established academic literature."
                        } else {
                            "These phrases are provocative, lack sources, floor user action in verifiable creator-based vectors."
                        },
                        color = Color(0xFF64748B),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Metric Card 6: Source reliability
            MetricCard(
                title = "Source reliability",
                status = if (isReal) "VERIFIED" else "UNKNOWN",
                statusColor = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                statusBg = if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                description = if (isReal) {
                    "Authoritative domain with transparent editorial standards and institutional oversight."
                } else {
                    "Unknown publisher. No author, publication date or original notice link was found in the file. Missing attribution limits traceability."
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // AI explanation Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AI explanation",
                        color = Color(0xFF0F172A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = summary,
                        color = Color(0xFF334155),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Info Disclaimer Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEFF6FF))
                    .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "This report explores a model prediction. Access evidence and source confirmation to support the assessment.",
                    color = Color(0xFF1E40AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 17.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // View Fact Verification Action Button
            Button(
                onClick = onViewFactVerification,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB),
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
                        text = "View Fact Verification",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Branded Share Badge Card Button
            OutlinedButton(
                onClick = {
                    val itemToShare = analysisItem ?: AnalysisItem(
                        id = System.currentTimeMillis().toString(),
                        headline = headline,
                        publisher = publisher,
                        isReal = isReal,
                        confidence = confidence,
                        summary = summary,
                        timestamp = timestamp
                    )
                    ShareableBadgeHelper.generateAndShareBadge(context, itemToShare)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, Color(0xFF2563EB)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2563EB))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Fact-Check Badge",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share Fact-Check Badge",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    status: String,
    statusColor: Color,
    statusBg: Color,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color(0xFF0F172A),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = status,
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                color = Color(0xFF64748B),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DetailedAnalysisScreenPreview() {
    DetailedAnalysisScreen()
}
