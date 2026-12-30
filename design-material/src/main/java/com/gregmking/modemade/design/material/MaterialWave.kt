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

/**
 * The one wave this skin draws with, from progress bars to the icon. [height] gives its height in
 * pixels at an x. Both ends settle flat, so a tall wave never looks cut off; a low, even one looks better without
 * [settles]. That one grows to its full height over its first wavelength, so a short piece doesn't bob about.
 */
internal fun DrawScope.drawWave(path: Path, from: Float, to: Float, y: Float, color: Color, thickness: Float,
    wavelength: Float, phase: Float, settles: Boolean = true, height: (Float) -> Float) {
    if (to <= from) return
    path.reset()
    val step = 2f
    val ease = 10.dp.toPx()
    val grown = if (settles) 1f else ((to - from) / wavelength).coerceAtMost(1f)
    var x = from
    var first = true
    while (true) {
        val edge = if (settles) minOf(1f, (x - from) / ease, (to - x) / ease) else grown
        val at = y + sin(2 * PI * (x / wavelength - phase)).toFloat() * height(x) * edge
        if (first) { path.moveTo(x, at); first = false } else path.lineTo(x, at)
        if (x >= to) break
        x = (x + step).coerceAtMost(to)
    }
    drawPath(path, color, style = Stroke(thickness, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** A straight piece of the track, its round ends inside [from]..[to]. */
internal fun DrawScope.drawTrack(from: Float, to: Float, y: Float, color: Color, thickness: Dp) {
    val stroke = thickness.toPx()
    val a = from + stroke / 2
    val b = (to - stroke / 2).coerceAtLeast(a)
    if (to > from) drawLine(color, Offset(a, y), Offset(b, y), stroke, cap = StrokeCap.Round)
}
