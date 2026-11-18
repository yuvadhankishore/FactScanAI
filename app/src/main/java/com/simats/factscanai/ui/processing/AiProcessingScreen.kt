package com.simats.factscanai.ui.processing

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
import com.simats.factscanai.ui.components.ShimmerFactCheckPlaceholder
import com.simats.factscanai.ui.components.triggerFakeNewsAlertHaptic
import kotlinx.coroutines.delay

@Composable
fun AiProcessingScreen(
    analysisItem: AnalysisItem? = null,
    onBackClick: () -> Unit = {},
    onProcessingFinished: (AnalysisItem) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    var progressStep by remember { mutableIntStateOf(1) } // 1 to 5 steps

    val progressPercent = when (progressStep) {
        1 -> 20f
        2 -> 45f
        3 -> 68f
        4 -> 88f
        else -> 100f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progressPercent,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "progress_anim"
    )

    // Automatically simulate AI pipeline processing steps
    LaunchedEffect(Unit) {
        delay(900)
        progressStep = 2
        delay(1100)
        progressStep = 3
        delay(1200)
        progressStep = 4
        delay(1200)
        progressStep = 5
        delay(900)

        triggerFakeNewsAlertHaptic(haptic)

        // Complete AI Response with real item or dynamic offline analysis
        val resultItem = analysisItem ?: run {
            val evaluated = com.simats.factscanai.data.local.OfflineFactCheckEngine.evaluateOffline(
                "Uploaded news document for fact analysis",
                "DOCUMENT_UPLOAD"
            )
            AnalysisItem(
                id = evaluated.id.toString(),
                publisher = evaluated.publisher,
                headline = evaluated.headline,
                isReal = evaluated.isReal,
                confidence = evaluated.confidence,
                timestamp = evaluated.timestamp,
                summary = evaluated.summary
            )
        }
        onProcessingFinished(resultItem)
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

            // Top Bar: Back Button + Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                    text = "Analysis in progress",
                    color = Color(0xFF1E293B),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Hero Scanning Canvas Graphic Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A162B)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AiScanningDocumentGraphic()
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Headline
            Text(
                text = "FactScan AI is analyzing...",
                color = Color(0xFF0F172A),
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Reading beyond the headline. This usually takes less than 20 seconds.",
                color = Color(0xFF64748B),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Progress Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${animatedProgress.toInt()}% complete",
                    color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (progressStep >= 5) "Finishing up..." else "About ${(6 - progressStep)} seconds left",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress Bar Track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress / 100f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(com.simats.factscanai.ui.theme.AppTheme.colors.primary)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // AI Pipeline Processing Steps Checklist
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                PipelineStepItem(
                    stepNumber = 1,
                    title = "Text preprocessing",
                    description = "Cleaned and segmented",
                    currentStep = progressStep
                )

                PipelineStepItem(
                    stepNumber = 2,
                    title = "Feature extraction",
                    description = "Language signals identified",
                    currentStep = progressStep
                )

                PipelineStepItem(
                    stepNumber = 3,
                    title = "NLP analysis",
                    description = "Context and tone assessed",
                    currentStep = progressStep
                )

                PipelineStepItem(
                    stepNumber = 4,
                    title = "Machine learning prediction",
                    description = if (progressStep >= 4) "Evaluating reliability signals" else "Pending...",
                    currentStep = progressStep
                )

                PipelineStepItem(
                    stepNumber = 5,
                    title = "Fact verification",
                    description = if (progressStep >= 5) "Verified claims against sources" else "Compare claims with sources",
                    currentStep = progressStep
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Elegant Shimmer Loading Placeholder Card
            ShimmerFactCheckPlaceholder()

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom Note
            Text(
                text = "AI results are a starting point. Evidence matters most.",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PipelineStepItem(
    stepNumber: Int,
    title: String,
    description: String,
    currentStep: Int,
    accentColor: androidx.compose.ui.graphics.Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary
) {
    val isCompleted = currentStep > stepNumber
    val isActive = currentStep == stepNumber

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Step Icon Circle
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isCompleted -> Color(0xFFDCFCE7)
                        isActive -> Color(0xFFEFF6FF)
                        else -> Color(0xFFF1F5F9)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                isCompleted -> {
                    // Green Checkmark
                    Canvas(modifier = Modifier.size(14.dp)) {
                        val path = Path().apply {
                            moveTo(2.dp.toPx(), 7.dp.toPx())
                            lineTo(5.dp.toPx(), 10.dp.toPx())
                            lineTo(12.dp.toPx(), 3.dp.toPx())
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF166534),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                isActive -> {
                    // Active Loading Spinner Circle
                    Canvas(modifier = Modifier.size(16.dp)) {
                        drawArc(
                            color = accentColor,
                            startAngle = 0f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                else -> {
                    // Inactive Dot Circle
                    Canvas(modifier = Modifier.size(14.dp)) {
                        drawCircle(
                            color = Color(0xFFCBD5E1),
                            radius = 6.dp.toPx(),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                color = if (isActive || isCompleted) Color(0xFF0F172A) else Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = description,
                color = if (isActive) accentColor else Color(0xFF64748B),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun AiScanningDocumentGraphic() {
    Canvas(modifier = Modifier.size(160.dp, 120.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Glowing orbital rings
        drawCircle(
            color = Color(0xFF00E5FF),
            radius = 55.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // 3D Glass Document Frame
        val docW = 60.dp.toPx()
        val docH = 75.dp.toPx()
        val docLeft = cx - (docW / 2f)
        val docTop = cy - (docH / 2f)

        drawRoundRect(
            color = Color(0x3300E5FF),
            topLeft = Offset(docLeft, docTop),
            size = Size(docW, docH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )

        drawRoundRect(
            color = Color(0xFF00E5FF),
            topLeft = Offset(docLeft, docTop),
            size = Size(docW, docH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )

        // Document Text Lines
        for (i in 0..3) {
            val lineY = docTop + 18.dp.toPx() + (i * 12.dp.toPx())
            val lineW = if (i == 3) docW * 0.5f else docW * 0.72f
            drawRoundRect(
                color = Color(0xFF00E5FF),
                topLeft = Offset(docLeft + 10.dp.toPx(), lineY),
                size = Size(lineW, 3.dp.toPx()),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
        }

        // Horizontal Scanning Beam Line
        drawLine(
            color = Color(0xFF00E5FF),
            start = Offset(cx - 65.dp.toPx(), cy),
            end = Offset(cx + 65.dp.toPx(), cy),
            strokeWidth = 2.dp.toPx()
        )
        drawCircle(color = Color.White, radius = 4.dp.toPx(), center = Offset(cx + 40.dp.toPx(), cy))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AiProcessingScreenPreview() {
    AiProcessingScreen()
}
