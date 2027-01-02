package com.gregmking.modemade.design.api

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * An article in a list. [detail] is a short line such as its age and length, or what is left of it once [progress],
 * 0 to 1, is given. [mark] is the site's own icon; without one the site has its letter. [state] is read out, such as
 * "Read", which [isRead] only shows.
 */
class ArticleSummary(
    val title: String,
    val site: String,
    val detail: String,
    val picture: UiSlot? = null,
    val mark: UiSlot? = null,
    val progress: Float? = null,
    val isRead: Boolean = false,
    val state: String? = null,
)

/** The mark of a site: its [icon], or its first letter on a color that is always the same for that name. Says nothing aloud, since the name is beside it. */
@Composable
fun AppSiteMark(name: String, modifier: Modifier = Modifier, size: Dp = 20.dp, icon: UiSlot? = null) {
    val shape = RoundedCornerShape(Modemade.decisions.articles.markCorner)
    val dark = Modemade.tokens.colors.page.luminance() < 0.5f
    Box(modifier.size(size).clip(shape).background(if (icon == null) siteColor(name) else Color.White)
        // The darker colors would be lost on a dark page.
        .then(if (dark && icon == null) Modifier.border(1.dp, Color.White.copy(alpha = 0.28f), shape) else Modifier)
        .clearAndSetSemantics {}, Alignment.Center) {
        // Part of the picture, so the letter doesn't grow with the text.
        if (icon != null) icon() else {
            val letter = with(LocalDensity.current) { (size * 0.56f).toSp() }
            AppStyledText(siteLetter(name), Modemade.tokens.typography.label.copy(fontSize = letter, lineHeight = letter, fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
                color = Color.White, maxLines = 1, spill = true)
        }
    }
}

internal fun siteLetter(name: String): String {
    val at = name.indices.firstOrNull { !name[it].isLowSurrogate() && Character.isLetterOrDigit(name.codePointAt(it)) } ?: return ""
    return String(Character.toChars(name.codePointAt(at))).uppercase()
}

/** White can be read on each of these. */
internal val SiteColors = listOf(0xFF5A2BD6, 0xFF1F66C1, 0xFF2D7D46, 0xFF0B7A5B, 0xFF9A4600, 0xFFC3201F, 0xFF2B3E82, 0xFF8A2A6B).map { Color(it) }

internal fun siteColor(name: String) = SiteColors[name.lowercase().hashCode().mod(SiteColors.size)]

/** How much of an article has been read, over the article or, [small], in a list, where the words beside it say it. */
@Composable
fun AppReadingProgress(progress: () -> Float, modifier: Modifier = Modifier, small: Boolean = false, label: String? = null) =
    Modemade.skin.ReadingProgress({ progress().takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f }, modifier.clearAndSetSemantics {
        if (label != null) {
            contentDescription = label
            progressBarRangeInfo = ProgressBarRangeInfo(progress().takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f, 0f..1f)
        }
    }, small)

/** An article as a row in a group. Leave the site out on a page about that site. */
@Composable
fun AppArticleRow(
    article: ArticleSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    groupPosition: GroupPosition = GroupPosition.Single,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    swipeStart: LabeledAction? = null,
    swipeEnd: LabeledAction? = null,
    interactionKey: Any? = null,
    showSite: Boolean = true,
    titleMatchRanges: List<IntRange> = emptyList(),
    /** It is open beside the list. Null where nothing is. */
    selected: Boolean? = null,
) = AppListRow(
    article.title, modifier, onClick = onClick, onLongClick = onLongClick, onLongClickLabel = onLongClickLabel, groupPosition = groupPosition,
    stateDescription = article.state, swipeStart = swipeStart, swipeEnd = swipeEnd, interactionKey = interactionKey, titleMatchRanges = titleMatchRanges, selected = selected,
    trailing = article.picture?.let { { Picture(it, Modifier.size(80.dp)) } },
    supportingContent = { Detail(article) },
    words = RowWords(if (showSite) ({ SiteLine(article) }) else null, article.isRead),
)

/** The first article of a page, with its picture across, or beside the words where there is room. [action] is the one thing to do with it from here, such as saving it. */
@Composable
fun AppArticleLead(
    article: ArticleSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    groupPosition: GroupPosition = GroupPosition.Single,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    action: PlayerAction? = null,
    showSite: Boolean = true,
) {
    val look = Modemade.decisions.articles
    val inset = look.leadInset
    val picture: (@Composable (Modifier) -> Unit)? = article.picture?.let { { at -> Picture(it, at.aspectRatio(1.9f), if (inset == 0.dp) 0.dp else look.pictureCorner) } }
    val words: @Composable (Modifier) -> Unit = { at ->
        val side = Modemade.tokens.spacing.rowInset - inset
        // The touch area of the button is room enough above and below the last line.
        val room = if (action == null) 8.dp else 0.dp
        Column(at.padding(start = side, end = side, top = 14.dp, bottom = if (inset == 0.dp) room + 6.dp else room)) {
            if (showSite) Box(Modifier.padding(bottom = 8.dp)) { SiteLine(article) }
            val type = Modemade.tokens.typography
            val style = (if (look.heroHeadlines) type.hero else type.title.copy(fontWeight = FontWeight.SemiBold)).copy(fontSize = 21.sp, lineHeight = 27.sp)
            AppStyledText(article.title, style, color = ink(article), maxLines = if (sentenceLines() == 3) 4 else Int.MAX_VALUE)
            Row(Modifier.padding(top = room), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Detail(article) }
                action?.let { AppIconButton(it.symbol, it.label, it.onClick, enabled = it.enabled, selected = it.checked) }
            }
        }
    }
    BoxWithConstraints(modifier.groupRow(groupPosition).articleClick(article, onClick, onLongClick, onLongClickLabel).padding(inset)) {
        // Across a wide list the picture would fill the window, so it stands beside the words.
        if (maxWidth >= 600.dp && picture != null) Row(verticalAlignment = Alignment.CenterVertically) { picture(Modifier.weight(0.4f)); words(Modifier.weight(0.6f).padding(start = inset)) }
        else Column { picture?.invoke(Modifier.fillMaxWidth()); words(Modifier) }
    }
}

/** An article as a card in a wall, for a skin that decides on one. [ratio] is the shape of its picture, width by height. */
@Composable
fun AppArticleTile(
    article: ArticleSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ratio: Float = 1.6f,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
) {
    val tokens = Modemade.tokens
    Column(modifier.fillMaxWidth().clip(tokens.shapes.surface).background(tokens.colors.row).articleClick(article, onClick, onLongClick, onLongClickLabel).padding(6.dp)) {
        article.picture?.let { Picture(it, Modifier.fillMaxWidth().aspectRatio(ratio.coerceIn(0.75f, 2f)), 10.dp) }
        Column(Modifier.padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 8.dp), Arrangement.spacedBy(7.dp)) {
            AppStyledText(article.title, tokens.typography.body.copy(fontSize = 15.sp, lineHeight = 20.sp), color = ink(article), maxLines = if (sentenceLines() == 3) 4 else Int.MAX_VALUE)
            SiteLine(article, 16.dp)
            article.progress?.let { at -> AppReadingProgress({ at }, Modifier.width(78.dp), small = true) }
            AppStyledText(article.detail, tokens.typography.numeric.copy(fontSize = 12.sp, lineHeight = 16.sp), color = tokens.colors.secondaryText)
        }
    }
}

private fun Modifier.articleClick(article: ArticleSummary, onClick: () -> Unit, onLongClick: (() -> Unit)?, onLongClickLabel: String?) =
    combinedClickable(role = Role.Button, onLongClickLabel = onLongClickLabel, onLongClick = onLongClick, onClick = onClick)
        .semantics { article.state?.let { stateDescription = it } }

@Composable
private fun ink(article: ArticleSummary) = if (article.isRead) Modemade.tokens.colors.secondaryText else Modemade.tokens.colors.onSurface

/** The title says what the article is about, so its picture stays silent. */
@Composable
private fun Picture(picture: UiSlot, modifier: Modifier, corner: Dp = Modemade.decisions.articles.pictureCorner) =
    Box(modifier.clip(RoundedCornerShape(corner)).background(Modemade.tokens.colors.raised).clearAndSetSemantics {}) { Box(Modifier.fillMaxSize()) { picture() } }

@Composable
private fun SiteLine(article: ArticleSummary, mark: Dp = 18.dp) = Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
    AppSiteMark(article.site, size = mark, icon = article.mark)
    AppStyledText(article.site, Modemade.tokens.typography.supporting.copy(fontSize = if (mark < 18.dp) 12.sp else 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
        color = Modemade.tokens.colors.secondaryText, maxLines = 1)
}

@Composable
private fun Detail(article: ArticleSummary) = Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
    article.progress?.let { at -> AppReadingProgress({ at }, Modifier.width(56.dp), small = true) }
    AppStyledText(article.detail, Modemade.tokens.typography.supporting.copy(fontSize = 13.sp, lineHeight = 18.sp), color = Modemade.tokens.colors.secondaryText)
}
