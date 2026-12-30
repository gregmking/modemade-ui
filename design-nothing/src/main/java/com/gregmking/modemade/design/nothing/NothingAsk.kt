package com.gregmking.modemade.design.nothing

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*
import kotlin.math.abs

private val WidestPanel = 640.dp

/** The serif a page's name is set in, at another size. */
@Composable
internal fun serif(size: Int, line: Int) = Modemade.tokens.typography.hero.copy(fontSize = size.sp, lineHeight = line.sp, letterSpacing = 0.sp)

/** The field stays where it is, low enough for a thumb, and what there is to read stands over it. */
@Composable
internal fun NothingAskOverlay(state: AppAskState, parts: AskParts, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val pull = parts.pull
    val scrim = if (c.page.luminance() < 0.5f) Color.Black.copy(alpha = 0.5f) else Color(0x61171717)
    Box(modifier.fillMaxSize(), Alignment.BottomCenter) {
        Box(Modifier.matchParentSize()
            .drawBehind { drawRect(scrim, alpha = state.entrance.coerceIn(0f, 1f) * (1 - pull.distance / pull.height).coerceIn(0f, 1f)) }
            .clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClick = parts.onOutside)
            .semantics { contentDescription = parts.words.close })
        Column(
            Modifier.onSizeChanged { pull.height = it.height.toFloat().coerceAtLeast(1f) }
                .graphicsLayer {
                    val away = pull.distance
                    if (!state.isOpen && !parts.isAsking) translationY = away + (pull.height - away) * (1 - state.entrance)
                    else {
                        translationY = away + 24.dp.toPx() * (1 - state.entrance)
                        alpha = state.entrance
                    }
                }
                .windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 28.dp, bottom = 8.dp)
                .padding(horizontal = 12.dp).widthIn(max = WidestPanel).fillMaxWidth(),
            Arrangement.spacedBy(8.dp),
        ) {
            Card(Modifier.weight(1f, fill = !parts.isAsking && parts.settled)) {
                val alert = parts.alert
                when {
                    !parts.isAsking -> Found(parts)
                    alert != null -> Alert(alert)
                    else -> Intro(parts)
                }
            }
            val alert = parts.alert
            if (!parts.isAsking && alert != null) Card { Alert(alert) }
            val back = parts.onBack
            val listening = parts.listening
            val reading = parts.reading
            when {
                back != null -> BackRow(parts.words.back, back)
                listening != null -> {
                    // Before there is an answer, the card above says so.
                    if (!parts.isAsking || alert != null) Card { Intro(parts) }
                    Listening(state, parts, listening)
                }
                reading != null -> ReadingRow(reading)
                else -> AskField(state, parts)
            }
        }
        AskMenu(parts) { AddMenu(it) }
    }
}

/** Solid: a window can't frost the app behind only a part of itself, and unfrosted its words would show through. */
@Composable
private fun Card(modifier: Modifier = Modifier, content: UiSlot) {
    val c = Modemade.tokens.colors
    CompositionLocalProvider(LocalNothingInk provides c.onPage, LocalNothingFill provides c.page) {
        Box(modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(c.page).holdsTouches()) { content() }
    }
}

@Composable
private fun Intro(parts: AskParts) = Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 18.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
    val listening = parts.listening
    Column(Modifier.weight(1f)) {
        AppStyledText(listening?.title ?: parts.words.title, serif(24, 30), Modifier.semantics { heading() })
        AppStyledText(parts.words.note, Modemade.tokens.typography.supporting, Modifier.padding(top = 4.dp), Modemade.tokens.colors.secondaryText)
    }
    if (listening != null) NothingLevelMeter(listening.level, listening.isOn && !listening.isEnding, Modifier.width(118.dp).padding(end = 8.dp).clearAndSetSemantics {}, 49.dp, Color.Unspecified)
    else RoundButton(Modemade.tokens.colors.raised, parts.onSettings) { NothingSymbol(UiSymbol.Settings, parts.words.settings, Modifier.size(20.dp), Modemade.tokens.colors.onRaised) }
}

@Composable
private fun Alert(alert: AskAlert) = Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 16.dp).semantics { liveRegion = LiveRegionMode.Assertive }) {
    val type = Modemade.tokens.typography
    // With little room the words scroll, and the button stays.
    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 4.dp)) {
        AppStyledText(alert.title, serif(24, 30), Modifier.semantics { heading() })
        AppStyledText(alert.detail, type.body, Modifier.padding(top = 6.dp, bottom = 16.dp), Modemade.tokens.colors.secondaryText)
    }
    NothingButton(alert.action.label, alert.action.onClick, Modifier.fillMaxWidth().heightIn(min = 52.dp), ButtonKind.Primary, alert.action.enabled)
}

@Composable
private fun Found(parts: AskParts) = Column(Modifier.fillMaxWidth()) {
    Box(Modifier.fillMaxWidth().height(24.dp).handle(parts.pull), Alignment.Center) {
        Box(Modifier.size(40.dp, 4.dp).background(Modemade.tokens.colors.outline, CircleShape))
    }
    Column(Modifier.fillMaxWidth().nestedScroll(parts.pull.scrolling).verticalScroll(parts.scroll).padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
        parts.sheet?.invoke(this)
    }
}

@Composable
private fun Field(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = Modemade.tokens.colors
    val shape = RoundedCornerShape(30.dp)
    CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
        Column(modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.line, shape).holdsTouches(), content = content)
    }
}

@Composable
private fun FieldRow(modifier: Modifier = Modifier, start: Dp = 20.dp, gap: Dp = 12.dp, above: UiSlot? = null, content: @Composable RowScope.() -> Unit) = Field {
    above?.invoke()
    Row(Modifier.fillMaxWidth().then(modifier).heightIn(min = 60.dp).padding(start = start, end = 5.dp, top = 5.dp, bottom = 5.dp), Arrangement.spacedBy(gap), Alignment.CenterVertically, content)
}

/** The menu behind the +. */
@Composable
private fun AddMenu(adding: AskAdding) {
    val c = Modemade.tokens.colors
    val shape = RoundedCornerShape(24.dp)
    Column(Modifier.widthIn(min = 200.dp, max = 300.dp).width(IntrinsicSize.Max).clip(shape).background(c.surface).border(1.dp, c.line, shape).holdsTouches().padding(vertical = 6.dp)) {
        for (item in adding.items) Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = item.onClick).heightIn(min = 52.dp).padding(start = 18.dp, end = 20.dp),
            Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            NothingSymbol(item.symbol, null, Modifier.size(20.dp), c.onSurface)
            AppStyledText(item.label, Modemade.tokens.typography.body, color = c.onSurface)
        }
    }
}

@Composable
private fun Attachment(attachment: AskAttachment) {
    val c = Modemade.tokens.colors
    Row(Modifier.height(48.dp).clip(RoundedCornerShape(16.dp)).background(c.raised).padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        val picture = Modifier.size(30.dp, 36.dp).clip(RoundedCornerShape(10.dp))
        val preview = attachment.preview
        if (preview != null) Image(preview, null, picture, contentScale = ContentScale.Crop)
        else Box(picture.background(c.surface), Alignment.Center) { NothingSymbol(UiSymbol.File, null, Modifier.size(18.dp), c.onSurface) }
        val remove = attachment.remove
        AppStyledText(attachment.label, Modemade.tokens.typography.label, Modifier.padding(start = 9.dp, end = if (remove == null) 14.dp else 0.dp).widthIn(max = 180.dp).weight(1f, fill = false), c.onRaised, maxLines = 1)
        if (remove != null) Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = remove.onClick), Alignment.Center) {
            NothingSymbol(UiSymbol.Close, remove.label, Modifier.size(16.dp), c.onRaised)
        }
    }
}

/** What goes along, and with an [offer] what still could. */
@Composable
private fun Attachments(parts: AskParts, offer: AskAddition?, modifier: Modifier) {
    if (parts.attachments.isEmpty() && offer == null) return
    val c = Modemade.tokens.colors
    FlowRow(modifier, Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (attachment in parts.attachments) Attachment(attachment)
        if (offer != null) Row(Modifier.heightIn(min = 48.dp).clip(CircleShape).border(1.dp, c.outline, CircleShape).clickable(role = Role.Button, onClick = offer.onClick).padding(start = 14.dp, end = 18.dp),
            Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            NothingSymbol(offer.symbol, null, Modifier.size(18.dp), c.onSurface)
            AppStyledText(offer.label, Modemade.tokens.typography.label, color = c.onSurface, maxLines = 1)
        }
    }
}

/** In place of the field while someone talks. */
@Composable
private fun ColumnScope.Listening(state: AppAskState, parts: AskParts, listening: AskListening) {
    val c = Modemade.tokens.colors
    val isEmpty = state.field.text.isEmpty()
    Field(Modifier.weight(1f, fill = false)) {
        // The newest words stay in sight.
        Box(Modifier.weight(1f, fill = false).fillMaxWidth().clickable(onClickLabel = listening.stop.label, onClick = listening.stop.onClick).heightIn(min = 60.dp, max = with(LocalDensity.current) { (25 * 5).sp.toDp() } + 34.dp)
            .verticalScroll(rememberScrollState(), reverseScrolling = true).padding(horizontal = 20.dp, vertical = 17.dp)) {
            AppStyledText(if (isEmpty) listening.hint else state.field.text.toString(), Modemade.tokens.typography.rowTitle.copy(fontSize = 18.sp, lineHeight = 25.sp), color = if (isEmpty) c.secondaryText else c.onSurface)
        }
        Attachments(parts, listening.offer, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp))
    }
    val ready = !isEmpty && !listening.isEnding && parts.onStop == null
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
        Wide(listening.stop.label, c.surface, c.onSurface, true, listening.stop.onClick, Modifier.weight(1f)) { StopMark(it) }
        // Solid: another app is right behind it.
        Wide(parts.words.send, if (ready) c.selected else c.raised, if (ready) c.onSelected else c.secondaryText, ready, parts.onSend, Modifier.weight(2f)) { NothingSymbol(UiSymbol.Send, null, Modifier.size(20.dp), it) }
    }
}

@Composable
private fun StopMark(ink: Color) = Box(Modifier.size(13.dp).background(ink, RoundedCornerShape(2.dp)))

@Composable
private fun Wide(label: String, fill: Color, ink: Color, enabled: Boolean, onClick: () -> Unit, modifier: Modifier, mark: @Composable (Color) -> Unit) = Row(
    modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(28.dp)).background(fill).holdsTouches().clickable(enabled, role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
    Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
) {
    mark(ink)
    AppStyledText(label, Modemade.tokens.typography.label.copy(fontSize = 16.sp, lineHeight = 22.sp), Modifier.weight(1f, fill = false), ink, maxLines = 1)
}

/** In place of the field while an answer is read aloud. */
@Composable
private fun ReadingRow(reading: AskReading) = FieldRow {
    val c = Modemade.tokens.colors
    AppStyledText(reading.title, Modemade.tokens.typography.rowTitle, Modifier.weight(1f), c.onSurface, maxLines = 1)
    NothingLevelMeter(reading.level, true, Modifier.width(118.dp).clearAndSetSemantics {}, 45.dp, Color.Unspecified)
    RoundButton(c.selected, reading.stop.onClick) { Box(Modifier.semantics { contentDescription = reading.stop.label }) { StopMark(c.onSelected) } }
}

@Composable
private fun RoundButton(fill: Color, onClick: () -> Unit, content: UiSlot) =
    Box(Modifier.size(48.dp).clip(CircleShape).background(fill).clickable(role = Role.Button, onClick = onClick), Alignment.Center) { content() }

@Composable
private fun AskField(state: AppAskState, parts: AskParts) = FieldRow(
    start = if (parts.adding == null) 20.dp else 5.dp, gap = if (parts.adding == null && parts.talk == null) 12.dp else 2.dp,
    above = { Attachments(parts, null, Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp)) },
) {
    val c = Modemade.tokens.colors
    parts.adding?.let { Box(Modifier.askMenuAnchor(parts.menu)) { RoundButton(Color.Transparent, parts.menu::open) { NothingSymbol(UiSymbol.Add, it.label, Modifier.size(20.dp), c.onSurface) } } }
    val words = parts.words
    val hint = if (parts.isAsking) words.hint else words.followUpHint
    val style = Modemade.tokens.typography.rowTitle
    BasicTextField(state.field, Modifier.weight(1f).askFocus(parts).padding(vertical = 8.dp).semantics { contentDescription = hint },
        textStyle = style.copy(color = c.onSurface), cursorBrush = SolidColor(c.now), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { parts.onSend() }, lineLimits = TextFieldLineLimits.MultiLine(1, 5),
        decorator = { inner ->
            Box {
                if (state.field.text.isEmpty()) AppStyledText(hint, style, Modifier.clearAndSetSemantics {}, c.secondaryText, maxLines = 1)
                inner()
            }
        })
    parts.talk?.let { RoundButton(Color.Transparent, it.onClick) { NothingSymbol(UiSymbol.Mic, it.label, Modifier.size(20.dp), c.onSurface) } }
    val stop = parts.onStop
    when {
        stop != null -> RoundButton(c.raised, stop) { Box(Modifier.size(13.dp).background(c.onRaised, RoundedCornerShape(2.dp)).semantics { contentDescription = words.stop }) }
        state.field.text.isNotBlank() -> RoundButton(c.selected, parts.onSend) { NothingSymbol(UiSymbol.Send, words.send, Modifier.size(20.dp), c.onSelected) }
        else -> RoundButton(c.raised, state::close) { NothingSymbol(UiSymbol.Close, words.close, Modifier.size(20.dp), c.onRaised) }
    }
}

@Composable
private fun BackRow(label: String, onBack: () -> Unit) = FieldRow(Modifier.clickable(role = Role.Button, onClick = onBack)) {
    val c = Modemade.tokens.colors
    AppStyledText(label, Modemade.tokens.typography.rowTitle, Modifier.weight(1f), c.secondaryText)
    Box(Modifier.size(48.dp).background(c.raised, CircleShape), Alignment.Center) { NothingSymbol(UiSymbol.Close, null, Modifier.size(20.dp), c.onRaised) }
}

@Composable
internal fun NothingQuestion(text: String, attachments: List<AskAttachment>, modifier: Modifier) = Column(modifier, Arrangement.spacedBy(12.dp)) {
    if (attachments.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { for (attachment in attachments) Attachment(attachment) }
    AppStyledText(text, serif(26, 32), Modifier.semantics { heading() })
}

/** The magnifier of an empty search, with a band of light going over it. */
@Composable
internal fun NothingSearching(title: String, detail: String?, modifier: Modifier) = Column(modifier.fillMaxWidth().padding(top = 26.dp, bottom = 8.dp)) {
    val c = Modemade.tokens.colors
    val band = rememberWavePhase(true)
    Canvas(Modifier.align(Alignment.CenterHorizontally).size(272.dp, 208.dp).clearAndSetSemantics {}) {
        val pitch = 16.dp.toPx()
        val from = band.floatValue * (MagnifierDots[0].length + 10) - 5
        MagnifierDots.forEachIndexed { row, line ->
            line.forEachIndexed { column, dot ->
                val part = dot == '#'
                val lit = part && abs(column - (row - MagnifierDots.size / 2f) * 0.45f - from) < 1.7f
                drawCircle(if (lit) c.onPage else if (part) c.outline else c.off, (if (lit) 5.5.dp else if (part) 4.5.dp else 2.4.dp).toPx(),
                    Offset((column + .5f) * pitch, (row + .5f) * pitch))
            }
        }
    }
    val type = Modemade.tokens.typography
    AppStyledText(title, type.rowTitle.copy(lineHeight = 23.sp, fontWeight = FontWeight.Medium),
        Modifier.padding(top = 24.dp).semantics { liveRegion = LiveRegionMode.Polite; progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate })
    AppStyledText(detail.orEmpty(), type.supporting, Modifier.padding(top = 2.dp).semantics { hideFromAccessibility() }, c.secondaryText, maxLines = 1)
}

@Composable
internal fun NothingWorking(title: String, detail: String?, found: String, count: Int, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    Row(modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(16.dp)).background(c.surface).heightIn(min = 64.dp).padding(horizontal = 18.dp, vertical = 10.dp),
        Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        NothingBusyMark(Modifier, null, null, 20.dp, Color.Unspecified)
        Column(Modifier.weight(1f), Arrangement.spacedBy(1.dp)) {
            AppStyledText(title, type.body.copy(lineHeight = 21.sp), Modifier.semantics { liveRegion = LiveRegionMode.Polite; progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate })
            if (detail != null) AppStyledText(detail, type.supporting, color = c.secondaryText, maxLines = 1)
        }
        AppStyledText(twoFigures(count), type.readout.copy(fontSize = 28.sp, lineHeight = 32.sp, letterSpacing = (-1).sp), Modifier.clearAndSetSemantics { contentDescription = found }, maxLines = 1)
    }
}

/** Counts keep their width as they grow. */
internal fun twoFigures(count: Int) = count.toString().padStart(2, '0')
