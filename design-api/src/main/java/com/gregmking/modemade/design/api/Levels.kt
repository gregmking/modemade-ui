package com.gregmking.modemade.design.api

import androidx.compose.runtime.Stable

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
