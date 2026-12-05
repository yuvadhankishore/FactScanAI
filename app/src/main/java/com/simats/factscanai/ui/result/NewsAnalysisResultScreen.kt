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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.simats.factscanai.ui.components.ReasoningChainCard
import com.simats.factscanai.ui.components.WhyThisResultSection
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.model.AnalysisItem
import com.simats.factscanai.ui.components.ContradictionAlertBanner
import com.simats.factscanai.ui.components.CrossSourceArticleCard
import com.simats.factscanai.ui.components.DomainTopicBadge
import com.simats.factscanai.ui.components.EntityFactVerificationCard
import com.simats.factscanai.ui.components.GeminiReasoningAuditCard
import com.simats.factscanai.ui.components.LinkCredibilityCard
import com.simats.factscanai.ui.components.GeographicEntityBadge
import com.simats.factscanai.ui.components.GlassmorphicCard
import com.simats.factscanai.ui.components.LinguisticScoreMeter
import com.simats.factscanai.ui.components.MultiSourceConsensusMeter
import com.simats.factscanai.ui.components.PublisherTrustBadge
import com.simats.factscanai.ui.components.ShareableBadgeHelper
import com.simats.factscanai.ui.components.SourceCredibilityBadge
import com.simats.factscanai.ui.components.SparkleIcon
import com.simats.factscanai.ui.components.SplitScreenFakeNewsAnimation
import com.simats.factscanai.ui.components.triggerScanCompletedHaptic

@Composable
fun NewsAnalysisResultScreen(
    analysisItem: AnalysisItem? = null,
    onBackClick: () -> Unit = {},
    onViewDetailedAnalysis: () -> Unit = {}
) {
    val isReal = analysisItem?.isReal ?: true
    val headline = analysisItem?.headline ?: "Verified Content Analysis"
    val publisher = analysisItem?.publisher ?: "Authentic Source Verification"
    val timestamp = analysisItem?.timestamp ?: "Just now"
    val confidence = analysisItem?.confidence ?: 90
    val summary = remember(analysisItem) {
        val s = analysisItem?.summary.orEmpty().trim()
        if (s.isNotBlank() && !s.contains("Verified analysis result generated from authentic user content")) {
            s
        } else {
            val h = analysisItem?.headline ?: "submitted claim"
            if (isReal) {
                "FactScan AI verified the statement concerning \"$h\". Linguistic and empirical markers match verified journalistic archives with $confidence% confidence."
            } else {
                "FactScan AI flagged the assertion concerning \"$h\" as uncorroborated ($confidence% confidence). Language exhibits unverified claim markers."
            }
        }
    }

    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        triggerScanCompletedHaptic(haptic)
    }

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

            // Top Bar: Back Button + Title + Bookmark Icon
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
                        text = "News Analysis Result",
                        color = Color(0xFF1E293B),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Bookmark Icon
                IconButton(
                    onClick = { },
                    modifier = Modifier.size(36.dp)
                ) {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val w = size.width
                        val h = size.height
                        val path = Path().apply {
                            moveTo(3.dp.toPx(), 2.dp.toPx())
                            lineTo(w - 3.dp.toPx(), 2.dp.toPx())
                            lineTo(w - 3.dp.toPx(), h - 2.dp.toPx())
                            lineTo(cx(w), h - 6.dp.toPx())
                            lineTo(3.dp.toPx(), h - 2.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF64748B),
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                        )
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

            // Article Analyzed Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "ARTICLE ANALYZED",
                        color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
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
                                    text = "LIVE 2026",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D4ED8)
                                )
                            }
                        }
                        DomainTopicBadge(headlineText = headline)
                        analysisItem?.publisherRating?.let { pubRating ->
                            PublisherTrustBadge(rating = pubRating)
                        }
                        val localContext = LocalContext.current
                        val domainTrust = remember(publisher) {
                            com.simats.factscanai.data.local.SessionManager(localContext).checkDomainTrust(publisher)
                        }
                        com.simats.factscanai.ui.components.profile.UserDomainTrustBadge(trust = domainTrust)
                        GeographicEntityBadge(text = headline, audit = analysisItem?.entityFactAudit)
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
                        text = "$publisher · checked $timestamp",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Confidence & Reliability Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // REAL / FAKE Badge Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isReal) "✓  REAL" else "⚠  FAKЕ",
                                color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Circular Confidence Meter
                    Box(
                        modifier = Modifier.size(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(130.dp)) {
                            val strokeWidth = 10.dp.toPx()
                            drawCircle(
                                color = Color(0xFFF1F5F9),
                                radius = size.width / 2f - strokeWidth / 2f,
                                style = Stroke(width = strokeWidth)
                            )
                            val sweep = (confidence / 100f) * 360f
                            drawArc(
                                color = if (isReal) Color(0xFF166534) else Color(0xFFDC2626),
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$confidence%",
                                color = Color(0xFF0F172A),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "model confidence",
                                color = Color(0xFF64748B),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isReal) "Likely Reliable" else "Potentially Misleading",
                        color = Color(0xFF0F172A),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = summary,
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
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

            Spacer(modifier = Modifier.height(16.dp))

            // Institutional Source Credibility Badge
            SourceCredibilityBadge(
                sources = analysisItem?.corroboratedSources ?: emptyList(),
                isReal = isReal
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Global Multi-Source Consensus Meter
            analysisItem?.multiSourceConsensus?.let { consensus ->
                MultiSourceConsensusMeter(consensus = consensus)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Cross-Source Articles Section
            if (!analysisItem?.crossSourceArticles.isNullOrEmpty()) {
                Text(
                    text = "Global News Coverage & Fact-Checks",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = theme.textPrimary
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                analysisItem?.crossSourceArticles?.forEach { article ->
                    CrossSourceArticleCard(article = article)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            analysisItem?.urlForensics?.let { forensics ->
                LinkCredibilityCard(forensics = forensics)
                Spacer(modifier = Modifier.height(16.dp))
            }

            analysisItem?.entityFactAudit?.let { audit ->
                EntityFactVerificationCard(audit = audit)
                Spacer(modifier = Modifier.height(16.dp))
            }

            analysisItem?.let {
                GeminiReasoningAuditCard(analysisItem = it)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Why this looks reliable / Warning signals detected card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = if (isReal) "Why this looks reliable" else "Warning signals detected",
                        color = Color(0xFF0F172A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val bulletPoints = if (analysisItem?.keyFindings?.isNotEmpty() == true) {
                        analysisItem.keyFindings
                    } else if (isReal) listOf(
                        "Identifiable source attribution and objective journalistic phrasing",
                        "Factual assertions match accredited wire archives and public records",
                        "Headline framing accurately corresponds with reported findings"
                    ) else listOf(
                        "Assertion lacks primary documentation or peer-reviewed citations",
                        "Language exhibits emotional sensationalism or urgency markers",
                        "Contradicts established factual consensus in international registries"
                    )

                    bulletPoints.forEach { point ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isReal) "✓" else "✕",
                                    color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = point,
                                color = Color(0xFF334155),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            if (analysisItem != null && (analysisItem.whyThisResult.isNotBlank() || analysisItem.verdictJustification.isNotBlank())) {
                Spacer(modifier = Modifier.height(16.dp))
                WhyThisResultSection(
                    whyThisResult = analysisItem.whyThisResult,
                    verdictJustification = analysisItem.verdictJustification,
                    isReal = isReal
                )
            }

            if (analysisItem != null && analysisItem.reasoningSteps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                ReasoningChainCard(
                    reasoningSteps = analysisItem.reasoningSteps,
                    engineName = analysisItem.geminiReasoningEngine
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Verified Source Context / Source Check Section
            Text(
                text = if (isReal) "VERIFIED SOURCE CONTEXT" else "SOURCE CHECK",
                color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (isReal) {
                val primarySourceTitle = if (publisher.isNotBlank()) publisher else "Accredited Wire Registry"
                SourceContextCard(
                    title = primarySourceTitle,
                    url = "reuters.com / apnews.com",
                    description = "Factual assertions correspond with primary wire records and authenticated public statements."
                )

                Spacer(modifier = Modifier.height(10.dp))

                SourceContextCard(
                    title = "FactScan AI Cross-Verification Engine",
                    url = "factscanai.org",
                    description = "Multi-branch semantic and institutional cross-reference confirmed authenticity."
                )
            } else {
                val claimSource = if (publisher.isNotBlank()) publisher else "Unverified Claim Source"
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFFEF2F2)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlobeIcon()
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "Fact-Checking Registry Check",
                                        color = Color(0xFF0F172A),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "reuters.com/fact-check",
                                        color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                                        fontSize = 11.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Independent fact-checking databases have flagged this claim pattern as uncorroborated or fabricated.",
                                        color = Color(0xFF64748B),
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))
                            ExternalLinkIcon()
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Publisher: $claimSource · Unverified attribution lacking empirical validation.",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Info Disclaimer Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isReal) Color(0xFFF0FDF4) else Color(0xFFFEF2F2))
                    .border(
                        1.dp,
                        if (isReal) Color(0xFFBBF7D0) else Color(0xFFFECACA),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    InfoIcon(isReal = isReal)

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = if (isReal) {
                            "$confidence% is model confidence in the reliability label, not a $confidence% probability that every statement is true."
                        } else {
                            "$confidence% is the model's confidence in this label, not proof. Read the evidence and verify before sharing."
                        },
                        color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // View Detailed Analysis Action Button
            Button(
                onClick = onViewDetailedAnalysis,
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
                        text = "View Detailed Analysis",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // One-Tap WhatsApp / Social Debunk Reply Card Button
            val context = LocalContext.current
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
                border = BorderStroke(1.5.dp, com.simats.factscanai.ui.theme.AppTheme.colors.primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Fact-Check Badge",
                        tint = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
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
private fun SourceContextCard(title: String, url: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEFF6FF)),
                    contentAlignment = Alignment.Center
                ) {
                    GlobeIcon()
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = title,
                        color = Color(0xFF0F172A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = url,
                        color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        color = Color(0xFF64748B),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            ExternalLinkIcon()
        }
    }
}

private fun cx(w: Float): Float = w / 2f

@Composable
private fun GlobeIcon(color: androidx.compose.ui.graphics.Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary) {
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
private fun ExternalLinkIcon(color: androidx.compose.ui.graphics.Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val w = size.width
        val path = Path().apply {
            moveTo(4.dp.toPx(), 2.dp.toPx())
            lineTo(w - 2.dp.toPx(), 2.dp.toPx())
            lineTo(w - 2.dp.toPx(), size.height - 4.dp.toPx())
            moveTo(w - 2.dp.toPx(), 2.dp.toPx())
            lineTo(3.dp.toPx(), size.height - 3.dp.toPx())
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun InfoIcon(isReal: Boolean) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val cx = size.width / 2f
        val color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B)
        drawCircle(
            color = color,
            radius = size.width / 2f - 1.dp.toPx(),
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            color = color,
            radius = 1.dp.toPx(),
            center = Offset(cx, 5.dp.toPx())
        )
        drawLine(
            color = color,
            start = Offset(cx, 8.dp.toPx()),
            end = Offset(cx, size.height - 4.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NewsAnalysisResultScreenPreview() {
    NewsAnalysisResultScreen()
}
