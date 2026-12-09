package com.paiggysudoku.ui

import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

class AppHaptics(
    private val view: View,
    private val vibrator: Vibrator?
) {
    fun lightTick() {
        if (!Settings.hapticFeedback) return
        // OnePlus 8T feels View ticks weakly; prefer HEAVY_CLICK via Vibrator.
        if (vibratePrebaked(VibrationEffect.EFFECT_HEAVY_CLICK)) return
        if (vibratePrebaked(VibrationEffect.EFFECT_CLICK)) return
        view.isHapticFeedbackEnabled = true
        view.performHapticFeedback(
            HapticFeedbackConstants.LONG_PRESS,
            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
        )
    }

    fun confirmTick() {
        if (!Settings.hapticFeedback) return
        if (vibratePrebaked(VibrationEffect.EFFECT_DOUBLE_CLICK)) return
        lightTick()
    }

    /** Settings "Test" — always strongest reliable effect. */
    fun testTick() {
        if (vibratePrebaked(VibrationEffect.EFFECT_HEAVY_CLICK)) return
        if (vibratePrebaked(VibrationEffect.EFFECT_CLICK)) return
        view.isHapticFeedbackEnabled = true
        view.performHapticFeedback(
            HapticFeedbackConstants.LONG_PRESS,
            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
        )
    }

    private fun vibratePrebaked(effectId: Int): Boolean {
        val vib = vibrator ?: return false
        if (!vib.hasVibrator()) return false
        return try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                @Suppress("DEPRECATION")
                vib.vibrate(30)
                return true
            }
            val effect = VibrationEffect.createPredefined(effectId)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build()
                vib.vibrate(effect, attrs)
            } else {
                vib.vibrate(effect)
            }
            true
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun rememberAppHaptics(): AppHaptics {
    val view = LocalView.current
    val context = LocalContext.current
    return remember(view, context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        AppHaptics(view, vibrator)
    }
}
