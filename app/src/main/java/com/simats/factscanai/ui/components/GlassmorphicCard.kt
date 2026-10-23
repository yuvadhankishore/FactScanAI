package com.simats.factscanai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = Color(0xCC0F172A),
    glowAccentColor: Color = Color(0xFF38BDF8),
    borderColor: Color = Color(0xFF1E293B),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glowAccentColor.copy(alpha = 0.45f),
                        borderColor,
                        borderColor.copy(alpha = 0.3f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
    ) {
        // Subtle Frosted Glass Glow Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Ambient Radial Light Glow in Top Corner
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowAccentColor.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(0f, 0f),
                    radius = size.width * 0.75f
                )
            )
        }

        content()
    }
}
