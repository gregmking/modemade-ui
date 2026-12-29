package com.gregmking.modemade.design.api

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

/**
 * A media app's player as a sheet over its pages, moved by one offset: opening, closing and dragging all
 * drive the same value. It follows the finger, and the finger's speed on
 * release carries into the animation. A downward flick, or letting go past the collapse point (a
 * tick marks it), calls [onClose]. Otherwise it settles back. On a player taller than the screen,
 * pulling down from the top moves the sheet too.
 *
 * The back gesture calls [onBack] and shrinks the sheet as it goes, unless [previewBack] is false
 * because something inside the player closes first. [onCovers] says when the sheet is mostly on
 * screen, so the pages underneath can be kept from TalkBack and the keyboard. While [locked], as when
 * a finger is on the seek bar, it stays where it is.
 *
 * [content] gets the modifier that moves it.
 */
@Composable
fun AppPlayerSheet(
    open: Boolean,
    onClose: () -> Unit,
    onBack: () -> Unit = onClose,
    previewBack: Boolean = true,
    locked: Boolean = false,
    onCovers: (Boolean) -> Unit = {},
    content: @Composable (Modifier) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics by rememberUpdatedState(rememberUiHaptics())
    val screenHeight = LocalWindowInfo.current.containerSize.height.toFloat().coerceAtLeast(1f)
    val offset = remember { Animatable(if (open) 0f else screenHeight) }
    val backProgress = remember { Animatable(0f) }
    var past by remember { mutableStateOf(false) }
    fun mark(now: Boolean) {
        if (now && !past) haptics(UiHaptic.Threshold)
        past = now
    }
    // Critically damped: no bounce at the top edge, and released velocity carries through.
    val settle = remember { spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium, visibilityThreshold = 0.5f) }
    var releaseVelocity by remember { mutableFloatStateOf(0f) }
    var shown by remember { mutableStateOf(open) }
    LaunchedEffect(open) {
        if (open) {
            // Reopened before it finished closing, it carries on from where it is.
            if (!shown) offset.snapTo(screenHeight)
            shown = true
            backProgress.snapTo(0f)
            past = false
            offset.animateTo(0f, settle)
        } else if (shown) {
            val velocity = releaseVelocity.coerceAtLeast(0f)
            releaseVelocity = 0f
            offset.animateTo(screenHeight, settle, initialVelocity = velocity)
            shown = false
            backProgress.snapTo(0f)
        }
    }
    val isOpen by rememberUpdatedState(open)
    val covers by remember(screenHeight) { derivedStateOf { isOpen && offset.value < screenHeight / 2 } }
    val currentOnCovers by rememberUpdatedState(onCovers)
    LaunchedEffect(covers) { currentOnCovers(covers) }

    val flingSpeed = with(LocalDensity.current) { FLING_VELOCITY.toPx() }
    val close by rememberUpdatedState(onClose)
    fun place(target: Float) {
        // Snap now, not on a later frame: a queued snap landing after the finger lifts would
        // cancel the settle animation and leave the sheet stuck where it was let go.
        scope.launch(start = CoroutineStart.UNDISPATCHED) { offset.snapTo(target) }
        mark(target > screenHeight * COLLAPSE_AT)
    }
    fun moveTo(target: Float) = place(target.coerceAtLeast(0f))
    fun release(velocity: Float) {
        if (velocity > flingSpeed || (offset.value > screenHeight * COLLAPSE_AT && velocity > -flingSpeed)) {
            releaseVelocity = velocity
            close()
        } else {
            past = false
            scope.launch { offset.animateTo(0f, settle, initialVelocity = velocity) }
        }
    }
    var pulled by remember { mutableFloatStateOf(0f) }
    val dragState = rememberDraggableState { delta ->
        pulled += delta
        // Down follows the finger. Up resists, since there is nowhere to go.
        val room = screenHeight * 0.04f
        place(if (pulled >= 0f) pulled else pulled * room / (room - pulled))
    }
    val scrolling = remember(screenHeight, flingSpeed) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Pushed back up, the sheet closes the gap before the page scrolls again.
                if (!isOpen || source != NestedScrollSource.UserInput || available.y >= 0f || offset.value <= 0f) return Offset.Zero
                val used = maxOf(available.y, -offset.value)
                moveTo(offset.value + used)
                return Offset(0f, used)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (!isOpen || source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
                moveTo(offset.value + available.y)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!isOpen || offset.value <= 0f) return Velocity.Zero
                release(available.y)
                return available
            }
        }
    }
    if (!shown) return

    // Registered when the sheet opens, so it outranks the pages' own back handlers; otherwise
    // the swipe would act on the page hidden underneath.
    PredictiveBackHandler(enabled = open) { events ->
        try {
            events.collect {
                if (previewBack) {
                    backProgress.snapTo(BackEasing.transform(it.progress))
                    mark(it.progress > COLLAPSE_AT)
                }
            }
            onBack()
        } catch (e: CancellationException) {
            past = false
            scope.launch { backProgress.animateTo(0f, settle) }
            throw e
        }
    }
    content(
        Modifier
            .nestedScroll(scrolling)
            // Before the offset, so drag deltas are measured against the screen, not the moving
            // sheet. Off while closing, so it never catches touches meant for the pages.
            .draggable(dragState, Orientation.Vertical, enabled = open && !locked,
                onDragStarted = { offset.stop(); pulled = offset.value }, onDragStopped = { release(it) })
            // Moved by placement, so the pages take touches as soon as they're uncovered.
            .offset { IntOffset(0, offset.value.roundToInt()) }
            .graphicsLayer {
                val back = backProgress.value
                scaleX = 1f - 0.1f * back
                scaleY = 1f - 0.1f * back
                translationY = 48.dp.toPx() * back
                // Corners round as soon as it moves, so it reads as a card.
                val p = maxOf(back, offset.value / screenHeight).coerceIn(0f, 1f)
                shape = RoundedCornerShape(32.dp * (p * 4f).coerceAtMost(1f))
                clip = p > 0f
            },
    )
}

/** Android's predictive back guidance: quick at first, then slower. */
private val BackEasing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

/** A release faster than this closes (down) or keeps open (up) the sheet. */
private val FLING_VELOCITY = 125.dp

/** How far (fraction of the screen) the sheet must be pulled down before release closes it. */
private const val COLLAPSE_AT = 0.22f
