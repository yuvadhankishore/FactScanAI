package com.simats.factscanai.ui.components

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

fun triggerScanCompletedHaptic(haptic: HapticFeedback?) {
    try {
        haptic?.performHapticFeedback(HapticFeedbackType.LongPress)
    } catch (_: Exception) {}
}

fun triggerSliderDragHaptic(haptic: HapticFeedback?) {
    try {
        haptic?.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    } catch (_: Exception) {}
}

fun triggerFakeNewsAlertHaptic(haptic: HapticFeedback?) {
    try {
        haptic?.performHapticFeedback(HapticFeedbackType.LongPress)
    } catch (_: Exception) {}
}
