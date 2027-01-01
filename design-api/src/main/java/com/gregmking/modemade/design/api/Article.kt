package com.gregmking.modemade.design.api

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Words in an article that look the same. [link] is where a tap on them leads. */
data class ArticleSpan(val text: String, val strong: Boolean = false, val emphasis: Boolean = false, val code: Boolean = false, val link: String? = null)

/** A piece of an article, from one gap to the next. */
sealed interface ArticleBlock {
    data class Paragraph(val text: List<ArticleSpan>) : ArticleBlock
    /** [level] is 2 for a part of the article, and more for a part of that. */
    data class Heading(val text: String, val level: Int = 2) : ArticleBlock
    data class Quote(val text: List<ArticleSpan>) : ArticleBlock
    data class Points(val items: List<List<ArticleSpan>>, val numbered: Boolean = false) : ArticleBlock
    /** Text whose lines must not be broken. It scrolls sideways. */
    data class Code(val text: String) : ArticleBlock
    /** The first row names the columns if [hasHeader]. */
    data class Table(val rows: List<List<String>>, val hasHeader: Boolean) : ArticleBlock
    /** The app draws [content]. [ratio] is its width by its height, and [description] is for those who can't see it. */
    class Picture(val ratio: Float, val description: String?, val caption: String?, val content: UiSlot) : ArticleBlock
}

/** The words of a block as the voice gets them, and as [AppArticleBlock] counts them for `spoken`. */
val ArticleBlock.words: String
    get() = when (this) {
        is ArticleBlock.Paragraph -> text.words
        is ArticleBlock.Heading -> text
        is ArticleBlock.Quote -> text.words
        is ArticleBlock.Points -> items.joinToString("\n") { it.words }
        is ArticleBlock.Code, is ArticleBlock.Table, is ArticleBlock.Picture -> ""
    }

private val List<ArticleSpan>.words get() = joinToString("") { it.text }

/** What is known about an article besides its text. [length] is empty while it isn't known, and [intro] is a line under its title. */
class ArticleTop(
    val title: String, val site: String, val length: String,
    val author: String? = null, val date: String? = null, val intro: String? = null, val mark: UiSlot? = null,
    val picture: ArticleBlock.Picture? = null,
)

/** One column of text, in the middle of a wide window. */
@Composable
private fun Modifier.column(edge: Dp = Modemade.decisions.articles.edge) = fillMaxWidth().wrapContentWidth().widthIn(max = 680.dp).fillMaxWidth().padding(horizontal = edge)

/** The start of an article. Give it the full width of the page, as [AppArticleBlock]. */
@Composable
fun AppArticleHeader(article: ArticleTop, look: ReadingLook, modifier: Modifier = Modifier, onSite: LabeledAction? = null) = Column(modifier) {
    val c = readingColors
    val type = Modemade.tokens.typography
    val decided = Modemade.decisions.articles
    val small = type.supporting
    @Composable fun Site(size: Dp, text: String = article.site, place: Modifier = Modifier) = Row(
        place.then(if (onSite != null) Modifier.clip(RoundedCornerShape(8.dp)).clickable(onSite.enabled, onSite.label, Role.Button, onClick = onSite.onClick) else Modifier).padding(vertical = 4.dp),
        Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
    ) {
        AppSiteMark(article.site, size = size, icon = article.mark)
        AppStyledText(text, small.copy(fontWeight = FontWeight.Medium), color = c.quiet, maxLines = 2)
    }
    Column(Modifier.column()) {
        when (decided.header) {
            ArticleHeader.Tag -> Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Site(22.dp) }
                if (article.length.isNotEmpty()) AppStyledText(article.length, small.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold), Modifier.clip(RoundedCornerShape(9.dp)).background(c.raised).padding(horizontal = 12.dp, vertical = 5.dp), c.quiet, 1)
            }
            ArticleHeader.Ledger -> Box(Modifier.padding(bottom = 10.dp)) { Site(20.dp) }
            ArticleHeader.Deck -> Unit
        }
        val big = if (decided.heroHeadlines) 33 else 30
        AppStyledText(article.title, headline(look, big, FontWeight.Bold), Modifier.semantics { heading() }, c.ink)
        when (decided.header) {
            ArticleHeader.Tag -> listOfNotNull(article.author, article.date).takeIf { it.isNotEmpty() }?.let { AppStyledText(it.joinToString(" · "), small, Modifier.padding(top = 12.dp), c.quiet) }
            ArticleHeader.Ledger -> Row(Modifier.fillMaxWidth().padding(top = 14.dp), Arrangement.spacedBy(12.dp)) {
                AppStyledText(article.author.orEmpty(), small, Modifier.weight(1f), c.quiet)
                AppStyledText(listOfNotNull(article.date, article.length.ifEmpty { null }).joinToString("  "), type.numeric.copy(fontSize = 13.sp), color = c.quiet)
            }
            ArticleHeader.Deck -> {
                article.intro?.let { AppStyledText(it, type.body.copy(fontSize = 17.sp, lineHeight = 23.sp), Modifier.padding(top = 10.dp), c.quiet) }
                Site(22.dp, listOfNotNull(article.site, article.author, article.length.ifEmpty { null }).joinToString(" · "), Modifier.padding(top = 10.dp))
            }
        }
    }
    article.picture?.let { ArticlePicture(it, Modifier.padding(top = 18.dp), if (decided.header == ArticleHeader.Deck) 0.dp else decided.edge, cropped = true) }
    Box(Modifier.height(20.dp))
}

/**
 * One piece of an article, in the [look] chosen for reading. [spoken] is the part of its [words] being read aloud, and
 * while [isListening] a skin may quiet all the rest. Put each in a lazy list of its own width, so that long articles
 * open at once.
 */
@Composable
fun AppArticleBlock(block: ArticleBlock, look: ReadingLook, modifier: Modifier = Modifier, onLink: (String) -> Unit = {}, isListening: Boolean = false, spoken: IntRange? = null) {
    val c = readingColors
    val decided = Modemade.decisions.articles
    val ink = if (isListening && decided.spoken == SpokenLook.Ink) c.quiet else c.ink
    val size = 17.5f * look.scale
    val body = Modemade.tokens.typography.body.copy(fontFamily = fontOf(look.font), fontSize = size.sp, lineHeight = (size * look.spacing.line).sp, letterSpacing = 0.sp, lineHeightStyle = EvenLines)
    @Composable fun Words(text: List<ArticleSpan>, style: TextStyle, color: Color = ink, place: Modifier = Modifier, from: Int = 0) = ArticleText(text, style, color, place, spoken, from, onLink)
    when (block) {
        is ArticleBlock.Paragraph -> Words(block.text, body, place = modifier.column().padding(bottom = 18.dp))
        is ArticleBlock.Heading -> Words(listOf(ArticleSpan(block.text)), headline(look, if (block.level <= 2) 22 else 19, FontWeight.Bold), place = modifier.column().padding(top = 8.dp, bottom = 10.dp).semantics { heading() })
        is ArticleBlock.Quote -> {
            val style = headline(look, if (decided.quote == QuoteLook.Lines) 24 else 19, FontWeight.SemiBold).let { it.copy(lineHeight = it.fontSize * 1.42f) }
            Box(modifier.column().padding(top = 6.dp, bottom = 24.dp)) {
                when (decided.quote) {
                    QuoteLook.Bubble -> Words(block.text, style, place = Modifier.fillMaxWidth().background(c.raised, RoundedCornerShape(24.dp, 24.dp, 24.dp, 6.dp)).padding(horizontal = 22.dp, vertical = 20.dp))
                    QuoteLook.Card -> Words(block.text, style, place = Modifier.fillMaxWidth().background(c.raised, RoundedCornerShape(26.dp)).padding(horizontal = 22.dp, vertical = 20.dp))
                    QuoteLook.Lines -> Column {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                        Words(block.text, style, place = Modifier.padding(vertical = 18.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
                    }
                }
            }
        }
        is ArticleBlock.Points -> Column(modifier.column().padding(bottom = 22.dp), Arrangement.spacedBy(9.dp)) {
            var from = 0
            block.items.forEachIndexed { i, item ->
                Row(Modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(14.dp)) {
                    if (block.numbered) AppStyledText("${i + 1}.", body.copy(fontFeatureSettings = "tnum"), Modifier.widthIn(min = 20.dp), c.quiet)
                    else Box(Modifier.padding(top = with(LocalDensity.current) { (body.lineHeight.toDp() - 6.dp) / 2 }).size(6.dp).background(if (ink == c.ink) c.accent else ink, CircleShape))
                    Words(item, body, place = Modifier.weight(1f), from = from)
                }
                from += item.words.length + 1
            }
        }
        is ArticleBlock.Code -> Box(modifier.column().padding(bottom = 22.dp)) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(decided.pictureCorner)).background(c.raised).horizontalScroll(rememberScrollState()).padding(16.dp)) {
                BasicText(block.text, style = body.copy(fontFamily = Modemade.skin.readingFonts.mono, fontSize = (14 * look.scale).sp, lineHeight = (21 * look.scale).sp, color = ink), softWrap = false)
            }
        }
        is ArticleBlock.Table -> Box(modifier.column().padding(bottom = 22.dp)) { ArticleTable(block, body.copy(fontSize = (15 * look.scale).sp, lineHeight = (21 * look.scale).sp), ink, c) }
        is ArticleBlock.Picture -> ArticlePicture(block, modifier.padding(top = 6.dp, bottom = 22.dp), decided.edge)
    }
}

/** The same room above the first line as between the others, whatever a skin does in its own text. */
private val EvenLines = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/** In the face of page names where the skin writes headlines in it, and otherwise in the font someone reads in. */
@Composable
private fun headline(look: ReadingLook, size: Int, weight: FontWeight): TextStyle {
    val type = Modemade.tokens.typography
    val scaled = size * look.scale
    return (if (Modemade.decisions.articles.heroHeadlines) type.hero else type.title.copy(fontFamily = fontOf(look.font), fontWeight = weight))
        .copy(fontSize = scaled.sp, lineHeight = (scaled * 1.22f).sp, letterSpacing = if (size >= 30) (-0.4).sp else 0.sp)
}

@Composable
private fun ArticleText(text: List<ArticleSpan>, style: TextStyle, color: Color, modifier: Modifier, spoken: IntRange?, from: Int, onLink: (String) -> Unit) {
    val c = readingColors
    val look = Modemade.decisions.articles.spoken
    val mono = Modemade.skin.readingFonts.mono
    val open = rememberUpdatedState(onLink)
    val base = remember(text, c.accent, c.raised, mono) { annotate(text, c, mono) { open.value(it) } }
    val length = base.length
    // The last word of a sentence may be followed by one that isn't there, such as the gap between two points.
    val at = spoken?.let { maxOf(it.first - from, 0)..minOf(it.last - from, length - 1) }?.takeIf { !it.isEmpty() }
    BasicText(if (at == null) base else buildAnnotatedString {
        append(base)
        addStyle(when (look) {
            SpokenLook.Marker -> SpanStyle(background = c.mark)
            SpokenLook.Ink -> SpanStyle(color = c.ink)
            SpokenLook.Accent -> SpanStyle(color = c.accent)
        }, at.first, at.last + 1)
    }, modifier, style.copy(color = color))
}

private fun annotate(text: List<ArticleSpan>, c: ReadingColors, mono: FontFamily, onLink: (String) -> Unit): AnnotatedString = buildAnnotatedString {
    for (span in text) {
        val from = length
        append(span.text)
        if (span.text.isEmpty()) continue
        if (span.strong || span.emphasis || span.code) addStyle(SpanStyle(fontWeight = if (span.strong) FontWeight.Bold else null, fontStyle = if (span.emphasis) FontStyle.Italic else null,
            fontFamily = if (span.code) mono else null, background = if (span.code) c.raised else Color.Unspecified), from, length)
        span.link?.let { url -> addLink(LinkAnnotation.Clickable(url, TextLinkStyles(SpanStyle(color = c.accent, textDecoration = TextDecoration.Underline))) { onLink(url) }, from, length) }
    }
}

@Composable
private fun ArticlePicture(picture: ArticleBlock.Picture, modifier: Modifier, edge: Dp, cropped: Boolean = false) = Column(modifier) {
    val corner = if (edge == 0.dp) 0.dp else Modemade.decisions.articles.pictureCorner.let { if (it > 8.dp) it + 8.dp else it }
    val ratio = picture.ratio.takeIf { it.isFinite() && it > 0f }?.coerceIn(0.4f, 4f) ?: 1.6f
    Box(Modifier.column(edge)) {
        Box(Modifier.fillMaxWidth().aspectRatio(if (cropped) ratio.coerceIn(1.5f, 2.2f) else ratio).clip(RoundedCornerShape(corner)).background(readingColors.raised)
            .clearAndSetSemantics { picture.description?.let { contentDescription = it } }) { Box(Modifier.fillMaxSize()) { picture.content() } }
    }
    picture.caption?.let { AppStyledText(it, Modemade.tokens.typography.supporting.copy(fontSize = 13.sp, lineHeight = 18.sp), Modifier.column().padding(top = 8.dp), readingColors.quiet) }
}

/** Columns as wide as their words need, up to a limit, and wider together if there is room. What doesn't fit the page is a scroll away. */
@Composable
private fun ArticleTable(table: ArticleBlock.Table, style: TextStyle, ink: Color, c: ReadingColors) {
    val columns = table.rows.maxOfOrNull { it.size } ?: return
    if (columns == 0) return
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(Modemade.decisions.articles.pictureCorner)).background(c.raised).horizontalScroll(rememberScrollState()), propagateMinConstraints = true) {
        Layout(content = {
            table.rows.forEachIndexed { r, row ->
                for (i in 0 until columns) AppStyledText(row.getOrElse(i) { "" }, if (r == 0 && table.hasHeader) style.copy(fontWeight = FontWeight.SemiBold) else style,
                    Modifier.padding(horizontal = 14.dp, vertical = 10.dp), ink)
            }
            for (r in 1 until table.rows.size) Box(Modifier.background(c.line))
        }) { all, constraints ->
            val cells = all.take(table.rows.size * columns)
            val widths = IntArray(columns) { i -> cells.filterIndexed { at, _ -> at % columns == i }.maxOf { it.maxIntrinsicWidth(Constraints.Infinity) }.coerceAtMost(240.dp.roundToPx()) }
            val room = constraints.minWidth - widths.sum()
            if (room > 0) for (i in widths.indices) widths[i] += room * (i + 1) / columns - room * i / columns
            val placed = cells.mapIndexed { at, cell -> cell.measure(Constraints.fixedWidth(widths[at % columns])) }
            val heights = IntArray(table.rows.size) { r -> (0 until columns).maxOf { placed[r * columns + it].height } }
            val wide = widths.sum()
            val lines = all.drop(cells.size).map { it.measure(Constraints.fixed(wide, 1.dp.roundToPx())) }
            layout(wide, heights.sum()) {
                var y = 0
                for (r in heights.indices) {
                    var x = 0
                    for (i in 0 until columns) { placed[r * columns + i].placeRelative(x, y); x += widths[i] }
                    if (r > 0) lines[r - 1].placeRelative(0, y)
                    y += heights[r]
                }
            }
        }
    }
}
