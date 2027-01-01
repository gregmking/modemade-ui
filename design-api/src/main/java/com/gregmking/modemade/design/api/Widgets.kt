package com.gregmking.modemade.design.api

import android.graphics.Bitmap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/*
 * Home screen widgets are drawn by the launcher, which takes pictures and not Compose. These are the
 * pictures a skin makes for one. They're made off the main thread, so nothing here may read state.
 */

/**
 * Where a cover sits in a widget: as the whole of it, for a song or an episode, at the start of a row, in a
 * list of episodes, or as one of three side by side.
 */
enum class WidgetCover { Song, Episode, Row, Listed, First, Second, Third }

/** [played] and [rest] of the progress, and [now], the place between them. */
class WidgetInk(val played: Color, val rest: Color, val now: Color)

/** A widget's colors, taken from a cover. [accent] is under the play button, [quiet] under the others, and [rest] is the progress still to come. */
class WidgetPalette(val container: Color, val title: Color, val text: Color, val accent: Color, val onAccent: Color,
    val quiet: Color, val onQuiet: Color, val rest: Color = quiet) {
    val ink get() = WidgetInk(accent, rest, accent)
}

/** Draws into a new picture of [width] by [height] pixels. */
fun widgetPicture(width: Int, height: Int, density: Float, draw: DrawScope.() -> Unit): Bitmap {
    val bitmap = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    CanvasDrawScope().draw(Density(density), LayoutDirection.Ltr, Canvas(bitmap.asImageBitmap()), Size(width.toFloat(), height.toFloat()), draw)
    return bitmap
}

/** [source] cropped to a square and cut to [outline], in a picture of [size] pixels with [margin] left around it. */
fun cutWidgetCover(source: Bitmap, size: Int, density: Float, margin: Int = 0, outline: DrawScope.() -> Path): Bitmap = widgetPicture(size, size, density) {
    // A clip has no soft edge here, so the outline is painted first and the picture laid only where it is.
    val side = minOf(source.width, source.height)
    val whole = Rect(Offset.Zero, this.size)
    drawContext.canvas.apply {
        saveLayer(whole, Paint())
        drawPath(outline(), Paint().apply { isAntiAlias = true })
        drawImageRect(source.asImageBitmap(), IntOffset((source.width - side) / 2, (source.height - side) / 2), IntSize(side, side),
            IntOffset(margin, margin), IntSize(size - 2 * margin, size - 2 * margin), Paint().apply { filterQuality = FilterQuality.High; blendMode = BlendMode.SrcIn })
        restore()
    }
}

internal fun plainWidgetCover(source: Bitmap, size: Int, density: Float): Bitmap = cutWidgetCover(source, size, density) {
    Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, this@cutWidgetCover.size), CornerRadius(this@cutWidgetCover.size.width * 0.2f))) }
}

internal fun plainWidgetProgress(width: Int, height: Int, density: Float, fraction: Float, ink: WidgetInk): Bitmap = widgetPicture(width, height, density) {
    val stroke = 4.dp.toPx()
    val end = size.width - stroke / 2
    val at = stroke / 2 + (end - stroke / 2) * fraction.coerceIn(0f, 1f)
    drawLine(ink.rest, Offset(at, center.y), Offset(end, center.y), stroke, StrokeCap.Round)
    drawLine(ink.played, Offset(stroke / 2, center.y), Offset(at, center.y), stroke, StrokeCap.Round)
}
