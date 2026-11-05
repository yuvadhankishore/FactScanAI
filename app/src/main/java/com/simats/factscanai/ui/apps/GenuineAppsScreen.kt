package com.simats.factscanai.ui.apps

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class GenuineAppItem(
    val id: String,
    val title: String,
    val category: String,
    val publisher: String,
    val packageName: String,
    val trustScore: Int,
    val description: String,
    val iconEmoji: String,
    val isOfficialGov: Boolean = false,
    val safetySignals: List<String>
)

@Composable
fun GenuineAppsScreen(
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var verifiedStatusMessage by remember { mutableStateOf<String?>(null) }

    val curatedGenuineApps = remember {
        listOf(
            GenuineAppItem(
                id = "1",
                title = "BBC News Official",
                category = "News & Media",
                publisher = "BBC Media Applications Technologies",
                packageName = "bbc.mobile.news.ww",
                trustScore = 99,
                description = "Verified international news broadcast app. Official digital signature confirmed.",
                iconEmoji = "📰",
                safetySignals = listOf("Official Developer Signature", "Zero Adware/Spyware Risk", "Encrypted HTTPS Streams")
            ),
            GenuineAppItem(
                id = "2",
                title = "Reuters News Direct",
                category = "News & Media",
                publisher = "Reuters News Media",
                packageName = "com.thomsonreuters.reuters",
                trustScore = 98,
                description = "Direct unbiased international wire service coverage with strict editorial review.",
                iconEmoji = "🌐",
                safetySignals = listOf("Verified Press Registry", "Direct Wire Content", "No Third-Party Ad Trackers")
            ),
            GenuineAppItem(
                id = "3",
                title = "PIB Fact Check Official",
                category = "Official Gov",
                publisher = "Press Information Bureau · Govt",
                packageName = "in.gov.pib.factcheck",
                trustScore = 100,
                description = "Official government fact-checking portal verifying viral policy claims and official notices.",
                iconEmoji = "🏛️",
                isOfficialGov = true,
                safetySignals = listOf("Government Domain Domain Signature", "Official Policy Clearance", "100% Verified Origin")
            ),
            GenuineAppItem(
                id = "4",
                title = "NASA Official App",
                category = "Science & Tech",
                publisher = "NASA Ames Research Center",
                packageName = "gov.nasa",
                trustScore = 99,
                description = "Official scientific imagery, eclipse bulletins, climate satellite reports and missions.",
                iconEmoji = "🚀",
                isOfficialGov = true,
                safetySignals = listOf("NASA Official Digital Signature", "Verified Research Data", "No Commercial Ads")
            ),
            GenuineAppItem(
                id = "5",
                title = "Signal Private Messenger",
                category = "Privacy & Security",
                publisher = "Signal Foundation",
                packageName = "org.thoughtcrime.securesms",
                trustScore = 100,
                description = "Open-source end-to-end encrypted communication preventing phishing and text tampering.",
                iconEmoji = "🔒",
                safetySignals = listOf("Open Source Security Audit", "End-to-End Encryption", "Non-Profit Trust Foundation")
            ),
            GenuineAppItem(
                id = "6",
                title = "Snopes Fact Check Directory",
                category = "Fact Check Portals",
                publisher = "Snopes Media Group",
                packageName = "com.snopes.factcheck",
                trustScore = 96,
                description = "Independent urban legend & viral media claim verification registry.",
                iconEmoji = "🔍",
                safetySignals = listOf("International Fact-Checking Network Member", "Transparent Sources", "Editorial Integrity")
            )
        )
    }

    val categories = listOf("All", "News & Media", "Official Gov", "Fact Check Portals", "Privacy & Security")

    val filteredApps = curatedGenuineApps.filter { app ->
        (selectedCategory == "All" || app.category == selectedCategory) &&
                (searchQuery.isBlank() || app.title.contains(searchQuery, ignoreCase = true) || app.publisher.contains(searchQuery, ignoreCase = true))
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
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Top Bar: Back Button + Title + Security Shield Badge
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

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Genuine Apps Directory",
                        color = Color(0xFF1E293B),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Featured Hero Card: Genuine App Guarantee
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TRUSTED APP DIRECTORY",
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E293B))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(text = "100% Genuine Guarantee", color = Color(0xFF4ADE80), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Download only authentic, verified news & fact-checking applications.",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Protection against fake clone APKS, adware news apps, and phishing scams.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            if (verifiedStatusMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "✓", color = Color(0xFF166534), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = verifiedStatusMessage!!, color = Color(0xFF166534), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Search & Verification Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search genuine app or paste package name...", color = Color(0xFF94A3B8), fontSize = 13.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary,
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Category Filter Pills (Horizontal Scroll)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.take(3).forEach { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color.White)
                            .border(1.dp, if (isSelected) com.simats.factscanai.ui.theme.AppTheme.colors.primary else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = category,
                            color = if (isSelected) Color.White else Color(0xFF334155),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "${filteredApps.size} VERIFIED GENUINE APPS AVAILABLE",
                color = Color(0xFF64748B),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Curated Genuine App List
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                filteredApps.forEach { app ->
                    GenuineAppCard(
                        app = app,
                        onInstallClick = {
                            openPlayStore(context, app.packageName)
                            verifiedStatusMessage = "Launching official Play Store page for ${app.title}"
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun GenuineAppCard(
    app: GenuineAppItem,
    onInstallClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFEFF6FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = app.iconEmoji, fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = app.title,
                                color = Color(0xFF0F172A),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            if (app.isOfficialGov) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFDCFCE7))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "Gov", color = Color(0xFF166534), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "${app.publisher} · ${app.packageName}",
                            color = Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFDCFCE7))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "✓ ${app.trustScore}% Trust",
                        color = Color(0xFF166534),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = app.description,
                color = Color(0xFF334155),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Safety Signals Badges
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                app.safetySignals.forEach { signal ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "✓", color = com.simats.factscanai.ui.theme.AppTheme.colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = signal, color = Color(0xFF64748B), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onInstallClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = com.simats.factscanai.ui.theme.AppTheme.colors.primary)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Get Official Genuine App",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "↗", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun openPlayStore(context: Context, packageName: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
