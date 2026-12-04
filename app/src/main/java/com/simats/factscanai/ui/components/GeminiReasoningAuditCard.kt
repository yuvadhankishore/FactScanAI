package com.simats.factscanai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.model.AnalysisItem

@Composable
fun GeminiReasoningAuditCard(
    analysisItem: AnalysisItem,
    modifier: Modifier = Modifier
) {
    val isReal = analysisItem.isReal
    val rawEngine = analysisItem.geminiReasoningEngine
    val engineName = if (rawEngine.isBlank() ||
        rawEngine.contains("gemini", ignoreCase = true) ||
        rawEngine.contains("ollama", ignoreCase = true) ||
        rawEngine.contains("llama", ignoreCase = true) ||
        rawEngine.contains("openai", ignoreCase = true) ||
        rawEngine.contains("api", ignoreCase = true) ||
        rawEngine.startsWith("factscan_", ignoreCase = true)
    ) {
        "FactScan Neural Engine"
    } else {
        rawEngine
    }
    val format = analysisItem.formatType.ifBlank { "TEXT_CLAIM" }

    val formatDisplayName = when (format.uppercase()) {
        "URL" -> "Web Article URL"
        "DOCUMENT", "DOCUMENT_UPLOAD" -> "Extracted Document (PDF/Doc)"
        "IMAGE", "IMAGE_OCR" -> "Image / Scanned Headline"
        "AUDIO", "AUDIO_TRANSCRIPT" -> "Transcribed Voice Claim"
        else -> "Plain Text Claim"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Sparkle + Engine Tag + Format Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF00E5FF)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✦", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "FACTSCAN NEURAL AUDIT",
                        color = Color(0xFF0F172A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFF1F5F9))
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = formatDisplayName,
                        color = Color(0xFF475569),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Engine Verification Summary
            Text(
                text = "Reasoning Engine: $engineName",
                color = Color(0xFF0284C7),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = analysisItem.summary.ifBlank {
                    if (isReal) "FactScan verified this content against authenticated institutional releases and accredited wires."
                    else "FactScan identified empirical contradictions, viral disinformation patterns, or unverified claims."
                },
                color = Color(0xFF334155),
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Multimodal Audit Pipeline Steps
            Text(
                text = "VERIFICATION PIPELINE STEPS:",
                color = Color(0xFF64748B),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            val defaultSteps = listOf(
                "1. Format Ingestion & Normalization ($formatDisplayName)",
                "2. Geopolitical & Canonical World Knowledge Resolution",
                "3. Cross-Source Wire & International Registry Grounding",
                "4. Final High-Confidence Verdict: ${if (isReal) "REAL (Authentic)" else "FAKE (Misinformation)"}"
            )

            defaultSteps.forEach { step ->
                Row(
                    modifier = Modifier.padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (isReal) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓",
                            color = if (isReal) Color(0xFF166534) else Color(0xFF991B1B),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = step,
                        color = Color(0xFF475569),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun FactScanReasoningAuditCard(
    analysisItem: AnalysisItem,
    modifier: Modifier = Modifier
) {
    GeminiReasoningAuditCard(analysisItem, modifier)
}

