package com.gregmking.modemade.design.material

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*

/** Each site gets a color to know it by. Two are the scheme's own; the rest sit beside any wallpaper. */
@Composable
private fun siteColors(source: AnswerSource): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    fun pair(light: Long, dark: Long) = if (scheme.isDark) Color(dark) to Color(light) else Color(light) to Color(dark)
    return when ((source.number - 1).mod(6)) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> pair(0xFFFFDDB5, 0xFF5B3A00)
        2 -> pair(0xFFC6EFD0, 0xFF0B4A24)
        3 -> pair(0xFFF6D9E8, 0xFF6A2148)
        4 -> scheme.surfaceContainerHighest to scheme.onSurface
        else -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }
}

/** The first letter of a site. Its own icon would have to be fetched, which tells it who is asking. */
@Composable
private fun SiteMark(source: AnswerSource, size: Dp, modifier: Modifier = Modifier) {
    val (fill, ink) = siteColors(source)
    Box(modifier.size(size).background(fill, CircleShape).clearAndSetSemantics {}, Alignment.Center) {
        // Part of the picture, so it doesn't grow with the text.
        val text = with(LocalDensity.current) { (size * 0.46f).toSp() }
        Text(source.site.take(1).uppercase(), color = ink, maxLines = 1, style = flex(14, 20, FontWeight.Bold).copy(fontSize = text, lineHeight = text))
    }
}

@Composable
private fun chip(openLabel: String, onSource: (AnswerSource) -> Unit): AnswerChip {
    val style = flex(12, 16, FontWeight.Medium)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return AnswerChip({ source ->
        val text = remember(source.site, style, density) { measurer.measure(source.site, style, maxLines = 1).size }
        with(density) { DpSize((4 + 16 + 5 + 9 + 1).dp + text.width.toDp().coerceAtMost(160.dp), maxOf(22.dp, text.height.toDp() + 4.dp)) }
    }) { source ->
        DisableSelection {
            Row(Modifier.fillMaxSize().clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest).clickable(onClickLabel = openLabel, role = Role.Button, onClick = { onSource(source) })
                .semantics { contentDescription = source.description }.padding(start = 4.dp, end = 9.dp), Arrangement.spacedBy(5.dp), Alignment.CenterVertically) {
                SiteMark(source, 16.dp)
                Text(source.site, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, style = style)
            }
        }
    }
}

@Composable
internal fun MaterialAnswer(blocks: List<AnswerBlock>, sources: List<AnswerSource>, sourcesLabel: String, sourceCount: Int, onSources: () -> Unit, openLabel: String, onSource: (AnswerSource) -> Unit, title: String?, arriving: Boolean) = Column {
    val scheme = MaterialTheme.colorScheme
    val lead = flex(22, 29, FontWeight.SemiBold).copy(letterSpacing = (-0.1).sp)
    if (title != null) {
        HorizontalDivider(Modifier.padding(top = 24.dp), color = scheme.outlineVariant)
        Text(title, Modifier.padding(top = 20.dp).semantics { heading() }, style = lead)
    }
    if (sourceCount > 0) DisableSelection { SourcesButton(sources, sourcesLabel, onSources) }
    val body = flex(16, 25)
    val chip = chip(openLabel, onSource)
    val strong = SpanStyle(fontWeight = FontWeight.SemiBold)
    val code = SpanStyle(fontFamily = FontFamily.Monospace, background = scheme.surfaceContainerHighest)
    @Composable fun Words(text: List<AnswerSpan>, style: TextStyle, modifier: Modifier = Modifier) =
        AnswerWords(text, style, scheme.onSurface, chip, modifier, strong, code, arrive = if (arriving) tween(250) else null)
    blocks.forEachIndexed { i, block ->
        val first = i == 0
        when (block) {
            is AnswerBlock.Lead -> Words(block.text, lead, Modifier.padding(top = if (first) 8.dp else 20.dp))
            is AnswerBlock.Paragraph -> Words(block.text, body, Modifier.padding(top = if (first) 4.dp else 12.dp))
            is AnswerBlock.Heading -> Text(block.text, Modifier.padding(top = if (first) 8.dp else 20.dp).semantics { heading() }, style = flex(18, 25, FontWeight.SemiBold))
            is AnswerBlock.Points -> Column(Modifier.padding(top = if (first) 4.dp else 16.dp), Arrangement.spacedBy(10.dp)) {
                for (point in block.points) Row {
                    Text("•", Modifier.width(20.dp).padding(start = 5.dp).clearAndSetSemantics {}, style = body)
                    Words(if (point.label == null) point.text else listOf(AnswerSpan.Words("${point.label}: ", strong = true)) + point.text, body, Modifier.weight(1f))
                }
            }
            is AnswerBlock.Plain -> Box(Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(scheme.surfaceContainerHighest)
                .horizontalScroll(rememberScrollState()).padding(16.dp)) {
                Text(block.text, softWrap = false, style = flex(14, 20).copy(fontFamily = FontFamily.Monospace))
            }
        }
    }
}

@Composable
private fun SourcesButton(sources: List<AnswerSource>, label: String, onClick: () -> Unit) = Row(
    Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
) {
    Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
        for (source in sources.take(3)) SiteMark(source, 24.dp, Modifier.border(2.dp, MaterialTheme.colorScheme.surfaceContainerLow, CircleShape))
    }
    Text(label, style = flex(14, 20, FontWeight.SemiBold))
    MaterialSymbol(UiSymbol.ChevronRight, null, Modifier.size(20.dp), MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
internal fun MaterialAnswerActions(copy: LabeledAction, copied: Boolean, share: LabeledAction, deeper: LabeledAction?, listen: LabeledAction?, isReading: Boolean, modifier: Modifier) =
    Row(modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        val scheme = MaterialTheme.colorScheme
        if (deeper != null) {
            FilledTonalButton(deeper.onClick, enabled = deeper.enabled, contentPadding = PaddingValues(start = 14.dp, end = 18.dp),
                colors = ButtonDefaults.filledTonalButtonColors(scheme.primaryContainer, scheme.onPrimaryContainer)) {
                MaterialSymbol(UiSymbol.Search, null, Modifier.size(20.dp))
                Text(deeper.label, Modifier.padding(start = 8.dp), style = flex(14, 20, FontWeight.SemiBold))
            }
            Spacer(Modifier.weight(1f))
        }
        // Without a button before them, their icons line up with the text.
        Row(if (deeper == null) Modifier.offset(x = (-12).dp) else Modifier) {
            if (listen != null) {
                if (!isReading) MaterialIconButton(UiSymbol.Volume, listen.label, listen.onClick, Modifier, listen.enabled, null, false, Modifier)
                else Box(Modifier.size(48.dp).clip(CircleShape).background(scheme.secondaryContainer).clickable(role = Role.Button, onClick = listen.onClick)
                    .semantics { contentDescription = listen.label }, Alignment.Center) { Box(Modifier.size(14.dp).background(scheme.onSecondaryContainer, RoundedCornerShape(4.dp))) }
            }
            Crossfade(copied, animationSpec = MaterialMotion.fade(), label = "copied") {
                MaterialIconButton(if (it) UiSymbol.Check else UiSymbol.Copy, copy.label, copy.onClick, Modifier, copy.enabled, null, false, Modifier)
            }
            MaterialIconButton(UiSymbol.Share, share.label, share.onClick, Modifier, share.enabled, null, false, Modifier)
        }
    }

@Composable
internal fun MaterialSourceList(title: String, groups: List<SourceGroup>, openLabel: String, onOpen: (AnswerSource) -> Unit, modifier: Modifier) = Column(modifier) {
    val scheme = MaterialTheme.colorScheme
    Text(title, Modifier.padding(horizontal = 4.dp).semantics { heading() }, style = flex(28, 36, FontWeight.SemiBold))
    for (group in groups) {
        Text(group.title, Modifier.padding(start = 4.dp, end = 4.dp, top = 22.dp, bottom = 8.dp).semantics { heading() }, color = scheme.primary, style = flex(14, 20, FontWeight.SemiBold))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            group.sources.forEachIndexed { i, source ->
                val top = if (i == 0) 16.dp else 4.dp
                val bottom = if (i == group.sources.lastIndex) 16.dp else 4.dp
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(top, top, bottom, bottom)).background(scheme.card)
                    .clickable(onClickLabel = openLabel, role = Role.Button) { onOpen(source) }.heightIn(min = 72.dp).padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                    Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                    SiteMark(source, 32.dp)
                    Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
                        Text(source.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = flex(16, 21))
                        Text(source.site, color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, style = flex(14, 19))
                    }
                    MaterialSymbol(UiSymbol.OpenLink, null, Modifier.size(20.dp), scheme.onSurfaceVariant)
                }
            }
        }
    }
}
