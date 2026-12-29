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
data class CoverGrid(val columns: Int, val minimum: Dp, val gap: Dp, val rowGap: Dp, val edge: Dp, val titles: Boolean = true)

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
    /** Pages about one album or show take that cover's colors. */
    val coverColors: Boolean = true,
    /** Song and episode numbers are written 01, 02, 03. */
    val paddedNumbers: Boolean = false,
    /** Lyrics and transcripts show when each line starts. */
    val lineTimes: Boolean = false,
    /** Playing now takes the whole width of the cover. */
    val fullBleedCover: Boolean = true,
)

val Modemade.decisions: SkinDecisions
    @Composable @ReadOnlyComposable get() = skin.decisions
