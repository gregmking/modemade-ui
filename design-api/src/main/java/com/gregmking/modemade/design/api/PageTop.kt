package com.gregmking.modemade.design.api

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How much of the top of a page its [AppPageTop] covers, status bar included. Add it to a list's top content padding. */
val LocalPageTop = compositionLocalOf<Dp> { 0.dp }

/**
 * A page of an edge-to-edge [AppScaffold], with [header] staying put over it. The page runs under the
 * header and the status bar and starts its content [LocalPageTop] down. With [fade], what scrolls
 * under the header disappears into the page's own color, so the header stays readable. A skin that
 * keeps titles in a bar gets that bar instead. Glass in the header blurs the page, where the skin provides a [LocalBackdrop].
 */
@Composable
fun AppPageTop(modifier: Modifier = Modifier, header: UiSlot? = null, fade: Boolean = true, content: UiSlot) {
    val page = Modemade.tokens.colors.page
    val bar = Modemade.decisions.titleInBar
    val shade by animateFloatAsState(if (fade) 1f else 0f, Modemade.tokens.motion.fadeSpec, label = "page-top")
    val backdrop = LocalBackdrop.current
    SubcomposeLayout(modifier) { constraints ->
        val top = subcompose("header") {
            Box(Modifier.fillMaxWidth().drawBehind { if (shade > 0f && bar) drawRect(page, alpha = shade)
                else if (shade > 0f) drawRect(Brush.verticalGradient(0.72f to page, 1f to page.copy(alpha = 0f)), alpha = shade) }
                .windowInsetsPadding(WindowInsets.statusBars), contentAlignment = Alignment.TopStart) { header?.invoke() }
        }.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        val under = top.height.toDp()
        val pages = subcompose("page") {
            CompositionLocalProvider(LocalPageTop provides under, LocalBackdrop provides null) {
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
