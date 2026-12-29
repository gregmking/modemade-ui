package com.gregmking.modemade.design.material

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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.SettingTone
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.rememberUiHaptics

/** Android 16/17 Expressive colorful tonal badge for Settings rows. */
@Composable
internal fun MaterialSettingBadge(tone: SettingTone, modifier: Modifier, content: UiSlot) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val (bg, fg) = when (tone) {
        SettingTone.Accent -> scheme.primaryContainer to scheme.onPrimaryContainer
        SettingTone.Warm -> if (dark) Color(0xFF5A2B18) to Color(0xFFFFDBC9) else Color(0xFFFFE1D1) to Color(0xFF9A330B)
        SettingTone.Green -> if (dark) Color(0xFF174B2D) to Color(0xFFC5F0D4) else Color(0xFFD8F2E2) to Color(0xFF146238)
        SettingTone.Cool -> if (dark) Color(0xFF1B3A6B) to Color(0xFFD6E4FF) else Color(0xFFDBE6FF) to Color(0xFF183F92)
        SettingTone.Neutral -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }
    Box(modifier.size(40.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) { content() }
        }
    }
}

/** Expressive branded About hero card for the top of Settings. */
@Composable
internal fun MaterialAboutCard(name: String, version: String, summary: String?, mark: UiSlot, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Modemade.tokens.colors.surface,
        contentColor = scheme.onSurface,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp,
            ) {
                Box(contentAlignment = Alignment.Center) { mark() }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight(720)), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!summary.isNullOrBlank()) {
                    Text(summary, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Box(
                Modifier.clip(CircleShape).background(scheme.primaryContainer).padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(version, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = scheme.onPrimaryContainer, maxLines = 1)
            }
        }
    }
}

/** Side-by-side mini device theme preview tiles (System / Light / Dark). */
@Composable
internal fun MaterialThemePreview(mode: ThemeMode, onMode: (ThemeMode) -> Unit, labels: List<String>, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val haptic = rememberUiHaptics()
    val modes = ThemeMode.entries
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        modes.forEachIndexed { index, option ->
            val selected = option == mode
            val label = labels.getOrElse(index) { option.name }
            val (cardBg, barBg, dotColor, cardInk) = when (option) {
                ThemeMode.System -> Quad(Color(0xFFF0F4FA), Color(0xFFD6E3FF), scheme.primary, Color(0xFF1A1C1E))
                ThemeMode.Light -> Quad(Color(0xFFFFFFFF), Color(0xFFFFE1D1), Color(0xFFB04319), Color(0xFF1A1C1E))
                ThemeMode.Dark -> Quad(Color(0xFF181A20), Color(0xFF2C3140), Color(0xFFA9C7FF), Color(0xFFE8EAEF))
            }
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
                    .border(if (selected) 2.5.dp else 1.dp, if (selected) scheme.primary else scheme.outlineVariant, RoundedCornerShape(18.dp))
                    .selectable(selected = selected, role = Role.RadioButton) {
                        if (!selected) {
                            haptic(UiHaptic.Select)
                            onMode(option)
                        }
                    }
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(10.dp)).background(barBg).padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor))
                    Box(Modifier.weight(1f).height(5.dp).clip(CircleShape).background(dotColor.copy(alpha = 0.45f)))
                }
                Text(
                    label,
                    color = cardInk,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight(720) else FontWeight.Medium, fontSize = 12.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/** Material 3 Expressive full-pill bar chart for listening statistics. */
@Composable
internal fun MaterialStatsChart(values: List<Long>, highlight: Int?, labels: List<String>, description: String, modifier: Modifier, height: Dp) {
    val scheme = MaterialTheme.colorScheme
    val max = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier.fillMaxWidth().semantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val count = values.size.coerceAtLeast(1)
            val gap = 4.dp.toPx()
            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)
            val minBar = barWidth.coerceAtMost(8.dp.toPx())
            values.forEachIndexed { i, v ->
                val idx = if (rtl) count - 1 - i else i
                val h = if (v > 0L) (size.height * v / max).coerceAtLeast(minBar) else 4.dp.toPx()
                val peak = i == highlight && v > 0L
                drawRoundRect(
                    color = if (peak) scheme.primary else scheme.secondaryContainer,
                    topLeft = Offset(idx * (barWidth + gap), size.height - h),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach { label ->
                Text(label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 1)
            }
        }
    }
}
