package com.gregmking.modemade.design.api

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

/** Null outside a window host. Use the pane width for choosing navigation chrome. */
val LocalPaneWidth = staticCompositionLocalOf<Dp?> { null }

/** Install once at the edge-to-edge window root, before applying system bar insets. */
@Composable
fun FoldAwareWindow(content: UiSlot) {
    val activity = LocalActivity.current
    val fold = if (activity == null) null else {
        val info by remember(activity) {
            WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity)
        }.collectAsState(initial = null)
        info?.displayFeatures?.filterIsInstance<FoldingFeature>()?.firstOrNull { it.isSeparating }
            ?.bounds?.let { IntRect(it.left, it.top, it.right, it.bottom) }
    }
    PaneWindow(fold, content)
}

/** Window-relative pixels. A zero-width crease can still separate two physical panels. */
@Composable
fun PaneWindow(fold: IntRect?, content: UiSlot) {
    val background = Modemade.tokens.colors.page
    BoxWithConstraints(Modifier.fillMaxSize().background(background).layout { measurable, constraints ->
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        val pane = usablePane(w, h, fold)
        val child = measurable.measure(Constraints.fixed(pane.width, pane.height))
        layout(w, h) { child.place(pane.left, pane.top) }
    }) {
        CompositionLocalProvider(LocalPaneWidth provides maxWidth, content = content)
    }
}

internal fun usablePane(w: Int, h: Int, fold: IntRect?): IntRect {
    val full = IntRect(0, 0, w, h)
    if (fold == null) return full
    // Ignore stale coordinates during rotation. Prefer the larger side, left/top on ties.
    return when {
        fold.top == 0 && fold.bottom == h && fold.left > 0 && fold.right < w ->
            if (fold.left >= w - fold.right) full.copy(right = fold.left) else full.copy(left = fold.right)
        fold.left == 0 && fold.right == w && fold.top > 0 && fold.bottom < h ->
            if (fold.top >= h - fold.bottom) full.copy(bottom = fold.top) else full.copy(top = fold.bottom)
        else -> full
    }
}

/** Dimensions exclude navigation and surrounding chrome. Reserve extra room for scaled type. */
fun libraryPaneWidth(width: Dp, height: Dp, fontScale: Float): Dp? {
    val extra = (fontScale - 1f).coerceIn(0f, 1f)
    if (width < 736.dp + 160.dp * extra || height < 480.dp + 80.dp * extra) return null
    return (width * .44f).coerceIn(320.dp, 420.dp)
}
