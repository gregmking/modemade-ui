package com.gregmking.modemade.design.api

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first

/**
 * An [AppAskOverlay] that is there, or on its way out. What is typed is in [field] and nowhere else: neither this nor
 * the overlay writes it to saved state.
 */
@Stable
class AppAskState(val field: TextFieldState = TextFieldState()) {
    var isOpen by mutableStateOf(true)
        private set

    internal val arrival = Animatable(0f)

    /** From 0, not there, to 1, in its place. A skin with springs may see it pass 1. Read it while drawing. */
    val entrance: Float get() = arrival.value

    /** Starts the way out. The overlay calls its onClosed at the end. */
    fun close() { isOpen = false }
}

/** What an overlay says, or a screen reader says for it. A skin shows the ones it has a place for. */
data class AskWords(
    val title: String, val note: String, val hint: String, val followUpHint: String,
    val send: String, val stop: String, val settings: String, val close: String, val new: String, val back: String,
)

/** Something that kept a question from being sent. */
data class AskAlert(val title: String, val detail: String, val action: LabeledAction)

/** What an overlay shows and does, for its skin. */
class AskParts internal constructor(
    val words: AskWords,
    val onSend: () -> Unit,
    val onStop: (() -> Unit)?,
    val onSettings: () -> Unit,
    val onNew: () -> Unit,
    val onBack: (() -> Unit)?,
    val onOutside: () -> Unit,
    val alert: AskAlert?,
    val scroll: ScrollState,
    val settled: Boolean,
    val pull: PullAway,
    val sheet: (@Composable ColumnScope.() -> Unit)?,
) {
    /** The field takes a question now. */
    val isAsking get() = sheet == null
}

/**
 * A place to ask over whatever is on screen, as the whole content of a window that lets the app behind it show. It dims
 * that app and starts as a field with the keyboard up. With a [sheet] it becomes a panel of what was found, and the
 * field takes the next question.
 *
 * [onSend] is only called with something typed; the caller takes it from the state's field and empties that. While
 * [onStop] is set, the field's button stops the work instead. [onBack] is for a page behind the first one in the sheet,
 * which then has no field, and gets a [scroll] of its own. The panel keeps one height once it is [settled], so that
 * arriving text doesn't move what is being read.
 *
 * An [alert] stands over the field, also when there is an answer. [onNew] is only for a skin with a button for it: in
 * another, closing is the way to start over.
 *
 * Back, a tap outside an empty field, a pull on the sheet and the close button all lead to [AppAskState.close], and
 * once it is off the screen to [onClosed].
 */
@Composable
fun AppAskOverlay(
    state: AppAskState,
    words: AskWords,
    onSend: () -> Unit,
    onSettings: () -> Unit,
    onNew: () -> Unit,
    onClosed: () -> Unit,
    modifier: Modifier = Modifier,
    onStop: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    alert: AskAlert? = null,
    settled: Boolean = true,
    scroll: ScrollState = rememberScrollState(),
    sheet: (@Composable ColumnScope.() -> Unit)? = null,
) {
    // Nothing of an overlay that was closed may live on in the next.
    key(state) {
        val haptic = rememberUiHaptics()
        val focus = LocalFocusManager.current
        val closed by rememberUpdatedState(onClosed)
        val motion = Modemade.tokens.motion
        LaunchedEffect(state, state.isOpen) {
            if (state.isOpen) {
                haptic(UiHaptic.Open)
                state.arrival.animateTo(1f, motion.surfaceSpec)
            } else {
                // It has nowhere to spring back from.
                state.arrival.animateTo(0f, motion.leaveSpec)
                closed()
            }
        }
        LaunchedEffect(alert) { if (alert != null) haptic(UiHaptic.Problem) }
        val pull = rememberPullAway({ haptic(UiHaptic.Threshold) }) {
            state.close()
            awaitCancellation()
        }
        BackHandler(state.isOpen) { onBack?.invoke() ?: state.close() }
        Modemade.skin.AskOverlay(state, remember(words, onSend, onStop, onSettings, onNew, onBack, alert, scroll, settled, pull, sheet) {
            AskParts(
                words, {
                    if (state.isOpen && onStop == null && state.field.text.isNotBlank()) {
                        haptic(UiHaptic.Send)
                        // The answer needs the room the keyboard takes.
                        focus.clearFocus()
                        onSend()
                    }
                }, onStop, onSettings, onNew, onBack,
                // A question half written is easily lost to a stray tap.
                onOutside = { if (sheet != null || state.field.text.isBlank()) state.close() },
                alert, scroll, settled, pull, sheet,
            )
        }, modifier)
    }
}

/** What was asked, at the top of its answer. */
@Composable
fun AppQuestion(text: String, modifier: Modifier = Modifier) = Modemade.skin.Question(text, modifier)

/** A wait for an answer that has nothing to show yet, in the skin's picture. A screen reader hears [title], not each new [detail]. */
@Composable
fun AppSearching(title: String, detail: String?, modifier: Modifier = Modifier) = Modemade.skin.Searching(title, detail, modifier)

/** More being looked up, below an answer that can be read meanwhile. [found] says how much there is so far, for a skin that doesn't show the bare [count]. */
@Composable
fun AppWorking(title: String, detail: String?, found: String, count: Int, modifier: Modifier = Modifier) = Modemade.skin.Working(title, detail, found, count, modifier)

/** For a skin: touches between a surface's parts aren't taps on what is behind it. It says nothing to a screen reader. */
fun Modifier.holdsTouches(): Modifier = pointerInput(Unit) { detectTapGestures { } }

/** For a skin: the field a question is typed in. It takes the focus and brings up the keyboard each time the overlay starts to ask. */
@Composable
fun Modifier.askFocus(parts: AskParts): Modifier {
    val requester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val window = LocalWindowInfo.current
    LaunchedEffect(parts.isAsking) {
        if (!parts.isAsking) return@LaunchedEffect
        // A window that is still opening gets no keyboard.
        snapshotFlow { window.isWindowFocused }.first { it }
        requester.requestFocus()
        keyboard?.show()
    }
    return focusRequester(requester)
}
