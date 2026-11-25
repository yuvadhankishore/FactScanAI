package com.simats.factscanai.ui.share

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModelProvider
import com.simats.factscanai.MainActivity
import com.simats.factscanai.data.local.VerificationStorage
import com.simats.factscanai.ui.components.DebunkCardGenerator
import com.simats.factscanai.ui.theme.FactScanAITheme

class ShareVerifyActivity : ComponentActivity() {

    private lateinit var viewModel: ShareVerifyViewModel
    private lateinit var storage: VerificationStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[ShareVerifyViewModel::class.java]
        storage = VerificationStorage(applicationContext)

        processIncomingShare(intent)

        setContent {
            FactScanAITheme {
                val uiState by viewModel.uiState.collectAsState()
                val bgInteraction = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(
                            interactionSource = bgInteraction,
                            indication = null
                        ) { finish() },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* consume clicks on card */ }
                    ) {
                        ShareVerifyOverlayCard(
                            uiState = uiState,
                            onDismiss = { finish() },
                            onShareDebunkCard = { item ->
                                DebunkCardGenerator.generateAndShareDebunkCard(this@ShareVerifyActivity, item)
                            },
                            onOpenFullApp = { _ ->
                                val launchIntent = Intent(this@ShareVerifyActivity, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                }
                                startActivity(launchIntent)
                                finish()
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processIncomingShare(intent)
    }

    private fun processIncomingShare(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val mime = intent.type ?: ""
        if (mime.startsWith("text/")) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra(Intent.EXTRA_SUBJECT) ?: ""
            viewModel.verifySharedContent(sharedText, storage)
        }
    }
}
