package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.ChartLabel
import com.gregmking.modemade.design.api.ChartLabels
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.rememberUiHaptics
import kotlin.math.roundToInt

/** A quiet ring: every setting looks the same here, whatever it is about. */
@Composable
internal fun NothingSettingBadge(modifier: Modifier, content: UiSlot) {
    val c = Modemade.tokens.colors
    Box(modifier.size(36.dp).clip(CircleShape).background(c.surface).border(1.dp, c.line, CircleShape), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
            Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) { content() }
        }
    }
}

/** The app as a plate: its mark, a line of small type, and what is in it. */
@Composable
internal fun NothingAboutCard(name: String, version: String, summary: String?, tag: String, mark: UiSlot, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.line, shape).padding(14.dp).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).border(1.dp, c.line, CircleShape)) { mark() }
        CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (tag.isNotEmpty()) AppStyledText(tag, type.numeric.copy(fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.8.sp),
                    Modifier.clearAndSetSemantics {}, c.secondaryText, maxLines = 1)
                // The version goes under a name it doesn't fit beside.
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppStyledText(name, type.body.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), Modifier.alignByBaseline())
                    AppStyledText(version, type.numeric.copy(fontSize = 12.sp), Modifier.alignByBaseline(), c.secondaryText)
                }
                if (!summary.isNullOrEmpty()) NothingText(summary, role = TextRole.Caption, tone = TextTone.Secondary)
            }
        }
    }
}

private val LightPage = nothingTokens(dark = false).colors.page
private val DarkPage = nothingTokens(dark = true).colors.page

/** Two dots in the colors of the page each theme gives, whichever one is on now. */
@Composable
internal fun NothingThemePreview(mode: ThemeMode, onMode: (ThemeMode) -> Unit, labels: List<String>, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    val haptic = rememberUiHaptics()
    val shape = RoundedCornerShape(14.dp)
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEachIndexed { index, option ->
            val selected = option == mode
            Column(
                Modifier.weight(1f).clip(shape).background(c.surface)
                    .border(if (selected) 1.5.dp else 1.dp, if (selected) c.onPage else c.line, shape)
                    .selectable(selected, role = Role.RadioButton) { if (!selected) { haptic(UiHaptic.Select); onMode(option) } }
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Dot(if (option == ThemeMode.Dark) DarkPage else LightPage, 12.dp, c.outline)
                    Spacer(Modifier.width(4.dp))
                    Dot(if (option == ThemeMode.Light) LightPage else DarkPage, 12.dp, c.outline)
                    Spacer(Modifier.weight(1f))
                    Dot(if (selected) c.onSurface else c.off, 7.dp)
                }
                AppStyledText(labels[index], type.label.copy(fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
                    color = if (selected) c.onSurface else c.secondaryText, maxLines = 1)
            }
        }
    }
}

@Composable
private fun Dot(color: Color, size: Dp, edge: Color = Color.Unspecified) =
    Box(Modifier.size(size).background(color, CircleShape).then(if (edge.isSpecified) Modifier.border(1.dp, edge, CircleShape) else Modifier))

private const val CHART_ROWS = 6

/** Columns of dots, each as many as its share of the most. The one to point out is red, like the busiest day in a recap. */
@Composable
internal fun NothingStatsChart(values: List<Long>, highlight: Int?, labels: List<ChartLabel>, description: String, modifier: Modifier, height: Dp) {
    val c = Modemade.tokens.colors
    val most = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val across = size.width / values.size.coerceAtLeast(1)
            val up = size.height / CHART_ROWS
            val radius = minOf(across, up) * 0.32f
            values.forEachIndexed { i, value ->
                val x = ((if (rtl) values.lastIndex - i else i) + 0.5f) * across
                val lit = if (value <= 0L) 0 else (value.toFloat() / most * CHART_ROWS).roundToInt().coerceAtLeast(1)
                for (row in 0 until CHART_ROWS) drawCircle(
                    if (row >= lit) c.off else if (i == highlight) c.now else c.onPage,
                    if (row < lit) radius else radius * 0.44f,
                    Offset(x, size.height - (row + 0.5f) * up),
                )
            }
        }
        ChartLabels(labels, values.size) {
            AppStyledText(it, Modemade.tokens.typography.numeric.copy(fontSize = 11.sp), color = c.secondaryText, maxLines = 1)
        }
    }
}
