package com.gregmking.modemade.design.material

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

private val Rest = floatArrayOf(0.45f, 0.8f, 0.6f)
private val Peak = floatArrayOf(0.95f, 0.35f, 1f)
private val Beat = intArrayOf(310, 390, 270)

/** The mark on the current row: three bars that move while [playing] and rest when paused. */
@Composable
internal fun MaterialPlayingBars(playing: Boolean, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    // Composed only while playing, so a paused list schedules no frames.
    val moving = if (playing) moving() else null
    val amount = animateFloatAsState(if (playing) 1f else 0f, tween(250), label = "bars")
    Canvas(modifier) {
        val gap = size.width * 0.14f
        val width = (size.width - gap * 2) / 3
        repeat(3) { i ->
            val target = moving?.get(i)?.value ?: Rest[i]
            val h = size.height * (Rest[i] + (target - Rest[i]) * amount.value)
            drawRoundRect(color, Offset(i * (width + gap), size.height - h), Size(width, h), CornerRadius(width / 2))
        }
    }
}

@Composable
private fun moving(): List<State<Float>> {
    val beat = rememberInfiniteTransition(label = "playing")
    return List(3) { i ->
        beat.animateFloat(Rest[i], Peak[i], infiniteRepeatable(tween(Beat[i], easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bar-$i")
    }
}
