package com.gregmking.modemade.design.api

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

/**
 * How far a panel at the bottom has been pulled down, for a skin to draw it there. It follows the finger from a
 * [handle], or from a list inside that is already at its top ([scrolling]). Past a quarter of [height], or on a flick,
 * letting go takes it away; short of that it settles back.
 */
@Stable
class PullAway internal constructor(private val scope: CoroutineScope, private val fling: Float, private val far: Float) {
    private val offset = Animatable(0f)
    internal var settle: AnimationSpec<Float>? = null
    internal var onPast: () -> Unit = {}
    internal var onAway: suspend PullAway.(Float) -> Unit = {}
    private var past = false

    /** In pixels, never above its place. */
    val distance: Float get() = offset.value

    /** Of the panel, in pixels. The skin sets it. */
    var height by mutableFloatStateOf(1f)

    /** Off the bottom, for a panel that sees itself off. */
    suspend fun leave(spec: AnimationSpec<Float>, velocity: Float) { offset.animateTo(height, spec, velocity.coerceAtLeast(0f)) }

    private fun isFar() = offset.value > minOf(height * 0.25f, far)

    fun move(delta: Float) {
        // Now, not on a later frame, where it would undo what letting go started.
        scope.launch(start = CoroutineStart.UNDISPATCHED) { offset.snapTo((offset.value + delta).coerceAtLeast(0f)) }
        val now = isFar()
        if (now && !past) onPast()
        past = now
    }

    fun release(velocity: Float) {
        past = false
        if (offset.value <= 0f) return
        val away = velocity > fling || isFar() && velocity > -fling
        scope.launch {
            if (away) onAway(velocity)
            // Not away, or kept open by the caller.
            offset.animateTo(0f, settle ?: return@launch)
        }
    }

    val scrolling = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source != NestedScrollSource.UserInput || available.y >= 0f || offset.value <= 0f) return Offset.Zero
            val used = maxOf(available.y, -offset.value)
            move(used)
            return Offset(0f, used)
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
            move(available.y)
            return Offset(0f, available.y)
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (offset.value <= 0f) return Velocity.Zero
            release(available.y)
            return available
        }
    }
}

/** [onAway] is called when it is let go far enough, and may take its time: once it returns, a panel that is still there settles back. [onPast] is called when letting go would take it away. */
@Composable
fun rememberPullAway(onPast: () -> Unit = {}, onAway: suspend PullAway.(velocity: Float) -> Unit): PullAway {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val latestPast by rememberUpdatedState(onPast)
    val latestAway by rememberUpdatedState(onAway)
    val spec = Modemade.tokens.motion.componentSpec
    return remember(scope, density) {
        with(density) { PullAway(scope, 900.dp.toPx(), 160.dp.toPx()) }.apply {
            this.onPast = { latestPast() }
            this.onAway = { latestAway(it) }
        }
    }.also { it.settle = spec }
}

/** Pulls the panel from here. */
@Composable
fun Modifier.handle(pull: PullAway): Modifier =
    draggable(rememberDraggableState(pull::move), Orientation.Vertical, onDragStopped = { pull.release(it) })
