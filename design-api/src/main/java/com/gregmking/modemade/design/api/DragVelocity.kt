package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import kotlin.math.abs
import kotlin.math.sign

/**
 * How fast the finger is moving, in pixels a second. Watches without consuming anything, so it
 * sits beside the gesture that needs it, and a finger that rests before lifting reads as still.
 */
@Stable
class DragVelocity internal constructor() {
    private val tracker = VelocityTracker()
    val x: Float get() = tracker.calculateVelocity().x
    val y: Float get() = tracker.calculateVelocity().y

    /** Place before the gesture, on an element that doesn't move with the finger. */
    val modifier: Modifier = Modifier.pointerInput(this) {
        awaitPointerEventScope {
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull() ?: continue
                if (change.changedToDownIgnoreConsumed()) tracker.resetTracking()
                tracker.addPointerInputChange(change)
            }
        }
    }
}

@Composable
fun rememberDragVelocity(): DragVelocity = remember { DragVelocity() }

/** What letting go at [velocity] adds to a drag whose own movement was [fresh]. */
enum class Release { Settled, FlungOut, FlungBack }

fun releaseOf(fresh: Float, velocity: Float, minimum: Float): Release = when {
    fresh == 0f || abs(velocity) < minimum -> Release.Settled
    sign(velocity) == sign(fresh) -> Release.FlungOut
    else -> Release.FlungBack
}
