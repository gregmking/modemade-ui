package com.gregmking.modemade.design.nothing

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.backdropGlass

/** Tabs, search and the mini player are each a floating piece of their own. */
@Composable
internal fun Modifier.nothingGlass(shape: Shape): Modifier {
    val c = Modemade.tokens.colors
    return backdropGlass(shape, page = c.page, tint = c.surface.copy(alpha = .84f), solid = c.surface, edge = c.onSurface.copy(alpha = .07f))
}
