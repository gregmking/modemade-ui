package com.gregmking.modemade.design.api

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How much of the top of a page its [AppPageTop] covers, status bar included. Add it to a list's top content padding. */
val LocalPageTop = compositionLocalOf<Dp> { 0.dp }

/** What a header can know of the page under it. For skins whose header changes once the page has moved. */
@Stable
class PageHeader internal constructor() {
    private val lists = mutableStateListOf<ScrollableState>()
    private val moved by derivedStateOf {
        when (val list = lists.lastOrNull()) {
            null -> false
            // These know where they are before they are first drawn.
            is LazyListState -> list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 0
            is LazyGridState -> list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 0
            is ScrollState -> list.value > 0
            else -> list.canScrollBackward
        }
    }

    /** The page is not at its top. Always false for a page without [AppPageScroll]. */
    val isScrolled: Boolean get() = moved
    /** The page has said what scrolls. */
    val isKnown: Boolean get() = lists.isNotEmpty()
    /** How much lower the header is now than over a page at its top, in pixels. Set it while measuring; the page then stays where it is. */
    var folded = 0
    /** The first [floating] pixels of the header are pieces that float over the page and can be read by themselves, so the page shows between them. */
    var floats by mutableStateOf(false)
    /** Set it while measuring, like [folded]. */
    var floating = 0

    internal fun add(list: ScrollableState) { lists += list }
    internal fun remove(list: ScrollableState) { lists -= list }
}

/** Set by [AppPageTop] around its header and its page. */
val LocalPageHeader = staticCompositionLocalOf<PageHeader?> { null }

/** Tells the header of the [AppPageTop] around it what scrolls in this page. Put it beside the list. */
@Composable
fun AppPageScroll(list: ScrollableState) {
    val header = LocalPageHeader.current ?: return
    DisposableEffect(header, list) {
        header.add(list)
        onDispose { header.remove(list) }
    }
}

/** Set by a skin whose headers have glass in them. Each [AppPageTop] then keeps a picture of its own page for its header to blur. */
val LocalPageGlass = staticCompositionLocalOf { false }

/**
 * A page of an edge-to-edge [AppScaffold], with [header] staying put over it. The page runs under the
 * header and the status bar and starts its content [LocalPageTop] down. With [fade], what scrolls
 * under the header disappears into the page's own color, so the header stays readable. A skin that
 * keeps titles in a bar gets that bar instead, and a header that [PageHeader.floats] hides less. Glass in the header blurs this page, where the skin asks for that with [LocalPageGlass].
 */
@Composable
fun AppPageTop(modifier: Modifier = Modifier, header: UiSlot? = null, fade: Boolean = true, content: UiSlot) {
    // An article may have a page of its own color.
    val page = readingColors.page
    val bar = Modemade.decisions.titleInBar
    val shade by animateFloatAsState(if (fade) 1f else 0f, Modemade.tokens.motion.fadeSpec, label = "page-top")
    val backdrop = if (LocalPageGlass.current) rememberGraphicsLayer().let { remember(it) { Backdrop(it) } } else null
    val around = backdrop ?: LocalBackdrop.current
    val head = remember { PageHeader() }
    val clock = WindowInsets.statusBars
    SubcomposeLayout(modifier) { constraints ->
        val top = subcompose("header") {
            Box(Modifier.fillMaxWidth().drawBehind {
                if (head.floats) {
                    // Enough for the clock, and gone before the middle of what floats. Anything below that, such as an error, keeps its ground.
                    val end = (clock.getTop(this) + head.floating).toFloat().coerceAtMost(size.height)
                    drawRect(Brush.verticalGradient(0f to page, 0.5f to page.copy(alpha = 0f), endY = end), size = size.copy(height = end), alpha = shade)
                    if (end < size.height) drawRect(page, Offset(0f, end), size.copy(height = size.height - end), alpha = shade)
                }
                else if (shade > 0f && bar) drawRect(page, alpha = shade)
                else if (shade > 0f) drawRect(Brush.verticalGradient(0.72f to page, 1f to page.copy(alpha = 0f)), alpha = shade) }
                .windowInsetsPadding(WindowInsets.statusBars), contentAlignment = Alignment.TopStart) {
                CompositionLocalProvider(LocalPageHeader provides head, LocalBackdrop provides around) { header?.invoke() }
            }
        }.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        val under = (top.height + head.folded).toDp()
        val pages = subcompose("page") {
            CompositionLocalProvider(LocalPageTop provides under, LocalPageHeader provides head, LocalBackdrop provides if (backdrop != null) null else around) {
                Box(if (backdrop != null) Modifier.recordBackdrop(backdrop) else Modifier) { content() }
            }
        }
            .map { it.measure(Constraints.fixed(constraints.maxWidth, constraints.maxHeight)) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            pages.forEach { it.place(0, 0) }
            top.place(0, 0, 1f)
        }
    }
}
