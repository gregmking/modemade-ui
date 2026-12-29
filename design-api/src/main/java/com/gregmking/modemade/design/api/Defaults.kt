package com.gregmking.modemade.design.api

import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/** What a new skin gets until it draws its own: plain, correct, and made only from its tokens. */

@Composable
internal fun DefaultPlayerActions(actions: List<PlayerAction>, modifier: Modifier) {
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        actions.forEach { AppIconButton(it.symbol, it.label, it.onClick, enabled = it.enabled, selected = it.checked) }
    }
}

@Composable
internal fun DefaultMadeUpCover(title: String, modifier: Modifier) {
    val colors = Modemade.tokens.colors
    BoxWithConstraints(modifier.aspectRatio(1f).background(colors.raised).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        if (maxWidth >= 40.dp) AppStyledText(titleInitials(title), Modemade.tokens.typography.title, color = colors.onRaised, maxLines = 1)
    }
}

@Composable
internal fun DefaultLevelMeter(level: () -> Float, active: Boolean, modifier: Modifier, height: Dp, color: Color) {
    val ink = color.takeOrElse { Modemade.tokens.colors.accent }
    Canvas(modifier.fillMaxWidth().height(height)) {
        val amount = if (active) level().coerceIn(0f, 1f) else 0f
        val h = 4.dp.toPx() + (size.height - 4.dp.toPx()) * amount
        drawRoundRect(ink, Offset(0f, (size.height - h) / 2), Size(size.width, h), CornerRadius(h / 2))
    }
}

@Composable
internal fun DefaultScrollIndex(section: String, fraction: () -> Float, dragging: Boolean, modifier: Modifier) {
    val colors = Modemade.tokens.colors
    BoxWithConstraints(modifier) {
        val track = constraints.maxHeight
        Box(Modifier.align(Alignment.TopEnd).padding(end = 4.dp)
            .offset { IntOffset(0, ((track - 48.dp.toPx()) * fraction()).toInt().coerceAtLeast(0)) }
            .width(4.dp).height(48.dp).clip(CircleShape).background(colors.secondaryText))
        if (dragging && section.isNotBlank()) Box(Modifier.align(Alignment.TopEnd).padding(end = 48.dp)
            .offset { IntOffset(0, ((track - 72.dp.toPx()) * fraction()).toInt().coerceAtLeast(0)) }
            .size(72.dp).clip(CircleShape).background(colors.selected), contentAlignment = Alignment.Center) {
            AppStyledText(section, Modemade.tokens.typography.headline, color = colors.onSelected, maxLines = 1)
        }
    }
}
