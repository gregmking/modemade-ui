package com.gregmking.modemade.design.api

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** [Open] goes into something, [Close] comes back out, [Sideways] is another tab. */
enum class PageMove { Open, Close, Sideways }

internal fun defaultPageTransform(): ContentTransform = fadeIn() togetherWith fadeOut()

/**
 * An app's pages, moved the skin's way. [content] draws the page it is given, not the app's
 * current one: the page being left is still on screen while the next arrives.
 *
 * With a page to go [back] to, the back gesture shows it under the finger, and [onBack] runs once
 * the gesture is let go.
 */
@OptIn(ExperimentalTransitionApi::class)
@Composable
fun <T : Any> AppPages(
    page: T,
    move: (from: T, to: T) -> PageMove,
    modifier: Modifier = Modifier,
    direction: (from: T, to: T) -> Int = { _, _ -> 1 },
    back: T? = null,
    onBack: () -> Unit = {},
    content: @Composable (T) -> Unit,
) {
    val skin = Modemade.skin
    val state = remember { SeekableTransitionState(page) }
    val transition = rememberTransition(state, label = "pages")
    val scope = rememberCoroutineScope()
    val latestBack by rememberUpdatedState(back)
    val latestOnBack by rememberUpdatedState(onBack)
    LaunchedEffect(page) { if (state.currentState != page || state.targetState != page) state.animateTo(page) }
    PredictiveBackHandler(enabled = back != null) { events ->
        try {
            events.collect { event -> latestBack?.let { state.seekTo(event.progress.coerceIn(0f, 1f), it) } }
            latestOnBack()
        } catch (e: CancellationException) {
            scope.launch { state.animateTo(state.currentState) }
            throw e
        }
    }
    transition.AnimatedContent(
        modifier = modifier,
        transitionSpec = {
            skin.pageTransform(move(initialState, targetState), direction(initialState, targetState))
        },
        contentKey = { it },
    ) { shown -> content(shown) }
}
