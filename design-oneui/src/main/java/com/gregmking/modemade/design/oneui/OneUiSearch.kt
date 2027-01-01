package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gregmking.modemade.design.api.*

/** Results on the whole page, and the field floating under the thumb. Until it is touched it only leads to typing. */
@Composable
internal fun OneUiSearchPage(state: AppSearchState, hint: String, backLabel: String, clearLabel: String, onSearch: () -> Unit, resultCount: Int?, content: UiSlot) {
    if (!state.isOpen) {
        LaunchedEffect(state) { state.closed() }
        return
    }
    val c = Modemade.tokens.colors
    Dialog(onDismissRequest = state::close, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // This window takes its icons from the phone's theme, which can differ from the one chosen here.
        ThemeSystemBarIcons(dark = c.page.luminance() < c.onPage.luminance())
        val keyboard = LocalSoftwareKeyboardController.current
        val typed = state.field.text.toString().trim()
        var field by remember { mutableIntStateOf(0) }
        Box(Modifier.fillMaxSize().background(c.page).safeDrawingPadding()) {
            // The window ends above the system navigation and the keyboard.
            CompositionLocalProvider(LocalOneUiInk provides c.onPage, LocalOneUiFill provides c.page,
                LocalDockPadding provides with(LocalDensity.current) { field.toDp() }, content = content)
            CompositionLocalProvider(LocalOneUiInk provides c.onSurface, LocalOneUiFill provides c.surface) {
                Row(Modifier.align(Alignment.BottomCenter).onSizeChanged { field = it.height }.padding(horizontal = 14.dp).padding(top = 8.dp, bottom = 12.dp).widthIn(max = 640.dp)
                    .fillMaxWidth().heightIn(min = 54.dp).oneUiFloating(CircleShape).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    OneUiIconButton(UiSymbol.Back, backLabel, { keyboard?.hide(); state.back() }, Modifier, true, null, Modifier)
                    if (state.isTyping) TypingField(state, hint, Modifier.weight(1f)) { keyboard?.hide(); onSearch() }
                    else OneUiClickable(state::type, Modifier.weight(1f), description = hint) {
                        OneUiText(hint, Modifier.fillMaxWidth().padding(vertical = 12.dp).clearAndSetSemantics {}, tone = TextTone.Secondary, maxLines = 1)
                    }
                    if (state.isTyping && typed.isNotEmpty()) resultCount?.let { OneUiText(it.toString(), Modifier.padding(start = 8.dp), TextRole.Numeric, TextTone.Secondary) }
                    if (state.field.text.isNotEmpty()) OneUiIconButton(UiSymbol.Close, clearLabel, { state.field.clearText() }, Modifier, true, null, Modifier)
                }
            }
        }
    }
}

@Composable
private fun TypingField(state: AppSearchState, hint: String, modifier: Modifier, onSearch: () -> Unit) {
    val c = Modemade.tokens.colors
    val keyboard = LocalSoftwareKeyboardController.current
    val requester = remember { FocusRequester() }
    BasicTextField(
        state.field, modifier.focusRequester(requester).onFocusChanged { if (it.isFocused) state.focused() }.semantics { contentDescription = hint },
        textStyle = Modemade.tokens.typography.body.copy(color = c.onSurface), cursorBrush = SolidColor(c.accent),
        lineLimits = TextFieldLineLimits.SingleLine, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), onKeyboardAction = { onSearch() },
        decorator = { inner ->
            Box(Modifier.heightIn(min = 48.dp), Alignment.CenterStart) {
                if (state.field.text.isEmpty()) OneUiText(hint, tone = TextTone.Secondary, maxLines = 1)
                inner()
            }
        },
    )
    LaunchedEffect(state.wantsKeyboard) {
        if (state.wantsKeyboard) { requester.requestFocus(); keyboard?.show() }
    }
}

@Composable
internal fun OneUiNoResults(title: String, detail: String, primary: LabeledAction, secondary: LabeledAction, modifier: Modifier) =
    Column(modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 72.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        OneUiText(title, Modifier.semantics { heading() }, TextRole.Headline, align = TextAlign.Center)
        OneUiText(detail, tone = TextTone.Secondary, align = TextAlign.Center)
        OneUiButton(primary.label, primary.onClick, Modifier.padding(top = 14.dp), ButtonKind.Secondary, primary.enabled, primary.icon)
        OneUiButton(secondary.label, secondary.onClick, Modifier, ButtonKind.Text, secondary.enabled, secondary.icon)
    }
