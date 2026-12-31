package com.gregmking.modemade.showcase

import com.gregmking.modemade.design.api.SoundLevels
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

/** Stands in for measured sound; the showcase plays none. */
internal val showcaseLevels: SoundLevels = FixtureLevels()

/** Fixed, made-up levels. */
private class FixtureLevels(private val steps: Int = 57) : SoundLevels {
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
