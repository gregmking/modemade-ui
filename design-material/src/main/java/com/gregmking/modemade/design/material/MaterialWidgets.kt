package com.gregmking.modemade.design.material

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.WidgetCover
import com.gregmking.modemade.design.api.WidgetInk
import com.gregmking.modemade.design.api.WidgetPalette
import com.gregmking.modemade.design.api.cutWidgetCover
import com.gregmking.modemade.design.api.widgetPicture
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette

/** The player's own colors, on a card a little stronger than its page, so it stands out from the wallpaper. */
internal fun materialWidgetPalette(cover: Bitmap, dark: Boolean) = materialWidgetPalette(MaterialArtPalette.seed(cover)?.toArgb() ?: GREY, dark)

internal fun materialWidgetPalette(seed: Int, dark: Boolean): WidgetPalette {
    val scheme = MaterialArtPalette.scheme(seed, dark)
    val hct = Hct.fromInt(seed)
    val card = TonalPalette.fromHueAndChroma(hct.hue, hct.chroma.coerceAtMost(30.0)).tone(if (dark) 18 else 91)
    return WidgetPalette(Color(card), scheme.onSurface, scheme.onSurfaceVariant, scheme.primary, scheme.onPrimary,
        scheme.primaryContainer, scheme.onPrimaryContainer)
}

/** For a cover with no color of its own. */
private const val GREY = 0xFF777777.toInt()

/** The whole cover is a soft flower for a song and a cushion for an episode, with no card behind it. In a row it's a circle. */
internal fun materialWidgetCover(source: Bitmap, size: Int, place: WidgetCover, density: Float): Bitmap = cutWidgetCover(source, size, density) {
    Path().apply {
        val radius = this@cutWidgetCover.size.width / 2
        when (place) {
            WidgetCover.Song -> lobed(12, 0.045f, radius, center)
            WidgetCover.Episode -> lobed(4, 0.1f, radius, center, 0.785f)
            WidgetCover.Row -> addOval(Rect(Offset.Zero, this@cutWidgetCover.size))
        }
    }
}

/** The player's wave, standing still. */
internal fun materialWidgetProgress(width: Int, height: Int, density: Float, fraction: Float, ink: WidgetInk, level: ((Float) -> Float?)?): Bitmap =
    widgetPicture(width, height, density) {
        val stroke = 5.dp.toPx()
        val at = (size.width * fraction.coerceIn(0f, 1f)).coerceIn(stroke, size.width - stroke)
        val reach = ((size.height - stroke) / 2).coerceAtMost(6.dp.toPx())
        drawTrack(at + 7.dp.toPx(), size.width, center.y, ink.rest, 6.dp)
        drawWave(Path(), stroke / 2, at, center.y, ink.played, stroke, 20.dp.toPx(), 0f) { x -> reach * (0.45f + 0.55f * (level?.invoke(x / size.width) ?: 0.7f)) }
    }
