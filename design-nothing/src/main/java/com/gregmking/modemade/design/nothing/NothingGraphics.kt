package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.rememberUiHaptics
import kotlin.math.roundToInt

/** Quiet 36dp monochrome hairline icon ring for Nothing OS 5 Settings rows. */
@Composable
internal fun NothingSettingBadge(modifier: Modifier, content: UiSlot) {
    val c = Modemade.tokens.colors
    Box(
        modifier.size(36.dp).clip(CircleShape).background(c.surface).border(1.dp, c.line, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
            Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) { content() }
        }
    }
}

/** Industrial hardware spec-plate About header for Nothing OS 5 Settings. */
@Composable
internal fun NothingAboutCard(name: String, version: String, summary: String?, tag: String, mark: UiSlot, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface).border(1.dp, c.line, RoundedCornerShape(16.dp)).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(46.dp).clip(CircleShape).background(c.onPage), contentAlignment = Alignment.Center) { mark() }
        CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (tag.isNotBlank()) {
                    AppStyledText(tag, type.numeric.copy(fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.8.sp), color = c.secondaryText, maxLines = 1)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AppStyledText(name, type.body.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), maxLines = 1)
                    AppStyledText(version, type.numeric.copy(fontSize = 12.sp), color = c.secondaryText, maxLines = 1)
                }
                if (!summary.isNullOrBlank()) {
                    NothingText(summary, role = TextRole.Caption, tone = TextTone.Secondary, maxLines = 1)
                }
            }
        }
        Box(Modifier.size(8.dp).clip(CircleShape).background(c.now))
    }
}

/** Editorial monochrome schematic picker for Nothing OS 5 Appearance settings. */
@Composable
internal fun NothingThemePreview(mode: ThemeMode, onMode: (ThemeMode) -> Unit, labels: List<String>, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    val haptic = rememberUiHaptics()
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEachIndexed { index, option ->
            val selected = option == mode
            val label = labels.getOrElse(index) { option.name }
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surface)
                    .border(if (selected) 1.5.dp else 1.dp, if (selected) c.onPage else c.line, RoundedCornerShape(14.dp))
                    .selectable(selected = selected, role = Role.RadioButton) {
                        if (!selected) {
                            haptic(UiHaptic.Select)
                            onMode(option)
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    // Mini contrast schematic indicator for System / Light / Dark
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        val firstFill = if (option == ThemeMode.Dark) c.onPage else c.raised
                        val secondFill = if (option == ThemeMode.Light) c.raised else c.onPage
                        Box(Modifier.size(8.dp).clip(CircleShape).background(firstFill).border(1.dp, c.line, CircleShape))
                        Box(Modifier.size(8.dp).clip(CircleShape).background(secondFill).border(1.dp, c.line, CircleShape))
                    }
                    Box(Modifier.size(7.dp).clip(CircleShape).background(if (selected) c.now else c.off))
                }
                CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
                    AppStyledText(
                        label,
                        type.label.copy(fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
                        color = if (selected) c.onSurface else c.secondaryText,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Quantized 6-row dot-column telemetry chart matching Nothing Recap's hour matrix. */
@Composable
internal fun NothingStatsChart(values: List<Long>, highlight: Int?, labels: List<String>, description: String, modifier: Modifier, height: Dp) {
    val c = Modemade.tokens.colors
    val max = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val rows = 6
    Column(modifier.fillMaxWidth().semantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val cols = values.size.coerceAtLeast(1)
            val pitchX = size.width / cols
            val pitchY = size.height / rows
            val baseRadius = minOf(pitchX, pitchY) * 0.32f
            values.forEachIndexed { i, v ->
                val idx = if (rtl) cols - 1 - i else i
                val lit = if (v <= 0L) 0 else ((v.toFloat() / max) * rows).roundToInt().coerceIn(1, rows)
                val peak = i == highlight && v > 0L
                for (r in 0 until rows) {
                    val on = r < lit
                    val dotColor = when {
                        !on -> c.off
                        peak -> c.now
                        else -> c.onPage
                    }
                    val dotRadius = if (on) baseRadius * (if (peak) 1.12f else 0.96f) else baseRadius * 0.44f
                    drawCircle(dotColor, dotRadius, Offset((idx + 0.5f) * pitchX, size.height - (r + 0.5f) * pitchY))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach { label ->
                AppStyledText(label, Modemade.tokens.typography.numeric.copy(fontSize = 11.sp), color = c.secondaryText, maxLines = 1)
            }
        }
    }
}
