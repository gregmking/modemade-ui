package com.gregmking.modemade.design.api

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import kotlin.math.abs

/** A finite normalized position, with out-of-range finite values clamped. */
fun normalizedProgress(value: Float?): Float? = value?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)

fun normalizedSeekRange(range: SeekRange): SeekRange? {
    val start = normalizedProgress(range.start) ?: return null
    val end = normalizedProgress(range.end) ?: return null
    return if (start < end) SeekRange(start, end) else null
}

internal class SeekDraft {
    var fraction by mutableStateOf<Float?>(null)
        private set

    fun update(value: Float) {
        fraction = normalizedProgress(value)
    }

    fun finish(): Float? = fraction.also { fraction = null }

    fun cancel() {
        fraction = null
    }
}

data class SeekInteraction(
    /** Read during draw/semantics so frequent playback ticks need not recompose the track. */
    val fraction: () -> Float,
    val enabled: Boolean,
    val focused: Boolean,
    val scrubbing: Boolean,
    val modifier: Modifier,
)

/**
 * Common seek behavior, independent of the track drawing. Chronology is deliberately LTR
 * regardless of the surrounding navigation direction. A pointer drag updates local preview
 * only, then commits exactly once on a successful release; cancellation clears the preview.
 * Semantics/keyboard changes are discrete commits. The skin owns a >=48dp track hit area.
 * [trackInset] is the distance between the hit-area edge and the painted track endpoint.
 * Change [interactionKey] when media identity changes to cancel an old touch session. A
 * non-null [onPreviewChange] value also signals touch ownership; null retires that session.
 */
@Composable
fun rememberSeekInteraction(
    position: () -> Float?,
    label: String,
    onCommit: (Float) -> Unit,
    enabled: Boolean,
    positionLabel: ((Float) -> String?)? = null,
    trackInset: Dp,
    interactionKey: Any? = null,
    onPreviewChange: ((Float?) -> Unit)? = null,
    onTouchChange: ((Boolean) -> Unit)? = null,
    // Continuous value controls may update after horizontal slop is won, never on speculative down.
    onContinuousChange: ((Float) -> Unit)? = null,
    /** How many even steps a drag ticks through. */
    steps: Int = 20,
    /** Fractions that feel stronger to pass, such as where chapters start. */
    stops: List<Float> = emptyList(),
    /**
     * For a track that slides under a fixed mark: how long the whole of it is. Dragging then
     * pulls the track along, and a tap that doesn't drag leaves the position alone.
     */
    travel: Dp = Dp.Unspecified,
): SeekInteraction {
    val latestPosition by rememberUpdatedState(position)
    val available by remember { derivedStateOf { normalizedProgress(latestPosition()) != null } }
    val canSeek = enabled && available
    val latestCommit by rememberUpdatedState(onCommit)
    val latestTouch by rememberUpdatedState(onTouchChange)
    val latestKey by rememberUpdatedState(interactionKey)
    val latestPreview by rememberUpdatedState(onPreviewChange)
    val latestContinuous by rememberUpdatedState(onContinuousChange)
    val draft = remember(canSeek, interactionKey) { SeekDraft() }
    var focused by remember { mutableStateOf(false) }
    val scrubbing by remember(draft) { derivedStateOf { draft.fraction != null } }
    val progress = { if (canSeek) draft.fraction ?: normalizedProgress(latestPosition()) ?: 0f else normalizedProgress(latestPosition()) ?: 0f }
    val haptic by rememberUpdatedState(rememberUiHaptics())
    val latestTravel by rememberUpdatedState(travel)
    val latestSteps by rememberUpdatedState(steps)
    val latestStops by rememberUpdatedState(stops)

    var input = Modifier.semantics {
        contentDescription = label
        val displayed = progress()
        progressBarRangeInfo = ProgressBarRangeInfo(displayed, 0f..1f)
        // Format the displayed fraction, including the touch preview, not stale playback time.
        if (available) positionLabel?.invoke(displayed)?.let { stateDescription = it }
        if (!canSeek) {
            disabled()
        } else {
            setProgress { requested ->
                val target = normalizedProgress(requested)
                if (target == null || target == normalizedProgress(latestPosition())) false
                else {
                    draft.cancel()
                    latestCommit(target)
                    true
                }
            }
        }
    }
    if (canSeek) {
        if (onTouchChange != null) input = input.pointerInput(draft, interactionKey, onTouchChange != null) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val touch = latestTouch
                touch?.invoke(true)
                try {
                    do { val event = awaitPointerEvent(PointerEventPass.Initial) } while (event.changes.any { it.pressed })
                } finally { touch?.invoke(false) }
            }
        }
        // A sliding track always has a whole-length one beside it, and that one takes the keys.
        if (!travel.isSpecified) input = input.seekKeyboard({ latestPosition() }, { latestCommit(it) }) { focused = it }
        input = input
            .pointerInput(draft, trackInset, interactionKey) {
                val inset = trackInset.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    val start = down.position
                    val pulled = latestTravel.isSpecified
                    val origin = normalizedProgress(latestPosition()) ?: 0f
                    fun fractionAt(x: Float): Float =
                        if (pulled) (origin - (x - start.x) / latestTravel.toPx().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        else ((x - inset) / (size.width - inset * 2f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    var dragging = false
                    var previousStep = -1
                    var previousStop = -1
                    // Snapshot callbacks for this touch session; a changed key invalidates it.
                    val commit = latestCommit
                    val preview = latestPreview
                    val continuous = latestContinuous
                    var applied: Float? = null
                    fun report(x: Float) {
                        val fraction = fractionAt(x)
                        draft.update(fraction)
                        val step = (fraction * latestSteps.coerceAtLeast(1)).toInt()
                        val stop = latestStops.count { it <= fraction }
                        if (dragging && previousStop >= 0 && stop != previousStop) haptic(UiHaptic.Chapter)
                        else if (dragging && previousStep >= 0 && step != previousStep) haptic(UiHaptic.ScrubTick)
                        previousStep = step
                        previousStop = stop
                        preview?.invoke(draft.fraction)
                    }
                    try {
                        report(start.x)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (latestKey != interactionKey || change.isConsumed || event.changes.any { it.id != down.id && it.pressed }) break
                            val dx = abs(change.position.x - start.x)
                            val dy = abs(change.position.y - start.y)
                            if (!dragging && dy > viewConfiguration.touchSlop && dy > dx) break
                            if (!change.pressed) {
                                if (!dragging && (change.position.x < 0f || change.position.x > size.width ||
                                            change.position.y < 0f || change.position.y > size.height)) break
                                report(change.position.x)
                                change.consume()
                                if (latestKey == interactionKey && (dragging || !pulled)) {
                                    if (!dragging) haptic(UiHaptic.Select)
                                    draft.finish()?.let { if (it != applied) commit(it) }
                                }
                                break
                            }
                            if (dragging || dx > viewConfiguration.touchSlop) {
                                dragging = true
                                report(change.position.x)
                                change.consume()
                                if (continuous != null) draft.fraction?.takeIf { it != applied }?.let {
                                    applied = it
                                    continuous(it)
                                }
                            } else {
                                // A parent vertical scroll recognizer can claim the event in Main.
                                val finalEvent = awaitPointerEvent(PointerEventPass.Final)
                                if (finalEvent.changes.firstOrNull { it.id == down.id }?.isConsumed != false) break
                            }
                        }
                    } finally {
                        // Also runs on system cancellation, disable, or composition removal.
                        draft.cancel()
                        preview?.invoke(null)
                    }
                }
            }
    }
    return SeekInteraction(progress, canSeek, canSeek && focused, scrubbing, input)
}

/** Physical left/right always follow the timeline, including in RTL layouts. Apply only when enabled. */
fun Modifier.seekKeyboard(
    position: () -> Float?,
    onCommit: (Float) -> Unit,
    onFocus: (Boolean) -> Unit,
): Modifier = this
    .onKeyEvent { event ->
        val direction = when (event.key) {
            Key.DirectionLeft -> -1
            Key.DirectionRight -> 1
            else -> 0
        }
        if (direction == 0) false else {
            if (event.type == KeyEventType.KeyDown) {
                val start = normalizedProgress(position()) ?: 0f
                val target = (start + direction * 0.05f).coerceIn(0f, 1f)
                if (target != start) onCommit(target)
            }
            true
        }
    }
    .onFocusChanged { onFocus(it.isFocused) }
    .focusable()
