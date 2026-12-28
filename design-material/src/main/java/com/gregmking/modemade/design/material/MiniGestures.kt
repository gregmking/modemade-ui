package com.gregmking.modemade.design.material

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.rememberUiHaptics
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

internal data class MiniGestures(val modifier: Modifier, val offset: () -> Float, val lift: () -> Float)

/** Click continues to work below gesture slop; disabled/end-of-queue swipes resist and never act. */
@Composable
internal fun rememberMiniGestures(previous: LabeledAction?, next: LabeledAction?, onOpen: () -> Unit, key: Any?): MiniGestures {
    val latestPrev by rememberUpdatedState(previous)
    val latestNext by rememberUpdatedState(next)
    val latestOpen by rememberUpdatedState(onOpen)
    val latestKey by rememberUpdatedState(key)
    val scope = rememberCoroutineScope()
    val haptic by rememberUpdatedState(rememberUiHaptics())
    val spring = MaterialMotion.component<Float>()
    val settleX = remember { Animatable(0f) }
    val settleY = remember { Animatable(0f) }
    var x by remember { mutableFloatStateOf(0f) }
    var y by remember { mutableFloatStateOf(0f) }
    var xActive by remember { mutableStateOf(false) }
    var yActive by remember { mutableStateOf(false) }
    fun offset() = if (xActive) x else settleX.value
    fun lift() = if (yActive) y else settleY.value
    var modifier: Modifier = Modifier
    if (previous?.enabled == true || next?.enabled == true) modifier = modifier.pointerInput(key, previous?.enabled, next?.enabled) {
        var raw = 0f
        var fresh = 0f
        var latched = false
        var prev: LabeledAction? = null
        var forward: LabeledAction? = null
        fun finish(commit: Boolean) {
            val shown = offset()
            val action = if (fresh < 0f) forward else prev
            val fire = commit && latched && latestKey == key && action?.enabled == true
            xActive = false
            raw = 0f; fresh = 0f; latched = false
            if (fire) action?.onClick()
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                settleX.snapTo(shown)
                settleX.animateTo(0f, spring)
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
        var raw = 0f
        var latched = false
        var open: () -> Unit = {}
        fun finish(commit: Boolean) {
            val shown = lift()
            val fire = commit && latched && latestKey == key
            yActive = false; raw = 0f; latched = false
            if (fire) open()
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                settleY.snapTo(shown)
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
    return MiniGestures(modifier, ::offset, ::lift)
}
