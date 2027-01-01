package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Where a page's search starts. */
enum class SearchPlacement { /** A field at the top of the page. */ Header, /** A button beside the tabs. */ Dock }

/** What a library page says about itself before its first item. */
enum class LibraryHeader { /** A title with its buttons beside it. */ Buttons, /** A title with a count, then plain lines to sort and shuffle. */ Count }

/** What a wall of covers looks like on a phone. [titles] is false when a cover's name shows only while it is held. */
data class CoverGrid(val columns: Int, val minimum: Dp, val gap: Dp, val rowGap: Dp, val edge: Dp, val titles: Boolean = true) {
    /** How many covers fit side by side. Names in large type get a column to themselves. */
    fun columnsIn(width: Dp, fontScale: Float): Int =
        if (titles && (fontScale >= 1.5f || width < minimum * 2)) 1
        else ((width - edge * 2 + gap) / (minimum + gap)).toInt().coerceIn(minOf(2, columns), columns * 3)
}

/** What is over an article. */
enum class ArticleHeader { /** The site and the length, the title, then who wrote it and when. */ Tag, /** The site, the title, then a line with who at its start and when and how long at its end. */ Ledger, /** The title and what it is about, then one line about the rest, and a picture from edge to edge. */ Deck }

/** What sets a quote apart. */
enum class QuoteLook { Bubble, Lines, Card }

/** What the sentence being read aloud looks like. */
enum class SpokenLook { /** A marker went over it. */ Marker, /** All the rest is quieter. */ Ink, /** It has the accent color. */ Accent }

/** How articles are laid out. */
data class ArticleLook(
    /** Saved articles are a wall of cards in two columns. Otherwise they are rows. */
    val wall: Boolean = false,
    /** The first article of a page is a card of its own, over the group and not at its head. */
    val leadApart: Boolean = false,
    /** Around the picture of the first article. */
    val leadInset: Dp = 8.dp,
    val pictureCorner: Dp = 16.dp,
    /** Large headlines are in the face of page names. */
    val heroHeadlines: Boolean = false,
    /** How round a site's mark is, in percent: 50 is a circle. */
    val markCorner: Int = 50,
    val header: ArticleHeader = ArticleHeader.Tag,
    val quote: QuoteLook = QuoteLook.Bubble,
    val spoken: SpokenLook = SpokenLook.Marker,
    /** Beside the text of an article. */
    val edge: Dp = 24.dp,
    /** The text settings are rows in a group. Otherwise they stand on the panel itself. */
    val groupedSettings: Boolean = true,
    /** The font chosen has a line around it. Otherwise it is filled. */
    val outlinedChoice: Boolean = false,
)

/**
 * The choices a skin makes that change how a shared page is put together, rather than how it is
 * painted. Every one has a default, so a new skin only names what it does differently. Shared code
 * asks what the skin decided; it never asks which skin it is.
 */
data class SkinDecisions(
    val search: SearchPlacement = SearchPlacement.Header,
    val libraryHeader: LibraryHeader = LibraryHeader.Buttons,
    val coverGrid: CoverGrid = CoverGrid(columns = 2, minimum = 150.dp, gap = 16.dp, rowGap = 16.dp, edge = 24.dp),
    /** A strip of what was played lately above the covers. */
    val recentStrip: Boolean = true,
    /** Search shows its best match, faces and covers. Otherwise every result is a line under a count. */
    val searchGallery: Boolean = true,
    /** Without a gallery, how much a result holds is a figure at its end. Otherwise it says so in words, under its name and beside its picture. */
    val resultFigures: Boolean = true,
    /** What is playing stays in sight while searching. */
    val playerInSearch: Boolean = false,
    /** Pages about one album or show take that cover's colors. */
    val coverColors: Boolean = true,
    /** Song and episode numbers are written 01, 02, 03. */
    val paddedNumbers: Boolean = false,
    /** Lyrics and transcripts show when each line starts. */
    val lineTimes: Boolean = false,
    /** Playing now takes the whole width of the cover. */
    val fullBleedCover: Boolean = true,
    /** Settings open with a card about the app. Otherwise its name and version are a row under About. */
    val aboutCard: Boolean = true,
    /** A page's name moves into a plain bar once it has scrolled away. Otherwise the page fades out under its buttons. */
    val titleInBar: Boolean = false,
    /** A year's Recap is drawn to the edges of the screen, behind the row that shows how far along you are. */
    val recapFillsScreen: Boolean = false,
    /** The words under a page's name are centered, as the name is. */
    val centeredIntro: Boolean = false,
    /** What can be done about a setting, at the end of its row. */
    val rowAction: ButtonKind = ButtonKind.Secondary,
    /** Up next and chapters open inside the player, as lyrics do. Otherwise they come in a panel over it. */
    val listsInPlayer: Boolean = false,
    /** The library shows, while it opens, the shapes of its rows, from the top down. Otherwise a picture in its middle. */
    val loadsAsRows: Boolean = false,
    val articles: ArticleLook = ArticleLook(),
)

val Modemade.decisions: SkinDecisions
    @Composable @ReadOnlyComposable get() = skin.decisions
