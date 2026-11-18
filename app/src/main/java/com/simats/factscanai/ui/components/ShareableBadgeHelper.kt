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

object ShareableBadgeHelper {

    fun generateAndShareBadge(context: Context, item: AnalysisItem) {
        try {
            val width = 1080
            val height = 1200
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Background gradient
            val bgPaint = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    Color.parseColor("#0F172A"),
                    Color.parseColor("#020617"),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            // Outer card border
            val borderPaint = Paint().apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                color = Color.parseColor("#334155")
            }
            val cardRect = RectF(40f, 40f, width - 40f, height - 40f)
            canvas.drawRoundRect(cardRect, 32f, 32f, borderPaint)

            // Header: App Branding
            val headerPaint = Paint().apply {
                color = Color.parseColor("#38BDF8")
                textSize = 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("FACTSCAN AI  ·  VERIFICATION ENGINE", 80f, 130f, headerPaint)

            // Verdict Pill
            val isReal = item.isReal
            val verdictText = if (isReal) "VERIFIED REAL" else "FABRICATED / FAKE"
            val badgeColor = if (isReal) Color.parseColor("#16A34A") else Color.parseColor("#DC2626")

            val pillPaint = Paint().apply {
                color = badgeColor
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            val pillRect = RectF(80f, 180f, 80f + 450f, 180f + 70f)
            canvas.drawRoundRect(pillRect, 20f, 20f, pillPaint)

            val pillTextPaint = Paint().apply {
                color = Color.WHITE
                textSize = 32f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("$verdictText  [${item.confidence}%]", 110f, 228f, pillTextPaint)

            // Headline
            val headlinePaint = Paint().apply {
                color = Color.WHITE
                textSize = 42f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val words = item.headline.split(" ")
            var curLine = ""
            var yPos = 330f
            for (w in words) {
                val testLine = if (curLine.isEmpty()) w else "$curLine $w"
                if (headlinePaint.measureText(testLine) < 900) {
                    curLine = testLine
                } else {
                    canvas.drawText(curLine, 80f, yPos, headlinePaint)
                    yPos += 58f
                    curLine = w
                    if (yPos > 460f) break
                }
            }
            if (curLine.isNotEmpty() && yPos <= 460f) {
                canvas.drawText(curLine, 80f, yPos, headlinePaint)
                yPos += 58f
            }

            // Divider
            val divPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                strokeWidth = 3f
            }
            canvas.drawLine(80f, yPos + 20f, width - 80f, yPos + 20f, divPaint)
            yPos += 70f

            // Summary Heading
            val subHeadPaint = Paint().apply {
                color = Color.parseColor("#94A3B8")
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("AI EVIDENCE RATIONALE", 80f, yPos, subHeadPaint)
            yPos += 45f

            // Summary Body
            val summaryPaint = Paint().apply {
                color = Color.parseColor("#E2E8F0")
                textSize = 30f
                isAntiAlias = true
            }
            val rationaleText = if (item.whyThisResult.isNotBlank()) item.whyThisResult else item.summary
            val sumWords = rationaleText.split(" ")
            var sumLine = ""
            for (w in sumWords) {
                val test = if (sumLine.isEmpty()) w else "$sumLine $w"
                if (summaryPaint.measureText(test) < 900) {
                    sumLine = test
                } else {
                    canvas.drawText(sumLine, 80f, yPos, summaryPaint)
                    yPos += 42f
                    sumLine = w
                    if (yPos > yPos + 180f) break
                }
            }
            if (sumLine.isNotEmpty()) {
                canvas.drawText(sumLine, 80f, yPos, summaryPaint)
                yPos += 55f
            }

            // Key Findings box
            yPos = 820f
            val boxPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(80f, yPos, width - 80f, yPos + 220f), 24f, 24f, boxPaint)

            val findHead = Paint().apply {
                color = Color.parseColor("#38BDF8")
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("KEY AUDIT FINDINGS:", 110f, yPos + 50f, findHead)

            val bulletPaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 25f
                isAntiAlias = true
            }
            val findings = item.keyFindings.take(2)
            var fY = yPos + 95f
            for (f in findings) {
                val snippet = if (f.length > 70) f.take(67) + "..." else f
                canvas.drawText("• $snippet", 110f, fY, bulletPaint)
                fY += 45f
            }

            // Footer
            val footerPaint = Paint().apply {
                color = Color.parseColor("#64748B")
                textSize = 24f
                isAntiAlias = true
            }
            canvas.drawText("Corroborated across independent global fact-checking registries.", 80f, height - 70f, footerPaint)

            // Save to Cache & Share
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()
            val file = File(cachePath, "factscan_badge_${System.currentTimeMillis()}.png")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()

            val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                val shareExplanation = if (item.whyThisResult.isNotBlank()) item.whyThisResult else item.summary
                putExtra(
                    Intent.EXTRA_TEXT,
                    "FactScan AI Verdict: $verdictText [${item.confidence}%]\n\n\"${item.headline}\"\n\nWhy this result: $shareExplanation\n\nVerified via FactScan AI Multi-Domain Reasoning"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Fact-Check Badge"))
        } catch (e: Exception) {
            // Fallback to text share
            val shareExplanation = if (item.whyThisResult.isNotBlank()) item.whyThisResult else item.summary
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "FactScan AI Verdict: ${item.verdict} [${item.confidence}%]\n${item.headline}\n\nWhy this result: $shareExplanation")
            }
            context.startActivity(Intent.createChooser(textIntent, "Share Fact-Check"))
        }
    }
}

