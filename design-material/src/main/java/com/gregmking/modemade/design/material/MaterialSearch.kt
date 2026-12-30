package com.gregmking.modemade.design.material

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.Button
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberContainedSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.AppSearchState
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.LocalDockPadding
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol
import kotlin.math.roundToInt

/** The field over the page grows into the one of the search page, so both have to follow one state. The first of them makes it. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppSearchState.bar(): SearchBarState {
    val made = rememberContainedSearchBarState(if (isOpen) SearchBarValue.Expanded else SearchBarValue.Collapsed)
    return remember(this) { skinState as? SearchBarState ?: made.also { skinState = it } }
}

/** The native bar over a page. It only opens the search: typing happens on the search page. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialSearchField(state: AppSearchState, hint: String, modifier: Modifier, actions: UiSlot?) {
    val bar = state.bar()
    AppBarWithSearch(
        state = bar,
        inputField = { RestingField(state, bar, hint, null, state::open) },
        modifier = modifier,
        // What isn't about searching stands beside the field, not in it.
        actions = actions?.let { slot -> { slot() } },
        colors = SearchBarDefaults.appBarWithSearchColors(
            searchBarColors = SearchBarDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            appBarContainerColor = Color.Transparent),
        windowInsets = WindowInsets(0),
    )
}

/** Native expanding Material search, in a window of its own. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialSearchPage(state: AppSearchState, hint: String, backLabel: String, clearLabel: String, onSearch: () -> Unit, content: UiSlot) {
    val bar = state.bar()
    LaunchedEffect(state.isOpen) {
        if (state.isOpen) bar.animateToExpanded() else { bar.animateToCollapsed(); state.closed() }
    }
    // The window closes itself on Back, following the finger.
    LaunchedEffect(bar) { snapshotFlow { bar.targetValue }.collect { if (it == SearchBarValue.Collapsed && bar.progress > 0f && state.isOpen) state.close() } }
    // The window picks light or dark status bar icons from this color.
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        ExpandedFullScreenContainedSearchBar(
            state = bar,
            inputField = {
                Box(Modifier.besidePageMargin(bar), propagateMinConstraints = true) {
                    if (state.isTyping) TypingField(state, bar, hint, backLabel, clearLabel, onSearch) else RestingField(state, bar, hint, backLabel, state::type)
                }
            },
            colors = SearchBarDefaults.containedColors(bar),
            // Results scroll behind the system navigation, as on the other pages.
            windowInsets = { SearchBarDefaults.fullScreenWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal) },
        ) {
            val under = WindowInsets.navigationBars.union(WindowInsets.ime).asPaddingValues().calculateBottomPadding()
            CompositionLocalProvider(LocalDockPadding provides under, content = content)
        }
    }
}

/** The window leaves 8 dp beside its field and pages here have 16, so the rest comes as the field grows into the window. */
@OptIn(ExperimentalMaterial3Api::class)
private fun Modifier.besidePageMargin(bar: SearchBarState) = layout { measurable, constraints ->
    val side = (8.dp.toPx() * bar.progress).roundToInt()
    val field = measurable.measure(constraints.offset(horizontal = -2 * side))
    layout(field.width + 2 * side, field.height) { field.place(side, 0) }
}

/** The field while it only leads to typing. It looks like the real one, but doesn't take the focus, and so doesn't bring up the keyboard. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RestingField(state: AppSearchState, bar: SearchBarState, hint: String, backLabel: String?, onClick: () -> Unit) = Box(propagateMinConstraints = true) {
    SearchBarDefaults.InputField(
        modifier = Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {},
        textFieldState = state.field,
        searchBarState = bar,
        colors = if (backLabel != null) SearchBarDefaults.containedColors(bar).inputFieldColors else SearchBarDefaults.inputFieldColors(),
        onSearch = {},
        placeholder = { Text(hint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { if (backLabel == null) MaterialSymbol(UiSymbol.Search) else Spacer(Modifier.size(48.dp)) },
    )
    Row(Modifier.matchParentSize()) {
        if (backLabel != null) Box(Modifier.padding(start = 4.dp).fillMaxHeight(), Alignment.Center) { BackButton(state, backLabel) }
        Box(Modifier.weight(1f).fillMaxHeight().clip(CircleShape).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = hint })
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TypingField(state: AppSearchState, bar: SearchBarState, hint: String, backLabel: String, clearLabel: String, onSearch: () -> Unit) {
    val requester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    // The window gives its field the focus as it opens. Back from a result, that would bring up the keyboard over the results.
    var focusable by remember { mutableStateOf(state.wantsKeyboard) }
    SearchBarDefaults.InputField(
        modifier = Modifier.focusRequester(requester).focusProperties { canFocus = focusable }.onFocusChanged { if (it.isFocused) state.focused() },
        textFieldState = state.field,
        searchBarState = bar,
        colors = SearchBarDefaults.containedColors(bar).inputFieldColors,
        onSearch = { keyboard?.hide(); onSearch() },
        placeholder = { Text(hint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { BackButton(state, backLabel) },
        trailingIcon = {
            AnimatedVisibility(state.field.text.isNotEmpty(),
                enter = scaleIn(MaterialMotion.component(), initialScale = 0.7f) + fadeIn(MaterialMotion.fade()),
                exit = scaleOut(MaterialMotion.component(), targetScale = 0.7f) + fadeOut(MaterialMotion.fade())) {
                IconButton(onClick = { state.field.clearText() }, shapes = IconButtonDefaults.shapes()) { MaterialSymbol(UiSymbol.Close, clearLabel) }
            }
        },
    )
    LaunchedEffect(state.wantsKeyboard) {
        if (state.wantsKeyboard) {
            focusable = true
            withFrameNanos {}
            requester.requestFocus()
            keyboard?.show()
        } else if (!focusable) {
            repeat(2) { withFrameNanos {} }
            focusable = true
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BackButton(state: AppSearchState, label: String) {
    val keyboard = LocalSoftwareKeyboardController.current
    IconButton(onClick = { keyboard?.hide(); state.back() }, shapes = IconButtonDefaults.shapes()) { MaterialSymbol(UiSymbol.Back, label) }
}

/** A magnifier over the same soft shapes as the covers. */
@Composable
internal fun MaterialNoResults(title: String, detail: String, primary: LabeledAction, secondary: LabeledAction, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val path = remember { Path() }
    Column(modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 76.dp, bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(220.dp, 180.dp)) {
            val u = 1.dp.toPx()
            path.reset(); path.lobed(8, 0.081f, 75 * u, Offset(95 * u, 85 * u))
            drawPath(path, scheme.primaryContainer)
            path.reset(); path.lobed(4, 0.161f, 45 * u, Offset(165 * u, 129 * u))
            drawPath(path, scheme.tertiaryContainer)
            drawCircle(scheme.onPrimaryContainer, 28 * u, Offset(88 * u, 76 * u), style = Stroke(10 * u))
            drawLine(scheme.onPrimaryContainer, Offset(109 * u, 97 * u), Offset(132 * u, 120 * u), 10 * u, StrokeCap.Round)
        }
        Column(Modifier.widthIn(max = 480.dp).padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, Modifier.semantics { heading() }, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall)
            Text(detail, Modifier.padding(top = 8.dp), textAlign = TextAlign.Center, color = Modemade.tokens.colors.secondaryText, style = MaterialTheme.typography.bodyLarge)
            val label = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
            Button(primary.onClick, Modifier.padding(top = 28.dp).heightIn(min = 48.dp), enabled = primary.enabled, contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)) {
                Text(primary.label, style = label)
            }
            TextButton(secondary.onClick, Modifier.padding(top = 8.dp).heightIn(min = 48.dp), enabled = secondary.enabled, contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)) {
                Text(secondary.label, style = label)
            }
        }
    }
}
