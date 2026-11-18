package com.simats.factscanai.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplitScreenFakeNewsAnimation(
    modifier: Modifier = Modifier,
    headlineText: String = "Headline Content Verification",
    isFakeNews: Boolean = true,
    confidenceScore: Int = 91,
    onCloseClick: (() -> Unit)? = null
) {
    var scanStep by remember { mutableIntStateOf(0) } // 0: Idle, 1: Scanning Claim, 2: Extracting Flags, 3: Neural Cross-Ref, 4: Verified Verdict
    var isPlaying by remember { mutableStateOf(false) }

    // Infinite laser and pulse transitions (only animated during active playback to preserve 120fps)
    val infiniteTransition = rememberInfiniteTransition(label = "split_scan")
    val laserY by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "laser_y"
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    val pulseAlpha by if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
    } else {
        remember { mutableFloatStateOf(0.6f) }
    }

    // Animated score gauge
    val animatedConfidence by animateFloatAsState(
        targetValue = if (scanStep >= 3) confidenceScore.toFloat() else 0f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "confidence_score"
    )

    // Automated scanning sequence
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            scanStep = 1
            delay(1200)
            scanStep = 2
            delay(1300)
            scanStep = 3
            delay(1400)
            scanStep = 4
            isPlaying = false
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Top Header: Title + Mode Toggle + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) Color(0xFFEF4444) else Color(0xFF10B981))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SPLIT-SCREEN AI DETECTOR",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }

                if (onCloseClick != null) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF334155))
                            .clickable { onCloseClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "✕", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Split View Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF020617))
            ) {
                // Top Pane: Claim Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1010))
                        .padding(14.dp)
                ) {
                    UnverifiedClaimPane(
                        headline = headlineText,
                        laserY = { laserY },
                        pulseAlpha = { pulseAlpha },
                        scanStep = scanStep,
                        isFakeNews = isFakeNews
                    )
                }

                // Center Horizontal Split Beam
                SplitDividerBeam(
                    pulseAlpha = { pulseAlpha }
                )

                // Bottom Pane: Verified Fact Registry
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF062319))
                        .padding(14.dp)
                ) {
                    VerifiedFactPane(
                        confidence = animatedConfidence.toInt(),
                        scanStep = scanStep,
                        isFakeNews = isFakeNews
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Status Step Narrative Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (scanStep) {
                                1 -> "1/4 Scanning Claim Syntax & Sentiment..."
                                2 -> "2/4 Isolating Suspicious Claims & Keywords..."
                                3 -> "3/4 Cross-Referencing Official Web Registries..."
                                4 -> if (isFakeNews) "4/4 ⚠️ FAKE NEWS ISOLATED WITH HIGH CONFIDENCE" else "4/4 ✓ VERIFIED AUTHENTIC NEWS STORY"
                                else -> "Ready to play fake news detection scan"
                            },
                            color = when (scanStep) {
                                4 -> if (isFakeNews) Color(0xFFFCA5A5) else Color(0xFF86EFAC)
                                else -> Color(0xFF38BDF8)
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            isPlaying = true
                        },
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPlaying) Color(0xFF475569) else Color(0xFF2563EB)
                        ),
                        enabled = !isPlaying
                    ) {
                        Text(
                            text = if (isPlaying) "Scanning..." else "▶ Play Scan",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnverifiedClaimPane(
    headline: String,
    laserY: () -> Float,
    pulseAlpha: () -> Float,
    scanStep: Int,
    isFakeNews: Boolean
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔴 CLAIM INPUT SIDE",
                    color = Color(0xFFEF4444),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF7F1D1D))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = "UNVERIFIED", color = Color(0xFFFCA5A5), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "\"$headline\"",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Suspicious flags highlights
            if (scanStep >= 2) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isFakeNews) {
                        FlagTag(text = "⚠️ Sensational Phrase: 'Earth go dark'", color = Color(0xFFF87171))
                        FlagTag(text = "⚠️ Uncited Source: No official release", color = Color(0xFFFBBF24))
                    } else {
                        FlagTag(text = "✓ Verified Publisher Domain", color = Color(0xFF34D399))
                        FlagTag(text = "✓ Official Institutional Attribution", color = Color(0xFF60A5FA))
                    }
                }
            }
        }

        // Animated Laser Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val y = size.height * laserY()
            val alpha = pulseAlpha()
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFEF4444).copy(alpha = alpha),
                        Color(0xFFF87171),
                        Color(0xFFEF4444).copy(alpha = alpha),
                        Color.Transparent
                    )
                ),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}

@Composable
private fun VerifiedFactPane(
    confidence: Int,
    scanStep: Int,
    isFakeNews: Boolean
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🟢 FACT REGISTRY SIDE",
                color = Color(0xFF10B981),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isFakeNews) Color(0xFF7F1D1D) else Color(0xFF065F46))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isFakeNews) "HOAX DETECTED" else "REAL NEWS",
                    color = if (isFakeNews) Color(0xFFFCA5A5) else Color(0xFFA7F3D0),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Confidence Arc Meter
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 5.dp.toPx()
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val offset = Offset(stroke / 2f, stroke / 2f)

                    drawArc(
                        color = Color(0xFF1E293B),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = offset,
                        size = arcSize,
                        style = Stroke(width = stroke)
                    )

                    val sweep = (confidence / 100f) * 360f
                    drawArc(
                        color = if (isFakeNews) Color(0xFFEF4444) else Color(0xFF10B981),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = offset,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }

                Text(
                    text = "$confidence%",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = if (scanStep < 3) "Awaiting Neural Cross-Ref..." else if (isFakeNews) "Fake News Debunked" else "Cross-Corroborated",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isFakeNews) "Debunked: Uncorroborated assertion contradicted by factual registries" else "Corroborated: Adheres to verified news wire archives",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (scanStep >= 3) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FlagTag(text = if (isFakeNews) "✕ Refuted by primary official registries" else "✓ Corroborated across news registries", color = if (isFakeNews) Color(0xFFF87171) else Color(0xFF34D399))
                FlagTag(text = "✓ Evidence provenance cross-referenced", color = Color(0xFF38BDF8))
            }
        }
    }
}

@Composable
private fun SplitDividerBeam(
    pulseAlpha: () -> Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .background(Color(0xFF0F172A)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                color = Color(0xFF38BDF8).copy(alpha = pulseAlpha()),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 2.dp.toPx()
            )
        }

        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color(0xFF2563EB)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "⚡", fontSize = 9.sp)
        }
    }
}

@Composable
private fun FlagTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
