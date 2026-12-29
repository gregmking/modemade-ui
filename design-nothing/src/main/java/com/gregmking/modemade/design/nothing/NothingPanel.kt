package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gregmking.modemade.design.api.*
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Docked to the bottom, and moves with the finger: from its handle, or from a list inside that is
 * already at its top. Past a quarter of its height, or on a flick, it leaves and then closes.
 */
@Composable
internal fun NothingPanel(onDismiss: () -> Unit, closeLabel: String, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit) {
    val c = Modemade.tokens.colors
    val latestDismiss by rememberUpdatedState(onDismiss)
    val scope = rememberCoroutineScope()
    val spec = Modemade.tokens.motion.componentSpec
    val offset = remember { Animatable(0f) }
    var height by remember { mutableFloatStateOf(1f) }
    val fling = with(LocalDensity.current) { 900.dp.toPx() }
    val far = with(LocalDensity.current) { 160.dp.toPx() }
    fun move(delta: Float) {
        scope.launch(start = CoroutineStart.UNDISPATCHED) { offset.snapTo((offset.value + delta).coerceAtLeast(0f)) }
    }
    fun settle(velocity: Float) {
        if (offset.value <= 0f) return
        val leave = velocity > fling || offset.value > minOf(height * 0.25f, far) && velocity > -fling
        scope.launch {
            if (leave) {
                offset.animateTo(height, tween(180), initialVelocity = velocity.coerceAtLeast(0f))
                latestDismiss()
                // Still here: the caller kept it open.
                delay(300)
            }
            offset.animateTo(0f, spec)
        }
    }
    val nested = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y >= 0f || offset.value <= 0f) return Offset.Zero
                val used = maxOf(available.y, -offset.value)
                move(used)
                return Offset(0f, used)
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
                move(available.y)
                return Offset(0f, available.y)
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (offset.value <= 0f) return Velocity.Zero
                settle(available.y)
                return available
            }
        }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.BottomCenter) {
            val most = maxHeight * .92f
            Box(Modifier.matchParentSize().clickable(remember { MutableInteractionSource() }, null, role = Role.Button,
                onClickLabel = closeLabel, onClick = onDismiss).semantics { contentDescription = closeLabel })
            Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp).widthIn(max = maxWidth).fillMaxWidth().heightIn(max = most)
                .onSizeChanged { height = it.height.toFloat().coerceAtLeast(1f) }
                .graphicsLayer { translationY = offset.value }
                .clip(RoundedCornerShape(24.dp)).background(c.surface)
                // Touches on the panel's own padding aren't taps outside it.
                .clickable(remember { MutableInteractionSource() }, null, enabled = false) {}) {
                CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
                    Column(Modifier.fillMaxWidth().nestedScroll(nested).padding(bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.fillMaxWidth().height(48.dp)
                            .draggable(rememberDraggableState(::move), Orientation.Vertical, onDragStopped = { settle(it) })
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
