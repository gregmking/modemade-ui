package com.gregmking.modemade.design.api

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** One cover in a strip. [detail] is why it's there, such as "Played last night". */
data class StripCover(val key: Any, val title: String, val detail: String?, val onClick: () -> Unit, val artwork: UiSlot)

/** A few covers in a row to pick up again. Give it the full width of the page. A skin that decided against a recent strip never gets one. */
@Composable
fun AppCoverStrip(covers: List<StripCover>, modifier: Modifier = Modifier) {
    if (covers.isNotEmpty()) Modemade.skin.CoverStrip(covers, modifier)
}

@Composable
internal fun DefaultCoverStrip(covers: List<StripCover>, modifier: Modifier) =
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = Modemade.tokens.spacing.page)) {
        items(covers, key = { it.key }) { AppMediaTile(it.title, it.artwork, it.onClick, Modifier.width(132.dp), subtitle = it.detail) }
    }
