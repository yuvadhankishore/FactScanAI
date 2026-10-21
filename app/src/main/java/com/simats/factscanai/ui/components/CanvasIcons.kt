package com.simats.factscanai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun LinkChainIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val path = Path().apply {
            moveTo(6.dp.toPx(), 12.dp.toPx())
            lineTo(18.dp.toPx(), 12.dp.toPx())
        }
        drawPath(path = path, color = Color(0xFF2563EB), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun ScanFrameIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val corner = 5.dp.toPx()

        drawPath(
            path = Path().apply {
                moveTo(0f, corner); lineTo(0f, 0f); lineTo(corner, 0f)
                moveTo(w - corner, 0f); lineTo(w, 0f); lineTo(w, corner)
                moveTo(w, h - corner); lineTo(w, h); lineTo(w - corner, h)
                moveTo(corner, h); lineTo(0f, h); lineTo(0f, h - corner)
            },
            color = Color.White,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun SparkleIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val path = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx, cy, size.width, cy)
            quadraticTo(cx, cy, cx, size.height)
            quadraticTo(cx, cy, 0f, cy)
            quadraticTo(cx, cy, cx, 0f)
        }
        drawPath(path = path, color = Color(0xFF60A5FA))
    }
}

@Composable
fun GlobeWebIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.width / 2f - 1.dp.toPx()

        drawCircle(color = Color(0xFF2563EB), radius = radius, center = center, style = Stroke(width = 1.8.dp.toPx()))
        drawLine(color = Color(0xFF2563EB), start = Offset(0f, center.y), end = Offset(size.width, center.y), strokeWidth = 1.5.dp.toPx())
        drawLine(color = Color(0xFF2563EB), start = Offset(center.x, 0f), end = Offset(center.x, size.height), strokeWidth = 1.5.dp.toPx())
    }
}

@Composable
fun CitationDocIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = Color(0xFF2563EB),
            topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
            size = Size(w - 6.dp.toPx(), h - 4.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawLine(color = Color(0xFF2563EB), start = Offset(7.dp.toPx(), 7.dp.toPx()), end = Offset(w - 7.dp.toPx(), 7.dp.toPx()), strokeWidth = 1.5.dp.toPx())
        drawLine(color = Color(0xFF2563EB), start = Offset(7.dp.toPx(), 12.dp.toPx()), end = Offset(w - 10.dp.toPx(), 12.dp.toPx()), strokeWidth = 1.5.dp.toPx())
    }
}

@Composable
fun LockNoticeIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = Color(0xFF2563EB),
            topLeft = Offset(3.dp.toPx(), 9.dp.toPx()),
            size = Size(w - 6.dp.toPx(), h - 11.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )

        val shacklePath = Path().apply {
            moveTo(6.dp.toPx(), 9.dp.toPx())
            lineTo(6.dp.toPx(), 5.dp.toPx())
            cubicTo(
                6.dp.toPx(), 2.dp.toPx(),
                w - 6.dp.toPx(), 2.dp.toPx(),
                w - 6.dp.toPx(), 9.dp.toPx()
            )
            lineTo(w - 6.dp.toPx(), 9.dp.toPx())
        }
        drawPath(
            path = shacklePath,
            color = Color(0xFF2563EB),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
