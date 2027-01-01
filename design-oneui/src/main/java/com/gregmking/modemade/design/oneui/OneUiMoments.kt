package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*

/** A heart, filled in once it is liked. */
@Composable
internal fun OneUiLikeButton(liked: Boolean, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean) =
    OneUiClickable(onClick, modifier.size(48.dp).semantics { toggleableState = ToggleableState(liked) }, enabled, description = label,
        event = if (liked) UiHaptic.Select else UiHaptic.Like) {
        OneUiSymbol(if (liked) UiSymbol.LikeFilled else UiSymbol.Like, null, Modifier.size(24.dp), LocalOneUiInk.current)
    }

/** One color fading into a deeper one, both picked by the title, with its initials. */
@Composable
internal fun OneUiMadeUpCover(title: String, modifier: Modifier) {
    val hash = remember(title) { titleHash(title).toUInt() }
    val hue = (hash % 360u).toFloat()
    val light = Color.hsl(hue, 0.42f, 0.52f)
    val deep = Color.hsl((hue + 20f + (hash / 360u % 40u).toFloat()) % 360f, 0.48f, 0.27f)
    BoxWithConstraints(modifier.drawBehind { drawRect(Brush.linearGradient(listOf(light, deep), Offset.Zero, Offset(size.width, size.height))) }
        .clearAndSetSemantics {}, Alignment.Center) {
        // Part of the picture, so it grows with the cover and not with the text.
        val side = minOf(maxWidth, maxHeight)
        if (side >= 40.dp) with(LocalDensity.current) {
            AppStyledText(titleInitials(title), Modemade.tokens.typography.hero.copy(fontSize = (side * 0.34f).toSp(), lineHeight = (side * 0.4f).toSp()), color = Color.White, maxLines = 1)
        }
    }
}

/** Round bars, all of them light but the one pointed out. */
@Composable
internal fun OneUiStatsChart(values: List<Long>, highlight: Int?, labels: List<ChartLabel>, description: String, modifier: Modifier, height: Dp, color: Color) {
    val c = Modemade.tokens.colors
    val main = color.takeOrElse { c.accent }
    val rest = lerp(LocalOneUiFill.current, main, 0.35f)
    val most = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }, Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val pitch = size.width / values.size.coerceAtLeast(1)
            val bar = (pitch * 0.66f).coerceAtMost(18.dp.toPx())
            values.forEachIndexed { i, value ->
                val tall = if (value > 0L) (size.height * value / most).coerceIn(minOf(bar, size.height), size.height) else 3.dp.toPx()
                drawRoundRect(if (i == highlight) main else rest, Offset((if (rtl) values.lastIndex - i else i) * pitch + (pitch - bar) / 2, size.height - tall),
                    Size(bar, tall), CornerRadius(minOf(bar, tall) / 2))
            }
        }
        ChartLabels(labels, values.size) {
            val on = it.at == highlight
            AppStyledText(it.text, Modemade.tokens.typography.caption.copy(fontWeight = if (on) FontWeight.Bold else FontWeight.Medium),
                color = if (on) LocalOneUiInk.current else c.secondaryText, maxLines = 1)
        }
    }
}

/** A short bar at the edge, and the letter in a circle beside it while it is held. */
@Composable
internal fun OneUiScrollIndex(section: String, fraction: () -> Float, dragging: Boolean, modifier: Modifier) {
    val c = Modemade.tokens.colors
    BoxWithConstraints(modifier) {
        val track = constraints.maxHeight
        val place = Modifier.align(Alignment.TopEnd).offset { IntOffset(0, ((track - 64.dp.toPx()) * fraction()).toInt().coerceAtLeast(0)) }
        Box(place.padding(end = 6.dp).size(6.dp, 64.dp).background(if (dragging) c.accent else c.outline, CircleShape))
        if (dragging && section.isNotBlank()) Box(place.padding(end = 30.dp).size(64.dp).shadow(6.dp, CircleShape).background(c.accent, CircleShape).clearAndSetSemantics {}, Alignment.Center) {
            val size = with(LocalDensity.current) { (if (section.length > 2) 18.dp else 28.dp).toSp() }
            AppStyledText(section, Modemade.tokens.typography.headline.copy(fontSize = size, lineHeight = size), color = c.onAccent, maxLines = 1)
        }
    }
}
