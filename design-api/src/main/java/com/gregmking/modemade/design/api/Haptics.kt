package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

enum class UiHaptic { Select, ScrubTick, Threshold, Confirm, Detach, Reattach,
    /** An ordinary button press. */ Press,
    /** A gesture that has nowhere to go. */ Reject }

/** Optional host policy; the default uses platform touch feedback (no VIBRATE permission). */
private val LocalUiHaptics = staticCompositionLocalOf<((UiHaptic) -> Unit)?> { null }

@Composable
fun ProvideUiHaptics(handler: (UiHaptic) -> Unit, content: UiSlot) {
    CompositionLocalProvider(LocalUiHaptics provides handler, content = content)
}

@Composable
fun rememberUiHaptics(): (UiHaptic) -> Unit {
    val custom = LocalUiHaptics.current
    val platform = LocalHapticFeedback.current
    return custom ?: remember(platform) {
        { event ->
            platform.performHapticFeedback(when (event) {
                UiHaptic.Select -> HapticFeedbackType.SegmentTick
                UiHaptic.ScrubTick -> HapticFeedbackType.SegmentFrequentTick
                UiHaptic.Threshold, UiHaptic.Detach -> HapticFeedbackType.GestureThresholdActivate
                UiHaptic.Reattach -> HapticFeedbackType.SegmentTick
                UiHaptic.Press -> HapticFeedbackType.VirtualKey
                UiHaptic.Reject -> HapticFeedbackType.Reject
                UiHaptic.Confirm -> HapticFeedbackType.Confirm
            })
        }
    }
}
