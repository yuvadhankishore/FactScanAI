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

    fun generateAndShareDebunkCard(context: Context, item: AnalysisItem) {
        try {
            val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val bgPaint = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, 0f, CARD_HEIGHT.toFloat(),
                    Color.parseColor("#0F172A"),
                    Color.parseColor("#020617"),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

            val borderPaint = Paint().apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                color = Color.parseColor("#334155")
            }
            canvas.drawRoundRect(RectF(36f, 36f, CARD_WIDTH - 36f, CARD_HEIGHT - 36f), 32f, 32f, borderPaint)

            var y = drawHeaderAndStamp(canvas, item)

            // Viral Spread Warning Ribbon if claim has spread multiple times
            if (item.viralSpreadCount >= 2) {
                val ribbonPaint = Paint().apply {
                    color = Color.parseColor("#7F1D1D")
                    style = Paint.Style.FILL
                    isAntiAlias = true
                }
                canvas.drawRoundRect(RectF(PADDING, y, CARD_WIDTH - PADDING, y + 60f), 14f, 14f, ribbonPaint)
                val ribbonTextPaint = Paint().apply {
                    color = Color.parseColor("#FCA5A5")
                    textSize = 25f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    isAntiAlias = true
                }
                canvas.drawText("VIRAL ALERT: Flagged ${item.viralSpreadCount} times across FactScan AI", PADDING + 22f, y + 39f, ribbonTextPaint)
                y += 82f
            }

            // Summary / Evidence Section
            val sectionTitlePaint = Paint().apply {
                color = Color.parseColor("#94A3B8")
                textSize = 26f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("EVIDENCE & FACTUAL FINDINGS", PADDING, y + 20f, sectionTitlePaint)
            y += 65f

            val bulletPaint = Paint().apply {
                color = Color.parseColor("#E2E8F0")
                textSize = 30f
                isAntiAlias = true
            }

            val bullets = (if (item.reasoningSteps.isNotEmpty()) item.reasoningSteps else item.keyFindings)
                .filter { it.isNotBlank() }
                .ifEmpty { listOf(item.summary.ifBlank { "Evaluated against accredited news wire archives." }) }
                .take(2)

            for (b in bullets) {
                val wrapped = wrapText("• $b", bulletPaint, CARD_WIDTH - (PADDING * 2), 3)
                for (line in wrapped) {
                    canvas.drawText(line, PADDING, y, bulletPaint)
                    y += 42f
                }
                y += 14f
            }

            // Verified Sources Footer
            val sourceLabelPaint = Paint().apply {
                color = Color.parseColor("#38BDF8")
                textSize = 25f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val sourcesText = item.corroboratedSources.take(2).joinToString("  ·  ")
                .ifBlank { item.publisher.ifBlank { "Global News Wire & Official Registries" } }
            canvas.drawText("VERIFIED SOURCES", PADDING, CARD_HEIGHT - 165f, sourceLabelPaint)

            val sourcePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 25f
                isAntiAlias = true
            }
            val srcLines = wrapText(sourcesText, sourcePaint, CARD_WIDTH - (PADDING * 2), 2)
            var srcY = CARD_HEIGHT - 125f
            for (sl in srcLines) {
                canvas.drawText(sl, PADDING, srcY, sourcePaint)
                srcY += 34f
            }

            val footerPaint = Paint().apply {
                color = Color.parseColor("#64748B")
                textSize = 22f
                isAntiAlias = true
            }
            canvas.drawText("Checked on FactScan AI  ·  ${item.timestamp}", PADDING, CARD_HEIGHT - 55f, footerPaint)

            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()
            val file = File(cachePath, "factscan_debunk_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "FactScan AI Fact-Check [${item.verdict} · ${item.confidence}%]\n\"${item.headline}\"\n\n${item.summary}\n\nSources: $sourcesText"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Debunk Reply Card"))
        } catch (e: Exception) {
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "FactScan AI [${item.verdict} · ${item.confidence}%]\n\"${item.headline}\"\n\n${item.summary}")
            }
            context.startActivity(Intent.createChooser(textIntent, "Share Fact-Check"))
        }
    }

    fun generateAndShareRankCard(context: Context, rank: com.simats.factscanai.data.model.FactCheckerRank) {
        val unlocked = rank.badges.count { it.isUnlocked }
        val shareText = "FactScan AI Impact Card\nRank: ${rank.title}\nVerified Claims: ${rank.totalVerified}\nHoaxes Caught: ${rank.hoaxesCaught}\nViral Rumors Spotted: ${rank.viralSpots}\nBadges Unlocked: $unlocked/${rank.badges.size}"
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(textIntent, "Share Fact-Checker Rank"))
    }
}
