package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gregmking.modemade.design.api.*
import kotlinx.coroutines.delay

/**
 * Docked to the bottom, and moves with the finger: from its handle, or from a list inside that is
 * already at its top. Past a quarter of its height, or on a flick, it leaves and then closes.
 */
@Composable
internal fun NothingPanel(onDismiss: () -> Unit, closeLabel: String, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit) {
    val c = Modemade.tokens.colors
    val latestDismiss by rememberUpdatedState(onDismiss)
    val pull = rememberPullAway { velocity ->
        leave(tween(180), velocity)
        latestDismiss()
        // Still here: the caller kept it open.
        delay(300)
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.BottomCenter) {
            val most = maxHeight * .92f
            Box(Modifier.matchParentSize().clickable(remember { MutableInteractionSource() }, null, role = Role.Button,
                onClickLabel = closeLabel, onClick = onDismiss).semantics { contentDescription = closeLabel })
            Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp).widthIn(max = maxWidth).fillMaxWidth().heightIn(max = most)
                .onSizeChanged { pull.height = it.height.toFloat().coerceAtLeast(1f) }
                .graphicsLayer { translationY = pull.distance }
                .clip(RoundedCornerShape(24.dp)).background(c.page)
                // Touches on the panel's own padding aren't taps outside it.
                .clickable(remember { MutableInteractionSource() }, null, enabled = false) {}) {
                CompositionLocalProvider(LocalNothingInk provides c.onPage, LocalNothingFill provides c.page) {
                    Column(Modifier.fillMaxWidth().nestedScroll(pull.scrolling).padding(bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.fillMaxWidth().height(48.dp)
                            .handle(pull)
                            .clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClickLabel = closeLabel, onClick = onDismiss)
                            .semantics { contentDescription = closeLabel }, contentAlignment = Alignment.Center) {
                            Box(Modifier.size(40.dp, 4.dp).background(c.outline, CircleShape))
                        }
                        content()
                    }
                }
            }
        }
    }
}

/** A labelled field on a quiet fill; focus and errors change its edge, not only its color. */
@Composable
internal fun NothingTextField(state: TextFieldState, label: String, modifier: Modifier, secret: Boolean, error: String?,
    keyboardOptions: KeyboardOptions, onKeyboardAction: (() -> Unit)?, enabled: Boolean,
    placeholder: String?, minLines: Int, maxLines: Int, showLabel: Boolean) {
    val c = Modemade.tokens.colors
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val shape = RoundedCornerShape(12.dp)
    val style = Modemade.tokens.typography.body.copy(color = if (enabled) c.onRaised else c.secondaryText)
    val action = onKeyboardAction?.let { act -> KeyboardActionHandler { act() } }
    val field = modifier.fillMaxWidth().semantics {
        contentDescription = label
        error?.let { this.error(it) }
    }
    val box = TextFieldDecorator { inner ->
        Box(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(shape).background(c.raised)
            .border(if (focused || error != null) 2.dp else 1.dp, when { error != null -> c.error; focused -> c.onRaised; else -> c.outline }, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp), contentAlignment = if (minLines > 1) Alignment.TopStart else Alignment.CenterStart) {
            if (placeholder != null && state.text.isEmpty()) NothingText(placeholder, tone = TextTone.Secondary)
            inner()
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showLabel) NothingText(label, role = TextRole.Label, tone = TextTone.Secondary)
        if (secret) BasicSecureTextField(state = state, textObfuscationMode = TextObfuscationMode.Hidden, modifier = field, enabled = enabled, textStyle = style, keyboardOptions = keyboardOptions,
            onKeyboardAction = action, interactionSource = source, cursorBrush = SolidColor(c.accent), decorator = box)
        else BasicTextField(state = state, modifier = field, enabled = enabled, textStyle = style, keyboardOptions = keyboardOptions,
            onKeyboardAction = action, lineLimits = if (maxLines <= 1) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(minLines, maxLines), interactionSource = source,
            cursorBrush = SolidColor(c.accent), decorator = box)
        error?.let { NothingText(it, role = TextRole.Supporting, tone = TextTone.Error) }
    }
}
