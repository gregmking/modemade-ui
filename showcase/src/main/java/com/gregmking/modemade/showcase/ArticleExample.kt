package com.gregmking.modemade.showcase

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*

/** A made-up picture: a sky of one color with a hill in another. */
internal fun scene(sky: Long, hill: Long): UiSlot = {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Color(sky))
        drawCircle(Color.White.copy(alpha = 0.7f), size.minDimension * 0.1f, Offset(size.width * 0.74f, size.height * 0.26f))
        drawCircle(Color(hill), size.width * 0.7f, Offset(size.width * 0.3f, size.height * 0.6f + size.width * 0.7f))
    }
}

// Every site and headline here is made up.
private val lead = ArticleSummary("When is the best night to see the Quadrantids?", "Night Sky Almanac", "2 hr ago · 6 min", scene(0xFF13214A, 0xFF0A1230))
private val unread = listOf(
    ArticleSummary("What to pack for a winter night outside, and what to leave at home", "The Cold Camper", "3 hr ago · 8 min", scene(0xFFB9D3E8, 0xFF244A6B)),
    ArticleSummary("Moonrise and moonset in early January", "Moon Ledger", "5 hr ago · 2 min", scene(0xFF2D4B3E, 0xFF9FD3B4), isRead = true),
    ArticleSummary("Dark places to watch from", "Dark Sky Atlas", "Yesterday · 4 min"),
)
private val saved = listOf(
    ArticleSummary("A beginner’s guide to January’s meteors", "Clear Skies Club", "4 min left", scene(0xFFF2C4BC, 0xFFC5402F), progress = 0.4f),
    ArticleSummary("How many meteors will you really see?", "Field Notes", "3 min", scene(0xFFF0B54A, 0xFF7A3B12)),
    ArticleSummary("Finding the radiant near the Big Dipper", "Star Hopper", "5 min", scene(0xFFC9DCC2, 0xFF2B4526)),
    ArticleSummary("Chasing clear skies", "Cloud Break", "7 min"),
)

/** Articles the way a page of new ones and a page of saved ones show them. */
@Composable
internal fun ArticleExample(onExit: () -> Unit, modifier: Modifier = Modifier) {
    var kept by remember { mutableStateOf(false) }
    var reading by remember { mutableStateOf(false) }
    if (reading) return ReadingExample({ reading = false })
    val look = Modemade.decisions.articles
    AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
        Column(modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = Modemade.tokens.spacing.page), Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth()) {
                AppIconButton(UiSymbol.Back, stringResource(R.string.podcast_back), onExit)
                for (symbol in listOf(UiSymbol.Sites, UiSymbol.Archive, UiSymbol.MarkAllRead, UiSymbol.TextSettings, UiSymbol.Notify)) AppSymbol(symbol, modifier = Modifier.padding(12.dp))
            }
            AppSection(stringResource(R.string.articles_new))
            val keep = PlayerAction(stringResource(R.string.articles_save), if (kept) UiSymbol.BookmarkFilled else UiSymbol.Bookmark, { kept = !kept }, checked = kept)
            val first: GroupRow = { AppArticleLead(lead, { reading = true }, groupPosition = it, action = keep) }
            val rows = unread.map<ArticleSummary, GroupRow> { article -> { AppArticleRow(article, {}, groupPosition = it) } }
            if (look.leadApart) {
                AppRowGroup(first)
                AppRowGroup(*rows.toTypedArray())
            } else AppRowGroup(first, *rows.toTypedArray())
            AppSection(stringResource(R.string.articles_saved))
            if (look.wall) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (side in 0..1) Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
                    saved.filterIndexed { i, _ -> i % 2 == side }.forEachIndexed { i, article -> AppArticleTile(article, {}, ratio = if (i == side) 1.1f else 1.7f) }
                }
            } else AppRowGroup(*saved.map<ArticleSummary, GroupRow> { article -> { AppArticleRow(article, {}, groupPosition = it) } }.toTypedArray())
            AppReadingProgress({ 0.4f }, Modifier.padding(vertical = 12.dp), label = stringResource(R.string.articles_read))
        }
    }
}
