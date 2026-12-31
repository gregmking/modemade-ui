// Signature magnetic haptics adapted from Refrain (MIT), v1.9.3
// commit 711d7d3b56832b8f6f97a116242ef65b163a1960, core/haptics/Haptics.kt.
package com.gregmking.modemade.design.material

import android.Manifest
import android.annotation.SuppressLint
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.gregmking.modemade.design.api.ProvideUiHaptics
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.perform
import kotlinx.coroutines.CoroutineScope

/**
 * Gives [content] this skin's fuller vibrations for a row coming loose, a row going back and sound starting, on phones
 * that can make them. Everything else, and every other phone, keeps the platform's touch feedback. The app has to
 * ask for the VIBRATE permission.
 */
@RequiresPermission(Manifest.permission.VIBRATE)
@Composable
fun MaterialSignatureHaptics(content: UiSlot) {
    val feedback = LocalHapticFeedback.current
    val local = LocalContext.current
    val scope = rememberCoroutineScope()
    val context = local.applicationContext ?: local
    val haptics = remember(feedback, context, scope) {
        val vibrator = runCatching { context.getSystemService(VibratorManager::class.java)?.defaultVibrator }.getOrNull()
        SignatureHaptics(feedback, vibrator, scope)
    }
    ProvideUiHaptics(haptics::perform, content)
}

private class SignatureHaptics(private val feedback: HapticFeedback, private val vibrator: Vibrator?, private val scope: CoroutineScope) {
    private val detach = effect(VibrationEffect.Composition.PRIMITIVE_LOW_TICK to 0.40f, VibrationEffect.Composition.PRIMITIVE_CLICK to 0.80f, pause = 10)
    private val reattach = effect(VibrationEffect.Composition.PRIMITIVE_LOW_TICK to 0.45f)

    /** Sound starting: a rise, then the click. */
    private val play = effect(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE to 0.35f, VibrationEffect.Composition.PRIMITIVE_CLICK to 0.70f)

    /** [beats] one after another, [pause] milliseconds apart. Null when the phone can't make every one of them. */
    private fun effect(vararg beats: Pair<Int, Float>, pause: Int = 0): VibrationEffect? = runCatching {
        vibrator?.takeIf { it.hasVibrator() && it.areAllPrimitivesSupported(*IntArray(beats.size) { i -> beats[i].first }) }?.let {
            VibrationEffect.startComposition().apply {
                beats.forEachIndexed { i, (beat, strength) -> addPrimitive(beat, strength, if (i == 0) 0 else pause) }
            }.compose()
        }
    }.getOrNull()

    fun perform(event: UiHaptic) {
        val signature = when (event) {
            UiHaptic.Detach -> detach
            UiHaptic.Reattach -> reattach
            UiHaptic.Play -> play
            else -> null
        }
        // Never both: when the vibration was made, or Android chose not to make it, there's no touch feedback on top.
        if (!vibrate(signature)) feedback.perform(materialHaptics(event), scope)
    }

    @SuppressLint("MissingPermission") // Asked of the app, on MaterialSignatureHaptics.
    private fun vibrate(effect: VibrationEffect?): Boolean {
        val v = vibrator ?: return false
        if (effect == null) return false
        return runCatching { v.vibrate(effect, TOUCH); true }.getOrDefault(false)
    }

    private companion object {
        /** Follows the phone's setting for touch feedback. */
        val TOUCH: VibrationAttributes = VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build()
    }
}
