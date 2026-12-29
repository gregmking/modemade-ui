package com.gregmking.modemade.design.material

import android.graphics.Bitmap
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.scale
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.MaterialDynamicColors
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import com.materialkolor.quantize.QuantizerCelebi
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.score.Score

/**
 * Album colors: one seed color per cover, picked the way Android
 * picks wallpaper colors (Celebi quantizer + Score), expanded into a full Material scheme that
 * stays close to the artwork (the "content" style Android's own media controls use).
 */
object MaterialArtPalette {
    /** The cover's seed color, or null for covers with no usable color (grey, black, white). */
    fun seed(bitmap: Bitmap): Color? {
        val pixels = IntArray(SAMPLE_PX * SAMPLE_PX)
        var scaled: Bitmap? = null
        var software: Bitmap? = null
        try {
            val sample = bitmap.scale(SAMPLE_PX, SAMPLE_PX)
            scaled = sample
            val readable = if (sample.config == Bitmap.Config.HARDWARE) {
                sample.copy(Bitmap.Config.ARGB_8888, false)?.also { software = it } ?: return null
            } else sample
            readable.getPixels(pixels, 0, SAMPLE_PX, 0, 0, SAMPLE_PX, SAMPLE_PX)
        } catch (_: IllegalStateException) {
            return null
        } catch (_: IllegalArgumentException) {
            return null
        } finally {
            software?.takeUnless { it === bitmap || it === scaled }?.recycle()
            scaled?.takeUnless { it === bitmap }?.recycle()
        }
        val counts = QuantizerCelebi.quantize(pixels, 128)
        val best = Score.score(counts, 1, NO_COLOR, true).first()
        return best.takeIf { it != NO_COLOR }?.let { Color(it) }
    }

    internal fun scheme(seed: Int, dark: Boolean): ColorScheme {
        val s = SchemeContent(Hct.fromInt(seed), dark, 0.0, ColorSpec.SpecVersion.SPEC_2025)
        val c = MaterialDynamicColors()
        fun role(color: com.materialkolor.dynamiccolor.DynamicColor) = Color(color.getArgb(s))
        // The page is a wash of the cover's color, and what sits on it is a light tint of the same,
        // so the one strong color on the page is the button that plays.
        val hct = Hct.fromInt(seed)
        val wash = TonalPalette.fromHueAndChroma(hct.hue, hct.chroma.coerceAtMost(14.0))
        val quiet = TonalPalette.fromHueAndChroma(hct.hue, hct.chroma.coerceAtMost(26.0))
        val tint = TonalPalette.fromHueAndChroma(hct.hue, hct.chroma.coerceAtMost(48.0))
        fun TonalPalette.at(light: Int, night: Int) = Color(tone(if (dark) night else light))
        return ColorScheme(
            primary = role(c.primary), onPrimary = role(c.onPrimary),
            primaryContainer = tint.at(83, 28), onPrimaryContainer = tint.at(10, 90),
            inversePrimary = role(c.inversePrimary),
            secondary = role(c.secondary), onSecondary = role(c.onSecondary),
            secondaryContainer = tint.at(83, 28), onSecondaryContainer = tint.at(10, 90),
            tertiary = role(c.tertiary), onTertiary = role(c.onTertiary),
            tertiaryContainer = role(c.tertiaryContainer), onTertiaryContainer = role(c.onTertiaryContainer),
            background = wash.at(94, 8), onBackground = wash.at(10, 95),
            surface = wash.at(94, 8), onSurface = wash.at(10, 95),
            surfaceVariant = wash.at(88, 26), onSurfaceVariant = quiet.at(32, 82),
            surfaceTint = role(c.surfaceTint),
            inverseSurface = role(c.inverseSurface), inverseOnSurface = role(c.inverseOnSurface),
            error = role(c.error), onError = role(c.onError),
            errorContainer = role(c.errorContainer), onErrorContainer = role(c.onErrorContainer),
            outline = quiet.at(48, 62), outlineVariant = quiet.at(78, 34), scrim = role(c.scrim),
            surfaceBright = wash.at(98, 24), surfaceDim = wash.at(86, 8),
            surfaceContainer = wash.at(92, 14), surfaceContainerHigh = wash.at(90, 18),
            surfaceContainerHighest = wash.at(88, 22), surfaceContainerLow = wash.at(94, 11),
            surfaceContainerLowest = wash.at(98, 5),
            primaryFixed = role(c.primaryFixed), primaryFixedDim = role(c.primaryFixedDim),
            onPrimaryFixed = role(c.onPrimaryFixed), onPrimaryFixedVariant = role(c.onPrimaryFixedVariant),
            secondaryFixed = role(c.secondaryFixed), secondaryFixedDim = role(c.secondaryFixedDim),
            onSecondaryFixed = role(c.onSecondaryFixed), onSecondaryFixedVariant = role(c.onSecondaryFixedVariant),
            tertiaryFixed = role(c.tertiaryFixed), tertiaryFixedDim = role(c.tertiaryFixedDim),
            onTertiaryFixed = role(c.onTertiaryFixed), onTertiaryFixedVariant = role(c.onTertiaryFixedVariant),
        )
    }

    private const val SAMPLE_PX = 112
    private const val NO_COLOR = 0
}
