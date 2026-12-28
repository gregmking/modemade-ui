package com.gregmking.modemade.design.api

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/** A long-press target without an invented tap action. Descendant buttons retain their own gestures. */
@Composable
fun Modifier.longOnlyClick(enabled: Boolean, action: (() -> Unit)?, label: String? = null): Modifier {
    val latest by rememberUpdatedState(action)
    val haptic = LocalHapticFeedback.current
    if (action == null) return semantics(mergeDescendants = true) {}
    return semantics(mergeDescendants = true) {
        role = Role.Button
        if (!enabled) disabled()
        else onLongClick(label) { latest?.invoke(); true }
    }.then(if (enabled) Modifier.pointerInput(Unit) {
        detectTapGestures(onLongPress = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); latest?.invoke() })
    } else Modifier)
}
