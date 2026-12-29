package com.gregmking.modemade.design.api

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.ceil
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sqrt

/**
 * How loud one piece of audio was at each moment, filled in as it plays. The app adds what its own
 * player is about to play, by position in the piece, so a jump or a replay lands in the right place
 * and nothing depends on how far ahead the player buffers.
 *
 * One thread adds and any thread reads. A reader may see a level a moment late, never a wrong place.
 */
class RecordedLevels {
    /** Decibels below full scale, plus one, a byte per [STEP_MS]; 0 is not heard yet. */
    @Volatile private var steps = ByteArray(0)
    @Volatile private var sum = 0.0
    @Volatile private var squares = 0.0
    @Volatile private var count = 0

    /** [power] is the mean square of the samples in the step that holds [positionMs], 0 to 1. */
    fun add(positionMs: Long, power: Float) {
        val index = positionMs / STEP_MS
        if (positionMs < 0L || index >= MAX_STEPS) return
        val i = index.toInt()
        if (i >= steps.size) steps = steps.copyOf(max(i + 1, (steps.size * 2).coerceIn(1200, MAX_STEPS)))
        val below = if (power <= 0f) FLOOR_DB else (-10 * log10(power)).coerceIn(0f, FLOOR_DB)
        val old = steps[i].toInt() and 0xff
        steps[i] = (below.toInt() + 1).toByte()
        if (below < SILENCE_DB) {
            if (old != 0 && old - 1 < SILENCE_DB) return // counted the first time round
            sum += below; squares += below * below; count++
        }
    }

    /** The level around [fraction] of a piece [durationMs] long, or null if that part hasn't played. */
    fun at(fraction: Float, durationMs: Long): Float? {
        if (durationMs <= 0L) return null
        val now = steps
        // As wide as one column of a phone's progress bar.
        val half = (durationMs / 114f / STEP_MS).coerceAtLeast(1f)
        val center = fraction.coerceIn(0f, 1f) * durationMs / STEP_MS
        var total = 0f
        var heard = 0
        for (i in (center - half).toInt().coerceAtLeast(0)..ceil(center + half).toInt().coerceAtMost(now.size - 1)) {
            val v = now[i].toInt() and 0xff
            if (v != 0) { total += v - 1; heard++ }
        }
        return if (heard == 0) null else shape(total / heard, MIDDLE)
    }

    /** The level at one moment, for something that moves with the beat. */
    fun near(positionMs: Long): Float {
        val now = steps
        if (positionMs < 0L || positionMs / STEP_MS >= now.size) return 0f
        val i = (positionMs / STEP_MS).toInt()
        val v = now[i].toInt() and 0xff
        return if (v == 0) 0f else shape((v - 1).toFloat(), 0.6f)
    }

    /**
     * Loud records are loud all the way through, so a plain meter would draw them as a flat line.
     * What shows is how each part compares with the rest of the same piece.
     */
    private fun shape(below: Float, middle: Float): Float {
        if (below >= SILENCE_DB) return 0f
        val n = count
        if (n < 2) return middle
        val mean = (sum / n).toFloat()
        val spread = sqrt(max(0.0, squares / n - (sum / n) * (sum / n))).toFloat().coerceIn(3f, 9f)
        return (middle + 0.26f * (mean - below) / spread).coerceIn(0f, 1f)
    }

    companion object {
        const val STEP_MS = 50L
        private const val FLOOR_DB = 90f
        private const val SILENCE_DB = 60f
        private const val MIDDLE = 0.55f
        private const val MAX_STEPS = 12 * 60 * 60 * 20 // twelve hours
    }
}

/**
 * [recorded] as a progress bar draws it. The app's [position] only moves a few times a second, so
 * between those the current level follows the clock. With animations off, it stays with [position].
 */
@Composable
fun rememberSoundLevels(recorded: RecordedLevels?, position: () -> Long, durationMs: Long, playing: Boolean): SoundLevels? {
    if (recorded == null) return null
    val latest by rememberUpdatedState(position)
    val now = remember(recorded) { mutableFloatStateOf(0f) }
    LaunchedEffect(recorded, playing) {
        if (!playing) { now.floatValue = 0f; return@LaunchedEffect }
        val scale = coroutineContext[MotionDurationScale]
        snapshotFlow { scale?.scaleFactor ?: 1f }.collectLatest { speed ->
            if (speed <= 0f) snapshotFlow { latest() }.collect { now.floatValue = recorded.near(it) }
            var from = latest()
            var since = System.nanoTime()
            while (true) {
                val told = latest()
                if (told != from) { from = told; since = System.nanoTime() }
                now.floatValue = recorded.near(told + ((System.nanoTime() - since) / 1_000_000L).coerceAtMost(400L))
                delay(80)
                // Frames stop with the screen, and so does this.
                withInfiniteAnimationFrameNanos {}
            }
        }
    }
    return remember(recorded, durationMs) {
        object : SoundLevels {
            override fun at(fraction: Float) = recorded.at(fraction, durationMs)
            override val now get() = now.floatValue
        }
    }
}

/**
 * The levels of what played lately, by the app's own name for each piece. Measured from the samples the
 * app is already decoding: no microphone, no extra decoding, and nothing is saved.
 */
class LevelStore(private val kept: Int = 6) {
    private val pieces = object : LinkedHashMap<String, RecordedLevels>(8, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, RecordedLevels>) = size > kept
    }

    /** The levels for [id], made the first time it's asked for. */
    @Synchronized fun of(id: String): RecordedLevels = pieces.getOrPut(id) { RecordedLevels() }

    @Synchronized fun clear() = pieces.clear()
}

/** Turns samples into [RecordedLevels] steps. Used only by the thread that plays the audio. */
class LevelTap {
    private var into: RecordedLevels? = null
    private var framesPerStep = 0
    private var stepMs = 0L
    private var frames = 0
    private var power = 0.0

    /** Playback starts, or restarts after a seek, at [positionUs] in the piece. */
    fun start(levels: RecordedLevels?, positionUs: Long, sampleRate: Int) {
        into = levels
        framesPerStep = (sampleRate * RecordedLevels.STEP_MS / 1000L).toInt().coerceAtLeast(1)
        stepMs = positionUs / 1000L
        frames = 0
        power = 0.0
    }

    /** One frame's mean square across its channels. */
    fun frame(square: Float) {
        power += square
        if (++frames < framesPerStep) return
        into?.add(stepMs, (power / frames).toFloat())
        stepMs += RecordedLevels.STEP_MS
        frames = 0
        power = 0.0
    }
}
