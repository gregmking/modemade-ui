package com.gregmking.modemade.design.material

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.ChartLabel
import com.gregmking.modemade.design.api.ChartLabels
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.SettingTone
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.rememberUiHaptics

/** A round, tinted ground for a setting's icon. The hues are fixed, so what a color stands for doesn't change with the wallpaper. */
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

/** The app itself, with its version in a pill. */
@Composable
internal fun MaterialAboutCard(name: String, version: String, summary: String?, mark: UiSlot, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    // Large text needs the whole width for the name, so the pill goes under it.
    val beside = LocalDensity.current.fontScale < 1.3f
    val pill: UiSlot = {
        Text(version, Modifier.clip(CircleShape).background(scheme.primaryContainer).padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = scheme.onPrimaryContainer)
    }
    Surface(modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, RoundedCornerShape(24.dp), Modemade.tokens.colors.surface, scheme.onSurface) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(52.dp), RoundedCornerShape(16.dp), shadowElevation = 2.dp) { mark() }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight(720)))
                if (!summary.isNullOrEmpty()) Text(summary, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                if (!beside) Box(Modifier.padding(top = 4.dp)) { pill() }
            }
            if (beside) pill()
        }
    }
}

/** Small screens in each theme's own colors, whichever one is on now. System is one of each. */
@Composable
internal fun MaterialThemePreview(mode: ThemeMode, onMode: (ThemeMode) -> Unit, labels: List<String>, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val haptic = rememberUiHaptics()
    val dark = scheme.surface.luminance() < 0.5f
    val shape = RoundedCornerShape(20.dp)
    // The other theme's surface and accent are the inverse colors of this one.
    @Composable fun Screen(night: Boolean, corners: RoundedCornerShape, modifier: Modifier) {
        val page = if (night == dark) scheme.surface else scheme.inverseSurface
        val accent = if (night == dark) scheme.primary else scheme.inversePrimary
        Column(modifier.fillMaxHeight().clip(corners).background(page).border(1.dp, scheme.outlineVariant, corners).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.fillMaxWidth(0.5f).height(6.dp).background(accent.copy(alpha = 0.5f), CircleShape))
            Row(Modifier.fillMaxWidth().height(18.dp).background(accent.copy(alpha = 0.2f), RoundedCornerShape(8.dp)).padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(accent, CircleShape))
            }
        }
    }
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEachIndexed { index, option ->
            val selected = option == mode
            Column(
                Modifier.weight(1f).clip(shape)
                    .background(if (selected) scheme.secondaryContainer else Color.Transparent)
                    .border(if (selected) 2.dp else 1.dp, if (selected) scheme.primary else scheme.outlineVariant, shape)
                    .selectable(selected, role = Role.RadioButton) { if (!selected) { haptic(UiHaptic.Select); onMode(option) } }
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(Modifier.height(48.dp)) {
                    if (option == ThemeMode.System) {
                        Screen(false, RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp), Modifier.weight(1f))
                        Screen(true, RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp), Modifier.weight(1f))
                    } else Screen(option == ThemeMode.Dark, RoundedCornerShape(12.dp), Modifier.weight(1f))
                }
                Text(labels[index], color = if (selected) scheme.onSecondaryContainer else scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight(720) else FontWeight.Medium))
            }
        }
    }
}

/** Full, round columns, with the one to point out in the app's color. */
@Composable
internal fun MaterialStatsChart(values: List<Long>, highlight: Int?, labels: List<ChartLabel>, description: String, modifier: Modifier, height: Dp) {
    val scheme = MaterialTheme.colorScheme
    val most = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val pitch = size.width / values.size.coerceAtLeast(1)
            val bar = pitch - 4.dp.toPx()
            val least = minOf(bar, 8.dp.toPx())
            values.forEachIndexed { i, value ->
                val at = if (rtl) values.lastIndex - i else i
                val tall = if (value > 0L) (size.height * value / most).coerceAtLeast(least) else 3.dp.toPx()
                drawRoundRect(if (i == highlight) scheme.primary else scheme.secondaryContainer,
                    Offset(at * pitch + (pitch - bar) / 2, size.height - tall), Size(bar, tall), CornerRadius(minOf(bar, tall) / 2))
            }
        }
        ChartLabels(labels, values.size) { Text(it, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant, maxLines = 1) }
    }
}
