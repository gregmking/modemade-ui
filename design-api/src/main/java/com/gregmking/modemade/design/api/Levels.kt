package com.gregmking.modemade.design.api

import androidx.compose.runtime.Stable
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

/**
 * How loud the sound is, 0 to 1, for a progress bar to draw. The app measures its own playback;
 * this never listens to the microphone. Read in draw, so a change redraws without recomposing.
 */
@Stable
interface SoundLevels {
    /** The level heard at [fraction] of what is playing, or null if that part hasn't been heard. */
    fun at(fraction: Float): Float?
    /** The level right now. */
    val now: Float
}

/** What a bar shows for a part nobody has heard yet, such as after a jump ahead. */
const val QUIET_LEVEL = 0.3f

fun SoundLevels?.shown(fraction: Float): Float = (this?.at(fraction) ?: QUIET_LEVEL).coerceIn(0.12f, 1f)

/** Fixed, made-up levels for previews and tests. */
class FixtureLevels(private val steps: Int = 57) : SoundLevels {
    override fun at(fraction: Float) = sample(fraction * (steps - 1))
    override val now = 0.66f

    private fun sample(i: Float): Float {
        fun h(n: Float): Float = abs(sin(n * 12.9898) * 43758.5453).let { (it - floor(it)).toFloat() }
        val a = floor(i)
        val f = i - a
        val k = f * f * (3 - 2 * f)
        val z = h(a) * (1 - k) + h(a + 1) * k
        return (0.3f + 0.5f * z + 0.24f * sin(i * 0.19f + 0.6f)).coerceIn(0.16f, 1f)
    }
}
