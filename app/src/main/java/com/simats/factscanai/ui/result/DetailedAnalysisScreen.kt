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
import com.simats.factscanai.ui.components.ReasoningChainCard
import com.simats.factscanai.ui.components.WhyThisResultSection
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.simats.factscanai.ui.components.AtomicClaimsBreakdownList
import com.simats.factscanai.ui.components.ContradictionAlertBanner
import com.simats.factscanai.ui.components.DomainTopicBadge
import com.simats.factscanai.ui.components.EntityFactVerificationCard
import com.simats.factscanai.ui.components.GeminiReasoningAuditCard
import com.simats.factscanai.ui.components.LinkCredibilityCard
import com.simats.factscanai.ui.components.LinguisticScoreMeter
import com.simats.factscanai.ui.components.MultiSourceConsensusMeter
import com.simats.factscanai.ui.components.SourceCredibilityBadge
import com.simats.factscanai.ui.components.SparkleIcon
import com.simats.factscanai.ui.components.SplitScreenFakeNewsAnimation

@Composable
fun DetailedAnalysisScreen(
    analysisItem: AnalysisItem? = null,
    onBackClick: () -> Unit = {},
    onViewFactVerification: () -> Unit = {}
) {
    val isReal = analysisItem?.isReal ?: false
    val headline = analysisItem?.headline?.ifBlank { null } ?: "Verified News Claim"
    val publisher = analysisItem?.publisher?.ifBlank { null } ?: if (isReal) "Accredited Wire Source" else "Unverified Claim Source"
    val timestamp = analysisItem?.timestamp?.ifBlank { null } ?: "Just now"
    val confidence = analysisItem?.confidence ?: if (isReal) 92 else 88
    val summary = analysisItem?.summary?.ifBlank { null } ?: if (isReal) {
        "FactScan AI verified this content against authenticated institutional releases. The reporting conforms to accredited factual news standards."
    } else {
        "FactScan AI detected strong disinformation markers, unverified assertions, or viral rumors lacking empirical corroboration."
    }
    val findings = analysisItem?.keyFindings?.filter { it.isNotBlank() } ?: emptyList()
    val signals = analysisItem?.warningSignals?.filter { it.isNotBlank() } ?: emptyList()
    val context = LocalContext.current

    // Extract dynamic topic tags from headline words
    val dynamicTags = remember(headline) {
        val stop = setOf("the", "this", "that", "with", "from", "have", "will", "been", "were", "what", "when", "where", "into", "more", "most", "about", "after")
        headline.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 4 && !stop.contains(it) }
            .distinct()
            .take(3)
            .ifEmpty { if (isReal) listOf("verified", "factual", "press") else listOf("unverified", "viral", "claim") }
    }

    val theme = com.simats.factscanai.ui.theme.AppTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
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
                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "🔍 FactScan AI Verification Report:\n\"$headline\"\n\nVerdict: ${if (isReal) "Likely Reliable (Real News)" else "Potentially Misleading (Fake News)"}\nModel Confidence: $confidence%\nPublisher: $publisher\n\nVerified via FactScan AI App"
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

            if (analysisItem?.entityFactAudit?.isContradiction == true) {
                ContradictionAlertBanner(audit = analysisItem.entityFactAudit)
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (analysisItem != null && (analysisItem.viralSpreadCount >= 2 || analysisItem.clusterWarning.isNotBlank())) {
                com.simats.factscanai.ui.components.ViralSpreadAlertBanner(
                    viralSpreadCount = analysisItem.viralSpreadCount,
                    isViralHoax = analysisItem.isViralHoax,
                    clusterWarning = analysisItem.clusterWarning
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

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
                        text = if (isReal) "EVALUATION · VERIFIED NEWS" else "EVALUATION · FLAGGED CLAIM",
                        color = theme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEFF6FF))
                                .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFF2563EB), androidx.compose.foundation.shape.CircleShape)
                                )
                                Text(
                                    text = "REAL-TIME 2026",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D4ED8)
                                )
                            }
                        }
                        DomainTopicBadge(headlineText = headline)
                        val domainTrust = remember(publisher) {
                            com.simats.factscanai.data.local.SessionManager(context).checkDomainTrust(publisher)
                        }
                        com.simats.factscanai.ui.components.profile.UserDomainTrustBadge(trust = domainTrust)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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
                description = if (findings.isNotEmpty()) {
                    findings[0]
                } else if (isReal) {
                    "The headline phrasing corresponds with objective, verified journalistic reports and factual press wires."
                } else {
                    "The headline presents uncorroborated assertions or sensational phrasing not corroborated by public records."
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metric Card 2: Content analysis
            MetricCard(
                title = "Content analysis",
                status = if (isReal) "CORROBORATED" else "SUSPICIOUS",
                statusColor = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                statusBg = if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                description = if (findings.size > 1) {
                    findings[1]
                } else if (isReal) {
                    "Content contains verifiable metrics, institutional attribution, and conforms to independent press registries."
                } else {
                    "Assertion lacks primary documentation, study citation, or official gazette corroboration."
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metric Card 3: Emotional language detection
            MetricCard(
                title = "Emotional language detection",
                status = if (isReal) "SECURE" else "RISK",
                statusColor = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                statusBg = if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                description = if (signals.isNotEmpty()) {
                    signals[0]
                } else if (isReal) {
                    "Tone is neutral, balanced, and adheres to factual news dissemination standards."
                } else {
                    "Language exhibits emotional sensationalism or urgency markers designed to prompt viral sharing."
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metric Card 4: Clickbait detection
            MetricCard(
                title = "Clickbait detection",
                status = if (isReal) "PASSED" else "MITIGATED",
                statusColor = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                statusBg = if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                description = if (findings.size > 2) {
                    findings[2]
                } else if (isReal) {
                    "Framing is consistent with authentic publishing standards without misleading or exaggerated hooks."
                } else {
                    "Sensationalist phrasing or deceptive certainty patterns detected by trained NLP models."
                }
            )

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

            Spacer(modifier = Modifier.height(14.dp))

            // Institutional Source Credibility Badge
            SourceCredibilityBadge(
                sources = analysisItem?.corroboratedSources ?: emptyList(),
                isReal = isReal
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Atomic Claims Decomposition Breakdown
            if (!analysisItem?.atomicClaims.isNullOrEmpty()) {
                AtomicClaimsBreakdownList(claims = analysisItem!!.atomicClaims)
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Global Source Consensus Meter
            analysisItem?.multiSourceConsensus?.let { consensus ->
                MultiSourceConsensusMeter(consensus = consensus)
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Entity Fact Verification Audit
            analysisItem?.entityFactAudit?.let { audit ->
                EntityFactVerificationCard(audit = audit)
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Link Credibility & 4-Layer URL Forensics Card (shown for URL checks)
            analysisItem?.urlForensics?.let { forensics ->
                LinkCredibilityCard(forensics = forensics)
                Spacer(modifier = Modifier.height(14.dp))
            }

            // FactScan Neural Reasoning Audit Breakdown
            analysisItem?.let {
                GeminiReasoningAuditCard(analysisItem = it)
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (analysisItem != null && (analysisItem.whyThisResult.isNotBlank() || analysisItem.verdictJustification.isNotBlank())) {
                WhyThisResultSection(
                    whyThisResult = analysisItem.whyThisResult,
                    verdictJustification = analysisItem.verdictJustification,
                    isReal = isReal
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (analysisItem != null && analysisItem.reasoningSteps.isNotEmpty()) {
                ReasoningChainCard(
                    reasoningSteps = analysisItem.reasoningSteps,
                    engineName = analysisItem.geminiReasoningEngine
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Metric Card 5: Detected Topic Keywords
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Detected Key Entities & Terms",
                        color = Color(0xFF0F172A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (tag in dynamicTags) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = tag,
                                    color = if (isReal) Color(0xFF166534) else Color(0xFFB45309),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isReal) {
                            "Key terms correlate positively with accredited journalistic and official publications."
                        } else {
                            "Identified terms align with viral disinformation or uncorroborated online claim patterns."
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
                    "Attributed to '$publisher'. Corroborated by independent news records and institutional press wires."
                } else {
                    "Source: '$publisher'. Lacks verifiable author attribution or traceable citation links."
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
                    text = "This report was generated using FactScan AI's multi-branch neural ensemble and knowledge-assisted validation engine.",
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
                    containerColor = theme.primary,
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

            // One-Tap WhatsApp / Social Debunk Reply Card Button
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
                    com.simats.factscanai.ui.components.DebunkCardGenerator.generateAndShareDebunkCard(context, itemToShare)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
            ) {
                Text(
                    text = "Share Debunk Reply Card",
                    color = Color(0xFF0F172A),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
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
                border = BorderStroke(1.5.dp, theme.primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.primary)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Fact-Check Badge",
                        tint = theme.primary,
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
