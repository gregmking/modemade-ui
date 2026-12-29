package com.gregmking.modemade.design.material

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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.gregmking.modemade.design.api.Modemade

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialPanel(onDismiss: () -> Unit, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit) = ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    sheetMaxWidth = maxWidth,
    containerColor = Modemade.tokens.colors.page,
    content = content,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MaterialTextField(state: TextFieldState, label: String, modifier: Modifier, secret: Boolean, error: String?,
    keyboardOptions: KeyboardOptions, onKeyboardAction: (() -> Unit)?, enabled: Boolean) {
    val action = onKeyboardAction?.let { act -> androidx.compose.foundation.text.input.KeyboardActionHandler { act() } }
    val supporting: (@Composable () -> Unit)? = error?.let { { Text(it) } }
    if (secret) OutlinedSecureTextField(
        state = state, modifier = modifier.fillMaxWidth(), enabled = enabled, label = { Text(label) }, isError = error != null,
        supportingText = supporting, keyboardOptions = keyboardOptions, onKeyboardAction = action,
    ) else OutlinedTextField(
        state = state, modifier = modifier.fillMaxWidth(), enabled = enabled, label = { Text(label) }, isError = error != null,
        supportingText = supporting, keyboardOptions = keyboardOptions, onKeyboardAction = action,
        lineLimits = TextFieldLineLimits.SingleLine,
    )
}
