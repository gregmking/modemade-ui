package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class UiHaptic { Select, ScrubTick, Threshold, Confirm, Detach, Reattach,
    /** An ordinary button press. */ Press,
    /** A gesture that has nowhere to go. */ Reject,
    /** Sound starts. */ Play,
    /** Sound stops. */ Pause,
    /** Liked or followed; taking it back is [Select]. */ Like,
    /** The finger on a progress bar passes into another chapter. */ Chapter,
    /** A list pulled past its end. */ ListEnd,
    /** A place to ask opens. */ Open,
    /** A question is on its way. */ Send,
    /** An answer, or more of one, begins. */ Answer,
    /** The microphone is on. */ Listen,
    /** Something didn't work, and says so. */ Problem }

/** One tap of a pattern, [after] milliseconds from the start of it. */
data class HapticBeat(val type: HapticFeedbackType, val after: Long = 0L)

/** Plain platform feedback for a skin with no opinion. */
fun defaultHaptics(event: UiHaptic): List<HapticBeat> = listOf(HapticBeat(when (event) {
    UiHaptic.Select, UiHaptic.Reattach, UiHaptic.Answer, UiHaptic.Listen -> HapticFeedbackType.SegmentTick
    UiHaptic.ScrubTick -> HapticFeedbackType.SegmentFrequentTick
    UiHaptic.Threshold, UiHaptic.Detach, UiHaptic.Chapter -> HapticFeedbackType.GestureThresholdActivate
    UiHaptic.Press, UiHaptic.Play, UiHaptic.Pause, UiHaptic.Open, UiHaptic.Send -> HapticFeedbackType.VirtualKey
    UiHaptic.Reject, UiHaptic.Problem -> HapticFeedbackType.Reject
    UiHaptic.Confirm, UiHaptic.Like -> HapticFeedbackType.Confirm
    UiHaptic.ListEnd -> HapticFeedbackType.GestureEnd
}))

/** Optional host policy; the default plays the skin's own patterns with platform touch feedback (no VIBRATE permission). */
private val LocalUiHaptics = staticCompositionLocalOf<((UiHaptic) -> Unit)?> { null }

@Composable
fun ProvideUiHaptics(handler: (UiHaptic) -> Unit, content: UiSlot) {
    CompositionLocalProvider(LocalUiHaptics provides handler, content = content)
}

@Composable
fun rememberUiHaptics(): (UiHaptic) -> Unit {
    val custom = LocalUiHaptics.current
    val platform = LocalHapticFeedback.current
    val skin = Modemade.skinOrNull
    val scope = rememberCoroutineScope()
    return custom ?: remember(platform, skin, scope) { { event -> platform.perform(skin?.haptics(event) ?: defaultHaptics(event), scope) } }
}

/** Plays [beats]; the first is immediate, so a press never feels late. */
fun HapticFeedback.perform(beats: List<HapticBeat>, scope: CoroutineScope) {
    beats.firstOrNull()?.let { performHapticFeedback(it.type) }
    if (beats.size > 1) scope.launch {
        for (i in 1 until beats.size) {
            delay((beats[i].after - beats[i - 1].after).coerceAtLeast(0L))
            performHapticFeedback(beats[i].type)
        }
    }
}
