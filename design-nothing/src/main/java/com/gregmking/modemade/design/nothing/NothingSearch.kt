package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gregmking.modemade.design.api.AppSearchState
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.LocalDockPadding
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.ThemeSystemBarIcons
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol

/**
 * Search lives in the dock, so there is no field on the page. Opened, the page is what was found, headed by what was
 * typed, and the field stays under the thumb. Until it is touched it only leads to typing.
 */
@Composable
internal fun NothingSearchPage(state: AppSearchState, hint: String, backLabel: String, clearLabel: String, onSearch: () -> Unit, resultCount: Int?, content: UiSlot) {
    if (!state.isOpen) {
        LaunchedEffect(state) { state.closed() }
        return
    }
    val c = Modemade.tokens.colors
    Dialog(onDismissRequest = state::close, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // This window takes its icons from the phone's theme, which can differ from the one chosen here.
        ThemeSystemBarIcons(dark = c.page.luminance() < c.onPage.luminance())
        val keyboard = LocalSoftwareKeyboardController.current
        Column(Modifier.fillMaxSize().background(c.page).safeDrawingPadding()) {
            val typed = state.field.text.toString().trim()
            if (state.isTyping) AppStyledText(typed.ifBlank { hint }, Modemade.tokens.typography.hero,
                Modifier.padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 4.dp).then(if (typed.isEmpty()) Modifier.clearAndSetSemantics {} else Modifier.semantics { heading() }),
                color = if (typed.isEmpty()) c.secondaryText else c.onPage, maxLines = 1)
            // The window ends above the system navigation and the keyboard.
            Box(Modifier.weight(1f).fillMaxWidth()) { CompositionLocalProvider(LocalDockPadding provides 0.dp, content = content) }
            Row(
                Modifier.padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 20.dp).fillMaxWidth().heightIn(min = 60.dp).clip(FieldShape).background(c.surface)
                    .border(1.dp, c.line, FieldShape).padding(end = 5.dp),
                Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
            ) {
                if (state.isTyping) TypingField(state, hint, Modifier.weight(1f)) { keyboard?.hide(); onSearch() } else NothingClickable(state::type, Modifier.weight(1f), shape = FieldShape, description = hint) {
                    FieldRow { NothingText(hint, Modifier.weight(1f).clearAndSetSemantics {}, tone = TextTone.Secondary, maxLines = 1) }
                }
                if (state.isTyping && typed.isNotEmpty()) resultCount?.let { NothingText(it.toString(), role = TextRole.Numeric, tone = TextTone.Secondary) }
                // One button: first it empties the field, then it leaves. Back goes a step at a time.
                val action = if (state.field.text.isNotEmpty()) LabeledAction(clearLabel, { state.field.clearText() }) else LabeledAction(backLabel, { keyboard?.hide(); state.back() })
                NothingClickable(action.onClick, fill = c.raised, ink = c.onRaised, description = action.label) { NothingSymbol(UiSymbol.Close, modifier = Modifier.size(22.dp)) }
            }
        }
    }
}

private val FieldShape = RoundedCornerShape(30.dp)

@Composable
private fun FieldRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) =
    Row(modifier.fillMaxWidth().heightIn(min = 58.dp).padding(start = 19.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        NothingSymbol(UiSymbol.Search, modifier = Modifier.size(22.dp), tint = Modemade.tokens.colors.onSurface)
        content()
    }

@Composable
private fun TypingField(state: AppSearchState, hint: String, modifier: Modifier, onSearch: () -> Unit) {
    val c = Modemade.tokens.colors
    val keyboard = LocalSoftwareKeyboardController.current
    val requester = remember { FocusRequester() }
    FieldRow(modifier) {
        BasicTextField(
            state.field, Modifier.weight(1f).focusRequester(requester).onFocusChanged { if (it.isFocused) state.focused() }.semantics { contentDescription = hint },
            textStyle = Modemade.tokens.typography.body.copy(color = c.onSurface, fontSize = 17.sp), cursorBrush = SolidColor(c.now),
            lineLimits = TextFieldLineLimits.SingleLine, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { onSearch() },
            decorator = { inner -> Box { if (state.field.text.isEmpty()) NothingText(hint, tone = TextTone.Secondary, maxLines = 1); inner() } },
        )
    }
    LaunchedEffect(state.wantsKeyboard) {
        if (state.wantsKeyboard) { requester.requestFocus(); keyboard?.show() }
    }
}

/** The dots of a magnifier, which found nothing. */
private val MagnifierDots = listOf(
    ".................",
    ".................",
    "......###........",
    ".....#...#.......",
    "....#.....#......",
    "....#.....#......",
    "....#.....#......",
    ".....#...#.......",
    "......###.#......",
    "...........#.....",
    "............#....",
    ".................",
    ".................",
)

@Composable
internal fun NothingNoResults(title: String, detail: String, primary: LabeledAction, secondary: LabeledAction, modifier: Modifier) {
    val c = Modemade.tokens.colors
    Column(modifier.fillMaxWidth().padding(top = 60.dp, bottom = 24.dp)) {
        Canvas(Modifier.align(Alignment.CenterHorizontally).size(272.dp, 208.dp)) {
            val pitch = 16.dp.toPx()
            MagnifierDots.forEachIndexed { row, line ->
                line.forEachIndexed { column, dot ->
                    drawCircle(if (dot == '#') c.onPage else c.off, (if (dot == '#') 5.5.dp else 3.dp).toPx(), Offset((column + .5f) * pitch, (row + .5f) * pitch))
                }
            }
        }
        val type = Modemade.tokens.typography
        AppStyledText(title, type.hero.copy(fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = 0.sp), Modifier.padding(horizontal = 20.dp).padding(top = 36.dp).semantics { heading() })
        AppStyledText(detail, type.body.copy(lineHeight = 23.sp), Modifier.padding(horizontal = 20.dp).padding(top = 8.dp), c.secondaryText)
        NothingGroup(Modifier.padding(horizontal = 12.dp).padding(top = 24.dp)) {
            for (action in listOf(primary, secondary)) NothingLinkRow(action.label, action.onClick, enabled = action.enabled, shape = RoundedCornerShape(Modemade.tokens.shapes.groupInner))
        }
    }
}
