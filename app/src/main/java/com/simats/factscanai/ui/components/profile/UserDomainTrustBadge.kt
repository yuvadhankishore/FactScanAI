package com.simats.factscanai.ui.components.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.factscanai.data.model.UserDomainTrust

@Composable
fun UserDomainTrustBadge(
    trust: UserDomainTrust,
    modifier: Modifier = Modifier
) {
    if (trust == UserDomainTrust.NEUTRAL) return

    val isTrusted = trust == UserDomainTrust.USER_TRUSTED
    val bg = if (isTrusted) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
    val border = if (isTrusted) Color(0xFF86EFAC) else Color(0xFFFCA5A5)
    val fg = if (isTrusted) Color(0xFF166534) else Color(0xFF991B1B)
    val label = if (isTrusted) "★ YOUR TRUSTED SOURCE" else "⛔ IN YOUR FLAGGED LIST"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

