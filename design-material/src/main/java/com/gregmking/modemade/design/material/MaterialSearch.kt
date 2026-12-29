package com.gregmking.modemade.design.material

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberContainedSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextOverflow
import com.gregmking.modemade.design.api.ConsumeSearchOpenRequest
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol
import kotlinx.coroutines.launch

/** Native expanding Material search. Query and results belong to the consuming screen. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialSearchBar(field: TextFieldState, hint: String, backLabel: String, clearLabel: String,
    onSearch: () -> Unit, modifier: Modifier, actions: UiSlot?, openRequest: Long, results: @Composable (onClose: () -> Unit) -> Unit) {
    val state = rememberContainedSearchBarState()
    ConsumeSearchOpenRequest(openRequest) { state.animateToExpanded() }
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    val close = { keyboard?.hide(); scope.launch { state.animateToCollapsed() }; Unit }
    val open = SearchBarDefaults.containedColors(state)
    val input: @Composable (Boolean) -> Unit = { isExpandedInput ->
        val expanded = isExpandedInput && state.currentValue == SearchBarValue.Expanded
        val requester = remember { FocusRequester() }
        val inputKeyboard = LocalSoftwareKeyboardController.current
        SearchBarDefaults.InputField(
            modifier = if (isExpandedInput) Modifier.focusRequester(requester) else Modifier,
            textFieldState = field,
            searchBarState = state,
            colors = if (isExpandedInput) open.inputFieldColors else SearchBarDefaults.inputFieldColors(),
            onSearch = { inputKeyboard?.hide(); onSearch() },
            placeholder = { Text(hint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = {
                if (expanded) IconButton(onClick = close, shapes = IconButtonDefaults.shapes()) { MaterialSymbol(UiSymbol.Back, backLabel) }
                else MaterialSymbol(UiSymbol.Search)
            },
            trailingIcon = {
                if (expanded && field.text.isNotEmpty()) IconButton(onClick = { field.clearText() }, shapes = IconButtonDefaults.shapes()) {
                    MaterialSymbol(UiSymbol.Close, clearLabel)
                }
            },
        )
        LaunchedEffect(expanded, isExpandedInput) {
            if (expanded) {
                requester.requestFocus()
                inputKeyboard?.show()
            }
        }
    }
    AppBarWithSearch(
        state = state, inputField = { input(false) }, modifier = modifier,
        // What isn't about searching stands beside the field, not in it.
        actions = actions?.let { slot -> { slot() } },
        colors = SearchBarDefaults.appBarWithSearchColors(
            searchBarColors = SearchBarDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            appBarContainerColor = Color.Transparent),
        windowInsets = WindowInsets(0),
    )
    ExpandedFullScreenContainedSearchBar(state = state, inputField = { input(true) }, colors = open) { results(close) }
}
