package com.chaipuzzles.app.ui.components

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

class ChaiHaptics(private val view: View, private val enabled: Boolean) {
    fun tick() {
        if (enabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun tap() {
        if (enabled) view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun confirm() {
        if (enabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    fun reject() {
        if (enabled) view.performHapticFeedback(HapticFeedbackConstants.REJECT)
    }
}

@Composable
fun rememberChaiHaptics(enabled: Boolean): ChaiHaptics {
    val view = LocalView.current
    return remember(view, enabled) { ChaiHaptics(view, enabled) }
}
