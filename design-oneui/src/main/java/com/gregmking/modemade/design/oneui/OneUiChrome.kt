package com.gregmking.modemade.design.oneui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.util.lerp
import com.gregmking.modemade.design.api.*

/** What the top of a page says about the app it is in: its name, and the tabs across it where they belong there. */
internal class OneUiTop(val title: String, val tabs: UiSlot?, val collapsed: Boolean, val headers: MutableIntState? = null)
internal val LocalOneUiTop = compositionLocalOf<OneUiTop?> { null }

/** The tabs and the signs at the top while the page moves behind them. */
@Composable
internal fun Modifier.oneUiGlass(shape: Shape): Modifier {
    val c = Modemade.tokens.colors
    return backdropGlass(shape, page = c.page, tint = c.surface.copy(alpha = 0.84f), solid = c.surface, edge = c.onSurface.copy(alpha = 0.08f))
}

/** Which tabs are scrolled away from their top, as far as the finger says. Only a page with the tabs on it counts, and not one opened from it. */
private class ScrolledTabs(private val collapseAt: Float) : NestedScrollConnection {
    private val moved = HashMap<Int, Float>()
    private val scrolled = mutableStateSetOf<Int>()
    var tab = 0
    /** How many headers with tabs are on screen. */
    val headers = mutableIntStateOf(0)

    fun isScrolled(tab: Int) = tab in scrolled
    fun toTop(tab: Int) { moved[tab] = 0f; scrolled -= tab }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (headers.intValue == 0) return Offset.Zero
        if (available.y > 0f) { toTop(tab); return Offset.Zero }
        val at = ((moved[tab] ?: 0f) + consumed.y).coerceAtMost(0f)
        moved[tab] = at
        if (at <= -collapseAt) scrolled += tab else if (at > -1f) scrolled -= tab
        return Offset.Zero
    }
}

@Composable
internal fun OneUiScaffold(title: String, destinations: List<NavDestination>, selectedIndex: Int, onNavigate: (Int) -> Unit, modifier: Modifier,
    navigationLayout: NavigationLayout, actions: UiSlot?, accessory: UiSlot?, showHeader: Boolean, header: UiSlot?, contentBehindDock: Boolean,
    edgeToEdge: Boolean, content: UiSlot) {
    val c = Modemade.tokens.colors
    val bars = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    BoxWithConstraints(modifier.fillMaxSize().background(c.page).windowInsetsPadding(if (edgeToEdge) bars.only(WindowInsetsSides.Horizontal) else bars)) {
        val rail = destinations.isNotEmpty() && (navigationLayout == NavigationLayout.Rail || navigationLayout == NavigationLayout.Auto && maxWidth >= 600.dp)
        val collapseAt = with(LocalDensity.current) { 8.dp.toPx() }
        val scrolled = remember(collapseAt) { ScrolledTabs(collapseAt) }
        scrolled.tab = selectedIndex
        val latestNavigate by rememberUpdatedState(onNavigate)
        // Tapping the tab you are on goes to its top, which no finger reports.
        val navigate = { i: Int -> if (i == selectedIndex) scrolled.toTop(i); latestNavigate(i) }
        val tabs: UiSlot? = if (destinations.isEmpty() || rail) null else ({ OneUiTabs(destinations, selectedIndex, navigate) })
        Column(Modifier.fillMaxSize()) {
            if (!edgeToEdge) CompositionLocalProvider(LocalOneUiTop provides OneUiTop(title, null, false)) {
                if (showHeader && header != null) Box(Modifier.fillMaxWidth()) { header() }
                else if (showHeader) OneUiTitleRow(title, Modifier, actions)
                // The page draws them itself where it runs under the status bar.
                tabs?.let { Box(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) { it() } }
            }
            val under = contentBehindDock || edgeToEdge
            val frosted = rememberFrosted()
            val layer = rememberGraphicsLayer()
            val backdrop = remember(layer) { Backdrop(layer) }.takeIf { edgeToEdge && frosted }
            var dockHeight by remember { mutableIntStateOf(0) }
            val dockPadding = if (under) with(LocalDensity.current) { dockHeight.toDp() } else 0.dp
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Row(Modifier.fillMaxSize()) {
                    if (rail) OneUiRail(destinations, selectedIndex, navigate)
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        Box(Modifier.fillMaxSize().nestedScroll(scrolled)) { CompositionLocalProvider(
                            LocalDockPadding provides dockPadding,
                            LocalOneUiTop provides if (edgeToEdge) OneUiTop(title, tabs, tabs != null && scrolled.isScrolled(selectedIndex), scrolled.headers) else null,
                            LocalBackdrop provides backdrop, content = content,
                        ) }
                        if (under) Dock(Modifier.align(Alignment.BottomCenter).onSizeChanged { dockHeight = it.height }
                            .then(if (edgeToEdge) Modifier.navigationBarsPadding() else Modifier), c.page) { accessory?.invoke() }
                    }
                }
            }
            if (!under) Dock(Modifier.align(Alignment.CenterHorizontally), null) { accessory?.invoke() }
        }
    }
}

/** What floats at the bottom, over a page that fades out under it. Its margin goes when there is nothing. */
@Composable
private fun Dock(modifier: Modifier, fade: Color?, content: UiSlot) {
    var filled by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxWidth().drawBehind {
        if (fade != null && filled > 0) drawRect(Brush.verticalGradient(0f to fade.copy(alpha = 0f), 0.62f to fade))
    }.then(modifier), Alignment.Center) {
        Column(Modifier.layout { measurable, constraints ->
            val side = 14.dp.roundToPx()
            val pieces = measurable.measure(constraints.offset(horizontal = -2 * side))
            filled = pieces.height
            if (pieces.height == 0) layout(constraints.minWidth, 0) {}
            else layout(constraints.constrainWidth(pieces.width + 2 * side), pieces.height + 20.dp.roundToPx()) { pieces.place(side, 8.dp.roundToPx()) }
        }.widthIn(max = 540.dp).fillMaxWidth(), Arrangement.spacedBy(10.dp)) { content() }
    }
}

/** The app's name, and what there is to do beside it. */
@Composable
internal fun OneUiTitleRow(title: String, modifier: Modifier, actions: UiSlot?) =
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 24.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        OneUiText(title, Modifier.weight(1f).semantics { heading() }, TextRole.Display, maxLines = 2)
        actions?.invoke()
    }

/** Words in a row, the one you are on in a capsule. They move aside where they don't all fit. */
@Composable
private fun OneUiTabs(destinations: List<NavDestination>, selectedIndex: Int, onNavigate: (Int) -> Unit) {
    val c = Modemade.tokens.colors
    val haptic = rememberUiHaptics()
    val scroll = rememberScrollState()
    var from by remember { mutableIntStateOf(0) }
    var to by remember { mutableIntStateOf(0) }
    // The one you are on stays in sight, also when there is less room for them.
    LaunchedEffect(selectedIndex, scroll.viewportSize, from, to) {
        if (from < scroll.value) scroll.scrollTo(from)
        else if (to > scroll.value + scroll.viewportSize) scroll.scrollTo(to - scroll.viewportSize)
    }
    Row(Modifier.horizontalScroll(scroll).selectableGroup(), Arrangement.spacedBy(2.dp)) {
        destinations.forEachIndexed { i, destination ->
            val selected = i == selectedIndex
            val source = remember { MutableInteractionSource() }
            val focused by source.collectIsFocusedAsState()
            val pressed by source.collectIsPressedAsState()
            Box((if (selected) Modifier.onPlaced { from = it.positionInParent().x.toInt(); to = from + it.size.width } else Modifier)
                .heightIn(min = 48.dp).padding(vertical = 3.dp).clip(CircleShape).background(if (selected) c.selected else Color.Transparent)
                .then(if (focused) Modifier.border(2.dp, c.onPage, CircleShape) else Modifier)
                .then(if (pressed) Modifier.background(c.onPage.copy(alpha = 0.1f)) else Modifier)
                .selectable(selected, source, null, role = Role.Tab) { if (!selected) haptic(UiHaptic.Select); onNavigate(i) }
                .heightIn(min = 42.dp).padding(horizontal = 15.dp, vertical = 8.dp), Alignment.Center) {
                AppStyledText(destination.label, Modemade.tokens.typography.label.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                    color = if (selected) c.onSelected else c.secondaryText, maxLines = 1)
            }
        }
    }
}

/** Where there is room beside the page. */
@Composable
private fun OneUiRail(destinations: List<NavDestination>, selectedIndex: Int, onNavigate: (Int) -> Unit) {
    val c = Modemade.tokens.colors
    val haptic = rememberUiHaptics()
    Column(Modifier.width(104.dp).fillMaxHeight().windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical)).verticalScroll(rememberScrollState())
        .padding(horizontal = 10.dp, vertical = 16.dp).selectableGroup(), Arrangement.spacedBy(6.dp)) {
        destinations.forEachIndexed { i, destination ->
            val selected = i == selectedIndex
            val shape = RoundedCornerShape(22.dp)
            val source = remember { MutableInteractionSource() }
            val focused by source.collectIsFocusedAsState()
            val pressed by source.collectIsPressedAsState()
            val ink = if (selected) c.onSelected else c.secondaryText
            Column(Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(shape).background(if (selected) c.selected else Color.Transparent)
                .then(if (focused) Modifier.border(2.dp, c.onPage, shape) else Modifier)
                .then(if (pressed) Modifier.background(c.onPage.copy(alpha = 0.1f)) else Modifier)
                .selectable(selected, source, null, role = Role.Tab) { if (!selected) haptic(UiHaptic.Select); onNavigate(i) }
                .padding(horizontal = 4.dp, vertical = 8.dp), Arrangement.spacedBy(4.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
                CompositionLocalProvider(LocalOneUiInk provides ink, LocalOneUiFill provides if (selected) c.selected else c.page) {
                    Box(Modifier.size(24.dp), Alignment.Center) { (if (selected) destination.selectedIcon ?: destination.icon else destination.icon)() }
                }
                AppStyledText(destination.label, Modemade.tokens.typography.caption.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                    color = ink, maxLines = 1, align = TextAlign.Center)
            }
        }
    }
}

/**
 * The top of a page with tabs: the app's name with search beside it, and the tabs below. Once the page has moved the
 * name goes, and the tabs glide up into its place, where both they and the signs float in capsules.
 */
@Composable
internal fun OneUiSearchField(state: AppSearchState, hint: String, modifier: Modifier, actions: UiSlot?) {
    val top = LocalOneUiTop.current
    val tabs = top?.tabs
    val headers = top?.headers
    if (tabs != null && headers != null) DisposableEffect(headers) {
        headers.intValue++
        onDispose { headers.intValue-- }
    }
    val away by animateFloatAsState(if (top?.collapsed == true) 1f else 0f, eased(), label = "top")
    Layout({
        OneUiText(top?.title.orEmpty(), Modifier.graphicsLayer { alpha = 1 - away }.semantics { heading() }, TextRole.Display, maxLines = 1)
        Floating({ away }) {
            OneUiIconButton(UiSymbol.Search, hint, state::open, Modifier, true, null, Modifier)
            actions?.invoke()
        }
        if (tabs != null) Floating({ away }) { tabs() }
    }, modifier.fillMaxWidth()) { parts, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val edge = 12.dp.roundToPx()
        val inset = 24.dp.roundToPx()
        val gap = 8.dp.roundToPx()
        val signs = parts[1].measure(loose.offset(-2 * edge))
        val name = parts[0].measure(loose.copy(maxWidth = (constraints.maxWidth - inset - gap - signs.width - edge).coerceAtLeast(0)))
        val beside = (constraints.maxWidth - 2 * edge - gap - signs.width).coerceAtLeast(0)
        val words = parts.getOrNull(2)?.measure(loose.copy(maxWidth = lerp(constraints.maxWidth - 2 * edge, beside, away)))
        val first = maxOf(56.dp.roundToPx(), name.height, signs.height)
        layout(constraints.maxWidth, lerp(first + if (words == null) 0 else words.height + gap, first, away)) {
            name.placeRelative(inset, (first - name.height) / 2)
            signs.placeRelative(constraints.maxWidth - edge - signs.width, (first - signs.height) / 2)
            words?.placeRelative(edge, lerp(first, (first - words.height) / 2, away))
        }
    }
}

/** Plain at first, and in a capsule of glass as far as [amount]. */
@Composable
private fun Floating(amount: () -> Float, content: UiSlot) = Box {
    Box(Modifier.matchParentSize().graphicsLayer { alpha = amount() }.oneUiGlass(CircleShape))
    Row(Modifier.clip(CircleShape)) { content() }
}

/** A solid capsule floating over a page that has no picture of itself to blur. A tap between two of its buttons stays in it. */
@Composable
internal fun Modifier.oneUiFloating(shape: Shape): Modifier {
    val c = Modemade.tokens.colors
    return shadow(8.dp, shape, ambientColor = Color(0x59141428), spotColor = Color(0x59141428)).clip(shape).background(c.surface).border(1.dp, c.onSurface.copy(alpha = 0.06f), shape).holdsTouches()
}
