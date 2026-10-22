package com.simats.factscanai.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SplashScreen(
    onStartClick: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A11))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onStartClick
            )
    ) {
        // Ambient Blue Glowing Gradients in background
        AmbientBackgroundGlows()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Center Content: Metallic 3D Radar Emblem & Branding
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Metallic 3D Radar Emblem with Cyan Laser Scan
                FactScanLogoIcon(
                    modifier = Modifier.size(240.dp)
                )

                Spacer(modifier = Modifier.height(36.dp))

                // App Title: FactScan AI
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "FactScan ",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "AI",
                        color = Color(0xFF38BDF8),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle
                Text(
                    text = "Instant AI Truth Verification",
                    color = Color(0xFF94A3B8),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Drag to Start Slider Button
                DragToStartButton(onStartClick = onStartClick)
            }

            // Bottom Footer: Indicator, Powered by AI & Sparkle
            BottomFooterSection()
        }
    }
}

@Composable
private fun AmbientBackgroundGlows() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Top Left Ambient Blue Radial Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0369A1).copy(alpha = 0.25f),
                    Color(0xFF0284C7).copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(0f, size.height * 0.25f),
                radius = size.width * 0.85f
            )
        )

        // Bottom Right Ambient Blue Radial Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0EA5E9).copy(alpha = 0.28f),
                    Color(0xFF0369A1).copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(size.width, size.height * 0.75f),
                radius = size.width * 0.9f
            )
        )
    }
}

@Composable
fun FactScanLogoIcon(modifier: Modifier = Modifier) {
    MetallicRadarEmblem(modifier = modifier)
}

@Composable
private fun MetallicRadarEmblem(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "laser_sweep")
    val laserAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_glow"
    )

    val laserOffsetY by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.width * 0.44f

        // 1. Outer Metallic Beveled Ring Shading
        val metallicGradients = listOf(
            Color(0xFF64748B),
            Color(0xFF334155),
            Color(0xFF0F172A),
            Color(0xFF475569),
            Color(0xFF94A3B8),
            Color(0xFF1E293B)
        )

        drawCircle(
            brush = Brush.sweepGradient(colors = metallicGradients, center = Offset(cx, cy)),
            radius = radius,
            center = Offset(cx, cy)
        )

        // Outer Dark Ring Inset
        drawCircle(
            color = Color(0xFF0F172A),
            radius = radius * 0.92f,
            center = Offset(cx, cy)
        )

        // Metallic Inner Ring
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFCBD5E1),
                    Color(0xFF475569),
                    Color(0xFF0F172A),
                    Color(0xFF64748B),
                    Color(0xFFE2E8F0)
                ),
                center = Offset(cx, cy)
            ),
            radius = radius * 0.88f,
            center = Offset(cx, cy),
            style = Stroke(width = 6.dp.toPx())
        )

        // Dark Target Core Background
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1E293B), Color(0xFF090D16)),
                center = Offset(cx, cy),
                radius = radius * 0.78f
            ),
            radius = radius * 0.78f,
            center = Offset(cx, cy)
        )

        // 2. Tech Radar Concentric Circles & Reticle Lines
        val dashStyle = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = 0.45f),
            radius = radius * 0.68f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx(), pathEffect = dashStyle)
        )

        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = 0.35f),
            radius = radius * 0.52f,
            center = Offset(cx, cy),
            style = Stroke(width = 1f)
        )

        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = 0.5f),
            radius = radius * 0.35f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Crosshairs Lines
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.4f),
            start = Offset(cx - radius * 0.75f, cy),
            end = Offset(cx + radius * 0.75f, cy),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.4f),
            start = Offset(cx, cy - radius * 0.75f),
            end = Offset(cx, cy + radius * 0.75f),
            strokeWidth = 1.dp.toPx()
        )

        // Tech Radar Node Dots
        val nodeRadius = 2.5.dp.toPx()
        val nodeDist = radius * 0.68f
        val angles = listOf(0.0, 45.0, 90.0, 135.0, 180.0, 225.0, 270.0, 315.0)

        for (angle in angles) {
            val rad = Math.toRadians(angle)
            val nx = cx + (nodeDist * Math.cos(rad)).toFloat()
            val ny = cy + (nodeDist * Math.sin(rad)).toFloat()
            drawCircle(color = Color(0xFF38BDF8), radius = nodeRadius, center = Offset(nx, ny))
        }

        // 3. 3D Metallic Beveled Checkmark (✓)
        val checkPath = Path().apply {
            moveTo(cx - radius * 0.38f, cy - radius * 0.05f)
            lineTo(cx - radius * 0.12f, cy + radius * 0.28f)
            lineTo(cx + radius * 0.46f, cy - radius * 0.42f)
            lineTo(cx + radius * 0.36f, cy - radius * 0.52f)
            lineTo(cx - radius * 0.12f, cy + radius * 0.12f)
            lineTo(cx - radius * 0.28f, cy - radius * 0.12f)
            close()
        }

        // Shadow under checkmark
        drawPath(
            path = checkPath,
            color = Color.Black.copy(alpha = 0.5f)
        )

        // Main Metallic Beveled Checkmark Gradient
        drawPath(
            path = checkPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE0F2FE),
                    Color(0xFF38BDF8),
                    Color(0xFF0284C7),
                    Color(0xFF0369A1),
                    Color(0xFF60A5FA)
                ),
                start = Offset(cx - radius * 0.4f, cy - radius * 0.5f),
                end = Offset(cx + radius * 0.5f, cy + radius * 0.3f)
            )
        )

        // Checkmark Metallic Edge Stroke
        drawPath(
            path = checkPath,
            color = Color.White.copy(alpha = 0.8f),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // 4. Cyan Laser Scanning Beam
        val laserY = cy + laserOffsetY.dp.toPx()

        // Beam Glow Aura
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFF0EA5E9).copy(alpha = laserAlpha * 0.5f),
                    Color(0xFF22D3EE).copy(alpha = laserAlpha),
                    Color(0xFF0EA5E9).copy(alpha = laserAlpha * 0.5f),
                    Color.Transparent
                )
            ),
            start = Offset(cx - radius * 1.15f, laserY),
            end = Offset(cx + radius * 1.15f, laserY),
            strokeWidth = 6.dp.toPx()
        )

        // Core Bright Cyan Beam Line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.6f),
                    Color.White,
                    Color.White.copy(alpha = 0.6f),
                    Color.Transparent
                )
            ),
            start = Offset(cx - radius * 1.05f, laserY),
            end = Offset(cx + radius * 1.05f, laserY),
            strokeWidth = 2.dp.toPx()
        )

        // Particle Dots on Laser Line
        val particlePositions = listOf(-0.6f, -0.2f, 0.3f, 0.7f)
        for (pos in particlePositions) {
            val px = cx + radius * pos
            drawCircle(
                color = Color(0xFF22D3EE).copy(alpha = laserAlpha),
                radius = 2.dp.toPx(),
                center = Offset(px, laserY)
            )
        }
    }
}

@Composable
private fun DragToStartButton(
    onStartClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dragOffset = remember { Animatable(0f) }
    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val thumbSizeDp = 50.dp
    val thumbSizePx = with(density) { thumbSizeDp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(Color(0xFF0F172A))
            .border(1.5.dp, Color(0xFF0284C7), RoundedCornerShape(29.dp))
            .onGloballyPositioned { coordinates ->
                trackWidthPx = coordinates.size.width.toFloat()
            }
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val maxDragPx = (trackWidthPx - thumbSizePx - with(density) { 8.dp.toPx() }).coerceAtLeast(1f)

        // Filled Gradient Progress Track behind thumb
        Box(
            modifier = Modifier
                .height(50.dp)
                .width(with(density) { (dragOffset.value + thumbSizePx).toDp() })
                .clip(RoundedCornerShape(25.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF2563EB),
                            Color(0xFF0284C7),
                            Color(0xFF38BDF8)
                        )
                    )
                )
        )

        // Guide Shimmer Text
        Text(
            text = "Drag to Start ➔",
            color = Color.White.copy(alpha = (1f - (dragOffset.value / maxDragPx)).coerceIn(0.2f, 0.9f)),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Draggable Thumb Knob
        Box(
            modifier = Modifier
                .offset { IntOffset(dragOffset.value.roundToInt(), 0) }
                .size(thumbSizeDp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF38BDF8),
                            Color(0xFF0284C7),
                            Color(0xFF2563EB)
                        )
                    )
                )
                .border(1.5.dp, Color.White, CircleShape)
                .pointerInput(maxDragPx) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            coroutineScope.launch {
                                if (dragOffset.value >= maxDragPx * 0.65f) {
                                    dragOffset.animateTo(maxDragPx, tween(150))
                                    onStartClick()
                                } else {
                                    dragOffset.animateTo(0f, tween(300))
                                }
                            }
                        },
                        onDragCancel = {
                            coroutineScope.launch {
                                dragOffset.animateTo(0f, tween(300))
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            coroutineScope.launch {
                                val newOffset = (dragOffset.value + dragAmount).coerceIn(0f, maxDragPx)
                                dragOffset.snapTo(newOffset)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "▶", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun BottomFooterSection() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing cyan pill indicator bar
            Box(
                modifier = Modifier
                    .size(width = 24.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF38BDF8))
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Powered by AI",
                color = Color(0xFF64748B),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
        }

        // Sparkle Star Icon in Bottom Right Corner
        Canvas(
            modifier = Modifier
                .size(20.dp)
                .align(Alignment.BottomEnd)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val starPath = Path().apply {
                moveTo(cx, 0f)
                quadraticTo(cx, cy, size.width, cy)
                quadraticTo(cx, cy, cx, size.height)
                quadraticTo(cx, cy, 0f, cy)
                quadraticTo(cx, cy, cx, 0f)
            }
            drawPath(path = starPath, color = Color(0xFF94A3B8))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen()
}
