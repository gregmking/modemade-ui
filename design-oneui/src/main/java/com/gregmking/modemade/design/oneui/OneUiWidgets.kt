package com.gregmking.modemade.design.oneui

import android.graphics.Bitmap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import com.gregmking.modemade.design.api.WidgetCover
import com.gregmking.modemade.design.api.WidgetPalette
import com.gregmking.modemade.design.api.cutWidgetCover

/** A card in the cover's own color, deep enough for white words, the same in light and dark. A gray cover has a gray one. */
internal fun oneUiWidgetPalette(cover: Bitmap): WidgetPalette {
    val card = readable(coverColor(cover) ?: Color(0xFF55555C), Color.White, 6f)
    // The buttons beside play are the card's own color, so that only one that is on has a circle.
    return WidgetPalette(card, title = Color.White, text = Color.White.copy(alpha = 0.86f).compositeOver(card), accent = Color.White, onAccent = Color(0xFF17171A),
        quiet = card, onQuiet = Color.White, rest = Color.White.copy(alpha = 0.28f))
}

private const val SIDE = 48
private const val HUES = 24

/** The color there is most of, counting strong ones for more. Null where there is hardly any. */
internal fun coverColor(cover: Bitmap): Color? {
    val small = Bitmap.createScaledBitmap(cover, SIDE, SIDE, true)
    // A picture kept by the graphics card can't be read.
    val readable = if (small.config == Bitmap.Config.HARDWARE) small.copy(Bitmap.Config.ARGB_8888, false) else small
    val pixels = IntArray(SIDE * SIDE)
    readable.getPixels(pixels, 0, SIDE, 0, 0, SIDE, SIDE)
    val weight = FloatArray(HUES)
    val sums = Array(HUES) { FloatArray(3) }
    val hsv = FloatArray(3)
    for (pixel in pixels) {
        android.graphics.Color.colorToHSV(pixel, hsv)
        if (hsv[1] < 0.2f || hsv[2] < 0.15f) continue
        // Half a step on, so that the reds on both sides of 0 are counted as one.
        val hue = (hsv[0] / 360 * HUES + 0.5f).toInt() % HUES
        val counts = hsv[1] * hsv[2]
        weight[hue] += counts
        val color = Color(pixel)
        sums[hue][0] += color.red * counts
        sums[hue][1] += color.green * counts
        sums[hue][2] += color.blue * counts
    }
    val best = weight.indices.maxBy { weight[it] }
    if (weight[best] < pixels.size * 0.01f) return null
    val (red, green, blue) = sums[best].map { it / weight[best] }
    return Color(red, green, blue)
}

/** Round in a row, and a square with soft corners everywhere else, softer where it is small. */
internal fun oneUiWidgetCover(source: Bitmap, size: Int, place: WidgetCover, density: Float): Bitmap = cutWidgetCover(source, size, density) {
    val corner = when (place) {
        WidgetCover.Row -> 0.5f
        // A widget two cells across shows its cover small, above the words.
        WidgetCover.Song, WidgetCover.Episode, WidgetCover.Listed -> 0.3f
        WidgetCover.First, WidgetCover.Second, WidgetCover.Third -> 0.24f
    }
    Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, this@cutWidgetCover.size), CornerRadius(this@cutWidgetCover.size.width * corner))) }
}
