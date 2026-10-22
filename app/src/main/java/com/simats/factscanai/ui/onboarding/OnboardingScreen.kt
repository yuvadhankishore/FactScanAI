package com.simats.factscanai.ui.onboarding

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.ui.splash.FactScanLogoIcon
import kotlinx.coroutines.launch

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
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0369A1).copy(alpha = 0.22f),
                    Color(0xFF0284C7).copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.15f, size.height * 0.2f),
                radius = size.width * 0.85f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0EA5E9).copy(alpha = 0.25f),
                    Color(0xFF0369A1).copy(alpha = 0.10f),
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
        // Top Graphic Illustration Card with Dark Splash Theme
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.15f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0A162B))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(24.dp)),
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
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val centerY = h / 2f

        // Soft background ambient glow shapes
        drawCircle(
            color = Color(0xFF0284C7).copy(alpha = 0.25f),
            radius = w * 0.38f,
            center = Offset(centerX, centerY)
        )

        // 3D Phone Body Frame
        val phoneW = w * 0.42f
        val phoneH = h * 0.65f
        val phoneLeft = centerX - (phoneW / 2f)
        val phoneTop = centerY - (phoneH / 2f)

        // Outer phone shadow/border
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(phoneLeft, phoneTop),
            size = Size(phoneW, phoneH),
            cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
            style = Stroke(width = 3.dp.toPx())
        )

        // Phone screen background
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(phoneLeft + 3.dp.toPx(), phoneTop + 3.dp.toPx()),
            size = Size(phoneW - 6.dp.toPx(), phoneH - 6.dp.toPx()),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
        )

        // News article skeleton lines on phone
        val cardW = phoneW * 0.8f
        val cardLeft = centerX - (cardW / 2f)

        // Article Card 1
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(cardLeft, phoneTop + 24.dp.toPx()),
            size = Size(cardW, 44.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )

        // Misinformation Alert Badge (Center overlay card)
        val alertCardW = phoneW * 0.95f
        val alertCardH = 68.dp.toPx()
        val alertLeft = centerX - (alertCardW / 2f)
        val alertTop = centerY - (alertCardH / 2f) - 10.dp.toPx()

        drawRoundRect(
            color = Color(0xFF1E1010),
            topLeft = Offset(alertLeft, alertTop),
            size = Size(alertCardW, alertCardH),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
        )

        // Red Warning Triangle
        val triPath = Path().apply {
            moveTo(alertLeft + 16.dp.toPx(), alertTop + alertCardH - 18.dp.toPx())
            lineTo(alertLeft + 30.dp.toPx(), alertTop + alertCardH - 18.dp.toPx())
            lineTo(alertLeft + 23.dp.toPx(), alertTop + 16.dp.toPx())
            close()
        }
        drawPath(path = triPath, color = Color(0xFFEF4444))

        // Red MISINFORMATION Stamp box inside alert card
        drawRoundRect(
            color = Color(0xFF7F1D1D),
            topLeft = Offset(alertLeft + 38.dp.toPx(), alertTop + 20.dp.toPx()),
            size = Size(alertCardW - 48.dp.toPx(), 22.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Article Card 2
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(cardLeft, phoneTop + phoneH - 64.dp.toPx()),
            size = Size(cardW, 40.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )

        // Magnifying Glass over Checkmark
        val magX = centerX + 30.dp.toPx()
        val magY = centerY - 5.dp.toPx()
        val magRadius = 32.dp.toPx()

        // Glass Circle Lens
        drawCircle(
            color = Color(0xCC0F172A),
            radius = magRadius,
            center = Offset(magX, magY)
        )
        drawCircle(
            color = Color(0xFF38BDF8),
            radius = magRadius,
            center = Offset(magX, magY),
            style = Stroke(width = 3.5.dp.toPx())
        )

        // Handle
        drawLine(
            color = Color(0xFF38BDF8),
            start = Offset(magX + magRadius * 0.7f, magY + magRadius * 0.7f),
            end = Offset(magX + magRadius * 1.5f, magY + magRadius * 1.5f),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Green Checkmark inside magnifying glass
        val checkPath = Path().apply {
            moveTo(magX - 12.dp.toPx(), magY)
            lineTo(magX - 3.dp.toPx(), magY + 9.dp.toPx())
            lineTo(magX + 12.dp.toPx(), magY - 8.dp.toPx())
        }
        drawPath(
            path = checkPath,
            color = Color(0xFF10B981),
            style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Floating node connection dots (left & right)
        drawCircle(color = Color(0xFFF87171), radius = 5.dp.toPx(), center = Offset(centerX - phoneW * 0.7f, centerY - 20.dp.toPx()))
        drawCircle(color = Color(0xFFF87171), radius = 4.dp.toPx(), center = Offset(centerX - phoneW * 0.85f, centerY + 15.dp.toPx()))

        drawCircle(color = Color(0xFF34D399), radius = 5.dp.toPx(), center = Offset(centerX + phoneW * 0.75f, centerY - 15.dp.toPx()))
        drawCircle(color = Color(0xFF34D399), radius = 4.dp.toPx(), center = Offset(centerX + phoneW * 0.88f, centerY + 20.dp.toPx()))
    }
}

@Composable
private fun AiScanIllustrationGraphic() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val centerY = h / 2f

        // Ambient background glow
        drawCircle(color = Color(0xFF0369A1).copy(alpha = 0.35f), radius = w * 0.38f, center = Offset(centerX, centerY))

        // Shield Center
        val shieldW = 90.dp.toPx()
        val shieldH = 110.dp.toPx()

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

        drawPath(path = shieldPath, color = Color(0xFF0F172A))
        drawPath(
            path = shieldPath,
            color = Color(0xFF38BDF8),
            style = Stroke(width = 3.dp.toPx())
        )

        // AI Scan rings
        drawCircle(
            color = Color(0xFF0284C7),
            radius = 70.dp.toPx(),
            center = Offset(centerX, centerY),
            style = Stroke(width = 2.dp.toPx())
        )

        // Inner Checkmark inside shield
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
    }
}

@Composable
private fun VerifiedResultsIllustrationGraphic() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val centerY = h / 2f

        // Ambient background glow
        drawCircle(color = Color(0xFF0369A1).copy(alpha = 0.35f), radius = w * 0.42f, center = Offset(centerX, centerY))

        // Main News Card Frame
        val cardW = w * 0.72f
        val cardH = h * 0.58f
        val cardLeft = centerX - (cardW / 2f) - 10.dp.toPx()
        val cardTop = centerY - (cardH / 2f) - 15.dp.toPx()

        // Card Body
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Top Header of News Card: Red "D" Icon + THE DAILY SIGNAL
        val iconX = cardLeft + 16.dp.toPx()
        val iconY = cardTop + 16.dp.toPx()
        val iconSize = 22.dp.toPx()

        drawRoundRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(iconX, iconY),
            size = Size(iconSize, iconSize),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )

        // White "D" inside icon
        val dPath = Path().apply {
            moveTo(iconX + 6.dp.toPx(), iconY + 4.dp.toPx())
            lineTo(iconX + 11.dp.toPx(), iconY + 4.dp.toPx())
            cubicTo(
                iconX + 16.dp.toPx(), iconY + 4.dp.toPx(),
                iconX + 16.dp.toPx(), iconY + 18.dp.toPx(),
                iconX + 11.dp.toPx(), iconY + 18.dp.toPx()
            )
            lineTo(iconX + 6.dp.toPx(), iconY + 18.dp.toPx())
            close()
        }
        drawPath(path = dPath, color = Color.White)

        // Skeletal Content Lines
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(cardLeft + 16.dp.toPx(), cardTop + 48.dp.toPx()),
            size = Size(cardW * 0.55f, 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF0284C7),
            topLeft = Offset(cardLeft + 16.dp.toPx(), cardTop + 60.dp.toPx()),
            size = Size(cardW * 0.5f, 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )

        // Network Node Diagram inside news card
        val netX = cardLeft + cardW * 0.65f
        val netY = cardTop + 56.dp.toPx()

        drawLine(color = Color(0xFF334155), start = Offset(netX - 15.dp.toPx(), netY - 10.dp.toPx()), end = Offset(netX, netY), strokeWidth = 2.dp.toPx())
        drawLine(color = Color(0xFF334155), start = Offset(netX + 15.dp.toPx(), netY - 8.dp.toPx()), end = Offset(netX, netY), strokeWidth = 2.dp.toPx())
        drawLine(color = Color(0xFF334155), start = Offset(netX, netY), end = Offset(netX + 8.dp.toPx(), netY + 15.dp.toPx()), strokeWidth = 2.dp.toPx())

        drawCircle(color = Color(0xFF38BDF8), radius = 5.dp.toPx(), center = Offset(netX, netY))
        drawCircle(color = Color(0xFFF59E0B), radius = 4.dp.toPx(), center = Offset(netX - 15.dp.toPx(), netY - 10.dp.toPx()))
        drawCircle(color = Color(0xFF10B981), radius = 4.dp.toPx(), center = Offset(netX + 15.dp.toPx(), netY - 8.dp.toPx()))

        // 3D Floating Share Badge (Top Right)
        val shareX = centerX + 28.dp.toPx()
        val shareY = cardTop + 10.dp.toPx()
        val shareSize = 64.dp.toPx()

        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(shareX, shareY),
            size = Size(shareSize, shareSize),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(shareX, shareY),
            size = Size(shareSize, shareSize),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // 3D Share Node graphic inside purple badge
        val sCenterX = shareX + shareSize / 2f
        val sCenterY = shareY + shareSize / 2f

        drawLine(color = Color.White, start = Offset(sCenterX + 10.dp.toPx(), sCenterY - 10.dp.toPx()), end = Offset(sCenterX - 10.dp.toPx(), sCenterY), strokeWidth = 2.5.dp.toPx())
        drawLine(color = Color.White, start = Offset(sCenterX + 10.dp.toPx(), sCenterY + 10.dp.toPx()), end = Offset(sCenterX - 10.dp.toPx(), sCenterY), strokeWidth = 2.5.dp.toPx())

        drawCircle(color = Color(0xFF38BDF8), radius = 6.dp.toPx(), center = Offset(sCenterX - 10.dp.toPx(), sCenterY))
        drawCircle(color = Color(0xFFC084FC), radius = 6.dp.toPx(), center = Offset(sCenterX + 10.dp.toPx(), sCenterY - 10.dp.toPx()))
        drawCircle(color = Color(0xFF60A5FA), radius = 6.dp.toPx(), center = Offset(sCenterX + 10.dp.toPx(), sCenterY + 10.dp.toPx()))

        // Dark Navy Overlay Badge on Bottom Left
        val badgeW = cardW * 0.85f
        val badgeH = 38.dp.toPx()
        val badgeLeft = cardLeft - 10.dp.toPx()
        val badgeTop = cardTop + cardH - 22.dp.toPx()

        drawRoundRect(
            color = Color(0xFF0A162B),
            topLeft = Offset(badgeLeft, badgeTop),
            size = Size(badgeW, badgeH),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
        )

        // Shield Icon inside navy badge
        val sX = badgeLeft + 16.dp.toPx()
        val sY = badgeTop + 19.dp.toPx()
        val shieldPath = Path().apply {
            moveTo(sX - 6.dp.toPx(), sY - 8.dp.toPx())
            lineTo(sX + 6.dp.toPx(), sY - 8.dp.toPx())
            lineTo(sX + 6.dp.toPx(), sY - 1.dp.toPx())
            cubicTo(
                sX + 6.dp.toPx(), sY + 5.dp.toPx(),
                sX, sY + 8.dp.toPx(),
                sX, sY + 8.dp.toPx()
            )
            cubicTo(
                sX, sY + 8.dp.toPx(),
                sX - 6.dp.toPx(), sY + 5.dp.toPx(),
                sX - 6.dp.toPx(), sY - 1.dp.toPx()
            )
            close()
        }
        drawPath(
            path = shieldPath,
            color = Color(0xFF38BDF8),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreenPreview() {
    OnboardingScreen()
}
