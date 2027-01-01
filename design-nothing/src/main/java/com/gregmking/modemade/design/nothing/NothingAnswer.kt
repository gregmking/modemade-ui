package com.gregmking.modemade.design.nothing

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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*

/** A source is its number, the one it has in the list. */
@Composable
private fun chip(openLabel: String, onSource: (AnswerSource) -> Unit): AnswerChip {
    val style = Modemade.tokens.typography.numeric.copy(fontSize = 12.sp, lineHeight = 18.sp)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return AnswerChip({ source ->
        val text = remember(source.number, style, density) { measurer.measure(twoFigures(source.number), style).size }
        with(density) { DpSize(text.width.toDp() + 18.dp, text.height.toDp() + 4.dp) }
    }) { source ->
        DisableSelection {
            Box(Modifier.fillMaxSize().clip(CircleShape).background(Modemade.tokens.colors.raised).clickable(onClickLabel = openLabel, role = Role.Button, onClick = { onSource(source) })
                .semantics { contentDescription = source.description }, Alignment.Center) {
                AppStyledText(twoFigures(source.number), style, color = Modemade.tokens.colors.onRaised, maxLines = 1)
            }
        }
    }
}

@Composable
internal fun NothingAnswer(blocks: List<AnswerBlock>, sources: List<AnswerSource>, sourcesLabel: String, sourceCount: Int, onSources: () -> Unit, openLabel: String, onSource: (AnswerSource) -> Unit, title: String?, arriving: Boolean) = Column {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    if (title != null) {
        Box(Modifier.padding(top = 26.dp).fillMaxWidth().height(1.dp).background(c.line))
        AppStyledText(title, serif(26, 32), Modifier.padding(top = 20.dp).semantics { heading() })
    }
    val chip = chip(openLabel, onSource)
    val strong = SpanStyle(fontWeight = FontWeight.SemiBold)
    val figures = SpanStyle(fontFamily = mono)
    val code = SpanStyle(fontFamily = mono, background = c.raised)
    // Words are there, or they aren't: nothing fades here.
    @Composable fun Words(text: List<AnswerSpan>, style: TextStyle, modifier: Modifier = Modifier, numbers: SpanStyle? = null) =
        AnswerWords(text, style, c.onPage, chip, modifier, strong, code, numbers)
    val gap = if (title != null) 14.dp else 18.dp
    blocks.forEachIndexed { i, block ->
        val first = i == 0
        when (block) {
            is AnswerBlock.Lead -> Words(block.text, type.body.copy(fontSize = 19.sp, lineHeight = 27.sp, fontWeight = FontWeight.Medium), Modifier.padding(top = gap))
            is AnswerBlock.Paragraph -> Words(block.text, type.body.copy(lineHeight = 24.sp), Modifier.padding(top = if (first) gap else 10.dp))
            is AnswerBlock.Heading -> AppStyledText(block.text, serif(22, 28), Modifier.padding(top = if (first) gap else 22.dp).semantics { heading() })
            is AnswerBlock.Points -> Column(Modifier.padding(top = gap), Arrangement.spacedBy(12.dp)) {
                for (point in block.points) Column(Modifier.semantics(mergeDescendants = true) {}) {
                    point.label?.let { AppStyledText(it, type.supporting, color = c.secondaryText) }
                    Words(point.text, type.body, numbers = figures)
                }
            }
            is AnswerBlock.Plain -> Box(Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface)
                .horizontalScroll(rememberScrollState()).padding(16.dp)) {
                AppStyledText(block.text, type.numeric)
            }
        }
    }
    if (sourceCount > 0) DisableSelection {
        Row(Modifier.padding(top = 18.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface).clickable(role = Role.Button, onClick = onSources)
            .heightIn(min = 48.dp).padding(horizontal = 18.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            AppStyledText(sourcesLabel, type.label, color = c.onSurface)
            AppStyledText(twoFigures(sourceCount), type.numeric, color = c.secondaryText)
        }
    }
}

@Composable
internal fun NothingAnswerActions(copy: LabeledAction, share: LabeledAction, deeper: LabeledAction?, listen: LabeledAction?, modifier: Modifier) =
    Layout(modifier = modifier.fillMaxWidth().padding(top = 8.dp), content = {
        val c = Modemade.tokens.colors
        @Composable fun Pill(action: LabeledAction, main: Boolean) = Box(
            Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(24.dp)).background(if (main) c.selected else c.raised)
                .clickable(action.enabled, role = Role.Button, onClick = action.onClick).padding(horizontal = 20.dp), Alignment.Center) {
            AppStyledText(action.label, Modemade.tokens.typography.label, color = if (main) c.onSelected else c.onRaised, maxLines = 1)
        }
        if (deeper != null) Pill(deeper, true)
        if (listen != null) Pill(listen, false)
        Pill(copy, false)
        Pill(share, false)
    }) { pills, constraints ->
        val gap = 8.dp.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val rest = if (listen == null) 2 else 3
        val beside = pills.takeLast(rest).sumOf { it.maxIntrinsicWidth(constraints.maxHeight) + gap }
        val main = pills.dropLast(rest).firstOrNull()
        // The one to take fills the row, or has one to itself where large text leaves it too little.
        val above = main != null && main.maxIntrinsicWidth(constraints.maxHeight) > constraints.maxWidth - beside
        val first = main?.measure(Constraints.fixedWidth(if (above) constraints.maxWidth else constraints.maxWidth - beside))
        // Three of them, or two in large text, share a row of their own evenly.
        val even = Constraints.fixedWidth((constraints.maxWidth - gap * (rest - 1)) / rest)
        val small = pills.takeLast(rest).map { it.measure(if (above && rest > 2 || beside - gap > constraints.maxWidth) even else loose) }
        val top = if (above) first!!.height + gap else 0
        val row = maxOf(small.maxOf { it.height }, if (above) 0 else first?.height ?: 0)
        layout(constraints.maxWidth, top + row) {
            first?.placeRelative(0, 0)
            var x = if (first == null || above) 0 else first.width + gap
            for (pill in small) { pill.placeRelative(x, top); x += pill.width + gap }
        }
    }

@Composable
internal fun NothingSourceList(title: String, groups: List<SourceGroup>, openLabel: String, onOpen: (AnswerSource) -> Unit, modifier: Modifier) = Column(modifier) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    AppStyledText(title, type.hero, Modifier.semantics { heading() })
    for (group in groups) {
        AppStyledText(group.title, type.section, Modifier.padding(start = 4.dp, end = 4.dp, top = 22.dp, bottom = 8.dp).semantics { heading() }, c.secondaryText)
        NothingGroup(Modifier) {
            for (source in group.sources) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(c.row)
                .clickable(onClickLabel = openLabel, role = Role.Button) { onOpen(source) }.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                AppStyledText(twoFigures(source.number), type.numeric, Modifier.widthIn(min = 20.dp), c.secondaryText)
                Column(Modifier.weight(1f), Arrangement.spacedBy(1.dp)) {
                    AppStyledText(source.title, type.body.copy(lineHeight = 21.sp), color = c.onSurface, maxLines = 2)
                    AppStyledText(source.site, type.supporting.copy(lineHeight = 19.sp), color = c.secondaryText, maxLines = 1)
                }
            }
        }
    }
}
