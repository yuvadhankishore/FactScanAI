package com.simats.factscanai.ui.onboarding

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.ui.splash.FactScanLogoIcon
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

data class OnboardingPageData(
    val tagline: String,
    val title: String,
    val description: String,
    val pageType: OnboardingPageType
)

enum class OnboardingPageType {
    DETECT,
    AI_SCAN,
    VERIFIED_RESULTS
}

val onboardingPages = listOf(
    OnboardingPageData(
        tagline = "CLARITY, NOT GUESSWORK",
        title = "Detect Fake News\nInstantly",
        description = "Pause the scroll. Analyze suspicious news in seconds and see the signals behind the story.",
        pageType = OnboardingPageType.DETECT
    ),
    OnboardingPageData(
        tagline = "POWERED BY ADVANCED AI",
        title = "Real-Time Fact\nVerification",
        description = "Cross-reference articles against trusted global sources with deep-learning credibility analysis.",
        pageType = OnboardingPageType.AI_SCAN
    ),
    OnboardingPageData(
        tagline = "CLARITY, NOT GUESSWORK",
        title = "Know Before You\nShare",
        description = "Compare claims with trusted sources. Clear confidence scores guide your next step—AI predictions are signals, not proof.",
        pageType = OnboardingPageType.VERIFIED_RESULTS
    )
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A11))
    ) {
        // Ambient Radial Blue Glows matching Splash Screen
        OnboardingAmbientGlows()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header: Logo + App Name (Left) | Skip (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFF0284C7), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FactScanLogoIcon(modifier = Modifier.size(22.dp))
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "FactScan ",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "AI",
                            color = Color(0xFF38BDF8),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Text(
                    text = "Skip",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onFinishOnboarding() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Middle Horizontal Pager Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
            ) { page ->
                val pageData = onboardingPages[page]
                OnboardingPageContent(pageData = pageData)
            }

            // Bottom Control Bar: Page Indicators + Next/Get Started Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    repeat(onboardingPages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        val width by animateDpAsState(
                            targetValue = if (isSelected) 28.dp else 8.dp,
                            label = "indicator_width"
                        )
                        val color = if (isSelected) Color(0xFF38BDF8) else Color(0xFF1E293B)

                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }

                // Next / Get Started Action Button
                val isLastPage = pagerState.currentPage == onboardingPages.size - 1

                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinishOnboarding()
                        } else {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(27.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF2563EB),
                                        Color(0xFF0284C7),
                                        Color(0xFF38BDF8)
                                    )
                                )
                            )
                            .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.5f), RoundedCornerShape(27.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isLastPage) "Get Started" else "Next",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "→",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingAmbientGlows() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val gridSpacing = 32.dp.toPx()
        for (x in 0..(size.width / gridSpacing).toInt()) {
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.12f),
                start = Offset(x * gridSpacing, 0f),
                end = Offset(x * gridSpacing, size.height),
                strokeWidth = 1.dp.toPx()
            )
        }
        for (y in 0..(size.height / gridSpacing).toInt()) {
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.12f),
                start = Offset(0f, y * gridSpacing),
                end = Offset(size.width, y * gridSpacing),
                strokeWidth = 1.dp.toPx()
            )
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0369A1).copy(alpha = 0.28f),
                    Color(0xFF0284C7).copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.15f, size.height * 0.2f),
                radius = size.width * 0.85f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF7C3AED).copy(alpha = 0.18f),
                    Color(0xFF0EA5E9).copy(alpha = 0.20f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, size.height * 0.8f),
                radius = size.width * 0.85f
            )
        )
    }
}

@Composable
private fun OnboardingPageContent(pageData: OnboardingPageData) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Top Graphic Illustration Card with AI Generated Style Dark Glassmorphic Theme
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.15f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D182A),
                            Color(0xFF070E1B)
                        )
                    )
                )
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF38BDF8).copy(alpha = 0.5f),
                                Color(0xFF1E293B),
                                Color(0xFF0284C7).copy(alpha = 0.3f)
                            )
                        )
                    ),
                    RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            when (pageData.pageType) {
                OnboardingPageType.DETECT -> DetectIllustrationGraphic()
                OnboardingPageType.AI_SCAN -> AiScanIllustrationGraphic()
                OnboardingPageType.VERIFIED_RESULTS -> VerifiedResultsIllustrationGraphic()
            }
        }

        // Text Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Tagline Label
            Text(
                text = pageData.tagline,
                color = Color(0xFF38BDF8),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Main Headline
            Text(
                text = pageData.title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Description Paragraph
            Text(
                text = pageData.description,
                color = Color(0xFF94A3B8),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun DetectIllustrationGraphic() {
    val infiniteTransition = rememberInfiniteTransition(label = "detect_anim")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val scanYProgress by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_y"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val centerY = h / 2f

        // 1. AI Matrix Tech Grid Background
        val gridSpacing = 24.dp.toPx()
        for (x in 0..(w / gridSpacing).toInt()) {
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.3f),
                start = Offset(x * gridSpacing, 0f),
                end = Offset(x * gridSpacing, h),
                strokeWidth = 1.dp.toPx()
            )
        }
        for (y in 0..(h / gridSpacing).toInt()) {
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.3f),
                start = Offset(0f, y * gridSpacing),
                end = Offset(w, y * gridSpacing),
                strokeWidth = 1.dp.toPx()
            )
        }

        // 2. Ambient AI Backlight Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0284C7).copy(alpha = 0.35f * pulseAlpha),
                    Color(0xFF0EA5E9).copy(alpha = 0.15f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY),
                radius = w * 0.45f
            )
        )

        // 3. Futuristic Cyber Phone Frame
        val phoneW = w * 0.44f
        val phoneH = h * 0.68f
        val phoneLeft = centerX - (phoneW / 2f)
        val phoneTop = centerY - (phoneH / 2f)

        // Glowing outer border
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0F172A))
            ),
            topLeft = Offset(phoneLeft, phoneTop),
            size = Size(phoneW, phoneH),
            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
            style = Stroke(width = 2.5.dp.toPx())
        )

        // Screen background
        drawRoundRect(
            color = Color(0xFF070E1B),
            topLeft = Offset(phoneLeft + 2.dp.toPx(), phoneTop + 2.dp.toPx()),
            size = Size(phoneW - 4.dp.toPx(), phoneH - 4.dp.toPx()),
            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
        )

        // Article skeletal cards
        val cardW = phoneW * 0.82f
        val cardLeft = centerX - (cardW / 2f)

        // Card 1: Normal News Header
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(cardLeft, phoneTop + 20.dp.toPx()),
            size = Size(cardW, 36.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF38BDF8).copy(alpha = 0.6f),
            topLeft = Offset(cardLeft + 10.dp.toPx(), phoneTop + 30.dp.toPx()),
            size = Size(cardW * 0.6f, 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )

        // Card 2: Fake News Alert Box being analyzed
        val alertW = phoneW * 0.92f
        val alertH = 68.dp.toPx()
        val alertLeft = centerX - (alertW / 2f)
        val alertTop = centerY - 18.dp.toPx()

        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF2A0A0A), Color(0xFF1E1010))
            ),
            topLeft = Offset(alertLeft, alertTop),
            size = Size(alertW, alertH),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFFEF4444).copy(alpha = pulseAlpha),
            topLeft = Offset(alertLeft, alertTop),
            size = Size(alertW, alertH),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Red Warning Triangle Icon
        val triPath = Path().apply {
            moveTo(alertLeft + 14.dp.toPx(), alertTop + alertH - 18.dp.toPx())
            lineTo(alertLeft + 30.dp.toPx(), alertTop + alertH - 18.dp.toPx())
            lineTo(alertLeft + 22.dp.toPx(), alertTop + 16.dp.toPx())
            close()
        }
        drawPath(path = triPath, color = Color(0xFFEF4444))

        // Red Misinformation Text bar
        drawRoundRect(
            color = Color(0xFF991B1B),
            topLeft = Offset(alertLeft + 36.dp.toPx(), alertTop + 20.dp.toPx()),
            size = Size(alertW - 46.dp.toPx(), 12.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFFEF4444).copy(alpha = 0.7f),
            topLeft = Offset(alertLeft + 36.dp.toPx(), alertTop + 38.dp.toPx()),
            size = Size(alertW - 60.dp.toPx(), 8.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )

        // Card 3: Lower Article
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(cardLeft, phoneTop + phoneH - 52.dp.toPx()),
            size = Size(cardW, 36.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )

        // 4. Moving AI Laser Scanner Line
        val currentScanY = phoneTop + (phoneH * scanYProgress)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFF00E5FF).copy(alpha = 0.9f),
                    Color(0xFF38BDF8),
                    Color(0xFF00E5FF).copy(alpha = 0.9f),
                    Color.Transparent
                )
            ),
            start = Offset(phoneLeft - 10.dp.toPx(), currentScanY),
            end = Offset(phoneLeft + phoneW + 10.dp.toPx(), currentScanY),
            strokeWidth = 3.dp.toPx()
        )

        // Laser beam glow
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF00E5FF).copy(alpha = 0.25f),
                    Color.Transparent
                )
            ),
            topLeft = Offset(phoneLeft, currentScanY - 15.dp.toPx()),
            size = Size(phoneW, 15.dp.toPx())
        )

        // 5. Floating AI Holographic Lens (Magnifying Check Glass)
        val magX = centerX + 32.dp.toPx()
        val magY = centerY - 2.dp.toPx()
        val magRadius = 34.dp.toPx()

        // Outer neon aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0284C7).copy(alpha = 0.6f), Color.Transparent),
                center = Offset(magX, magY),
                radius = magRadius * 1.6f
            )
        )
        // Lens glass body
        drawCircle(
            color = Color(0xEE0B132B),
            radius = magRadius,
            center = Offset(magX, magY)
        )
        // Lens cyan border
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(Color(0xFF00E5FF), Color(0xFF38BDF8), Color(0xFF10B981), Color(0xFF00E5FF))
            ),
            radius = magRadius,
            center = Offset(magX, magY),
            style = Stroke(width = 3.5.dp.toPx())
        )

        // Magnifier Handle
        drawLine(
            color = Color(0xFF38BDF8),
            start = Offset(magX + magRadius * 0.7f, magY + magRadius * 0.7f),
            end = Offset(magX + magRadius * 1.45f, magY + magRadius * 1.45f),
            strokeWidth = 5.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Emerald AI Checkmark Inside Lens
        val checkPath = Path().apply {
            moveTo(magX - 13.dp.toPx(), magY)
            lineTo(magX - 3.dp.toPx(), magY + 10.dp.toPx())
            lineTo(magX + 13.dp.toPx(), magY - 9.dp.toPx())
        }
        drawPath(
            path = checkPath,
            color = Color(0xFF10B981),
            style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // 6. Neural Network Synapse Nodes (Floating left & right)
        val nodeLeft1 = Offset(centerX - phoneW * 0.75f, centerY - 25.dp.toPx())
        val nodeLeft2 = Offset(centerX - phoneW * 0.88f, centerY + 20.dp.toPx())
        drawLine(color = Color(0xFFEF4444).copy(alpha = 0.5f), start = nodeLeft1, end = Offset(alertLeft, alertTop + 20.dp.toPx()), strokeWidth = 1.5.dp.toPx())
        drawLine(color = Color(0xFFEF4444).copy(alpha = 0.5f), start = nodeLeft2, end = Offset(alertLeft, alertTop + 45.dp.toPx()), strokeWidth = 1.5.dp.toPx())

        drawCircle(color = Color(0xFFEF4444), radius = 5.dp.toPx(), center = nodeLeft1)
        drawCircle(color = Color(0xFFF87171), radius = 3.5.dp.toPx(), center = nodeLeft2)

        val nodeRight1 = Offset(centerX + phoneW * 0.78f, centerY - 22.dp.toPx())
        val nodeRight2 = Offset(centerX + phoneW * 0.88f, centerY + 25.dp.toPx())
        drawLine(color = Color(0xFF10B981).copy(alpha = 0.6f), start = Offset(magX + magRadius, magY), end = nodeRight1, strokeWidth = 1.5.dp.toPx())
        drawLine(color = Color(0xFF38BDF8).copy(alpha = 0.6f), start = Offset(magX + magRadius * 0.7f, magY + magRadius), end = nodeRight2, strokeWidth = 1.5.dp.toPx())

        drawCircle(color = Color(0xFF10B981), radius = 5.5.dp.toPx(), center = nodeRight1)
        drawCircle(color = Color(0xFF38BDF8), radius = 4.dp.toPx(), center = nodeRight2)
    }
}

@Composable
private fun AiScanIllustrationGraphic() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_anim")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val centerY = h / 2f

        // Tech grid lines
        val gridSpacing = 24.dp.toPx()
        for (x in 0..(w / gridSpacing).toInt()) {
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.25f),
                start = Offset(x * gridSpacing, 0f),
                end = Offset(x * gridSpacing, h),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Ambient AI Core Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0284C7).copy(alpha = 0.45f),
                    Color(0xFF0369A1).copy(alpha = 0.15f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY),
                radius = w * 0.45f
            )
        )

        // Radar Scanning Ring Outer
        val outerRadius = 82.dp.toPx()
        drawCircle(
            color = Color(0xFF1E293B),
            radius = outerRadius,
            center = Offset(centerX, centerY),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Orbiting Ring 1 (Dashed Cyan)
        drawCircle(
            color = Color(0xFF38BDF8),
            radius = outerRadius,
            center = Offset(centerX, centerY),
            style = Stroke(
                width = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), rotationAngle)
            )
        )

        // Orbiting Ring 2 (Dashed Violet)
        drawCircle(
            color = Color(0xFF8B5CF6),
            radius = outerRadius * 0.72f,
            center = Offset(centerX, centerY),
            style = Stroke(
                width = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 12f), -rotationAngle * 1.5f)
            )
        )

        // Central Shield & Neural Brain Core
        val shieldW = 80.dp.toPx()
        val shieldH = 98.dp.toPx()
        val shieldPath = Path().apply {
            moveTo(centerX - shieldW / 2f, centerY - shieldH / 2f)
            lineTo(centerX + shieldW / 2f, centerY - shieldH / 2f)
            lineTo(centerX + shieldW / 2f, centerY)
            cubicTo(
                centerX + shieldW / 2f, centerY + shieldH * 0.4f,
                centerX, centerY + shieldH / 2f,
                centerX, centerY + shieldH / 2f
            )
            cubicTo(
                centerX, centerY + shieldH / 2f,
                centerX - shieldW / 2f, centerY + shieldH * 0.4f,
                centerX - shieldW / 2f, centerY
            )
            close()
        }

        drawPath(path = shieldPath, color = Color(0xFF0B132B))
        drawPath(
            path = shieldPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF00E5FF), Color(0xFF38BDF8), Color(0xFF8B5CF6))
            ),
            style = Stroke(width = 3.dp.toPx())
        )

        // Inner Checkmark in Shield
        val checkPath = Path().apply {
            moveTo(centerX - 16.dp.toPx(), centerY - 2.dp.toPx())
            lineTo(centerX - 4.dp.toPx(), centerY + 10.dp.toPx())
            lineTo(centerX + 16.dp.toPx(), centerY - 12.dp.toPx())
        }
        drawPath(
            path = checkPath,
            color = Color(0xFF10B981),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Orbiting Satellite Data Nodes
        val nodeCount = 4
        val orbitR = outerRadius * 1.15f
        for (i in 0 until nodeCount) {
            val angleDeg = (rotationAngle + i * (360f / nodeCount))
            val angleRad = Math.toRadians(angleDeg.toDouble())
            val nx = centerX + (orbitR * cos(angleRad)).toFloat()
            val ny = centerY + (orbitR * sin(angleRad)).toFloat()

            drawLine(
                color = Color(0xFF00E5FF).copy(alpha = 0.4f),
                start = Offset(centerX, centerY),
                end = Offset(nx, ny),
                strokeWidth = 1.dp.toPx()
            )

            drawCircle(
                color = if (i % 2 == 0) Color(0xFF00E5FF) else Color(0xFF10B981),
                radius = 6.dp.toPx(),
                center = Offset(nx, ny)
            )
            drawCircle(
                color = Color.White,
                radius = 2.5.dp.toPx(),
                center = Offset(nx, ny)
            )
        }

        // Radar Scan Beam Line radiating from center
        val beamRad = Math.toRadians(rotationAngle.toDouble())
        val beamEndX = centerX + (outerRadius * 1.2f * cos(beamRad)).toFloat()
        val beamEndY = centerY + (outerRadius * 1.2f * sin(beamRad)).toFloat()
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF00E5FF), Color.Transparent)
            ),
            start = Offset(centerX, centerY),
            end = Offset(beamEndX, beamEndY),
            strokeWidth = 2.5.dp.toPx()
        )
    }
}

@Composable
private fun VerifiedResultsIllustrationGraphic() {
    val infiniteTransition = rememberInfiniteTransition(label = "verified_anim")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val centerY = h / 2f

        // Grid background
        val gridSpacing = 24.dp.toPx()
        for (x in 0..(w / gridSpacing).toInt()) {
            drawLine(
                color = Color(0xFF1E293B).copy(alpha = 0.25f),
                start = Offset(x * gridSpacing, 0f),
                end = Offset(x * gridSpacing, h),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Ambient Background Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF059669).copy(alpha = 0.35f * pulseGlow),
                    Color(0xFF0284C7).copy(alpha = 0.20f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY),
                radius = w * 0.48f
            )
        )

        // Main AI Verified Results Card Frame
        val cardW = w * 0.72f
        val cardH = h * 0.62f
        val cardLeft = centerX - (cardW / 2f) - 10.dp.toPx()
        val cardTop = centerY - (cardH / 2f) - 10.dp.toPx()

        // Card Container
        drawRoundRect(
            color = Color(0xFF0B132B),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFF0284C7))
            ),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )

        // Top Publisher Icon
        val iconX = cardLeft + 16.dp.toPx()
        val iconY = cardTop + 16.dp.toPx()
        val iconSize = 22.dp.toPx()

        drawRoundRect(
            color = Color(0xFF10B981),
            topLeft = Offset(iconX, iconY),
            size = Size(iconSize, iconSize),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )

        // White checkmark inside publisher icon
        val miniCheck = Path().apply {
            moveTo(iconX + 5.dp.toPx(), iconY + 11.dp.toPx())
            lineTo(iconX + 9.dp.toPx(), iconY + 15.dp.toPx())
            lineTo(iconX + 17.dp.toPx(), iconY + 7.dp.toPx())
        }
        drawPath(path = miniCheck, color = Color.White, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

        // Skeletal Header Lines
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(cardLeft + 48.dp.toPx(), cardTop + 20.dp.toPx()),
            size = Size(cardW * 0.45f, 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF64748B),
            topLeft = Offset(cardLeft + 48.dp.toPx(), cardTop + 30.dp.toPx()),
            size = Size(cardW * 0.3f, 5.dp.toPx()),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
        )

        // Central AI Score Gauge Arc (98% VERIFIED)
        val arcCenterX = cardLeft + cardW * 0.5f
        val arcCenterY = cardTop + cardH * 0.52f
        val arcRadius = 38.dp.toPx()

        // Track Arc (Dark)
        drawArc(
            color = Color(0xFF1E293B),
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(arcCenterX - arcRadius, arcCenterY - arcRadius),
            size = Size(arcRadius * 2, arcRadius * 2),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Progress Arc (Green/Cyan Gradient)
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFF10B981))
            ),
            startAngle = 135f,
            sweepAngle = 270f * 0.98f,
            useCenter = false,
            topLeft = Offset(arcCenterX - arcRadius, arcCenterY - arcRadius),
            size = Size(arcRadius * 2, arcRadius * 2),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Inner Check Mark
        val checkP = Path().apply {
            moveTo(arcCenterX - 10.dp.toPx(), arcCenterY)
            lineTo(arcCenterX - 2.dp.toPx(), arcCenterY + 8.dp.toPx())
            lineTo(arcCenterX + 10.dp.toPx(), arcCenterY - 8.dp.toPx())
        }
        drawPath(path = checkP, color = Color(0xFF10B981), style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))

        // 3D Floating Share Badge (Top Right Overlay)
        val shareX = centerX + 28.dp.toPx()
        val shareY = cardTop + 12.dp.toPx()
        val shareSize = 58.dp.toPx()

        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(shareX, shareY),
            size = Size(shareSize, shareSize),
            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF00E5FF), Color(0xFF8B5CF6))
            ),
            topLeft = Offset(shareX, shareY),
            size = Size(shareSize, shareSize),
            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Share Node graphic
        val sCX = shareX + shareSize / 2f
        val sCY = shareY + shareSize / 2f
        drawLine(color = Color.White, start = Offset(sCX + 9.dp.toPx(), sCY - 9.dp.toPx()), end = Offset(sCX - 9.dp.toPx(), sCY), strokeWidth = 2.dp.toPx())
        drawLine(color = Color.White, start = Offset(sCX + 9.dp.toPx(), sCY + 9.dp.toPx()), end = Offset(sCX - 9.dp.toPx(), sCY), strokeWidth = 2.dp.toPx())

        drawCircle(color = Color(0xFF38BDF8), radius = 5.dp.toPx(), center = Offset(sCX - 9.dp.toPx(), sCY))
        drawCircle(color = Color(0xFFC084FC), radius = 5.dp.toPx(), center = Offset(sCX + 9.dp.toPx(), sCY - 9.dp.toPx()))
        drawCircle(color = Color(0xFF10B981), radius = 5.dp.toPx(), center = Offset(sCX + 9.dp.toPx(), sCY + 9.dp.toPx()))

        // Bottom Verified HUD Badge
        val badgeW = cardW * 0.88f
        val badgeH = 36.dp.toPx()
        val badgeLeft = cardLeft - 8.dp.toPx()
        val badgeTop = cardTop + cardH - 20.dp.toPx()

        drawRoundRect(
            color = Color(0xFF070E1B),
            topLeft = Offset(badgeLeft, badgeTop),
            size = Size(badgeW, badgeH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF10B981),
            topLeft = Offset(badgeLeft, badgeTop),
            size = Size(badgeW, badgeH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Shield icon inside bottom badge
        val shieldX = badgeLeft + 16.dp.toPx()
        val shieldY = badgeTop + 18.dp.toPx()
        val sPath = Path().apply {
            moveTo(shieldX - 6.dp.toPx(), shieldY - 7.dp.toPx())
            lineTo(shieldX + 6.dp.toPx(), shieldY - 7.dp.toPx())
            lineTo(shieldX + 6.dp.toPx(), shieldY)
            cubicTo(
                shieldX + 6.dp.toPx(), shieldY + 6.dp.toPx(),
                shieldX, shieldY + 8.dp.toPx(),
                shieldX, shieldY + 8.dp.toPx()
            )
            cubicTo(
                shieldX, shieldY + 8.dp.toPx(),
                shieldX - 6.dp.toPx(), shieldY + 6.dp.toPx(),
                shieldX - 6.dp.toPx(), shieldY
            )
            close()
        }
        drawPath(path = sPath, color = Color(0xFF10B981), style = Stroke(width = 1.5.dp.toPx()))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreenPreview() {
    OnboardingScreen()
}
