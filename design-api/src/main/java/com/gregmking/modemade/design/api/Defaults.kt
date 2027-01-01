package com.gregmking.modemade.design.api

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** What a new skin gets until it draws its own: plain, correct, and made only from its tokens. */

@Composable
internal fun DefaultPlayerActions(actions: List<PlayerAction>, modifier: Modifier) {
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        actions.forEach { AppIconButton(it.symbol, it.label, it.onClick, enabled = it.enabled, selected = it.checked) }
    }
}

@Composable
internal fun DefaultFormDialog(title: String, confirm: LabeledAction, dismiss: LabeledAction, content: @Composable ColumnScope.() -> Unit) = Dialog({ if (dismiss.enabled) dismiss.onClick() }) {
    AppSurface(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppText(title, Modifier.semantics { heading() }, TextRole.Headline)
            content()
            AppActionPair(confirm, dismiss)
        }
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

@Composable
internal fun DefaultSettingBadge(modifier: Modifier, content: UiSlot) =
    Box(modifier.size(36.dp), contentAlignment = Alignment.Center) { content() }

@Composable
internal fun DefaultAboutCard(name: String, version: String, summary: String?, mark: UiSlot, modifier: Modifier) =
    AppSurface(modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))) { mark() }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                AppText(name, role = TextRole.Title)
                AppText(version, role = TextRole.Numeric, tone = TextTone.Secondary)
                summary?.let { AppText(it, role = TextRole.Supporting, tone = TextTone.Secondary) }
            }
        }
    }

@Composable
internal fun DefaultThemePreview(mode: ThemeMode, onMode: (ThemeMode) -> Unit, labels: List<String>, modifier: Modifier) =
    AppChoice(labels.map { Choice(it) }, mode.ordinal, { onMode(ThemeMode.entries[it]) }, modifier)

@Composable
internal fun DefaultStatsChart(values: List<Long>, highlight: Int?, labels: List<ChartLabel>, description: String, modifier: Modifier, height: Dp) {
    val most = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val colors = Modemade.tokens.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val pitch = size.width / values.size.coerceAtLeast(1)
            val bar = pitch * 0.64f
            values.forEachIndexed { i, value ->
                val at = if (rtl) values.lastIndex - i else i
                val tall = if (value > 0L) (size.height * value / most).coerceAtLeast(4.dp.toPx()) else 2.dp.toPx()
                drawRoundRect(if (i == highlight) colors.accent else colors.outline,
                    Offset(at * pitch + (pitch - bar) / 2, size.height - tall), Size(bar, tall), CornerRadius(minOf(bar, tall) / 2))
            }
        }
        ChartLabels(labels, values.size) { AppText(it.text, role = TextRole.Caption, tone = TextTone.Secondary, maxLines = 1) }
    }
}
