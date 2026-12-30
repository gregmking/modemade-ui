package com.gregmking.modemade.design.api

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.time.Duration

/** Semantic, skin-owned values. Consumers use names rather than assuming a palette or font. */
data class UiColors(
    val page: Color,
    val onPage: Color,
    val surface: Color,
    val onSurface: Color,
    val raised: Color,
    val onRaised: Color,
    val secondaryText: Color,
    val accent: Color,
    val onAccent: Color,
    val selected: Color,
    val onSelected: Color,
    val outline: Color,
    val error: Color,
    /** An icon at the start of a row. */
    val leading: Color = onSurface,
    /** The place in time: where the sound is, which row is playing. Besides that, only the one column a chart points out. */
    val now: Color = accent,
    /** Behind a row in a group. */
    val row: Color = surface,
    /** A line between things. Only a divider: nothing depends on seeing it. */
    val line: Color = outline,
)

data class UiTypography(
    val display: TextStyle,
    val headline: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val supporting: TextStyle,
    val label: TextStyle,
    val caption: TextStyle = supporting,
    val section: TextStyle = title,
    val numeric: TextStyle = supporting.copy(fontFeatureSettings = "tnum"),
    /** The name of a row in a group. */
    val rowTitle: TextStyle = body,
    /** The name of a page, or of what is playing. */
    val hero: TextStyle = display,
    /** One big number a page is built around. */
    val readout: TextStyle = display.copy(fontFeatureSettings = "tnum"),
)

data class UiShapes(val surface: Shape, val control: Shape, val artwork: Shape, val groupOuter: Dp = 16.dp, val groupInner: Dp = 4.dp)

/** [textInset] lines text on the page up with the text in rows, [rowInset] is a row's own padding, [iconGap] is the space between a row's icon and its words, and [textButtonInset] is the space beside a text button's label. */
data class UiSpacing(val compact: Dp, val normal: Dp, val generous: Dp, val page: Dp, val touchTarget: Dp, val groupGap: Dp = 2.dp,
    val textInset: Dp = 0.dp, val rowInset: Dp = 16.dp, val textButtonInset: Dp = 12.dp, val iconGap: Dp = 12.dp)

data class UiMotion(
    val short: Duration,
    val standard: Duration,
    val emphasized: Duration,
    val surfaceSpec: FiniteAnimationSpec<Float> = tween(emphasized.inWholeMilliseconds.toInt()),
    val componentSpec: FiniteAnimationSpec<Float> = tween(short.inWholeMilliseconds.toInt()),
    val fadeSpec: FiniteAnimationSpec<Float> = tween(short.inWholeMilliseconds.toInt()),
    /** A cover on its way from a page to the next. */
    val boundsSpec: FiniteAnimationSpec<Rect> = tween(emphasized.inWholeMilliseconds.toInt()),
    /** Something large on its way off the screen. */
    val leaveSpec: FiniteAnimationSpec<Float> = tween(standard.inWholeMilliseconds.toInt()),
)

data class UiTokens(
    val colors: UiColors,
    val typography: UiTypography,
    val shapes: UiShapes,
    val spacing: UiSpacing,
    val motion: UiMotion,
)
