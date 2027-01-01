package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*

/** A source is its number in a small square. */
@Composable
private fun chip(openLabel: String, onSource: (AnswerSource) -> Unit): AnswerChip {
    val style = Modemade.tokens.typography.caption.copy(fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val fill = askColors.chip
    return AnswerChip({ source ->
        val text = remember(source.number, style, density) { measurer.measure(source.number.toString(), style).size }
        with(density) { DpSize((text.width.toDp() + 14.dp).coerceAtLeast(26.dp), text.height.toDp() + 4.dp) }
    }) { source ->
        DisableSelection {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp)).background(fill).clickable(onClickLabel = openLabel, role = Role.Button, onClick = { onSource(source) })
                .semantics { contentDescription = source.description }, Alignment.Center) {
                AppStyledText(source.number.toString(), style, color = Modemade.tokens.colors.onPage, maxLines = 1)
            }
        }
    }
}

@Composable
internal fun OneUiAnswer(blocks: List<AnswerBlock>, sources: List<AnswerSource>, sourcesLabel: String, sourceCount: Int, onSources: () -> Unit, openLabel: String, onSource: (AnswerSource) -> Unit, title: String?, arriving: Boolean) = Column(Modifier.fillMaxWidth()) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    if (title != null) {
        Box(Modifier.padding(top = 16.dp).fillMaxWidth().height(1.dp).background(askColors.chip))
        AppStyledText(title, type.headline, Modifier.padding(top = 16.dp).semantics { heading() }, c.onPage)
    }
    if (sourceCount > 0) DisableSelection { Sites(sources, sourcesLabel, onSources) }
    val chip = chip(openLabel, onSource)
    val strong = SpanStyle(fontWeight = FontWeight.Bold)
    val code = SpanStyle(fontFamily = FontFamily.Monospace, background = askColors.chip)
    val body = type.body.copy(lineHeight = 24.sp)
    @Composable fun Words(text: List<AnswerSpan>, style: TextStyle, modifier: Modifier = Modifier) = AnswerWords(text, style, c.onPage, chip, modifier, strong, code, arrive = if (arriving) eased(250) else null)
    blocks.forEachIndexed { i, block ->
        val above = Modifier.padding(top = if (i == 0 && sourceCount > 0) 4.dp else 13.dp)
        when (block) {
            is AnswerBlock.Lead -> Words(block.text, type.headline.copy(fontSize = 22.sp, lineHeight = 29.sp), above)
            is AnswerBlock.Paragraph -> Words(block.text, body, above)
            is AnswerBlock.Heading -> AppStyledText(block.text, type.headline, above.padding(top = 5.dp).semantics { heading() }, c.onPage)
            is AnswerBlock.Points -> Column(above, Arrangement.spacedBy(11.dp)) {
                for (point in block.points) Row(Modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(10.dp)) {
                    AppStyledText("•", body, Modifier.clearAndSetSemantics {}, c.onPage)
                    Column(Modifier.weight(1f)) {
                        point.label?.let { AppStyledText(it, body.copy(fontWeight = FontWeight.Bold), color = c.onPage) }
                        Words(point.text, body)
                    }
                }
            }
            is AnswerBlock.Plain -> Box(above.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(askColors.source).horizontalScroll(rememberScrollState()).padding(16.dp)) {
                AppStyledText(block.text, type.numeric.copy(fontFamily = FontFamily.Monospace), color = c.onSurface)
            }
        }
    }
}

/** The first letters of a few of the sites, overlapping, and how many there are. */
@Composable
private fun Sites(sources: List<AnswerSource>, label: String, onClick: () -> Unit) {
    val a = askColors
    val c = Modemade.tokens.colors
    val disc = with(LocalDensity.current) { 24.sp.toDp() }
    OneUiClickable(onClick, Modifier.padding(top = 6.dp)) {
        Row(Modifier.padding(end = 6.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            Row(Modifier.clearAndSetSemantics {}, Arrangement.spacedBy((-6).dp)) {
                for (source in sources.distinctBy { it.site }.take(3)) Box(Modifier.size(disc).background(a.panel, CircleShape).padding(2.dp).background(a.chip, CircleShape), Alignment.Center) {
                    AppStyledText(source.site.take(1).uppercase(), Modemade.tokens.typography.caption.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold), color = c.onPage, maxLines = 1)
                }
            }
            AppStyledText(label, Modemade.tokens.typography.section, color = c.onPage)
            OneUiSymbol(UiSymbol.ChevronRight, null, Modifier.size(17.dp))
        }
    }
}

@Composable
internal fun OneUiAnswerActions(copy: LabeledAction, copied: Boolean, share: LabeledAction, deeper: LabeledAction?, listen: LabeledAction?, isReading: Boolean, modifier: Modifier) =
    FlowRow(modifier.fillMaxWidth().padding(top = 12.dp), if (deeper == null) Arrangement.Start else Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
        val fill = askColors.field
        deeper?.let {
            OneUiClickable(it.onClick, enabled = it.enabled, fill = fill) {
                Row(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(7.dp), Alignment.CenterVertically) {
                    OneUiSymbol(UiSymbol.Search, null, Modifier.size(18.dp))
                    AppStyledText(it.label, Modemade.tokens.typography.label.copy(fontSize = 15.sp), color = LocalOneUiInk.current, maxLines = 1)
                }
            }
        }
        Row {
            listen?.let { OneUiIconButton(if (isReading) UiSymbol.Muted else UiSymbol.Volume, it.label, it.onClick, Modifier, it.enabled, null, Modifier) }
            OneUiIconButton(if (copied) UiSymbol.Check else UiSymbol.Copy, copy.label, copy.onClick, Modifier, copy.enabled, null, Modifier)
            OneUiIconButton(UiSymbol.Share, share.label, share.onClick, Modifier, share.enabled, null, Modifier)
        }
    }

@Composable
internal fun OneUiSourceList(title: String, groups: List<SourceGroup>, openLabel: String, onOpen: (AnswerSource) -> Unit, modifier: Modifier) = Column(modifier) {
    val a = askColors
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    AppStyledText(title, type.headline, Modifier.semantics { heading() }, c.onPage)
    for (group in groups) {
        OneUiText(group.title, Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp).semantics { heading() }, TextRole.Section, TextTone.Secondary)
        Column(Modifier.fillMaxWidth().clip(Modemade.tokens.shapes.surface).background(a.source)) {
            group.sources.forEachIndexed { i, source ->
                Row(Modifier.fillMaxWidth().groupLine(GroupPosition(i, group.sources.size), a.chip, 18.dp)
                    .clickable(onClickLabel = openLabel, role = Role.Button) { onOpen(source) }.heightIn(min = 64.dp).padding(horizontal = 18.dp, vertical = 12.dp),
                    Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                    Box(Modifier.sizeIn(minWidth = 30.dp, minHeight = 30.dp).background(a.chip, RoundedCornerShape(9.dp)), Alignment.Center) {
                        AppStyledText(source.number.toString(), type.section.copy(fontWeight = FontWeight.Bold), color = c.onPage, maxLines = 1)
                    }
                    Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
                        AppStyledText(source.title, type.body.copy(fontWeight = FontWeight.Medium, lineHeight = 21.sp), color = c.onSurface, maxLines = 2)
                        AppStyledText(source.site, type.supporting, color = c.secondaryText, maxLines = 1)
                    }
                    OneUiSymbol(UiSymbol.OpenLink, null, Modifier.size(20.dp), c.secondaryText)
                }
            }
        }
    }
}
