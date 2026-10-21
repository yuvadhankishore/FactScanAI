package com.simats.factscanai.ui.upload

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.model.AnalysisItem
import com.simats.factscanai.ui.components.ScanFrameIcon
import com.simats.factscanai.ui.components.SparkleIcon
import kotlinx.coroutines.delay

@Composable
fun UploadArticleScreen(
    onBackClick: () -> Unit = {},
    onAnalysisComplete: (AnalysisItem) -> Unit = {}
) {
    var selectedFileName by remember { mutableStateOf<String?>("forwarded-space-claim.pdf") }
    var fileSizeInfo by remember { mutableStateOf("842 KB · 2 pages · text extracted") }
    var extractedSnippet by remember { mutableStateOf("NASA confirms Earth will go dark for six days in December") }

    var isAnalyzing by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Top Bar: Back Button + Title + Help Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val path = Path().apply {
                                moveTo(size.width, size.height / 2f)
                                lineTo(2.dp.toPx(), size.height / 2f)
                                moveTo(8.dp.toPx(), 2.dp.toPx())
                                lineTo(2.dp.toPx(), size.height / 2f)
                                lineTo(8.dp.toPx(), size.height - 2.dp.toPx())
                            }
                            drawPath(
                                path = path,
                                color = Color(0xFF334155),
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Upload Article",
                        color = Color(0xFF1E293B),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Help Icon ?
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color(0xFFCBD5E1), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "?",
                        color = Color(0xFF64748B),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Headline
            Text(
                text = "Bring the full story.",
                color = Color(0xFF0F172A),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Choose a document or scan a printed article. We'll extract the text for analysis.",
                color = Color(0xFF64748B),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // File Dropzone Box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        selectedFileName = "forwarded-space-claim.pdf"
                        fileSizeInfo = "842 KB · 2 pages · text extracted"
                        extractedSnippet = "NASA confirms Earth will go dark for six days in December"
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Cloud Upload Badge
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        CloudUploadIcon()
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Tap to choose a file",
                        color = Color(0xFF0F172A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "or drag and drop here",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "PDF  ·  DOCX  ·  TXT   /   Up to 10 MB",
                        color = Color(0xFF2563EB),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scan with camera button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        selectedFileName = "camera_scan_article.pdf"
                        fileSizeInfo = "1.2 MB · 1 page · OCR extracted"
                        extractedSnippet = "Breaking report claims unusual satellite signals detected over polar region."
                    },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScanFrameIconBlue()

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Scan with camera",
                        color = Color(0xFF2563EB),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Selected Document Section
            if (selectedFileName != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SELECTED DOCUMENT",
                        color = Color(0xFF2563EB),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFDCFCE7))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "✓  READY",
                            color = Color(0xFF166534),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Selected File Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFEFF6FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    DocPdfIcon()
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = selectedFileName!!,
                                        color = Color(0xFF0F172A),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = fileSizeInfo,
                                        color = Color(0xFF64748B),
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Close / Remove button
                            Text(
                                text = "✕",
                                color = Color(0xFF94A3B8),
                                fontSize = 16.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { selectedFileName = null }
                                    .padding(6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = extractedSnippet,
                            color = Color(0xFF334155),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // File Uploaded Success Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF0FDF4))
                        .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GreenCheckCircleIcon()

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "File uploaded successfully. The document is ready for analysis.",
                            color = Color(0xFF166534),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main Analyze Action Button
            if (isAnalyzing) {
                LaunchedEffect(Unit) {
                    delay(1800)
                    val isReal = !(extractedSnippet.contains("dark", ignoreCase = true) || extractedSnippet.contains("fake", ignoreCase = true))
                    val newItem = AnalysisItem(
                        id = System.currentTimeMillis().toString(),
                        publisher = selectedFileName ?: "Uploaded Document Source",
                        headline = extractedSnippet,
                        isReal = isReal,
                        confidence = if (isReal) 94 else 91,
                        timestamp = "Just now",
                        summary = if (isReal) "PDF document verified with NASA space research repositories." else "Fact check verified: Solar blackout claim debunked by astronomical societies."
                    )
                    onAnalysisComplete(newItem)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Extracting document claims & running AI verification...",
                        color = Color(0xFF2563EB),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2563EB))
                    )
                }
            } else {
                Button(
                    onClick = {
                        if (selectedFileName != null) {
                            isAnalyzing = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedFileName != null) Color(0xFF2563EB) else Color(0xFFE2E8F0),
                        contentColor = if (selectedFileName != null) Color.White else Color(0xFF94A3B8)
                    ),
                    enabled = selectedFileName != null
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        SparkleIcon()

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Analyze",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedFileName != null) Color.White else Color(0xFF94A3B8)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer Permission Note
            Text(
                text = "Only upload content you have permission to use.",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun CloudUploadIcon() {
    Canvas(modifier = Modifier.size(28.dp)) {
        val w = size.width
        val h = size.height

        // Cloud outline
        val cloudPath = Path().apply {
            moveTo(w * 0.25f, h * 0.65f)
            cubicTo(w * 0.1f, h * 0.65f, w * 0.1f, h * 0.4f, w * 0.3f, h * 0.4f)
            cubicTo(w * 0.35f, h * 0.15f, w * 0.65f, h * 0.15f, w * 0.7f, h * 0.4f)
            cubicTo(w * 0.9f, h * 0.4f, w * 0.9f, h * 0.65f, w * 0.75f, h * 0.65f)
            close()
        }

        drawPath(
            path = cloudPath,
            color = Color(0xFF2563EB),
            style = Stroke(width = 2.dp.toPx())
        )

        // Arrow Up inside cloud
        drawLine(
            color = Color(0xFF2563EB),
            start = Offset(w * 0.5f, h * 0.72f),
            end = Offset(w * 0.5f, h * 0.45f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF2563EB),
            start = Offset(w * 0.38f, h * 0.55f),
            end = Offset(w * 0.5f, h * 0.43f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF2563EB),
            start = Offset(w * 0.62f, h * 0.55f),
            end = Offset(w * 0.5f, h * 0.43f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ScanFrameIconBlue() {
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
            color = Color(0xFF2563EB),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun DocPdfIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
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
private fun GreenCheckCircleIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f

        drawCircle(
            color = Color(0xFF166534),
            radius = size.width / 2f - 1.dp.toPx(),
            style = Stroke(width = 1.8.dp.toPx())
        )

        val checkPath = Path().apply {
            moveTo(cx - 4.dp.toPx(), cy)
            lineTo(cx - 1.dp.toPx(), cy + 3.dp.toPx())
            lineTo(cx + 4.dp.toPx(), cy - 3.dp.toPx())
        }
        drawPath(
            path = checkPath,
            color = Color(0xFF166534),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UploadArticleScreenPreview() {
    UploadArticleScreen()
}
