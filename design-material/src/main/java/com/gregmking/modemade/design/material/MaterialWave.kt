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

/**
 * The one wave this skin draws with, from progress bars to the icon. [height] gives its height in
 * pixels at an x; both ends settle flat, so it never looks cut off.
 */
internal fun DrawScope.drawWave(path: Path, from: Float, to: Float, y: Float, color: Color, thickness: Float,
    wavelength: Float, phase: Float, height: (Float) -> Float) {
    if (to <= from) return
    path.reset()
    val step = 2f
    val ease = 10.dp.toPx()
    var x = from
    var first = true
    while (true) {
        val edge = minOf(1f, (x - from) / ease, (to - x) / ease)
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
