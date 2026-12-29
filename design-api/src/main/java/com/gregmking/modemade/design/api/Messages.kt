package com.gregmking.modemade.design.api

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** A short message about something that just happened, with an optional way to take it back. [key] is the caller's own. */
class UiMessage(val text: String, val action: LabeledAction? = null, val key: Any? = null)

/** The one message on screen. A newer one replaces it, since an old Undo is easy to misread. */
@Stable
class UiMessages {
    var current by mutableStateOf<UiMessage?>(null)
        private set
    fun show(message: UiMessage) { current = message }
    fun show(text: String) = show(UiMessage(text))
    fun dismiss() { current = null }
}

val LocalUiMessages = staticCompositionLocalOf<UiMessages?> { null }

/** Takes the message away in time, allowing for the longer reading time set in Accessibility. Use it once per app. */
@Composable
fun UiMessageTimeout(messages: UiMessages) {
    val message = messages.current
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect
        val usual = if (message.action == null) SHORT_MS else ACTION_MS
        delay(accessibility?.calculateRecommendedTimeoutMillis(usual, containsIcons = true, containsText = true,
            containsControls = message.action != null) ?: usual)
        if (messages.current === message) messages.dismiss()
    }
}

/** Draws the current message of [LocalUiMessages]. Whatever is in front draws it, such as an open panel. */
@Composable
fun AppMessageBar(closeLabel: String, modifier: Modifier = Modifier) {
    val messages = LocalUiMessages.current ?: return
    val message = messages.current ?: return
    AppSurface(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), SurfaceTone.Raised) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            AppText(message.text, Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }, TextRole.Supporting)
            message.action?.let { action ->
                AppButton(action.label, { messages.dismiss(); action.onClick() }, kind = ButtonKind.Text, enabled = action.enabled)
            }
            AppIconButton(UiSymbol.Close, closeLabel, messages::dismiss)
        }
    }
}

private const val SHORT_MS = 4_000L
private const val ACTION_MS = 10_000L
