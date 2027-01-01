package com.gregmking.modemade.design.api

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpSize
import kotlinx.coroutines.delay

/** A page an answer was made from. [number] is its place among all of them, from 1. */
data class AnswerSource(val number: Int, val title: String, val site: String, val url: String)

sealed interface AnswerSpan {
    data class Words(val text: String, val strong: Boolean = false, val code: Boolean = false) : AnswerSpan
    /** Where the words before it come from. */
    data class Cite(val source: AnswerSource) : AnswerSpan
}

sealed interface AnswerBlock {
    /** The answer itself, in a sentence. */
    data class Lead(val text: List<AnswerSpan>) : AnswerBlock
    data class Paragraph(val text: List<AnswerSpan>) : AnswerBlock
    data class Points(val points: List<AnswerPoint>) : AnswerBlock
    data class Heading(val text: String) : AnswerBlock
    /** Text whose columns have to line up, such as code or a table. It scrolls sideways. */
    data class Plain(val text: String) : AnswerBlock
}

/** [label] says what it is about, in a word or two. */
data class AnswerPoint(val label: String?, val text: List<AnswerSpan>)

/** Sources with something in common, such as being quoted in the answer. */
data class SourceGroup(val title: String, val sources: List<AnswerSource>)

/**
 * An answer from its first words on. While [arriving], new text appears the skin's way at the end of what is there.
 * [title] is for one that continues another. [sourcesLabel] with [sourceCount] leads to its sources; without [sources]
 * there is no such line. A tap on a citation is for [onSource], and [openLabel] says what it does. The text can be selected.
 *
 * Play [UiHaptic.Answer] when the first words of one come in. This can't: it may be shown again after another page.
 */
@Composable
fun AppAnswer(
    blocks: List<AnswerBlock>,
    sources: List<AnswerSource>,
    sourcesLabel: String,
    onSources: () -> Unit,
    openLabel: String,
    onSource: (AnswerSource) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    sourceCount: Int = sources.size,
    arriving: Boolean = false,
) = SelectionContainer(modifier) { Modemade.skin.Answer(blocks, sources, sourcesLabel, sourceCount, onSources, openLabel, onSource, title, arriving) }

/**
 * What to do with an answer: [deeper] is the one to take, if there is one. [copied] is what Copy says for a moment afterwards.
 * [listen] reads the answer aloud, or stops that while [isReading].
 */
@Composable
fun AppAnswerActions(copy: LabeledAction, copied: String, share: LabeledAction, modifier: Modifier = Modifier, deeper: LabeledAction? = null, listen: LabeledAction? = null, isReading: Boolean = false) {
    var copies by remember { mutableIntStateOf(0) }
    val justCopied = copies > 0
    if (justCopied) LaunchedEffect(copies) { delay(COPIED_MS); copies = 0 }
    Modemade.skin.AnswerActions(copy.copy(label = if (justCopied) copied else copy.label, onClick = { copy.onClick(); copies++ }), justCopied, share, deeper, listen, isReading, modifier)
}

private const val COPIED_MS = 1600L

/** Every page an answer was made from. [openLabel] says what a tap does. */
@Composable
fun AppSourceList(title: String, groups: List<SourceGroup>, openLabel: String, onOpen: (AnswerSource) -> Unit, modifier: Modifier = Modifier) =
    Modemade.skin.SourceList(title, groups, openLabel, onOpen, modifier)

// For skins.

/** What a screen reader says for a citation: two pages can be from one site. */
val AnswerSource.description get() = "$title, $site"

/** How a skin draws a citation in a line of text: how much room it takes, and what is there. */
class AnswerChip(val size: @Composable (AnswerSource) -> DpSize, val content: @Composable (AnswerSource) -> Unit)

/**
 * Text with citations in it. New words at its end come in by [arrive], or are just there without it.
 * [numbers] is for a skin that sets figures apart, and [strong] and [code] for how it stresses words.
 */
@Composable
fun AnswerWords(
    text: List<AnswerSpan>, style: TextStyle, color: Color, chip: AnswerChip, modifier: Modifier = Modifier,
    strong: SpanStyle, code: SpanStyle, numbers: SpanStyle? = null, arrive: AnimationSpec<Float>? = null,
) {
    val density = LocalDensity.current
    val sources = text.filterIsInstance<AnswerSpan.Cite>().map { it.source }.distinct()
    val inline = sources.associate { source ->
        val size = chip.size(source)
        source.number.toString() to InlineTextContent(with(density) {
            Placeholder(size.width.toSp(), size.height.toSp(), PlaceholderVerticalAlign.TextCenter)
        }) { chip.content(source) }
    }
    val words = remember(text, strong, code, numbers) { annotate(text, strong, code, numbers) }
    val phrases = rememberPhrases(words.length, arrive)
    BasicText(if (phrases.all { it.alpha.value >= 1f }) words else buildAnnotatedString {
        append(words)
        for (phrase in phrases) addStyle(SpanStyle(color = color.copy(alpha = color.alpha * phrase.alpha.value.coerceIn(0f, 1f))),
            phrase.from.coerceAtMost(words.length), phrase.to.coerceAtMost(words.length))
    }, modifier, style.copy(color = color), inlineContent = inline)
}

private fun annotate(text: List<AnswerSpan>, strong: SpanStyle, code: SpanStyle, numbers: SpanStyle?): AnnotatedString = buildAnnotatedString {
    for ((i, span) in text.withIndex()) when (span) {
        is AnswerSpan.Words -> {
            val from = length
            when {
                span.code -> withStyle(code) { append(span.text) }
                span.strong -> withStyle(strong) { append(span.text) }
                else -> append(span.text)
            }
            if (numbers != null && !span.code) Figures.findAll(span.text).forEach { addStyle(numbers, from + it.range.first, from + it.range.last + 1) }
        }
        is AnswerSpan.Cite -> {
            // Each opens a page of its own, so they stand apart.
            if (text.getOrNull(i - 1) is AnswerSpan.Cite) append(" ")
            appendInlineContent(span.source.number.toString(), "[${span.source.number}]")
        }
    }
}

private val Figures = Regex("""\d+(?:[.,:]\d+)*""")

private class Phrase(val from: Int, val to: Int, val alpha: Animatable<Float, *>)

/** The parts a text arrived in, each with how much of it can be seen. */
@Composable
private fun rememberPhrases(length: Int, arrive: AnimationSpec<Float>?): List<Phrase> {
    val all = remember { ArrayList<Phrase>() }
    remember(length) {
        val from = all.lastOrNull()?.to ?: 0
        // Text that is taken back is only ever a mark that turned into something else.
        Phrase(minOf(from, length), length, Animatable(if (arrive != null) 0f else 1f)).also { all.removeAll { old -> old.alpha.value >= 1f }; all += it }
    }
    // Each on its own: more text must not stop the last words halfway.
    for (phrase in all) key(phrase) {
        LaunchedEffect(arrive == null) { if (arrive != null) phrase.alpha.animateTo(1f, arrive) else phrase.alpha.snapTo(1f) }
    }
    return all
}
