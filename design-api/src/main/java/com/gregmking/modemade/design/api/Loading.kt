package com.gregmking.modemade.design.api

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** A wait shorter than this shows nothing at all, so a page that is nearly ready doesn't blink. */
const val LOADING_WAIT_MS = 300L
/** Once a wait is shown, it stays at least this long. */
const val LOADING_LEAST_MS = 500L

/** Whether the wait before showing anything is over already, so that one piece inside another doesn't wait again. */
private val LocalLoadingWaited = compositionLocalOf { false }

/**
 * A wait in words and the skin's own picture, as wide as it's given. Without [progress] there is no telling
 * how long; with it, the picture fills from 0 to 1. [title] says what is going on and [detail] how far it is:
 * a screen reader hears a new title, not every new detail. Nothing shows for the first moment unless [wait]
 * is off, but the space is taken from the start.
 */
@Composable
fun AppLoading(
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    progress: (() -> Float)? = null,
    scene: EmptyScene = EmptyScene.Library,
    wait: Boolean = true,
) {
    val waited = LocalLoadingWaited.current || !wait
    var shown by remember { mutableStateOf(waited) }
    if (!shown) LaunchedEffect(Unit) { delay(LOADING_WAIT_MS); shown = true }
    val alpha by animateFloatAsState(if (shown) 1f else 0f, Modemade.tokens.motion.fadeSpec, label = "loading")
    // It takes its space from the start, so nothing moves, but a screen reader shouldn't hear about it early either.
    Box(modifier.graphicsLayer { this.alpha = alpha }.then(if (shown) Modifier else Modifier.clearAndSetSemantics {}),
        contentAlignment = Alignment.Center) { Modemade.skin.Loading(title, Modifier, detail, progress, scene) }
}

/**
 * [AppLoading] in the middle of the page a person can see: below what covers its top and above what covers its
 * bottom. For a page with nothing else on it yet; in a list, use [AppLoading].
 */
@Composable
fun AppLoadingPage(
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    progress: (() -> Float)? = null,
    scene: EmptyScene = EmptyScene.Library,
    wait: Boolean = true,
    top: Dp = LocalPageTop.current,
    bottom: Dp = LocalDockPadding.current,
) = Box(modifier.fillMaxSize().padding(top = top, bottom = bottom),
    // How far something is is a picture in every skin.
    contentAlignment = if (progress == null && scene == EmptyScene.Library && Modemade.decisions.loadsAsRows) Alignment.TopCenter else Alignment.Center) {
    // Only very large text on a very short screen needs to scroll.
    Box(Modifier.verticalScroll(rememberScrollState())) { AppLoading(title, Modifier, detail, progress, scene, wait) }
}

/**
 * [content] once [value] is here and [loading] until then: nothing for a short wait, and never a blink for one
 * that is just longer. What was there from the start shows at once; anything later fades in.
 */
@Composable
fun <T : Any> AppLoadable(
    value: T?,
    modifier: Modifier = Modifier,
    loading: UiSlot,
    content: @Composable (T) -> Unit,
) {
    val stage = rememberLoadingStage(value != null)
    // The page that fades out still needs something to show.
    var last by remember { mutableStateOf(value) }
    if (value != null && last != value) last = value
    Crossfade(stage, modifier, Modemade.tokens.motion.fadeSpec, "loading") { now ->
        when (now) {
            LoadingStage.Quiet -> Box(Modifier.fillMaxSize())
            LoadingStage.Shown -> CompositionLocalProvider(LocalLoadingWaited provides true) { loading() }
            LoadingStage.Done -> (value ?: last)?.let { content(it) }
        }
    }
}

enum class LoadingStage { Quiet, Shown, Done }

/** Where a wait is: not worth mentioning yet, shown, or over. What is [ready] at first is over from the start, and a new wait only counts once it isn't short. */
@Composable
fun rememberLoadingStage(ready: Boolean): LoadingStage {
    val latest by rememberUpdatedState(ready)
    var stage by remember { mutableStateOf(if (ready) LoadingStage.Done else LoadingStage.Quiet) }
    LaunchedEffect(Unit) {
        while (true) {
            // What was there stays through a short wait too.
            snapshotFlow { latest }.first { !it }
            val quick = withTimeoutOrNull(LOADING_WAIT_MS) { snapshotFlow { latest }.first { it } } != null
            if (!quick) {
                stage = LoadingStage.Shown
                delay(LOADING_LEAST_MS)
                snapshotFlow { latest }.first { it }
            }
            stage = LoadingStage.Done
        }
    }
    // Without waiting for the effect: ready before anything was shown.
    return if (ready && stage == LoadingStage.Quiet) LoadingStage.Done else stage
}

/**
 * The small sign of something going on, in place of the icon of the row or button that started it. [progress]
 * fills it. Decorative next to words that say what is going on; alone it needs a [label].
 */
@Composable
fun AppBusyMark(
    modifier: Modifier = Modifier,
    label: String? = null,
    progress: (() -> Float)? = null,
    size: Dp = 24.dp,
    color: Color = Color.Unspecified,
) = Modemade.skin.BusyMark(modifier, label, progress, size, color)

/** How far something in a row is, such as a download, as wide as it's given. Without [progress] it only moves. */
@Composable
fun AppProgressLine(progress: (() -> Float)?, modifier: Modifier = Modifier) = Modemade.skin.ProgressLine(progress, modifier)
