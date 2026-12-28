package com.gregmking.modemade.design.api

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

data class MiniGestures(val modifier: Modifier, val offset: () -> Float, val lift: () -> Float, val alpha: () -> Float = { 1f })

/** Which side the next content comes in from after a swipe, in widths (+ is the right). */
private class MiniEntry {
    var from = 0f
    var at = 0L
    fun expect(side: Float) { from = side; at = SystemClock.uptimeMillis() }
    fun take(): Float {
        val side = if (SystemClock.uptimeMillis() - at < 1_500) from else 0f
        from = 0f
        return side
    }
}

/**
 * Swipe sideways to skip, up to open. Past a third of the width, or on a flick, the content leaves
 * the way it was pushed, then the action runs and the new content follows from the other side.
 * With nowhere to go it resists and never acts. [shown] identifies what is displayed: when it
 * changes without a swipe, the new content slides in a little. A tap still works below slop.
 */
@Composable
fun rememberMiniGestures(previous: LabeledAction?, next: LabeledAction?, onOpen: () -> Unit, key: Any?,
    spring: FiniteAnimationSpec<Float>, shown: Any? = key): MiniGestures {
    val latestPrev by rememberUpdatedState(previous)
    val latestNext by rememberUpdatedState(next)
    val latestOpen by rememberUpdatedState(onOpen)
    val latestKey by rememberUpdatedState(key)
    val scope = rememberCoroutineScope()
    val haptic by rememberUpdatedState(rememberUiHaptics())
    val velocity = rememberDragVelocity()
    val entry = remember { MiniEntry() }
    val settleX = remember { Animatable(0f) }
    val settleY = remember { Animatable(0f) }
    var width by remember { mutableFloatStateOf(1f) }
    var x by remember { mutableFloatStateOf(0f) }
    var y by remember { mutableFloatStateOf(0f) }
    var xActive by remember { mutableStateOf(false) }
    var yActive by remember { mutableStateOf(false) }
    fun offset() = if (xActive) x else settleX.value
    fun lift() = if (yActive) y else settleY.value

    var lastKey by remember { mutableStateOf(key) }
    var lastShown by remember { mutableStateOf(shown) }
    LaunchedEffect(key, shown) {
        val changed = lastShown != null && shown != null && lastShown != shown
        val keyed = lastKey != key
        lastKey = key; lastShown = shown
        if (!changed && !(keyed && entry.from != 0f)) return@LaunchedEffect
        val side = entry.take().let { if (it != 0f) it else ENTRY }
        // On the scope, not this effect: another change of key mustn't leave the content part way.
        scope.launch { settleX.snapTo(side * width); settleX.animateTo(0f, spring) }
    }

    var modifier: Modifier = Modifier.onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }.then(velocity.modifier)
    if (previous?.enabled == true || next?.enabled == true) modifier = modifier.pointerInput(key, previous?.enabled, next?.enabled) {
        val fling = FLING.toPx()
        var raw = 0f
        var fresh = 0f
        var latched = false
        var prev: LabeledAction? = null
        var forward: LabeledAction? = null
        fun finish(commit: Boolean) {
            val from = offset()
            val action = if (fresh < 0f) forward else prev
            val speed = if (commit) velocity.x else 0f
            val release = releaseOf(fresh, speed, fling)
            val side = sign(fresh)
            // A grab of content still settling the other way is not a push toward this side.
            val fire = commit && (latched && release != Release.FlungBack || release == Release.FlungOut) &&
                latestKey == key && action?.enabled == true
            xActive = false
            if (fire && !latched) haptic(UiHaptic.Threshold)
            // Pushed far enough, with nothing on that side.
            if (commit && action?.enabled != true && (abs(raw) >= size.width * 0.3f || release == Release.FlungOut)) haptic(UiHaptic.Reject)
            raw = 0f; fresh = 0f; latched = false
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                settleX.snapTo(from)
                if (fire) {
                    settleX.animateTo(side * width, tween(EXIT_MS))
                    if (latestKey == key) {
                        entry.expect(-side)
                        action.onClick()
                        // The new content brings itself in. If nothing changed, bring this back.
                        delay(1_000)
                        if (entry.from == 0f || xActive) return@launch
                        entry.from = 0f
                    }
                    settleX.animateTo(0f, spring)
                } else settleX.animateTo(0f, spring, initialVelocity = speed)
            }
        }
        try {
            detectHorizontalDragGestures(
                onDragStart = {
                    prev = latestPrev; forward = latestNext
                    x = settleX.value; raw = x; fresh = 0f; latched = false; xActive = true
                    scope.launch(start = CoroutineStart.UNDISPATCHED) { settleX.stop() }
                },
                onHorizontalDrag = { change, delta ->
                    change.consume(); raw += delta; fresh += delta
                    val visualAction = if (raw < 0f) forward else prev
                    val action = if (fresh < 0f) forward else prev
                    val allowed = visualAction?.enabled == true
                    val threshold = (size.width * 0.3f).coerceAtLeast(48.dp.toPx())
                    x = if (allowed) raw.coerceIn(-size.width.toFloat(), size.width.toFloat()) else
                        sign(raw) * (abs(raw) * 0.15f).coerceAtMost(20.dp.toPx())
                    // Re-grabbing an in-flight settle resumes visual offset, but cannot inherit
                    // a previous gesture's earned threshold/action. Fresh movement owns commit.
                    val crossed = action?.enabled == true && abs(fresh) >= threshold
                    if (crossed && !latched) haptic(UiHaptic.Threshold)
                    latched = crossed
                },
                onDragEnd = { finish(true) },
                onDragCancel = { finish(false) },
            )
        } finally { if (xActive) finish(false) }
    }
    modifier = modifier.pointerInput(key) {
        val fling = FLING.toPx()
        var raw = 0f
        var latched = false
        var open: () -> Unit = {}
        fun finish(commit: Boolean) {
            val from = lift()
            val release = releaseOf(raw, if (commit) velocity.y else 0f, fling)
            val fire = commit && (latched && release != Release.FlungBack || release == Release.FlungOut) && latestKey == key
            yActive = false; raw = 0f; latched = false
            if (fire) open()
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                settleY.snapTo(from)
                settleY.animateTo(0f, spring)
            }
        }
        try {
            detectVerticalDragGestures(
                onDragStart = {
                    open = latestOpen; raw = 0f; y = settleY.value; yActive = true; latched = false
                    scope.launch(start = CoroutineStart.UNDISPATCHED) { settleY.stop() }
                },
                onVerticalDrag = { change, delta ->
                    change.consume(); raw = (raw + delta).coerceAtMost(0f)
                    y = (raw * 0.45f).coerceAtLeast(-24.dp.toPx())
                    val crossed = -raw >= 28.dp.toPx()
                    if (crossed && !latched) haptic(UiHaptic.Threshold)
                    latched = crossed
                },
                onDragEnd = { finish(true) },
                onDragCancel = { finish(false) },
            )
        } finally { if (yActive) finish(false) }
    }
    return MiniGestures(modifier, ::offset, ::lift) { 1f - (abs(offset()) / width).coerceIn(0f, 1f) * 0.75f }
}

private val FLING = 900.dp
private const val ENTRY = 0.35f
private const val EXIT_MS = 140
