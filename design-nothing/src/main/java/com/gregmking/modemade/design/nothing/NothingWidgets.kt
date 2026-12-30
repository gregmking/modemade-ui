package com.gregmking.modemade.design.nothing

import android.graphics.Bitmap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.WidgetCover
import com.gregmking.modemade.design.api.WidgetInk
import com.gregmking.modemade.design.api.cutWidgetCover
import com.gregmking.modemade.design.api.widgetPicture
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** A record, with room around it for [nothingWidgetRing]. In a list there's no ring, and of three side by side only the first is round. */
internal fun nothingWidgetCover(source: Bitmap, size: Int, place: WidgetCover, density: Float): Bitmap {
    val margin = when (place) {
        WidgetCover.Song, WidgetCover.Episode -> size * 9 / 104
        WidgetCover.Row -> size * 9 / 80
        else -> 0
    }
    return cutWidgetCover(source, size, density, margin) {
        val whole = Rect(Offset.Zero, this.size).deflate(margin.toFloat())
        Path().apply {
            if (place == WidgetCover.Second || place == WidgetCover.Third) addRoundRect(RoundRect(whole, CornerRadius(whole.width * 12 / 92)))
            else addOval(whole)
        }
    }
}

/** The record's edge: a dot for every 48th of the audio, from the top, and a larger red one for now. */
internal fun nothingWidgetRing(size: Int, density: Float, fraction: Float, ink: WidgetInk): Bitmap = widgetPicture(size, size, density) {
    val dots = 48
    val now = if (fraction < 0f) -1 else (fraction.coerceAtMost(1f) * dots).roundToInt().coerceAtMost(dots - 1)
    val dot = 2.dp.toPx()
    val reach = this.size.width / 2 - dot - 1.5.dp.toPx()
    for (i in 0 until dots) {
        val turn = i * 2 * PI.toFloat() / dots
        val at = Offset(center.x + reach * sin(turn), center.y - reach * cos(turn))
        drawCircle(if (i == now) ink.now else if (i < now) ink.played else ink.rest, if (i == now) dot * 1.7f else dot, at)
    }
}

/**
 * The player's strip of dots: as tall as the sound where that's known, else one dot high, and at least two where a
 * chapter starts. Where there's only room for a line, it's a line of dots. Either way, now is red.
 */
internal fun nothingWidgetProgress(width: Int, height: Int, density: Float, fraction: Float, ink: WidgetInk, level: ((Float) -> Float?)?, marks: List<Float>): Bitmap =
    widgetPicture(width, height, density) {
        val here = fraction.coerceIn(0f, 1f)
        if (size.height < 16.dp.toPx()) {
            val pitch = 6.dp.toPx()
            val columns = (size.width / pitch).toInt().coerceAtLeast(2)
            val now = (here * (columns - 1)).roundToInt()
            for (column in 0 until columns) {
                val color = if (column == now) ink.now else if (column < now) ink.played else ink.rest
                drawCircle(color, (if (column == now) 3.4 else 2.0).dp.toPx(), Offset((column + 0.5f) * pitch, center.y))
            }
            return@widgetPicture
        }
        val rows = 6
        val pitch = size.height / rows
        val radius = pitch * 0.35f
        val columns = (size.width / pitch).toInt().coerceAtLeast(2)
        val step = (size.width - 2 * radius) / (columns - 1)
        val now = (here * (columns - 1)).roundToInt()
        val starts = marks.mapTo(HashSet()) { (it.coerceIn(0f, 1f) * (columns - 1)).roundToInt() }
        for (column in 0 until columns) {
            val least = if (column in starts) 2 else 1
            val lit = when {
                column == now -> rows
                column > now || level == null -> least
                else -> ((level(column / (columns - 1f)) ?: 0f) * rows).roundToInt().coerceAtLeast(least)
            }
            val color = if (column == now) ink.now else if (column < now) ink.played else ink.rest
            repeat(lit) { drawCircle(color, radius, Offset(radius + column * step, size.height - pitch / 2 - it * pitch)) }
        }
    }
