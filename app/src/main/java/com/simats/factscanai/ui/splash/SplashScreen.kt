package com.simats.factscanai.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.ui.components.triggerScanCompletedHaptic
import com.simats.factscanai.ui.components.triggerSliderDragHaptic
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SplashScreen(
    onStartClick: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }

    // Entrance Animation States - Initialized visible and ready for spring pop
    val logoScale = remember { Animatable(0.85f) }
    val logoAlpha = remember { Animatable(1.0f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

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
                // Animated Metallic 3D Radar Emblem with Cyan Laser Scan
                Box(
                    modifier = Modifier
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value),
                    contentAlignment = Alignment.Center
                ) {
                    FactScanLogoIcon(
                        modifier = Modifier.size(240.dp)
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Title & Subtitle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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
            }

            // Bottom Footer: Indicator, Powered by AI & Sparkle
            BottomFooterSection()
        }
    }
}

@Composable
private fun AmbientBackgroundGlows() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_glows")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Top Left Ambient Blue Radial Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0369A1).copy(alpha = pulseGlow),
                    Color(0xFF0284C7).copy(alpha = pulseGlow * 0.5f),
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
                    Color(0xFF0EA5E9).copy(alpha = pulseGlow * 1.1f),
                    Color(0xFF0369A1).copy(alpha = pulseGlow * 0.5f),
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
    val infiniteTransition = rememberInfiniteTransition(label = "logo_animation")

    // 1. Continuous Rotation Angle for Metallic Beveled Outer Ring & Radar Sweep
    val outerRotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing)
        ),
        label = "outer_rotation"
    )

    // 2. Reverse Inner Radar Ring Rotation
    val innerRotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing)
        ),
        label = "inner_rotation"
    )

    // 3. Laser Scanner Vertical Sweep Motion
    val laserOffsetY by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    val laserAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_glow"
    )

    // 4. Core Ambient Energy Glow Pulse
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    // 5. Radar Wave Ripple Shockwave Ring
    val waveScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing)
        ),
        label = "wave_scale"
    )

    val waveAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing)
        ),
        label = "wave_alpha"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.width * 0.44f

        // Radar Ripple Wave Shockwave Ring radiating outwards
        drawCircle(
            color = Color(0xFF00E5FF).copy(alpha = waveAlpha),
            radius = radius * waveScale,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx())
        )

        // Ambient Backlight Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF38BDF8).copy(alpha = pulseAlpha),
                    Color(0xFF0284C7).copy(alpha = pulseAlpha * 0.4f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = radius * 1.35f
            )
        )

        // 1. Outer Metallic Beveled Ring Shading with Animated Rotating Gradient Sweep
        val metallicGradients = listOf(
            Color(0xFF64748B),
            Color(0xFF334155),
            Color(0xFF0F172A),
            Color(0xFF00E5FF).copy(alpha = 0.9f),
            Color(0xFF38BDF8),
            Color(0xFF94A3B8),
            Color(0xFF1E293B),
            Color(0xFF64748B)
        )

        drawCircle(
            brush = Brush.sweepGradient(
                colors = metallicGradients,
                center = Offset(cx, cy)
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        // Outer Dark Ring Inset
        drawCircle(
            color = Color(0xFF0F172A),
            radius = radius * 0.92f,
            center = Offset(cx, cy)
        )

        // Metallic Inner Ring with Rotating Cyan Highlights
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFCBD5E1),
                    Color(0xFF38BDF8),
                    Color(0xFF0F172A),
                    Color(0xFF00E5FF),
                    Color(0xFFE2E8F0)
                ),
                center = Offset(cx, cy)
            ),
            radius = radius * 0.88f,
            center = Offset(cx, cy),
            style = Stroke(width = 5.dp.toPx())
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

        // 2. Tech Radar Concentric Circles & Spinning Reticle Lines
        val dashStyle = PathEffect.dashPathEffect(
            floatArrayOf(12f, 8f),
            innerRotationAngle
        )

        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = 0.65f),
            radius = radius * 0.68f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.4.dp.toPx(), pathEffect = dashStyle)
        )

        drawCircle(
            color = Color(0xFF00E5FF).copy(alpha = 0.45f),
            radius = radius * 0.52f,
            center = Offset(cx, cy),
            style = Stroke(width = 1f)
        )

        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = 0.6f),
            radius = radius * 0.35f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Crosshairs Lines
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.45f),
            start = Offset(cx - radius * 0.75f, cy),
            end = Offset(cx + radius * 0.75f, cy),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.45f),
            start = Offset(cx, cy - radius * 0.75f),
            end = Offset(cx, cy + radius * 0.75f),
            strokeWidth = 1.dp.toPx()
        )

        // Orbiting Tech Radar Node Dots
        val nodeRadius = 3.dp.toPx()
        val nodeDist = radius * 0.68f
        val angles = listOf(0.0, 45.0, 90.0, 135.0, 180.0, 225.0, 270.0, 315.0)

        for (angle in angles) {
            val totalAngle = angle + outerRotationAngle
            val rad = Math.toRadians(totalAngle)
            val nx = cx + (nodeDist * Math.cos(rad)).toFloat()
            val ny = cy + (nodeDist * Math.sin(rad)).toFloat()
            drawCircle(color = Color(0xFF00E5FF), radius = nodeRadius, center = Offset(nx, ny))
            drawCircle(color = Color.White, radius = nodeRadius * 0.5f, center = Offset(nx, ny))
        }

        // Radar Sweeping Scan Line Beam (Rotating 360 Degrees)
        val sweepRad = Math.toRadians(outerRotationAngle.toDouble())
        val sweepEndX = cx + (radius * 0.76f * Math.cos(sweepRad)).toFloat()
        val sweepEndY = cy + (radius * 0.76f * Math.sin(sweepRad)).toFloat()
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.9f), Color.Transparent)
            ),
            start = Offset(cx, cy),
            end = Offset(sweepEndX, sweepEndY),
            strokeWidth = 2.5.dp.toPx()
        )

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
            color = Color.Black.copy(alpha = 0.6f)
        )

        // Main Metallic Beveled Checkmark Gradient with Animated Cyan Sheen
        drawPath(
            path = checkPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE0F2FE),
                    Color(0xFF38BDF8),
                    Color(0xFF0284C7),
                    Color(0xFF00E5FF),
                    Color(0xFF60A5FA)
                ),
                start = Offset(cx - radius * 0.4f, cy - radius * 0.5f),
                end = Offset(cx + radius * 0.5f, cy + radius * 0.3f)
            )
        )

        // Checkmark Metallic Edge Stroke
        drawPath(
            path = checkPath,
            color = Color.White.copy(alpha = 0.85f),
            style = Stroke(width = 1.8.dp.toPx())
        )

        // 4. Vertical Cyan Laser Scanning Beam
        val laserY = cy + laserOffsetY.dp.toPx()

        // Beam Glow Aura
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFF0EA5E9).copy(alpha = laserAlpha * 0.5f),
                    Color(0xFF00E5FF).copy(alpha = laserAlpha),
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
                color = Color(0xFF00E5FF).copy(alpha = laserAlpha),
                radius = 2.5.dp.toPx(),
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
    val haptic = LocalHapticFeedback.current
    val dragOffset = remember { Animatable(0f) }
    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val thumbSizeDp = 50.dp
    val thumbSizePx = with(density) { thumbSizeDp.toPx() }

    val maxDragPx = (trackWidthPx - thumbSizePx - with(density) { 12.dp.toPx() }).coerceAtLeast(0f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFF0F172A))
            .border(
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0284C7).copy(alpha = 0.6f),
                            Color(0xFF0EA5E9).copy(alpha = 0.3f),
                            Color(0xFF38BDF8).copy(alpha = 0.6f)
                        )
                    )
                ),
                shape = RoundedCornerShape(30.dp)
            )
            .onGloballyPositioned { coordinates ->
                trackWidthPx = coordinates.size.width.toFloat()
            },
        contentAlignment = Alignment.CenterStart
    ) {
        // Track Background Text Hint
        Text(
            text = "Drag to Start ➔",
            color = Color(0xFF64748B),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        // Drag Track Fill Progress
        if (maxDragPx > 0f) {
            val progressWidth = with(density) { (dragOffset.value + thumbSizePx / 2f).toDp() }
            Box(
                modifier = Modifier
                    .width(progressWidth)
                    .height(60.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF0284C7).copy(alpha = 0.25f),
                                Color(0xFF0EA5E9).copy(alpha = 0.45f)
                            )
                        )
                    )
            )
        }

        // Draggable Thumb Button
        Box(
            modifier = Modifier
                .offset { IntOffset(dragOffset.value.roundToInt() + with(density) { 6.dp.roundToPx() }, 0) }
                .size(50.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF38BDF8),
                            Color(0xFF0284C7)
                        )
                    )
                )
                .pointerInput(maxDragPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            triggerSliderDragHaptic(haptic)
                        },
                        onDragEnd = {
                            if (maxDragPx > 0f && dragOffset.value >= maxDragPx * 0.75f) {
                                coroutineScope.launch {
                                    dragOffset.animateTo(maxDragPx, tween(150))
                                    triggerScanCompletedHaptic(haptic)
                                    onStartClick()
                                }
                            } else {
                                coroutineScope.launch {
                                    dragOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                }
                            }
                        },
                        onDragCancel = {
                            coroutineScope.launch {
                                dragOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            if (maxDragPx > 0f) {
                                val newOffset = (dragOffset.value + dragAmount).coerceIn(0f, maxDragPx)
                                coroutineScope.launch {
                                    dragOffset.snapTo(newOffset)
                                }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "▶",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BottomFooterSection() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Page Dots Indicator
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF0284C7))
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen()
}
