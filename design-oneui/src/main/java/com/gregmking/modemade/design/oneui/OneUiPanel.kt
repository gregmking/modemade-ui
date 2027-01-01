package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gregmking.modemade.design.api.*
import kotlinx.coroutines.delay

private val CardShape = RoundedCornerShape(30.dp)

/** A card floating over the bottom of the screen, where a thumb reaches it. */
@Composable
internal fun OneUiDialog(title: String, message: String, confirmLabel: String, dismissLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit, destructive: Boolean) {
    val latestDismiss by rememberUpdatedState(onDismiss)
    val confirm = if (destructive) Modemade.tokens.colors.error else Modemade.tokens.colors.accent
    val c = Modemade.tokens.colors
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), Alignment.BottomCenter) {
            // Back and the words say the same to a screen reader.
            Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { latestDismiss() } })
            CompositionLocalProvider(LocalOneUiInk provides c.onSurface, LocalOneUiFill provides c.surface) {
                Column(Modifier.padding(horizontal = 12.dp).padding(bottom = 16.dp).widthIn(max = 480.dp).fillMaxWidth().heightIn(max = maxHeight * 0.9f).clip(CardShape).background(c.surface)
                    .holdsTouches().padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 14.dp)) {
                    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                        OneUiText(title, Modifier.semantics { heading() }, TextRole.Headline)
                        OneUiText(message, Modifier.padding(top = 10.dp, bottom = 18.dp))
                    }
                    val stacked = LocalDensity.current.fontScale >= 1.5f
                    val word = Modemade.tokens.typography.label.copy(fontSize = 17.sp, lineHeight = 23.sp)
                    @Composable fun Word(label: String, onClick: () -> Unit, ink: Color, place: Modifier) = OneUiClickable(onClick, place, ink = ink) {
                        AppStyledText(label, word, Modifier.padding(horizontal = 8.dp, vertical = 12.dp), LocalOneUiInk.current, align = TextAlign.Center)
                    }
                    if (stacked) {
                        Word(confirmLabel, onConfirm, confirm, Modifier.fillMaxWidth())
                        Word(dismissLabel, onDismiss, c.onSurface, Modifier.fillMaxWidth())
                    } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Word(dismissLabel, onDismiss, c.onSurface, Modifier.weight(1f))
                        Box(Modifier.size(1.dp, 18.dp).background(c.buttonEdge))
                        Word(confirmLabel, onConfirm, confirm, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * Floats over the bottom, and moves with the finger: from its handle, or from a list inside that is already at its top.
 * Past a quarter of its height, or on a flick, it leaves and then closes.
 */
@Composable
internal fun OneUiPanel(onDismiss: () -> Unit, closeLabel: String, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit) {
    val c = Modemade.tokens.colors
    val latestDismiss by rememberUpdatedState(onDismiss)
    val pull = rememberPullAway { velocity ->
        leave(eased(200), velocity)
        latestDismiss()
        // Still here: the caller kept it open.
        delay(300)
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), Alignment.BottomCenter) {
            val most = maxHeight * 0.92f
            Box(Modifier.matchParentSize().clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClickLabel = closeLabel, onClick = onDismiss)
                .semantics { contentDescription = closeLabel })
            // On the page's color, so that the cards in it are seen.
            CompositionLocalProvider(LocalOneUiInk provides c.onPage, LocalOneUiFill provides c.page) {
                Column(Modifier.padding(horizontal = 12.dp).padding(top = 8.dp, bottom = 16.dp).widthIn(max = maxWidth).fillMaxWidth().heightIn(max = most)
                    .onSizeChanged { pull.height = it.height.toFloat().coerceAtLeast(1f) }.graphicsLayer { translationY = pull.distance }
                    .clip(CardShape).background(c.page)
                    // On a black page its edge would not be seen.
                    .then(if (c.page.luminance() < 0.5f) Modifier.border(1.dp, c.buttonEdge, CardShape) else Modifier)
                    // Touches on the panel's own padding aren't taps outside it.
                    .holdsTouches()
                    .nestedScroll(pull.scrolling).padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.fillMaxWidth().height(48.dp).handle(pull)
                        .clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClickLabel = closeLabel, onClick = onDismiss)
                        .semantics { contentDescription = closeLabel }, Alignment.Center) { Grip() }
                    content()
                }
            }
        }
    }
}

@Composable
internal fun Grip() = Box(Modifier.size(34.dp, 4.dp).background(Modemade.tokens.colors.secondaryText.copy(alpha = 0.5f), CircleShape))

/** A line to write on, on a card unless it is in a dialog. Focus and errors make the line thicker, not only another color. */
@Composable
internal fun OneUiTextField(state: TextFieldState, label: String, modifier: Modifier, secret: Boolean, error: String?, keyboardOptions: KeyboardOptions,
    onKeyboardAction: (() -> Unit)?, enabled: Boolean, placeholder: String?, minLines: Int, maxLines: Int, showLabel: Boolean) {
    val c = Modemade.tokens.colors
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val onPage = LocalOneUiFill.current == c.page
    val style = Modemade.tokens.typography.body.copy(color = if (enabled) c.onSurface else c.secondaryText)
    val action = onKeyboardAction?.let { act -> KeyboardActionHandler { act() } }
    val field = modifier.fillMaxWidth().semantics {
        contentDescription = label
        error?.let { this.error(it) }
    }
    val box = TextFieldDecorator { inner ->
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).drawBehind {
            val thick = (if (focused || error != null) 2.dp else 1.dp).toPx()
            drawRect(if (error != null) c.error else if (focused) c.accent else c.outline, Offset(0f, size.height - thick), Size(size.width, thick))
        }.padding(vertical = 10.dp), if (minLines > 1) Alignment.TopStart else Alignment.CenterStart) {
            if (placeholder != null && state.text.isEmpty()) OneUiText(placeholder, tone = TextTone.Secondary)
            inner()
        }
    }
    val card = if (onPage) Modifier.clip(Modemade.tokens.shapes.surface).background(c.surface).padding(horizontal = 20.dp, vertical = 16.dp) else Modifier
    CompositionLocalProvider(LocalOneUiFill provides if (onPage) c.surface else LocalOneUiFill.current) { Column(card, Arrangement.spacedBy(6.dp)) {
        if (showLabel) OneUiText(label, Modifier, TextRole.Section, TextTone.Secondary)
        val cursor = SolidColor(c.accent)
        if (secret) BasicSecureTextField(state, field, enabled, onKeyboardAction = action, textStyle = style, interactionSource = source, cursorBrush = cursor,
            decorator = box, textObfuscationMode = TextObfuscationMode.Hidden, keyboardOptions = keyboardOptions)
        else BasicTextField(state, field, enabled, textStyle = style, keyboardOptions = keyboardOptions, onKeyboardAction = action,
            lineLimits = if (maxLines <= 1) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(minLines, maxLines), interactionSource = source,
            cursorBrush = cursor, decorator = box)
        error?.let { OneUiText(it, Modifier, TextRole.Supporting, TextTone.Error) }
    } }
}
