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
import kotlin.math.roundToInt

/** Square, but for the corners that sit in the widget's own corners. */
internal fun nothingWidgetCover(source: Bitmap, size: Int, place: WidgetCover, density: Float, rtl: Boolean): Bitmap = cutWidgetCover(source, size, density) {
    val outer = CornerRadius(16.dp.toPx())
    val inner = CornerRadius(2.dp.toPx())
    val whole = place != WidgetCover.Row
    val left = if (whole || !rtl) outer else inner
    val right = if (whole || rtl) outer else inner
    Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, this@cutWidgetCover.size), left, right, right, left)) }
}

/** The player's strip of dots where the sound is known, else a line. Either way, now is red. */
internal fun nothingWidgetProgress(width: Int, height: Int, density: Float, fraction: Float, ink: WidgetInk, level: ((Float) -> Float?)?): Bitmap =
    widgetPicture(width, height, density) {
        val here = fraction.coerceIn(0f, 1f)
        if (level == null) {
            val thin = 2.dp.toPx()
            val at = (size.width * here).coerceIn(thin, size.width - thin)
            drawLine(ink.rest, Offset(0f, center.y), Offset(size.width, center.y), thin)
            drawLine(ink.played, Offset(0f, center.y), Offset(at, center.y), thin)
            drawLine(ink.now, Offset(at, center.y - 8.dp.toPx()), Offset(at, center.y + 8.dp.toPx()), 2.5.dp.toPx())
            return@widgetPicture
        }
        val rows = 6
        val pitch = size.height / rows
        val radius = pitch * 0.34f
        val columns = (size.width / pitch).toInt().coerceAtLeast(2)
        val step = (size.width - 2 * radius) / (columns - 1)
        val now = (here * (columns - 1)).roundToInt()
        for (column in 0 until columns) {
            val lit = when {
                column == now -> rows
                column > now -> 1
                else -> ((level(column / (columns - 1f)) ?: 0f) * rows).roundToInt().coerceAtLeast(1)
            }
            val color = if (column == now) ink.now else if (column < now) ink.played else ink.rest
            repeat(lit) { drawCircle(color, radius, Offset(radius + column * step, size.height - pitch / 2 - it * pitch)) }
        }
    }
