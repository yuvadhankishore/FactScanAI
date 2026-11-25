package com.simats.factscanai.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.simats.factscanai.model.AnalysisItem
import java.io.File
import java.io.FileOutputStream

/**
 * Generates high-contrast, WhatsApp/Social-ready Debunk Reply Cards
 * with verdict seal, top evidence bullets, viral spread ribbon, and accredited citations.
 */
object DebunkCardGenerator {

    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1350
    private const val PADDING = 72f

    private fun wrapText(text: String, paint: Paint, maxWidth: Float, maxLines: Int): List<String> {
        val words = text.trim().split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = ""
        for (w in words) {
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
            } else {
                if (current.isNotEmpty()) lines.add(current)
                current = w
                if (lines.size >= maxLines) break
            }
        }
        if (current.isNotEmpty() && lines.size < maxLines) {
            lines.add(current)
        }
        return lines
    }

    private fun drawHeaderAndStamp(canvas: Canvas, item: AnalysisItem): Float {
        val isReal = item.isReal
        val verdictUpper = item.verdict.uppercase()
        val stampLabel = when {
            verdictUpper == "MISLEADING" -> "MISLEADING"
            isReal -> "VERIFIED REAL"
            else -> "DEBUNKED · FAKE"
        }
        val stampColor = when {
            verdictUpper == "MISLEADING" -> Color.parseColor("#D97706")
            isReal -> Color.parseColor("#16A34A")
            else -> Color.parseColor("#DC2626")
        }

        // Brand bar
        val brandPaint = Paint().apply {
            color = Color.parseColor("#38BDF8")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("FACTSCAN AI  ·  DEBUNK REPLY CARD", PADDING, 115f, brandPaint)

        // Stamp Pill
        val pillPaint = Paint().apply {
            color = stampColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val pillRect = RectF(PADDING, 155f, PADDING + 520f, 232f)
        canvas.drawRoundRect(pillRect, 20f, 20f, pillPaint)

        val stampTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("$stampLabel  ·  ${item.confidence}%", PADDING + 28f, 205f, stampTextPaint)

        // Claim Headline
        val headlinePaint = Paint().apply {
            color = Color.WHITE
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        var y = 305f
        val headlineLines = wrapText("\"${item.headline}\"", headlinePaint, CARD_WIDTH - (PADDING * 2), 3)
        for (line in headlineLines) {
            canvas.drawText(line, PADDING, y, headlinePaint)
            y += 56f
        }
        return y + 18f
    }
}
