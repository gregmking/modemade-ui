package com.gregmking.modemade.design.api

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * Where a search is: closed, on its landing page, or at what is typed. The [AppSearchField] over a page and the
 * [AppSearchPage] share one, and anything else may open or close the search with it.
 *
 * A search [hasLanding] when there is something to look at before typing. It then opens there without the keyboard,
 * and leaving it starts the next one afresh. One without opens straight into typing and keeps what was typed.
 */
@Stable
class AppSearchState internal constructor(val field: TextFieldState, val hasLanding: Boolean, open: Boolean, typing: Boolean, aside: Boolean, editing: Boolean) {
    var isOpen by mutableStateOf(open)
        private set

    /** The field is in use: recent searches or results are on the page, not what it lands on. */
    var isTyping by mutableStateOf(typing)
        private set

    /** Closed to look at a page opened from it, which [resume] comes back from. */
    var isAside by mutableStateOf(aside)
        private set

    /** Whether the field should take the keyboard when it next appears. For the skin. */
    var wantsKeyboard by mutableStateOf(open && editing)
        private set

    /** The field has the keyboard, as far as anyone said, so it gets it again when the screen is made again. */
    private var editing = editing

    /** What the skin keeps to move the field into the page. */
    var skinState: Any? = null

    fun open() { if (hasLanding) { startAfresh(); isAside = false; isOpen = true } else type() }

    /** Opens the search, if it isn't, with the keyboard up. */
    fun type() { startAfresh(); isAside = false; wantsKeyboard = true; isTyping = true; isOpen = true }

    /** Shows what was found for text put in the field by something other than typing, such as a recent search. The keyboard stays as it is. */
    fun show() { isAside = false; isTyping = true; isOpen = true }

    /** One step back: from typing to the landing page, and from there out. */
    fun back() { if (isTyping && hasLanding) { field.clearText(); land() } else close() }

    /** Back to the landing page, whatever was typed. */
    fun land() { field.clearText(); wantsKeyboard = false; editing = false; isTyping = !hasLanding }

    fun close() {
        // Aside there is no page for the skin to see off.
        val unseen = isAside
        isAside = false; wantsKeyboard = false; editing = false; isOpen = false
        if (unseen) closed()
    }

    /** A search that isn't on screen may still hold what was left there. */
    private fun startAfresh() { if (!isOpen && hasLanding) land() }

    /** Makes way for a page opened from the search. */
    fun stepAside() { if (isOpen) { isAside = true; wantsKeyboard = false; editing = false; isOpen = false } }

    /** Comes back from such a page to what was there, without the keyboard. */
    fun resume() { if (isAside) { isAside = false; isOpen = true } }

    /** The page is there for good that [stepAside] made way for, so the next search starts afresh. */
    fun forget() { if (isAside) { isAside = false; closed() } }

    /** The field took the focus, whoever asked for it. For the skin. */
    fun focused() { wantsKeyboard = false; editing = true }

    /** What was typed is searched for, and the keyboard put away. */
    internal fun submitted() { editing = false }

    /** The page is off the screen, so nobody sees it being emptied. For the skin. */
    fun closed() { if (!isOpen && !isAside && hasLanding) land() }

    companion object {
        internal fun saver(field: TextFieldState, hasLanding: Boolean) = listSaver<AppSearchState, Boolean>(
            save = { listOf(it.isOpen, it.isTyping, it.isAside, it.editing) },
            restore = { AppSearchState(field, hasLanding, it[0], it[1], it[2], it[3]) },
        )
    }
}

@Composable
fun rememberAppSearchState(hasLanding: Boolean = false, field: TextFieldState = rememberTextFieldState()): AppSearchState =
    rememberSaveable(field, hasLanding, saver = AppSearchState.saver(field, hasLanding)) {
        AppSearchState(field, hasLanding, open = false, typing = !hasLanding, aside = false, editing = false)
    }

/**
 * The search field over a page, which opens the [AppSearchPage]. What isn't about searching stands beside it as
 * [actions]. A skin that opens search from its dock draws nothing here, so a page there has its actions elsewhere.
 */
@Composable
fun AppSearchField(state: AppSearchState, hint: String, modifier: Modifier = Modifier, actions: UiSlot? = null) =
    Modemade.skin.SearchField(state, hint, modifier, actions)

/**
 * The search itself, over the whole screen: put it once beside the pages it covers. [landing] is what it opens on if
 * the [state] has such a page, title included; [results] is everything while the field is in use. Without a query a
 * skin may show the [hint] as its title. [resultCount] is how many were found, or null while looking.
 * What either part saves, such as how far it is scrolled, is still there after [AppSearchState.resume].
 */
@Composable
fun AppSearchPage(
    state: AppSearchState,
    hint: String,
    backLabel: String,
    clearLabel: String,
    onSearch: () -> Unit,
    resultCount: Int? = null,
    landing: UiSlot = {},
    results: UiSlot,
) {
    // Outside the skin's window, which is gone while the search is aside.
    val kept = rememberSaveableStateHolder()
    // Back on the landing page, the results that were left are over.
    LaunchedEffect(state.isTyping) { if (state.hasLanding && !state.isTyping) kept.removeState("results") }
    Modemade.skin.SearchPage(state, hint, backLabel, clearLabel, { state.submitted(); onSearch() }, resultCount) {
        // Inside the skin's own window, whose Back would otherwise leave from anywhere.
        BackHandler(state.isTyping && state.hasLanding, state::back)
        Crossfade(state.isTyping, Modifier.fillMaxSize(), Modemade.tokens.motion.fadeSpec, "search") { typing ->
            if (typing) kept.SaveableStateProvider("results", results) else kept.SaveableStateProvider("landing", landing)
        }
    }
}

/** A search that found nothing: what to try instead, in words and in two actions. */
@Composable
fun AppNoResults(title: String, detail: String, primary: LabeledAction, secondary: LabeledAction, modifier: Modifier = Modifier) =
    Modemade.skin.NoResults(title, detail, primary, secondary, modifier)
