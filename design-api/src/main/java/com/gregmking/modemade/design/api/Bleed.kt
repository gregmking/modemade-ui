package com.gregmking.modemade.design.api

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.offset

/** Reaches [side] past the page's margin on both sides, as far as the edges of the screen. */
fun Modifier.bleed(side: Dp) = layout { measurable, constraints ->
    val out = side.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = out * 2))
    layout(placeable.width - out * 2, placeable.height) { placeable.place(-out, 0) }
}
