package com.simats.factscanai.ui.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.ui.theme.CyanAccent
import com.simats.factscanai.ui.theme.CyanGlow
import com.simats.factscanai.ui.theme.DarkNavyButtonIcon
import com.simats.factscanai.ui.theme.DotActive
import com.simats.factscanai.ui.theme.DotDim
import com.simats.factscanai.ui.theme.FooterText
import com.simats.factscanai.ui.theme.LimeStartButton
import com.simats.factscanai.ui.theme.SplashBackground
import com.simats.factscanai.ui.theme.TextPrimaryWhite
import com.simats.factscanai.ui.theme.TextSecondarySub

@Composable
fun SplashScreen(
    onStartClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBackground)
    ) {
        // Subtle HUD grid circles & target lines background
        HudBackgroundGrid()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Center Content: Logo, Titles, Dots, Start Button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // AI Scanning Shield Logo Icon
                FactScanLogoIcon(
                    modifier = Modifier.size(110.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // App Title
                Text(
                    text = "FactScan AI",
                    color = TextPrimaryWhite,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle
                Text(
                    text = "Instant Fake News Detection",
                    color = TextSecondarySub,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.2.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Animated Scanning Dots Indicator
                AnimatedScanningDots()

                Spacer(modifier = Modifier.height(40.dp))

                // Start Action Button
                StartButton(onClick = onStartClick)
            }

            // Bottom Footer
            FooterBrand()
        }
    }
}

@Composable
private fun HudBackgroundGrid() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2f
        val centerY = size.height * 0.45f
        val maxRadius = size.width * 0.7f

        val lineStyle = Stroke(
            width = 1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        )
        val dimColor = Color(0xFF132A4A)

        // Concentric background circles
        drawCircle(
            color = dimColor,
            radius = maxRadius * 0.5f,
            center = Offset(centerX, centerY),
            style = lineStyle
        )
        drawCircle(
            color = dimColor,
            radius = maxRadius * 0.85f,
            center = Offset(centerX, centerY),
            style = lineStyle
        )

        // Horizontal HUD reference line
        drawLine(
            color = dimColor,
            start = Offset(0f, centerY - 140f),
            end = Offset(size.width, centerY - 140f),
            strokeWidth = 1f,
            pathEffect = lineStyle.pathEffect
        )
        drawLine(
            color = dimColor,
            start = Offset(0f, centerY + 180f),
            end = Offset(size.width, centerY + 180f),
            strokeWidth = 1f,
            pathEffect = lineStyle.pathEffect
        )
    }
}

@Composable
fun FactScanLogoIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val margin = w * 0.15f
        val boxWidth = w - (margin * 2)
        val boxHeight = h - (margin * 2)

        // Outer cyan scan box frame
        drawRoundRect(
            color = CyanGlow,
            topLeft = Offset(margin, margin),
            size = Size(boxWidth, boxHeight),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )

        // 4 Corner handle blocks (matching design)
        val handleSize = 10.dp.toPx()
        val halfHandle = handleSize / 2f

        val corners = listOf(
            Offset(margin - halfHandle, margin - halfHandle),
            Offset(margin + boxWidth - halfHandle, margin - halfHandle),
            Offset(margin - halfHandle, margin + boxHeight - halfHandle),
            Offset(margin + boxWidth - halfHandle, margin + boxHeight - halfHandle)
        )

        for (corner in corners) {
            drawRoundRect(
                color = Color.White,
                topLeft = corner,
                size = Size(handleSize, handleSize),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }

        // Inner Shield Path
        val centerX = w / 2f
        val shieldTop = h * 0.32f
        val shieldBottom = h * 0.68f
        val shieldWidth = w * 0.38f
        val shieldHalfW = shieldWidth / 2f

        val shieldPath = Path().apply {
            moveTo(centerX - shieldHalfW, shieldTop)
            lineTo(centerX + shieldHalfW, shieldTop)
            lineTo(centerX + shieldHalfW, shieldTop + (shieldBottom - shieldTop) * 0.45f)
            cubicTo(
                centerX + shieldHalfW, shieldBottom,
                centerX, shieldBottom + 4.dp.toPx(),
                centerX, shieldBottom + 6.dp.toPx()
            )
            cubicTo(
                centerX, shieldBottom + 4.dp.toPx(),
                centerX - shieldHalfW, shieldBottom,
                centerX - shieldHalfW, shieldTop + (shieldBottom - shieldTop) * 0.45f
            )
            close()
        }

        drawPath(
            path = shieldPath,
            color = CyanAccent,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Inner Checkmark inside shield
        val checkPath = Path().apply {
            moveTo(centerX - 8.dp.toPx(), shieldTop + 18.dp.toPx())
            lineTo(centerX - 1.dp.toPx(), shieldTop + 24.dp.toPx())
            lineTo(centerX + 8.dp.toPx(), shieldTop + 14.dp.toPx())
        }

        drawPath(
            path = checkPath,
            color = CyanAccent,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun AnimatedScanningDots() {
    val infiniteTransition = rememberInfiniteTransition(label = "dots_animation")
    val activeIndex by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "active_dot_index"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 8) {
            val dist = Math.abs(i - activeIndex)
            val isHighlighted = dist < 1.5f
            val dotWidth = if (isHighlighted) 16.dp else 6.dp
            val dotColor = if (isHighlighted) DotActive else DotDim

            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(dotWidth)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
private fun StartButton(
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth(0.68f)
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(LimeStartButton)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        // Circular Play Icon container on the left
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(DarkNavyButtonIcon),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val trianglePath = Path().apply {
                    moveTo(size.width * 0.25f, size.height * 0.15f)
                    lineTo(size.width * 0.85f, size.height * 0.5f)
                    lineTo(size.width * 0.25f, size.height * 0.85f)
                    close()
                }
                drawPath(path = trianglePath, color = LimeStartButton)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // "Start" Text
        Text(
            text = "Start",
            color = SplashBackground,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(1.3f))
    }
}

@Composable
private fun FooterBrand() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.width / 2f
            drawCircle(
                color = FooterText,
                radius = radius,
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawLine(
                color = FooterText,
                start = Offset(center.x, 0f),
                end = Offset(center.x, size.height),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = FooterText,
                start = Offset(0f, center.y),
                end = Offset(size.width, center.y),
                strokeWidth = 1.dp.toPx()
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "BUILT FOR A BETTER-INFORMED WORLD",
            color = FooterText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.2.sp
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen()
}
