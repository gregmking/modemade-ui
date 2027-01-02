package com.gregmking.modemade.design.material

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** Material 3 Expressive's own wave: how far it swings to each side, and how long one turn is. */
internal val WaveHeight = 3.dp
internal val WaveLength = 40.dp

/** One turn where there is only room for a mark, as in Material's own short wave. */
internal val ShortWaveLength = 20.dp

/**
 * The one wave this skin draws with. It is even: every turn is [height] pixels high. Where it [settles], both ends
 * lie flat, so a tall wave never looks cut off. Otherwise it grows to its full height over its first wavelength, so a
 * short piece doesn't bob about. Keep [height] within [smoothWave], or its crests turn into points.
 */
fun Path.wave(from: Float, to: Float, y: Float, wavelength: Float, phase: Float, height: Float, settles: Boolean = false) {
    reset()
    if (to <= from) return
    val ease = minOf(wavelength, to - from) / 2
    val grown = ((to - from) / wavelength).coerceAtMost(1f)
    var x = from
    while (true) {
        val edge = if (settles) minOf(1f, (x - from) / ease, (to - x) / ease).let { it * it * (3 - 2 * it) } else grown
        val at = y + sin(2 * PI * (x / wavelength - phase)).toFloat() * height * edge
        if (x == from) moveTo(x, at) else lineTo(x, at)
        if (x >= to) break
        x = (x + 2f).coerceAtMost(to)
    }
}

/** The highest wave that a line of [thickness] can follow: its crests are still rounder than the line's own edge. */
fun smoothWave(wavelength: Float, thickness: Float): Float {
    val turn = wavelength / (2 * PI.toFloat())
    return turn * turn / (thickness * 0.75f)
}

internal fun DrawScope.drawWave(path: Path, from: Float, to: Float, y: Float, color: Color, thickness: Float,
    wavelength: Float, phase: Float, height: Float, settles: Boolean = false) {
    if (to <= from) return
    path.wave(from, to, y, wavelength, phase, height, settles)
    drawPath(path, color, style = Stroke(thickness, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** A straight piece of the track, its round ends inside [from]..[to]. */
internal fun DrawScope.drawTrack(from: Float, to: Float, y: Float, color: Color, thickness: Dp) {
    val stroke = thickness.toPx()
    val a = from + stroke / 2
    val b = (to - stroke / 2).coerceAtLeast(a)
    if (to > from) drawLine(color, Offset(a, y), Offset(b, y), stroke, cap = StrokeCap.Round)
}
