package com.simats.factscanai.ui.url

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import com.simats.factscanai.ui.analysis.FactCheckViewModel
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalClipboardManager
import com.simats.factscanai.model.AnalysisItem
import com.simats.factscanai.ui.components.CitationDocIcon
import com.simats.factscanai.ui.components.ContextualAiChatView
import com.simats.factscanai.ui.components.GlobeWebIcon
import com.simats.factscanai.ui.components.LinkChainIcon
import com.simats.factscanai.ui.components.LockNoticeIcon
import com.simats.factscanai.ui.components.ScanFrameIcon
import kotlinx.coroutines.delay

@Composable
fun CheckUrlScreen(
    viewModel: FactCheckViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onAnalysisComplete: (AnalysisItem) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var urlInput by remember { mutableStateOf("") }
    var screenMode by remember { mutableStateOf("CHAT") } // "CHAT" or "QUICK"
    val clipboardManager = LocalClipboardManager.current
    val theme = com.simats.factscanai.ui.theme.AppTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(com.simats.factscanai.ui.theme.AppTheme.colors.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top Bar: Back Button + Title + Help Icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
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
                        text = "Check News URL",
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

            // Mode Switcher: [💬 Chat with URL (Gemini)] | [⚡ Quick Verify]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xFFE2E8F0))
                        .padding(3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (screenMode == "CHAT") com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color.Transparent)
                                .clickable { screenMode = "CHAT" }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "💬 Chat with URL (Gemini)",
                                color = if (screenMode == "CHAT") Color.White else Color(0xFF475569),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (screenMode == "QUICK") com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color.Transparent)
                                .clickable { screenMode = "QUICK" }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "⚡ Quick Verify",
                                color = if (screenMode == "QUICK") Color.White else Color(0xFF475569),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (screenMode == "CHAT") {
                // Top URL bar for Chat mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = { Text("https://example.com/article...", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEFF6FF))
                            .clickable {
                                val text = clipboardManager.getText()?.text ?: ""
                                if (text.isNotBlank()) urlInput = text
                            }
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        Text(text = "Paste", color = com.simats.factscanai.ui.theme.AppTheme.colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                ContextualAiChatView(
                    contextType = "URL",
                    targetUrl = urlInput,
                    initialGreeting = "Hello! 🌐 I am your **URL Analysis Assistant** powered by Gemini 2.0 & deep learning models.\n\nEnter or paste any article URL above, and I will read the live webpage, verify its claims, detect clickbait or hoaxes, and answer any questions you have!",
                    suggestionChips = listOf(
                        "Verify this URL",
                        "Check geopolitical facts & boundaries",
                        "Cross-reference live wire records",
                        "Summarize the article",
                        "Is this website reliable?",
                        "List suspicious claims",
                        "Explain key takeaways"
                    ),
                    modifier = Modifier.weight(1f)
                )
            } else {
                // Quick verify scrollable column
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Top Link Icon Badge Container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFEFF6FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            LinkChainIcon()
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Headline
                    Text(
                        text = "Follow the source.",
                        color = Color(0xFF0F172A),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Subtitle
                    Text(
                        text = "We will read the public article, examine its claims and compare available evidence.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Text Field for URL Input
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = {
                            Text(
                                text = "https://example.com/article...",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Helper Row: "Supported: news outlets, blogs" + "Paste URL"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Supported: news outlets, blogs",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val text = clipboardManager.getText()?.text ?: ""
                                    if (text.isNotBlank()) urlInput = text
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            ClipboardIcon()
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Paste URL",
                                color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Domain Credibility & Verification Preview Banner
                    if (urlInput.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        val domain = remember(urlInput) {
                            try {
                                val clean = urlInput.trim().lowercase()
                                val host = if (clean.startsWith("http://") || clean.startsWith("https://")) {
                                    java.net.URI(clean).host ?: clean
                                } else {
                                    java.net.URI("https://$clean").host ?: clean
                                }
                                host.removePrefix("www.")
                            } catch (_: Exception) {
                                urlInput.take(25)
                            }
                        }
                        val isHighTrust = remember(domain) {
                            listOf("reuters.com", "apnews.com", "bbc.com", "who.int", "nasa.gov", "nature.com", "pib.gov.in", "gov.in", "cdc.gov", "nih.gov").any { domain.endsWith(it) }
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isHighTrust) Color(0xFFF0FDF4) else Color(0xFFF8FAFC)
                            ),
                            border = BorderStroke(1.dp, if (isHighTrust) Color(0xFFBBF7D0) else Color(0xFFE2E8F0)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isHighTrust) Color(0xFF16A34A) else Color(0xFF3B82F6))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isHighTrust) "AUTHORITATIVE DOMAIN: $domain" else "TARGET DOMAIN: $domain",
                                        color = if (isHighTrust) Color(0xFF166534) else Color(0xFF1E293B),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isHighTrust)
                                        "Verified institutional publisher indexed in primary facts database. AI will inspect specific claims and context."
                                    else
                                        "Multi-stage verification active: AI will extract claims, check sovereign boundaries, and explain evidence reasoning.",
                                    color = if (isHighTrust) Color(0xFF15803D) else Color(0xFF64748B),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Error Banner
                    if (uiState.errorMessage != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                            border = BorderStroke(1.dp, Color(0xFFFECACA)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.errorMessage ?: "",
                                    color = Color(0xFF991B1B),
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { viewModel.clearError() }) {
                                    Text("Dismiss", color = Color(0xFFDC2626), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Analyze URL Action Button
                    if (uiState.isAnalyzing) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Analyzing URL with FactScan AI engine...",
                                    color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(com.simats.factscanai.ui.theme.AppTheme.colors.primary)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                val trimmed = urlInput.trim()
                                val formatted = if (!trimmed.startsWith("http://", ignoreCase = true) && !trimmed.startsWith("https://", ignoreCase = true)) {
                                    "https://$trimmed"
                                } else {
                                    trimmed
                                }
                                if (formatted.isNotBlank()) {
                                    viewModel.analyze(formatted, "URL") { item ->
                                        onAnalysisComplete(item)
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                ScanFrameIcon()
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Analyze URL",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // WHAT WE CHECK Info Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "WHAT WE CHECK",
                                color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GlobeWebIcon()
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Original publisher and source context",
                                    color = Color(0xFF0F172A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CitationDocIcon()
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Claims, citations, and author attribution",
                                    color = Color(0xFF0F172A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LockNoticeIcon()
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Cross-referenced fact-checking registry",
                                    color = Color(0xFF0F172A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }
    }
}

@Composable
private fun ClipboardIcon(color: androidx.compose.ui.graphics.Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary) {
    Canvas(modifier = Modifier.size(14.dp)) {
        drawRoundRect(
            color = color,
            topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
            size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CheckUrlScreenPreview() {
    CheckUrlScreen()
}
