package com.gregmking.modemade.design.material

import androidx.compose.foundation.layout.size
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.gregmking.modemade.design.api.LocalDockPadding
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.NavigationLayout
import com.gregmking.modemade.design.api.StripCover
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.rememberWavePhase

/** Pages run to every edge; the mini player floats over them and the tabs close the bottom. The tabs fold away on a page that has none. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialEdgeScaffold(destinations: List<NavDestination>, selectedIndex: Int, onNavigate: (Int) -> Unit, modifier: Modifier,
    navigationLayout: NavigationLayout, accessory: UiSlot?, content: UiSlot) {
    val colors = Modemade.tokens.colors
    BoxWithConstraints(modifier.fillMaxSize().background(colors.page)) {
        val rail = destinations.isNotEmpty() && roomForRail(navigationLayout, maxWidth)
        val bottom = destinations.isNotEmpty() && !rail
        // The tabs being folded away stay drawn until they're gone.
        var last by remember { mutableStateOf(destinations) }
        if (destinations.isNotEmpty()) last = destinations
        var dock by remember { mutableIntStateOf(0) }
        CompositionLocalProvider(LocalContentColor provides colors.onPage) {
            Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
                if (rail) MaterialRail(destinations, selectedIndex, onNavigate)
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    CompositionLocalProvider(LocalDockPadding provides with(LocalDensity.current) { dock.toDp() }, content = content)
                }
            }
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { dock = it.height }) {
                Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) { accessory?.invoke() }
                AnimatedVisibility(bottom, enter = expandVertically(MaterialMotion.surface(), Alignment.Top), exit = shrinkVertically(MaterialMotion.surface(), Alignment.Top)) {
                    MaterialTabs(last, selectedIndex, onNavigate)
                }
                if (!bottom) Box(Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
internal fun roomForRail(layout: NavigationLayout, width: Dp): Boolean = when (layout) {
    NavigationLayout.Auto -> width >= 600.dp &&
        currentWindowAdaptiveInfoV2().windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
    NavigationLayout.Bottom -> false
    NavigationLayout.Rail -> true
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialTabs(destinations: List<NavDestination>, selectedIndex: Int, onNavigate: (Int) -> Unit) = ShortNavigationBar {
    destinations.forEachIndexed { index, destination ->
        val selected = index == selectedIndex
        ShortNavigationBarItem(
            selected = selected, onClick = { onNavigate(index) },
            icon = if (selected) destination.selectedIcon ?: destination.icon else destination.icon,
            label = { Text(destination.label, maxLines = 2) },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialRail(destinations: List<NavDestination>, selectedIndex: Int, onNavigate: (Int) -> Unit) = WideNavigationRail(
    colors = WideNavigationRailDefaults.colors(containerColor = Modemade.tokens.colors.page), arrangement = Arrangement.Center,
) {
    destinations.forEachIndexed { index, destination ->
        val selected = index == selectedIndex
        WideNavigationRailItem(
            selected = selected, onClick = { onNavigate(index) },
            icon = if (selected) destination.selectedIcon ?: destination.icon else destination.icon,
            label = { Text(destination.label, maxLines = 2) },
            railExpanded = false,
        )
    }
}

/** What was played lately: the newest cover is wide and named, the next ones narrow as they reach the edge. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialCoverStrip(covers: List<StripCover>, modifier: Modifier) {
    val state = rememberCarouselState { covers.size }
    HorizontalMultiBrowseCarousel(state, preferredItemWidth = 212.dp, modifier = modifier.fillMaxWidth().height(172.dp), itemSpacing = 8.dp,
        minSmallItemWidth = 48.dp, maxSmallItemWidth = 56.dp, contentPadding = PaddingValues(horizontal = 16.dp)) { index ->
        val cover = covers.getOrNull(index) ?: return@HorizontalMultiBrowseCarousel
        val info = carouselItemDrawInfo
        val label = listOfNotNull(cover.title, cover.detail).joinToString()
        Box(Modifier.fillMaxSize().maskClip(RoundedCornerShape(28.dp)).clickable(role = Role.Button, onClick = cover.onClick).semantics { contentDescription = label }) {
            cover.artwork()
            // The name leaves before its cover is too narrow for it.
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().graphicsLayer {
                alpha = if (info.maxSize > info.minSize) (1f - (info.maxSize - info.size) / (info.maxSize - info.minSize) * 4f).coerceIn(0f, 1f) else 1f
                translationX = info.maskRect.left
            }.background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB8180B06)))).padding(start = 16.dp, end = 16.dp, top = 40.dp, bottom = 14.dp)) {
                Text(cover.title, color = Color.White, style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                cover.detail?.let { Text(it, color = Color.White, style = MaterialTheme.typography.bodyMedium, maxLines = 1) }
            }
        }
    }
}

/** One turn of the wave: this is the one playing. It travels with the sound and lies flat when paused. */
@Composable
fun MaterialWaveMark(playing: Boolean, modifier: Modifier = Modifier, color: Color = LocalContentColor.current) {
    val phase = rememberWavePhase(playing)
    val amplitude = animateFloatAsState(if (playing) 1f else 0f, MaterialMotion.color(), label = "mark-wave")
    val path = remember { Path() }
    Canvas(modifier.size(24.dp, 20.dp)) {
        val thick = 4.dp.toPx()
        drawWave(path, thick / 2, size.width - thick / 2, size.height / 2, color, thick, ShortWaveLength.toPx(), phase.floatValue, amplitude.value * WaveHeight.toPx())
    }
}
