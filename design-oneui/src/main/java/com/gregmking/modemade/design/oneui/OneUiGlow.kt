package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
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
