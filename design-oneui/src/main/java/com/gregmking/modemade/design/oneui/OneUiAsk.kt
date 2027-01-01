package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*

/** The assistant has colors of its own, a little bluer than the app behind it. */
internal class AskColors(val panel: Color, val field: Color, val bubble: Color, val chip: Color, val source: Color, val mark: Color, val scrim: Color)

private val LightAsk = AskColors(Color(0xFFECEDF9), Color(0xFFFDFDFF), Color(0xFFD5E2FF), Color(0xFFDADCE8), Color(0xFFFDFDFF), Color(0xFFB35900), Color(0x4214141E))
private val DarkAsk = AskColors(Color(0xFF1E1E26), Color(0xFF3A3A44), Color(0xFF2C3C63), Color(0xFF45454F), Color(0xFF2A2A33), Color(0xFFFFC061), Color(0x80000000))

internal val askColors: AskColors @Composable get() = if (Modemade.tokens.colors.page.luminance() < 0.5f) DarkAsk else LightAsk

private val Glow = listOf(0f to Color(0xFFFFB52E), 0.55f to Color(0xFFFF6FA5), 1f to Color(0xFF8C7BFF)).toTypedArray()
private val WidestPanel = 640.dp

/** One panel with the field at its foot. Before there is a question the field floats alone. */
@Composable
internal fun OneUiAskOverlay(state: AppAskState, parts: AskParts, modifier: Modifier) {
    val a = askColors
    val pull = parts.pull
    Box(modifier.fillMaxSize(), Alignment.BottomCenter) {
        Box(Modifier.matchParentSize()
            .drawBehind { drawRect(a.scrim, alpha = state.entrance.coerceIn(0f, 1f) * (1 - pull.distance / pull.height).coerceIn(0f, 1f)) }
            .clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClick = parts.onOutside)
            .semantics { contentDescription = parts.words.close })
        val alert = parts.alert
        val inPanel = !parts.isAsking || alert != null
        Column(Modifier.onSizeChanged { pull.height = it.height.toFloat().coerceAtLeast(1f) }
            .graphicsLayer {
                val away = pull.distance
                if (!state.isOpen && !parts.isAsking) translationY = away + (pull.height - away) * (1 - state.entrance)
                else {
                    translationY = away + 24.dp.toPx() * (1 - state.entrance)
                    alpha = state.entrance
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 28.dp, bottom = 14.dp).padding(horizontal = if (inPanel) 8.dp else 14.dp).widthIn(max = WidestPanel).fillMaxWidth()) {
            if (!inPanel) Foot(state, parts, floating = true)
            else {
                val shape = RoundedCornerShape(34.dp)
                Inked(a.panel) {
                    Column(Modifier.fillMaxWidth().clip(shape).background(a.panel).border(1.dp, Color.White.copy(alpha = if (a === LightAsk) 0.9f else 0.12f), shape).holdsTouches()) {
                        if (parts.isAsking) Alert(alert!!, Modifier.weight(1f, fill = false))
                        else {
                            Found(state, parts, Modifier.weight(1f, fill = parts.settled))
                            if (alert != null) Alert(alert, Modifier)
                        }
                        // A page behind the first has its way back at the top.
                        if (parts.onBack == null) Box(Modifier.padding(10.dp)) { Foot(state, parts, floating = false) }
                    }
                }
            }
        }
        AskMenu(parts) { AddMenu(it) }
    }
}

@Composable
private fun Inked(fill: Color, content: UiSlot) = CompositionLocalProvider(LocalOneUiInk provides Modemade.tokens.colors.onPage, LocalOneUiFill provides fill, content = content)

@Composable
private fun Found(state: AppAskState, parts: AskParts, modifier: Modifier) = Column(modifier.fillMaxWidth()) {
    Box(Modifier.fillMaxWidth().height(22.dp).handle(parts.pull), Alignment.Center) { Grip() }
    val back = parts.onBack
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (back != null) Sign(UiSymbol.Back, parts.words.back, back)
        Spacer(Modifier.weight(1f))
        if (back == null) {
            Sign(UiSymbol.Edit, parts.words.new, parts.onNew)
            Sign(UiSymbol.Close, parts.words.close, state::close)
        }
    }
    Column(Modifier.fillMaxWidth().nestedScroll(parts.pull.scrolling).verticalScroll(parts.scroll).padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) { parts.sheet?.invoke(this) }
}

@Composable
private fun Alert(alert: AskAlert, modifier: Modifier) = Column(modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 24.dp, bottom = 8.dp).semantics { liveRegion = LiveRegionMode.Assertive }) {
    // With little room the words scroll, and the button stays.
    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
        OneUiText(alert.title, Modifier.semantics { heading() }, TextRole.Headline)
        OneUiText(alert.detail, Modifier.padding(top = 8.dp, bottom = 16.dp))
    }
    OneUiButton(alert.action.label, alert.action.onClick, Modifier, ButtonKind.Primary, alert.action.enabled, alert.action.icon)
}

/** What is at the bottom: the field, or what stands in for it while someone talks or an answer is read. */
@Composable
private fun Foot(state: AppAskState, parts: AskParts, floating: Boolean) {
    val listening = parts.listening
    val reading = parts.reading
    when {
        listening != null -> Listening(state, parts, listening)
        reading != null -> Capsule(false) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 18.dp, end = 6.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                OneUiText(reading.title, Modifier.weight(1f), TextRole.Body, maxLines = 1)
                OneUiLevelMeter(reading.level, true, Modifier.width(44.dp).clearAndSetSemantics {}, 24.dp, askColors.mark)
                Stop(reading.stop.label, reading.stop.onClick)
            }
        }
        else -> Capsule(floating) { AskField(state, parts) }
    }
}

@Composable
private fun Capsule(floating: Boolean, content: UiSlot) {
    val shape = RoundedCornerShape(30.dp)
    val fill = askColors.field
    Inked(fill) {
        Box(Modifier.fillMaxWidth().shadow(if (floating) 10.dp else 2.dp, shape, ambientColor = Color(0x59141432), spotColor = Color(0x59141432)).clip(shape).background(fill).holdsTouches()) { content() }
    }
}

@Composable
private fun AskField(state: AppAskState, parts: AskParts) = Column {
    val c = Modemade.tokens.colors
    val words = parts.words
    Attachments(parts, Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp))
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = if (parts.adding == null) 20.dp else 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        parts.adding?.let { Box(Modifier.askMenuAnchor(parts.menu)) { Sign(UiSymbol.Add, it.label, parts.menu::open) } }
        val hint = if (parts.isAsking) words.hint else words.followUpHint
        val style = Modemade.tokens.typography.body
        BasicTextField(state.field, Modifier.weight(1f).askFocus(parts).padding(vertical = 8.dp).semantics { contentDescription = hint },
            textStyle = style.copy(color = c.onSurface), cursorBrush = SolidColor(c.accent), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { parts.onSend() }, lineLimits = TextFieldLineLimits.MultiLine(1, 5),
            decorator = { inner ->
                Box {
                    if (state.field.text.isEmpty()) OneUiText(hint, Modifier.clearAndSetSemantics {}, tone = TextTone.Secondary, maxLines = 1)
                    inner()
                }
            })
        val stop = parts.onStop
        val typed = state.field.text.isNotBlank()
        if (stop != null) Stop(words.stop, stop)
        else if (parts.isAsking && !typed) Sign(UiSymbol.Settings, words.settings, parts.onSettings)
        parts.talk?.let { Sign(UiSymbol.Mic, it.label, it.onClick) }
        if (stop == null && typed) Send(words.send, true, parts.onSend)
    }
}

/** The capsule glows while it listens, and the newest words stay in sight. */
@Composable
private fun Listening(state: AppAskState, parts: AskParts, listening: AskListening) = Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
    val a = askColors
    val empty = state.field.text.isEmpty()
    FlowRow(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        parts.offer?.let { Pill(it.label, it.onClick) { OneUiSymbol(it.symbol, null, Modifier.size(18.dp)) } }
        Pill(listening.stop.label, listening.stop.onClick) { StopMark() }
    }
    Box(Modifier.padding(bottom = 6.dp)) {
        val lit = Brush.linearGradient(*Glow)
        // Battery saver asks for less work than a blur.
        if (rememberFrosted()) Box(Modifier.matchParentSize().layout { measurable, constraints ->
            val out = 7.dp.roundToPx()
            val placed = measurable.measure(Constraints.fixed(constraints.maxWidth + 2 * out, constraints.maxHeight + 2 * out))
            layout(constraints.maxWidth, constraints.maxHeight) { placed.place(-out, -out) }
        }.blur(13.dp, BlurredEdgeTreatment.Unbounded).drawBehind {
            // A layer of its own for this would cut the blur off at its edges.
            val strength = if (listening.isOn && !listening.isEnding) 0.45f + 0.35f * listening.level().coerceIn(0f, 1f) else 0.3f
            drawRoundRect(lit, cornerRadius = CornerRadius(37.dp.toPx()), alpha = strength)
        })
        Inked(a.field) {
            Column(Modifier.fillMaxWidth().background(lit, RoundedCornerShape(30.dp)).padding(2.dp).clip(RoundedCornerShape(28.dp)).background(a.field).holdsTouches().semantics { paneTitle = listening.title }) {
                Attachments(parts, Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp), offers = false)
                Row(Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(start = 20.dp, end = 6.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).clickable(onClickLabel = listening.stop.label, onClick = listening.stop.onClick)
                        .heightIn(max = with(LocalDensity.current) { (24 * 5).sp.toDp() } + 30.dp).verticalScroll(rememberScrollState(), reverseScrolling = true).padding(vertical = 15.dp)) {
                        AppStyledText(if (empty) listening.hint else state.field.text.toString(), Modemade.tokens.typography.title.copy(lineHeight = 24.sp),
                            color = if (empty) readable(Modemade.tokens.colors.secondaryText, a.field) else Modemade.tokens.colors.onPage)
                    }
                    OneUiLevelMeter(listening.level, listening.isOn && !listening.isEnding, Modifier.width(36.dp).clearAndSetSemantics {}, 28.dp, a.mark)
                    Send(parts.words.send, !empty && !listening.isEnding && parts.onStop == null, parts.onSend)
                }
            }
        }
    }
}

/** A few bars, standing as tall as it is loud. */
@Composable
internal fun OneUiLevelMeter(level: () -> Float, active: Boolean, modifier: Modifier, height: Dp, color: Color) {
    val ink = if (color == Color.Unspecified) Modemade.tokens.colors.accent else color
    Canvas(modifier.fillMaxWidth().height(height)) {
        val wide = 3.5.dp.toPx()
        val step = 6.5.dp.toPx()
        val count = ((size.width + step - wide) / step).toInt().coerceAtLeast(1)
        val left = (size.width - (count - 1) * step - wide) / 2
        val amount = if (active) level().coerceIn(0f, 1f) else 0f
        for (i in 0 until count) {
            val tall = (wide + (size.height - wide) * amount * Bars[i % Bars.size]).coerceAtMost(size.height)
            drawRoundRect(ink, Offset(left + i * step, (size.height - tall) / 2), Size(wide, tall),
                CornerRadius(wide / 2))
        }
    }
}

private val Bars = floatArrayOf(0.45f, 0.85f, 0.6f, 1f, 0.5f, 0.75f, 0.4f)

@Composable
private fun Sign(symbol: UiSymbol, label: String, onClick: () -> Unit) = OneUiIconButton(symbol, label, onClick, Modifier, true, null, Modifier)

@Composable
private fun StopMark() = Box(Modifier.size(13.dp).background(LocalOneUiInk.current, RoundedCornerShape(3.dp)))

@Composable
private fun Stop(label: String, onClick: () -> Unit) = OneUiClickable(onClick, Modifier.size(48.dp), description = label) { StopMark() }

@Composable
private fun Send(label: String, enabled: Boolean, onClick: () -> Unit) {
    val c = Modemade.tokens.colors
    OneUiClickable(onClick, Modifier.size(48.dp), enabled, description = label) {
        // The circle is smaller than what can be tapped, so the sign's color has to go by the circle.
        Box(Modifier.size(42.dp).background(if (enabled) c.accent else askColors.chip, CircleShape), Alignment.Center) {
            OneUiSymbol(UiSymbol.Send, null, Modifier.size(21.dp), if (enabled) c.onAccent else c.secondaryText)
        }
    }
}

/** A small button floating over the app behind. */
@Composable
private fun Pill(label: String, onClick: () -> Unit, mark: UiSlot) = Inked(askColors.field) {
    OneUiClickable(onClick, fill = askColors.field) {
        Row(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(7.dp), Alignment.CenterVertically) {
            mark()
            AppStyledText(label, Modemade.tokens.typography.label.copy(fontSize = 15.sp), color = LocalOneUiInk.current, maxLines = 1)
        }
    }
}

/** The menu behind the +. */
@Composable
private fun AddMenu(adding: AskAdding) {
    val c = Modemade.tokens.colors
    Inked(c.surface) {
        Column(Modifier.widthIn(min = 206.dp, max = 300.dp).width(IntrinsicSize.Max).oneUiFloating(RoundedCornerShape(26.dp)).padding(vertical = 8.dp)) {
            for (item in adding.items) Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = item.onClick).heightIn(min = 52.dp).padding(horizontal = 22.dp),
                Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                OneUiSymbol(item.symbol, null, Modifier.size(22.dp))
                AppStyledText(item.label, Modemade.tokens.typography.body.copy(fontWeight = FontWeight.Medium), color = c.onSurface)
            }
        }
    }
}

/** What goes along, and what is offered to. */
@Composable
private fun Attachments(parts: AskParts, modifier: Modifier, offers: Boolean = true) {
    val offer = parts.offer.takeIf { offers }
    if (parts.attachments.isEmpty() && offer == null) return
    FlowRow(modifier, Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (attachment in parts.attachments) Attachment(attachment)
        if (offer != null) OneUiClickable(offer.onClick, edge = Modemade.tokens.colors.outline) {
            Row(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(7.dp), Alignment.CenterVertically) {
                OneUiSymbol(offer.symbol, null, Modifier.size(18.dp))
                OneUiText(offer.label, role = TextRole.Label, maxLines = 1)
            }
        }
    }
}

@Composable
private fun Attachment(attachment: AskAttachment) {
    val a = askColors
    Inked(a.chip) {
        Row(Modifier.height(48.dp).clip(RoundedCornerShape(16.dp)).background(a.chip).padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            val picture = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp))
            val preview = attachment.preview
            if (preview != null) Image(preview, null, picture, contentScale = ContentScale.Crop)
            else Box(picture.background(a.field), Alignment.Center) { OneUiSymbol(UiSymbol.File, null, Modifier.size(20.dp)) }
            val remove = attachment.remove
            OneUiText(attachment.label, Modifier.padding(start = 9.dp, end = if (remove == null) 14.dp else 0.dp).widthIn(max = 180.dp).weight(1f, fill = false), TextRole.Section, maxLines = 1)
            if (remove != null) OneUiClickable(remove.onClick, Modifier.size(48.dp), description = remove.label) { OneUiSymbol(UiSymbol.Close, null, Modifier.size(17.dp)) }
        }
    }
}

/** What was asked, as a message of one's own. */
@Composable
internal fun OneUiQuestion(text: String, attachments: List<AskAttachment>, modifier: Modifier) = Column(modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.End) {
    val c = Modemade.tokens.colors
    if (attachments.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalArrangement = Arrangement.spacedBy(8.dp)) { for (attachment in attachments) Attachment(attachment) }
    AppStyledText(text, Modemade.tokens.typography.body.copy(fontWeight = FontWeight.Medium),
        Modifier.padding(start = 48.dp).background(askColors.bubble, RoundedCornerShape(22.dp)).padding(horizontal = 17.dp, vertical = 11.dp).semantics { heading() }, c.onPage)
}

@Composable
internal fun OneUiSearching(title: String, detail: String?, modifier: Modifier) = Row(modifier.fillMaxWidth().padding(vertical = 16.dp), Arrangement.spacedBy(13.dp)) { Waiting(title, detail) }

@Composable
private fun RowScope.Waiting(title: String, detail: String?) {
    OneUiBusyMark(Modifier, null, null, 20.dp, askColors.mark)
    Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
        OneUiText(title, Modifier.semantics { liveRegion = LiveRegionMode.Polite; progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }, TextRole.Label)
        detail?.let { OneUiText(it, role = TextRole.Supporting, tone = TextTone.Secondary, maxLines = 1) }
    }
}

@Composable
internal fun OneUiWorking(title: String, detail: String?, found: String, count: Int, modifier: Modifier) = Inked(askColors.source) {
    Row(modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(22.dp)).background(askColors.source).heightIn(min = 64.dp).padding(horizontal = 18.dp, vertical = 12.dp),
        Arrangement.spacedBy(13.dp), Alignment.CenterVertically) {
        Waiting(title, detail)
        OneUiText(count.toString(), Modifier.clearAndSetSemantics { contentDescription = found }, TextRole.Headline, maxLines = 1)
    }
}
