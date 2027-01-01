package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.Modemade

/** A player's page, lit from below by two shades of the cover. */
@Composable
fun Modifier.oneUiGlow(seed: Color? = LocalOneUiSeed.current): Modifier {
    val page = Modemade.tokens.colors.page
    val near = if (seed == null) page else glowNear(page, Modemade.tokens.colors.onPage, seed)
    val far = lerp(page, near, 0.67f)
    return background(page).drawBehind {
        drawRect(Brush.radialGradient(listOf(near, near.copy(alpha = 0f)), Offset(size.width * 0.15f, size.height), size.height * 0.5f))
        drawRect(Brush.radialGradient(listOf(far, far.copy(alpha = 0f)), Offset(size.width * 0.95f, size.height * 0.78f), size.height * 0.5f))
    }
}

/** What lights the pages in it from below, or null. */
internal val LocalOneUiLight = staticCompositionLocalOf<Color?> { null }

/** A page that listens, or is about to: one [light] rises from the middle of its foot. Each [com.gregmking.modemade.design.api.AppPage] in [content] is lit. */
@Composable
fun OneUiLitPage(light: Color, content: @Composable () -> Unit) = CompositionLocalProvider(LocalOneUiLight provides light, content = content)

internal fun Modifier.lit(light: Color) = drawBehind {
    val high = 272.dp.toPx()
    val foot = Offset(size.width / 2, size.height)
    // Wider than it is high or the other way around, as the screen is.
    withTransform({ scale((size.width * 0.58f / high).coerceAtMost(1.6f), 1f, foot) }) {
        drawCircle(Brush.radialGradient(listOf(light, light.copy(alpha = 0f)), foot, high), high, foot)
    }
}
