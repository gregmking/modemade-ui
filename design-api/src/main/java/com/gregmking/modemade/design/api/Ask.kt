package com.gregmking.modemade.design.api

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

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

    /** Whoever stops talking goes on by typing. */
    internal var wantsKeyboard = false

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

/** Something that goes along with a question. Without a [preview] a skin draws a page. [remove] is there until it is sent. */
data class AskAttachment(val label: String, val preview: ImageBitmap? = null, val remove: LabeledAction? = null)

/** One thing that can be added to a question. */
data class AskAddition(val label: String, val symbol: UiSymbol, val onClick: () -> Unit)

/** What can be added to a question, behind one button that says [label]. */
data class AskAdding(val label: String, val items: List<AskAddition>)

/**
 * A question that is spoken instead of typed. The caller writes the words into the state's field as they come. [title]
 * says that it listens, and [hint] what to do before there are any. [level] is how loud it is, 0 to 1, and is read while
 * drawing. [stop] is for going on by typing. It [isOn] once the microphone hears, and [isEnding] when it was sent and
 * the last words are still on their way.
 */
data class AskListening(
    val title: String, val hint: String, val stop: LabeledAction, val level: () -> Float,
    val isOn: Boolean = true, val isEnding: Boolean = false,
)

/** An answer that is being read aloud, in place of the field for the next question. */
data class AskReading(val title: String, val stop: LabeledAction, val level: () -> Float)

/** What an overlay shows and does, for its skin. */
class AskParts internal constructor(
    internal val state: AppAskState,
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
    val attachments: List<AskAttachment>,
    val offer: AskAddition?,
    val adding: AskAdding?,
    val menu: AskMenuState,
    val talk: LabeledAction?,
    val listening: AskListening?,
    val reading: AskReading?,
) {
    /** The field takes a question now. */
    val isAsking get() = sheet == null
}

/** The menu of what can be added. A skin has a button that opens it, marked with [askMenuAnchor], and draws it in [AskMenu]. */
@Stable
class AskMenuState internal constructor() {
    var isOpen by mutableStateOf(false)
        internal set
    internal var anchor by mutableStateOf(Offset.Zero)
    fun open() { isOpen = true }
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
 * What someone wants to go along with a question is in [attachments], and [adding] is how to add more. An [offer] is
 * one thing to add without that menu, for what is at hand just now. With [talk] the
 * field has a microphone. While [listening], what is said takes the place of the field and its keyboard, and [onSend]
 * can be called before the last words are in. While [reading], the field for the next question makes way for a bar that
 * stops it.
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
    attachments: List<AskAttachment> = emptyList(),
    offer: AskAddition? = null,
    adding: AskAdding? = null,
    talk: LabeledAction? = null,
    listening: AskListening? = null,
    reading: AskReading? = null,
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
        // Now someone can start.
        LaunchedEffect(listening?.isOn == true) { if (listening?.isOn == true) haptic(UiHaptic.Listen) }
        LaunchedEffect(alert) { if (alert != null) haptic(UiHaptic.Problem) }
        val pull = rememberPullAway({ haptic(UiHaptic.Threshold) }) {
            state.close()
            awaitCancellation()
        }
        BackHandler(state.isOpen) { onBack?.invoke() ?: state.close() }
        val menu = remember { AskMenuState() }
        LaunchedEffect(adding == null, listening == null) { if (adding == null || listening != null) menu.isOpen = false }
        BackHandler(menu.isOpen) { menu.isOpen = false }
        Modemade.skin.AskOverlay(state, remember(words, onSend, onStop, onSettings, onNew, onBack, alert, scroll, settled, pull, sheet, attachments, offer, adding, talk, listening, reading) {
            AskParts(
                state, words, {
                    if (state.isOpen && onStop == null && listening?.isEnding != true && state.field.text.isNotBlank()) {
                        haptic(UiHaptic.Send)
                        // The answer needs the room the keyboard takes.
                        focus.clearFocus()
                        onSend()
                    }
                }, onStop, onSettings, onNew, onBack,
                // A question half written is easily lost to a stray tap.
                onOutside = { if (sheet != null || state.field.text.isBlank() && attachments.isEmpty()) state.close() },
                alert, scroll, settled, pull, sheet, attachments, offer,
                adding?.copy(items = adding.items.map { item -> item.copy(onClick = { menu.isOpen = false; item.onClick() }) }), menu,
                talk?.copy(onClick = { focus.clearFocus(); talk.onClick() }),
                listening?.copy(stop = listening.stop.copy(onClick = {
                    haptic(UiHaptic.Press)
                    state.wantsKeyboard = true
                    listening.stop.onClick()
                })),
                reading,
            )
        }, modifier)
    }
}

/** What was asked, at the top of its answer, with what went along. */
@Composable
fun AppQuestion(text: String, modifier: Modifier = Modifier, attachments: List<AskAttachment> = emptyList()) = Modemade.skin.Question(text, attachments, modifier)

/** A wait for an answer that has nothing to show yet, in the skin's picture. A screen reader hears [title], not each new [detail]. */
@Composable
fun AppSearching(title: String, detail: String?, modifier: Modifier = Modifier) = Modemade.skin.Searching(title, detail, modifier)

/** More being looked up, below an answer that can be read meanwhile. [found] says how much there is so far, for a skin that doesn't show the bare [count]. */
@Composable
fun AppWorking(title: String, detail: String?, found: String, count: Int, modifier: Modifier = Modifier) = Modemade.skin.Working(title, detail, found, count, modifier)

/** For a skin: touches between a surface's parts aren't taps on what is behind it. It says nothing to a screen reader. */
fun Modifier.holdsTouches(): Modifier = pointerInput(Unit) { detectTapGestures { } }

/** For a skin: the button that opens the menu. */
fun Modifier.askMenuAnchor(menu: AskMenuState): Modifier = onGloballyPositioned { menu.anchor = it.positionInRoot() }

/**
 * For a skin: over everything else in the overlay, what can be added, just above the button for it. It is no window of
 * its own, which would take the keyboard away.
 */
@Composable
fun AskMenu(parts: AskParts, card: @Composable (AskAdding) -> Unit) {
    val adding = parts.adding
    val menu = parts.menu
    if (adding == null || !menu.isOpen) return
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        Box(Modifier.matchParentSize().clickable(remember { MutableInteractionSource() }, null, role = Role.Button) { menu.isOpen = false }
            .semantics { contentDescription = parts.words.close })
        Box(Modifier.semantics { paneTitle = adding.label }.layout { child, constraints ->
            val placed = child.measure(constraints.copy(minWidth = 0, minHeight = 0))
            layout(constraints.maxWidth, constraints.maxHeight) {
                val at = menu.anchor - origin
                placed.place(at.x.roundToInt().coerceIn(0, (constraints.maxWidth - placed.width).coerceAtLeast(0)), (at.y.roundToInt() - placed.height - 4.dp.roundToPx()).coerceAtLeast(0))
            }
        }) { card(adding) }
    }
}

/** For a skin: the field a question is typed in. It takes the focus and brings up the keyboard each time the overlay starts to ask, and after someone stops talking. */
@Composable
fun Modifier.askFocus(parts: AskParts): Modifier {
    val requester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val window = LocalWindowInfo.current
    LaunchedEffect(parts.isAsking) {
        val isWanted = parts.state.wantsKeyboard
        parts.state.wantsKeyboard = false
        if (!parts.isAsking && !isWanted) return@LaunchedEffect
        // A window that is still opening gets no keyboard.
        snapshotFlow { window.isWindowFocused }.first { it }
        requester.requestFocus()
        keyboard?.show()
    }
    return focusRequester(requester)
}
