package com.gregmking.modemade.design.api

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/** A row that is pulled aside for one of its two actions. See [rememberRowSwipe]. */
class RowSwipe internal constructor(
    /** For the whole row, which takes the finger. */
    val modifier: Modifier,
    /** What can be done by swiping now, for a screen reader to offer too. */
    val actions: List<LabeledAction>,
    /** Which side shows: 1 is the left one, -1 the right one and 0 neither. */
    val side: Float,
    /** What the side that shows does. */
    val action: LabeledAction?,
    private val shown: () -> Float,
    private val leaving: () -> Boolean,
) {
    /** How far to move the row's own part, for a row this [width] wide. Read it while drawing. */
    fun offset(width: Float): Float = shown().let { if (leaving()) it else it.coerceIn(-width / 2, width / 2) }
}

/**
 * For a skin whose rows move with the finger alone: past a fixed distance, or on a flick, letting go takes the action,
 * and the row goes back by [spec]. One that is removed by its action leaves first. [key] is the item the row shows.
 */
@Composable
fun rememberRowSwipe(start: LabeledAction?, end: LabeledAction?, enabled: Boolean, key: Any?, spec: FiniteAnimationSpec<Float>): RowSwipe {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val latestStart by rememberUpdatedState(start)
    val latestEnd by rememberUpdatedState(end)
    val latestEnabled by rememberUpdatedState(enabled)
    val latestKey by rememberUpdatedState(key)
    val haptic by rememberUpdatedState(rememberUiHaptics())
    val scope = rememberCoroutineScope()
    val settle = remember(key) { Animatable(0f) }
    var raw by remember(key) { mutableFloatStateOf(0f) }
    var held by remember(key) { mutableStateOf(false) }
    var sessionStart by remember(key) { mutableStateOf<LabeledAction?>(null) }
    var sessionEnd by remember(key) { mutableStateOf<LabeledAction?>(null) }
    fun actionFor(offset: Float) = if ((offset > 0f) != rtl) sessionStart else sessionEnd
    fun shown() = if (held) raw else settle.value
    val actions = listOfNotNull(start, end).filter { it.enabled }
    val velocity = rememberDragVelocity()
    var width by remember { mutableFloatStateOf(1f) }
    var leaving by remember(key) { mutableStateOf(false) }
    val modifier = if (enabled && actions.isNotEmpty()) Modifier.onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }.then(velocity.modifier).pointerInput(key, rtl, start?.enabled, end?.enabled) {
        var fresh = 0f
        var armed = false
        fun finish(commit: Boolean) {
            val visible = shown()
            val action = actionFor(raw)
            val speed = if (commit) velocity.x else 0f
            val toward = sign(raw)
            val release = releaseOf(fresh, speed, 800.dp.toPx())
            val fire = commit && (armed && release != Release.FlungBack || release == Release.FlungOut) && latestEnabled && latestKey == key &&
                action?.enabled == true && sign(fresh) == toward
            if (fire && !armed) haptic(UiHaptic.Threshold)
            held = false; raw = 0f; fresh = 0f; armed = false
            if (fire && action.removes) {
                leaving = true
                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    settle.snapTo(visible)
                    settle.animateTo(toward * width, tween(180), initialVelocity = speed)
                    // The list may have moved on meanwhile; only this item may be removed.
                    if (latestKey != key) return@launch
                    (if ((toward > 0f) != rtl) latestStart else latestEnd)?.takeIf { it.enabled && it.removes }?.onClick()
                    // Normally the row is gone by now. If it was refused, bring it back.
                    delay(500)
                    leaving = false
                    settle.animateTo(0f, spec)
                }
                return
            }
            if (fire) action.onClick()
            scope.launch(start = CoroutineStart.UNDISPATCHED) { settle.snapTo(visible); settle.animateTo(0f, spec, initialVelocity = speed) }
        }
        try {
            detectHorizontalDragGestures(onDragStart = start@{
                if (leaving) return@start
                sessionStart = latestStart; sessionEnd = latestEnd; raw = settle.value; fresh = 0f; held = true; armed = false
                scope.launch(start = CoroutineStart.UNDISPATCHED) { settle.stop() }
            }, onHorizontalDrag = drag@{ change, delta ->
                change.consume()
                if (!held) return@drag
                raw += delta; fresh += delta
                if (actionFor(raw)?.enabled != true) raw = 0f
                val crossed = abs(fresh) >= 64.dp.toPx() && actionFor(fresh)?.enabled == true && actionFor(fresh) == actionFor(raw)
                if (crossed && !armed) haptic(UiHaptic.Threshold)
                armed = crossed
            }, onDragEnd = { if (held) finish(true) }, onDragCancel = { if (held) finish(false) })
        } finally { if (held) finish(false) }
    } else Modifier
    // Which side shows, not how far: only a change of side recomposes the row during a drag.
    val side by remember(key) { derivedStateOf { shown().let { if (abs(it) > 1f) sign(it) else 0f } } }
    return RowSwipe(modifier, actions, side, if (side == 0f) null else actionFor(side), ::shown) { leaving }
}
