package com.simats.factscanai.ui.upload

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import com.simats.factscanai.ui.analysis.FactCheckViewModel
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
// removed duplicate import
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.simats.factscanai.model.AnalysisItem
import com.simats.factscanai.ui.components.ContextualAiChatView
import androidx.compose.ui.platform.LocalClipboardManager
import com.simats.factscanai.ui.components.ScanFrameIcon
import com.simats.factscanai.ui.components.SparkleIcon
import kotlinx.coroutines.delay

@Composable
fun UploadArticleScreen(
    viewModel: FactCheckViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onAnalysisComplete: (AnalysisItem) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var fileSizeInfo by remember { mutableStateOf("") }
    var extractedSnippet by remember { mutableStateOf("") }
    var isExtractingText by remember { mutableStateOf(false) }

    var isAnalyzing by remember { mutableStateOf(false) }
    var screenMode by remember { mutableStateOf("CHAT") } // "CHAT" or "QUICK"
    val clipboardManager = LocalClipboardManager.current

    // File / Image picker launcher with automatic Google ML Kit OCR for screenshots
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val path = it.lastPathSegment ?: "document.pdf"
            val fileName = path.substringAfterLast('/')
            selectedFileName = if (fileName.isNotBlank()) fileName else "uploaded_document.pdf"
            
            val isImage = fileName.endsWith(".jpg", ignoreCase = true) ||
                    fileName.endsWith(".jpeg", ignoreCase = true) ||
                    fileName.endsWith(".png", ignoreCase = true) ||
                    fileName.endsWith(".webp", ignoreCase = true)

            isExtractingText = true
            if (isImage) {
                fileSizeInfo = "Screenshot/Photo · Scanning with ML Kit OCR..."
                coroutineScope.launch {
                    try {
                        val ocrText = withContext(Dispatchers.IO) {
                            com.simats.factscanai.data.local.OcrHelper.extractTextFromUri(context, it)
                        }
                        extractedSnippet = if (ocrText.isNotBlank()) ocrText else "Extracted text from $selectedFileName"
                        fileSizeInfo = "Screenshot/Photo · ML Kit OCR completed"
                    } finally {
                        isExtractingText = false
                    }
                }
            } else {
                fileSizeInfo = "1 file · Document loaded"
                coroutineScope.launch {
                    try {
                        val cleanedText = withContext(Dispatchers.IO) {
                            context.contentResolver.openInputStream(it)?.use { stream ->
                                val bytes = stream.readBytes()
                                val text = String(bytes, Charsets.UTF_8).filter { ch ->
                                    ch.isLetterOrDigit() || ch.isWhitespace() || ch in ".,:;?!'\"-()/@#%&+=<>[]"
                                }
                                text.replace(Regex("\\s+"), " ").trim()
                            }
                        }
                        extractedSnippet = if (!cleanedText.isNullOrBlank() && cleanedText.length > 20) cleanedText.take(4000) else "Document content: $selectedFileName"
                    } catch (e: Exception) {
                        extractedSnippet = "Uploaded document: $selectedFileName"
                    } finally {
                        isExtractingText = false
                    }
                }
            }
        }
    }

    // Camera capture launcher for scanning printed articles with ML Kit OCR
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            selectedFileName = "camera_scanned_article.jpg"
            fileSizeInfo = "Captured photo · Extracting text with ML Kit OCR..."
            isExtractingText = true
            coroutineScope.launch {
                try {
                    val ocrText = withContext(Dispatchers.IO) {
                        com.simats.factscanai.data.local.OcrHelper.extractTextFromBitmap(bitmap)
                    }
                    extractedSnippet = if (ocrText.isNotBlank()) ocrText else "Captured camera photo. Text could not be clearly resolved."
                    fileSizeInfo = "Captured photo · ML Kit OCR completed"
                } finally {
                    isExtractingText = false
                }
            }
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        }
    }

    val theme = com.simats.factscanai.ui.theme.AppTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(com.simats.factscanai.ui.theme.AppTheme.colors.background)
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Upload Article",
                            color = Color(0xFF1E293B),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEFF6FF))
                                .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LIVE 2026",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D4ED8)
                            )
                        }
                    }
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

            // Mode Switcher: [💬 Chat with Text] | [⚡ Quick Analysis]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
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
                                text = "💬 Chat with Text",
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
                                text = "⚡ Quick Analysis",
                                color = if (screenMode == "QUICK") Color.White else Color(0xFF475569),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (screenMode == "CHAT") {
                // Top Controls for Document Upload in Chat Mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFEFF6FF))
                            .clickable { filePickerLauncher.launch("*/*") }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📂 Upload Doc", color = com.simats.factscanai.ui.theme.AppTheme.colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFEFF6FF))
                            .clickable {
                                val permission = Manifest.permission.CAMERA
                                if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                                    cameraLauncher.launch(null)
                                } else {
                                    cameraPermissionLauncher.launch(permission)
                                }
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📷 Camera OCR", color = com.simats.factscanai.ui.theme.AppTheme.colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFEFF6FF))
                            .clickable {
                                val text = clipboardManager.getText()?.text ?: ""
                                if (text.isNotBlank()) {
                                    extractedSnippet = text
                                    selectedFileName = "pasted_text_snippet.txt"
                                    fileSizeInfo = "Clipboard text loaded"
                                }
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📋 Paste Text", color = com.simats.factscanai.ui.theme.AppTheme.colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (!selectedFileName.isNullOrBlank() || extractedSnippet.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📄", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${selectedFileName ?: "Text Snippet"} (${extractedSnippet.length} chars loaded)",
                                color = Color(0xFF00E5FF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                ContextualAiChatView(
                    contextType = "DOCUMENT",
                    targetText = extractedSnippet,
                    initialGreeting = "Hello! 📄 I am your **FactScan Document & Text Assistant** powered by deep verification models.\n\nUpload a file, take a camera photo with OCR, or paste text above, and I will analyze its factual claims, detect misleading hoaxes, and answer your questions!",
                    suggestionChips = listOf(
                        "Fact-check this document",
                        "Verify geopolitical & country claims",
                        "Cross-reference Wikipedia & registries",
                        "Summarize key points",
                        "Find misleading claims",
                        "Explain in simple words",
                        "Check source reliability"
                    ),
                    modifier = Modifier.height(480.dp)
                )
            } else {

            Spacer(modifier = Modifier.height(12.dp))

            // Step Progress Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(com.simats.factscanai.ui.theme.AppTheme.colors.primary)
            )

            Spacer(modifier = Modifier.height(20.dp))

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
                    .dashedBorder(
                        strokeWidth = 1.5.dp,
                        color = Color(0xFF93C5FD),
                        cornerRadius = 20.dp
                    )
                    .clickable {
                        filePickerLauncher.launch("*/*")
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
                        color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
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
                        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                            cameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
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
                        color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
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
                        color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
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

                        OutlinedTextField(
                            value = extractedSnippet,
                            onValueChange = { extractedSnippet = it },
                            placeholder = { Text("Document text snippet for analysis...", color = Color(0xFF94A3B8), fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF8FAFC),
                                unfocusedContainerColor = Color(0xFFF8FAFC),
                                focusedBorderColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A)
                            )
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

                Spacer(modifier = Modifier.height(14.dp))

                // Evidence Reasoning Preview Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔬", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MULTI-DOMAIN REASONING ACTIVE",
                                color = Color(0xFF1E293B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Engine cross-examines sovereign geography, medical registries, astronomical ephemerides, and institutional wires. Result includes step-by-step why-this-result justification.",
                            color = Color(0xFF64748B),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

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

            // Main Analyze Action Button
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
                            text = "Extracting document claims & verifying with FactScan AI...",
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
            } else if (isExtractingText) {
                // OCR / Text Extraction Progress Indicator
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Extracting article content with OCR...",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                val hasContent = extractedSnippet.isNotBlank() || selectedFileName != null
                Button(
                    onClick = {
                        val inputToSend = if (extractedSnippet.isNotBlank()) extractedSnippet else "Document: ${selectedFileName ?: "Uploaded Document"}"
                        viewModel.analyze(inputToSend, "DOCUMENT_UPLOAD") { item ->
                            onAnalysisComplete(item)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasContent) com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color(0xFFE2E8F0),
                        contentColor = if (hasContent) Color.White else Color(0xFF94A3B8)
                    ),
                    enabled = hasContent && !isExtractingText
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        SparkleIcon()

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Analyze Document",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasContent) Color.White else Color(0xFF94A3B8)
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
}

@Composable
private fun CloudUploadIcon(color: androidx.compose.ui.graphics.Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary) {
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
            color = color,
            style = Stroke(width = 2.dp.toPx())
        )

        // Arrow Up inside cloud
        drawLine(
            color = color,
            start = Offset(w * 0.5f, h * 0.72f),
            end = Offset(w * 0.5f, h * 0.45f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.38f, h * 0.55f),
            end = Offset(w * 0.5f, h * 0.43f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.62f, h * 0.55f),
            end = Offset(w * 0.5f, h * 0.43f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ScanFrameIconBlue(color: androidx.compose.ui.graphics.Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary) {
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
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun DocPdfIcon(color: androidx.compose.ui.graphics.Color = com.simats.factscanai.ui.theme.AppTheme.colors.primary) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = color,
            topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
            size = Size(w - 6.dp.toPx(), h - 4.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawLine(color = color, start = Offset(7.dp.toPx(), 7.dp.toPx()), end = Offset(w - 7.dp.toPx(), 7.dp.toPx()), strokeWidth = 1.5.dp.toPx())
        drawLine(color = color, start = Offset(7.dp.toPx(), 12.dp.toPx()), end = Offset(w - 10.dp.toPx(), 12.dp.toPx()), strokeWidth = 1.5.dp.toPx())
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

private fun Modifier.dashedBorder(
    strokeWidth: Dp,
    color: Color,
    cornerRadius: Dp,
    dashLength: Dp = 6.dp,
    gapLength: Dp = 4.dp
): Modifier = this.drawWithContent {
    drawContent()
    val stroke = Stroke(
        width = strokeWidth.toPx(),
        pathEffect = PathEffect.dashPathEffect(
            floatArrayOf(dashLength.toPx(), gapLength.toPx()),
            0f
        )
    )
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
        style = stroke
    )
}
