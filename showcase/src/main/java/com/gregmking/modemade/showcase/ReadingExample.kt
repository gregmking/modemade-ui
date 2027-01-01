package com.gregmking.modemade.showcase

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*

private fun plain(text: String) = listOf(ArticleSpan(text))

// The article, its site and its author are made up.
internal val readingBlocks = listOf(
    ArticleBlock.Paragraph(listOf(ArticleSpan("The Quadrantids are the first meteor shower of the year, and the shortest. Most showers last for days. "),
        ArticleSpan("This one is over in hours", strong = true), ArticleSpan(", so the night you choose matters more than the place."))),
    ArticleBlock.Paragraph(listOf(ArticleSpan("They seem to come from a spot near the "), ArticleSpan("Big Dipper", link = "https://example.com/dipper"), ArticleSpan(", which climbs after midnight."))),
    ArticleBlock.Quote(plain("Give your eyes twenty minutes, and put the phone away.")),
    ArticleBlock.Heading("What to bring"),
    ArticleBlock.Points(listOf(plain("A chair that leans back"), plain("More layers than you think you need, and a blanket for the ground"), plain("Something warm to drink"))),
    ArticleBlock.Picture(1.6f, "A dark hill under the moon", "The hill above the town, an hour before sunrise.", scene(0xFF2D4B3E, 0xFF9FD3B4)),
    ArticleBlock.Heading("Hour by hour", level = 3),
    ArticleBlock.Table(listOf(listOf("Time", "Moon", "Meteors an hour"), listOf("11 PM", "Low", "5"), listOf("3 AM", "Set", "40")), hasHeader = true),
    ArticleBlock.Points(listOf(plain("Look up"), plain("Wait")), numbered = true),
    ArticleBlock.Code("rate = zenith * sin(height) / dimming"),
)

private val top = ArticleTop("When is the best night to see the Quadrantids?", "Night Sky Almanac", "6 min", "June Ashby", "January 1",
    "The year’s first meteor shower is short. Here is when to look up.", picture = ArticleBlock.Picture(1.8f, "A night sky", null, scene(0xFF13214A, 0xFF0A1230)))

/** An article with everything that floats over it. [listening] starts with it being read aloud. */
@Composable
internal fun ReadingExample(onExit: () -> Unit, listening: Boolean = false, settings: Boolean = false, start: ReadingLook = ReadingLook()) {
    BackHandler(onBack = onExit)
    var look by remember { mutableStateOf(start) }
    var isListening by remember { mutableStateOf(listening) }
    var playing by remember { mutableStateOf(true) }
    var changing by remember { mutableStateOf(settings) }
    var kept by remember { mutableStateOf(false) }
    var at by remember { mutableIntStateOf(0) }
    val list = rememberLazyListState()
    AppReadingPage(look.page, Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), list, PaddingValues(bottom = 200.dp)) {
                item { Row(Modifier.padding(horizontal = 8.dp)) { AppIconButton(UiSymbol.Back, stringResource(R.string.podcast_back), onExit) } }
                item { AppArticleHeader(top, look) }
                itemsIndexed(readingBlocks) { i, block ->
                    val sentence = block.words.indexOf(". ").let { if (it < 0) block.words.length else it + 1 }
                    AppArticleBlock(block, look, isListening = isListening, spoken = if (isListening && i == at) 0 until sentence else null)
                }
            }
            Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp).fillMaxWidth(), Arrangement.Bottom, Alignment.CenterHorizontally) {
                if (isListening) AppReadingPlayer(playing, stringResource(if (playing) R.string.reading_pause else R.string.reading_play), { playing = !playing },
                    { 0.37f }, stringResource(R.string.articles_read), "2:04", "5:31",
                    LabeledAction(stringResource(R.string.reading_previous), { at-- }, enabled = at > 0),
                    LabeledAction(stringResource(R.string.reading_next), { at++ }, enabled = at < 1),
                    LabeledAction(stringResource(R.string.reading_speed), {}), "1.2×",
                    LabeledAction(stringResource(R.string.reading_stop), { isListening = false }))
                else AppArticleToolbar(listOf(
                    PlayerAction(stringResource(R.string.reading_text), UiSymbol.TextSettings, { changing = true }),
                    PlayerAction(stringResource(R.string.articles_save), if (kept) UiSymbol.BookmarkFilled else UiSymbol.Bookmark, { kept = !kept }, checked = kept),
                    PlayerAction(stringResource(R.string.reading_share), UiSymbol.Share, {}),
                ), listen = PlayerAction(stringResource(R.string.reading_listen), UiSymbol.Headphones, { isListening = true }))
            }
        }
    }
    if (changing) AppPanel({ changing = false }, stringResource(R.string.reading_text)) {
        AppReadingLook(look, { look = it }, readingWords(), Modifier.padding(bottom = 16.dp))
    }
}

@Composable
internal fun readingWords() = ReadingLookWords(stringArrayResource(R.array.reading_fonts).toList(), stringResource(R.string.reading_size), stringResource(R.string.reading_spacing),
    stringArrayResource(R.array.reading_spacings).toList(), stringResource(R.string.reading_page), stringArrayResource(R.array.reading_pages).toList())
