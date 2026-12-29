package com.gregmking.modemade.design.material

import androidx.compose.foundation.text.input.TextObfuscationMode
import com.gregmking.modemade.design.api.UiSymbol
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.MaterialTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialPanel(onDismiss: () -> Unit, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit) = ModalBottomSheet(
    onDismissRequest = onDismiss,
    modifier = Modifier.belowStatusBar(),
    sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
    sheetMaxWidth = maxWidth,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    content = content,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialTextField(state: TextFieldState, label: String, modifier: Modifier, secret: Boolean, error: String?,
    keyboardOptions: KeyboardOptions, onKeyboardAction: (() -> Unit)?, enabled: Boolean,
    placeholder: String?, minLines: Int, maxLines: Int, showLabel: Boolean) {
    val action = onKeyboardAction?.let { act -> androidx.compose.foundation.text.input.KeyboardActionHandler { act() } }
    val supporting: (@Composable () -> Unit)? = error?.let { { Text(it) } }
    val visible: (@Composable TextFieldLabelScope.() -> Unit)? = if (showLabel) ({ Text(label) }) else null
    val hint: (@Composable () -> Unit)? = placeholder?.let { { Text(it) } }
    val field = modifier.fillMaxWidth().then(if (showLabel) Modifier else Modifier.semantics { contentDescription = label })
    if (secret) OutlinedSecureTextField(
        state = state, textObfuscationMode = TextObfuscationMode.Hidden, modifier = field, enabled = enabled, label = visible, placeholder = hint, isError = error != null,
        supportingText = supporting, keyboardOptions = keyboardOptions, onKeyboardAction = action,
    ) else OutlinedTextField(
        state = state, modifier = field, enabled = enabled, label = visible, placeholder = hint, isError = error != null,
        supportingText = supporting, keyboardOptions = keyboardOptions, onKeyboardAction = action,
        lineLimits = if (maxLines <= 1) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(minLines, maxLines),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialIconButton(symbol: UiSymbol, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean,
    selected: Boolean?, filled: Boolean, symbolModifier: Modifier) {
    val glyph: @Composable () -> Unit = { MaterialSymbol(symbol, label, symbolModifier, Color.Unspecified) }
    // Back and More are plain in a bar, whatever is behind them.
    val tinted = filled && symbol != UiSymbol.Back && symbol != UiSymbol.More
    when {
        selected != null && filled -> FilledTonalIconToggleButton(selected, { onClick() }, IconButtonDefaults.toggleableShapes(), modifier, enabled, content = glyph)
        selected != null -> IconToggleButton(selected, { onClick() }, IconButtonDefaults.toggleableShapes(), modifier, enabled, content = glyph)
        tinted -> FilledTonalIconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled, content = glyph)
        else -> IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled, content = glyph)
    }
}
