package com.gregmking.modemade.design.material

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

internal fun contrastRatio(a: Color, b: Color): Float {
    val first = a.luminance()
    val second = b.luminance()
    return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
}

/** Prefer skin roles; fall back to the higher-contrast neutral for any opaque dynamic color. */
internal fun visibleOn(background: Color, vararg preferred: Color): Color =
    preferred.firstOrNull { contrastRatio(it, background) >= 4.5f }
        ?: if (contrastRatio(Color.Black, background) >= contrastRatio(Color.White, background)) Color.Black else Color.White
