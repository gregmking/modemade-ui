package com.gregmking.modemade.design.material

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.gregmking.modemade.design.api.*
import kotlin.math.roundToInt

private val Corner = 28.dp
private val WidestSheet = 640.dp

internal val ColorScheme.isDark get() = surface.luminance() < 0.5f

/** What floats on the sheet or over another app. */
internal val ColorScheme.card get() = if (isDark) surfaceContainerHigh else surfaceContainerLowest

@Composable
internal fun flex(size: Int, line: Int, weight: FontWeight = FontWeight.Normal): TextStyle =
    MaterialTheme.typography.bodyLarge.copy(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = 0.sp)

/** One surface: the box a question is typed in stretches into the sheet its answer comes in. */
@Composable
internal fun MaterialAskOverlay(state: AppAskState, parts: AskParts, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val growth = animateFloatAsState(if (parts.isAsking) 0f else 1f, MaterialMotion.surface(), label = "growth")
    val grown by remember { derivedStateOf { growth.value > 0.5f } }
    val whole by remember { derivedStateOf { growth.value >= 1f } }
    val empty by remember { derivedStateOf { growth.value <= 0f } }
    // Still to be seen while the sheet becomes the box again.
    val shown = remember { mutableStateOf(parts) }
    if (!parts.isAsking) SideEffect { shown.value = parts }
    val pull = parts.pull
    val scrim = if (scheme.isDark) Color.Black.copy(alpha = 0.52f) else Color(0x6B14141C)
    CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
        Box(modifier.fillMaxSize()) {
            Box(Modifier.matchParentSize()
                .drawBehind { drawRect(scrim, alpha = state.entrance.coerceIn(0f, 1f) * (1 - pull.distance / pull.height).coerceIn(0f, 1f)) }
                .clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClick = parts.onOutside)
                .semantics { contentDescription = parts.words.close })
            val bottom = WindowInsets.ime.union(WindowInsets.navigationBars)
            val top = WindowInsets.statusBars
            val sides = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
            Layout(content = {
                Box(Modifier.layoutId(Part.Above).graphicsLayer { alpha = (1 - growth.value * 3).coerceIn(0f, 1f) }) {
                    if (!grown) Above(parts)
                }
                Layout(content = {
                    if (!whole) AskBox(state.field, parts, Modifier.layoutId(Part.Ask).graphicsLayer { alpha = (1 - growth.value * 3).coerceIn(0f, 1f) })
                    if (!empty) Sheet(state.field, if (parts.isAsking) shown.value else parts, Modifier.layoutId(Part.Sheet).graphicsLayer { alpha = (growth.value * 2 - 0.6f).coerceIn(0f, 1f) })
                }, modifier = Modifier.layoutId(Part.Surface)
                    .graphicsLayer {
                        val at = growth.value.coerceIn(0f, 1f)
                        val foot = lerp(Corner, 0.dp, at)
                        shape = RoundedCornerShape(Corner, Corner, foot, foot)
                        clip = true
                        shadowElevation = 12.dp.toPx() * (1 - at)
                    }
                    .drawBehind { drawRect(lerp(scheme.card, scheme.surfaceContainerLow, growth.value.coerceIn(0f, 1f))) }
                    .holdsTouches(),
                ) { children, constraints ->
                    // The two shapes to go between: as wide as can be, and the box as high as its text makes it.
                    val at = growth.value.coerceAtLeast(0f)
                    val margin = 8.dp.roundToPx()
                    val sheet = children.find { it.layoutId == Part.Sheet }?.measure(Constraints.fixed(constraints.maxWidth, constraints.maxHeight))
                    val ask = children.find { it.layoutId == Part.Ask }?.measure(Constraints.fixedWidth(constraints.maxWidth - 2 * margin).copy(maxHeight = (constraints.maxHeight - bottom.getBottom(this)).coerceAtLeast(0)))
                    // The box is gone from here on, and its height no longer matters.
                    val from = ask?.height ?: constraints.maxHeight
                    val width = androidx.compose.ui.util.lerp(constraints.maxWidth - 2 * margin, constraints.maxWidth, at.coerceAtMost(1f))
                    val height = androidx.compose.ui.util.lerp(from, constraints.maxHeight, at).coerceIn(0, constraints.maxHeight)
                    layout(width, height) {
                        ask?.place((width - ask.width) / 2, 0)
                        sheet?.place((width - sheet.width) / 2, 0)
                    }
                }
            }, modifier = Modifier.fillMaxSize().windowInsetsPadding(sides).graphicsLayer {
                val away = pull.distance
                // A sheet drops off the screen. The box only slips away.
                if (!state.isOpen && !parts.isAsking) translationY = away + (pull.height - away) * (1 - state.entrance)
                else {
                    translationY = away + 64.dp.toPx() * (1 - state.entrance)
                    alpha = state.entrance.coerceIn(0f, 1f)
                }
            }) { children, constraints ->
                val at = growth.value.coerceIn(0f, 1f)
                val width = minOf(constraints.maxWidth, WidestSheet.roundToPx())
                val below = ((bottom.getBottom(this) + 8.dp.roundToPx()) * (1 - at)).roundToInt()
                val room = constraints.maxHeight - top.getTop(this)
                val full = (room - 48.dp.roundToPx()).coerceAtLeast(0)
                pull.height = full.toFloat().coerceAtLeast(1f)
                val surface = children.first { it.layoutId == Part.Surface }.measure(Constraints(maxWidth = width, maxHeight = full))
                val above = children.first { it.layoutId == Part.Above }.let {
                    // What the box leaves of the screen, for an alert that would need more.
                    val left = constraints.maxHeight - below - surface.height - 8.dp.roundToPx() - top.getTop(this)
                    it.measure(Constraints(maxWidth = width - 2 * 8.dp.roundToPx(), maxHeight = left.coerceAtLeast(0)))
                }
                layout(constraints.maxWidth, constraints.maxHeight) {
                    val y = constraints.maxHeight - below - surface.height
                    surface.place((constraints.maxWidth - surface.width) / 2, y)
                    above.place((constraints.maxWidth - above.width) / 2, y - 8.dp.roundToPx() - above.height)
                }
            }
            AskMenu(parts) { AddMenu(it) }
        }
    }
}

private enum class Part { Above, Surface, Ask, Sheet }

/** Over the box: what happens to an answer, or why there isn't one. */
@Composable
private fun Above(parts: AskParts) {
    val scheme = MaterialTheme.colorScheme
    val alert = parts.alert
    if (alert != null) Alert(alert)
    else Row(Modifier.shadow(6.dp, CircleShape).background(scheme.card).holdsTouches().heightIn(min = 36.dp).padding(start = 12.dp, end = 16.dp),
        Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        MaterialSymbol(UiSymbol.Shield, null, Modifier.size(18.dp), scheme.primary)
        Text(parts.words.note, color = scheme.onSurfaceVariant, style = flex(14, 20, FontWeight.Medium))
    }
}

@Composable
private fun Alert(alert: AskAlert) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(Corner)).background(scheme.card).holdsTouches()
        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp).semantics { liveRegion = LiveRegionMode.Assertive }) {
        // With little room the words scroll, and the button stays.
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            Text(alert.title, Modifier.semantics { heading() }, style = flex(20, 26, FontWeight.SemiBold))
            Text(alert.detail, Modifier.padding(top = 6.dp, bottom = 12.dp), color = scheme.onSurfaceVariant, style = flex(16, 23))
        }
        Button(alert.action.onClick, Modifier.align(Alignment.End), enabled = alert.action.enabled) { Text(alert.action.label, style = flex(14, 20, FontWeight.SemiBold)) }
    }
}

/** The menu behind the +. */
@Composable
private fun AddMenu(adding: AskAdding) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.widthIn(min = 200.dp, max = 300.dp).width(IntrinsicSize.Max).shadow(8.dp, RoundedCornerShape(20.dp)).background(scheme.card).holdsTouches().padding(vertical = 6.dp)) {
        for (item in adding.items) Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = item.onClick).heightIn(min = 52.dp).padding(start = 16.dp, end = 20.dp),
            Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            MaterialSymbol(item.symbol, null, Modifier.size(22.dp), scheme.onSurfaceVariant)
            Text(item.label, style = flex(16, 22))
        }
    }
}

@Composable
private fun AddButton(parts: AskParts) = parts.adding?.let {
    MaterialIconButton(UiSymbol.Add, it.label, parts.menu::open, Modifier.askMenuAnchor(parts.menu), true, null, false, Modifier)
}

@Composable
private fun TalkButton(parts: AskParts) = parts.talk?.let { MaterialIconButton(UiSymbol.Mic, it.label, it.onClick, Modifier, it.enabled, null, false, Modifier) }

@Composable
private fun Attachment(attachment: AskAttachment) = Row(Modifier.height(48.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(14.dp)).padding(start = 6.dp),
    verticalAlignment = Alignment.CenterVertically) {
    val scheme = MaterialTheme.colorScheme
    val picture = Modifier.size(30.dp, 36.dp).clip(RoundedCornerShape(7.dp))
    val preview = attachment.preview
    if (preview != null) Image(preview, null, picture, contentScale = ContentScale.Crop)
    else Box(picture.background(scheme.card), Alignment.Center) { MaterialSymbol(UiSymbol.File, null, Modifier.size(20.dp), scheme.onSurfaceVariant) }
    val remove = attachment.remove
    Text(attachment.label, Modifier.padding(start = 9.dp, end = if (remove == null) 14.dp else 0.dp).widthIn(max = 180.dp).weight(1f, fill = false),
        color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, style = flex(14, 20, FontWeight.Medium))
    if (remove != null) Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = remove.onClick), Alignment.Center) {
        MaterialSymbol(UiSymbol.Close, remove.label, Modifier.size(18.dp), scheme.onSurfaceVariant)
    }
}

/** What goes along, and with an [offer] what still could. */
@Composable
private fun Attachments(parts: AskParts, offer: AskAddition?, modifier: Modifier) {
    if (parts.attachments.isEmpty() && offer == null) return
    val scheme = MaterialTheme.colorScheme
    FlowRow(modifier, Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (attachment in parts.attachments) Attachment(attachment)
        if (offer != null) Row(Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, scheme.outline, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = offer.onClick).padding(start = 12.dp, end = 16.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            MaterialSymbol(offer.symbol, null, Modifier.size(18.dp), scheme.onSurfaceVariant)
            Text(offer.label, color = scheme.onSurface, style = flex(14, 20, FontWeight.Medium))
        }
    }
}

/** In place of the field while someone talks. */
@Composable
private fun Listening(field: TextFieldState, parts: AskParts, listening: AskListening, modifier: Modifier) = Column(modifier.padding(10.dp)) {
    val scheme = MaterialTheme.colorScheme
    val isEmpty = field.text.isEmpty()
    // The newest words stay in sight.
    Box(Modifier.weight(1f, fill = false).fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClickLabel = listening.stop.label, onClick = listening.stop.onClick).heightIn(min = 48.dp, max = with(LocalDensity.current) { (28 * 6).sp.toDp() } + 20.dp)
        .verticalScroll(rememberScrollState(), reverseScrolling = true).padding(horizontal = 12.dp, vertical = 10.dp)) {
        Text(if (isEmpty) listening.hint else field.text.toString(), color = if (isEmpty) scheme.onSurfaceVariant else scheme.onSurface, style = flex(20, 28))
    }
    Attachments(parts, listening.offer, Modifier.padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 4.dp))
    Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Text(listening.title, color = scheme.primary, style = flex(14, 20, FontWeight.SemiBold))
        MaterialLevelMeter(listening.level, listening.isOn && !listening.isEnding, Modifier.weight(1f).clearAndSetSemantics {}, 28.dp, scheme.primary)
    }
    val ready = !isEmpty && !listening.isEnding && parts.onStop == null
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
        Wide(listening.stop.label, scheme.secondaryContainer, scheme.onSecondaryContainer, true, listening.stop.onClick, Modifier.weight(1f)) { StopMark(it) }
        Wide(parts.words.send, if (ready) scheme.primary else scheme.surfaceContainerHighest, if (ready) scheme.onPrimary else scheme.onSurfaceVariant, ready, parts.onSend, Modifier.weight(2f)) {
            MaterialSymbol(UiSymbol.Send, null, Modifier.size(22.dp), it)
        }
    }
}

@Composable
private fun StopMark(ink: Color) = Box(Modifier.size(14.dp).background(ink, RoundedCornerShape(4.dp)))

@Composable
private fun Wide(label: String, fill: Color, ink: Color, enabled: Boolean, onClick: () -> Unit, modifier: Modifier, mark: @Composable (Color) -> Unit) = Row(
    modifier.heightIn(min = 56.dp).clip(CircleShape).background(fill).clickable(enabled, role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
    Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
) {
    mark(ink)
    Text(label, Modifier.weight(1f, fill = false), color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis, style = flex(16, 22, FontWeight.Medium))
}

/** In place of the field while an answer is read aloud. */
@Composable
private fun Reading(reading: AskReading) = Floating {
    val scheme = MaterialTheme.colorScheme
    Bar(Modifier.padding(start = 20.dp, end = 6.dp), 14.dp) {
        Text(reading.title, color = scheme.primary, style = flex(14, 20, FontWeight.SemiBold))
        MaterialLevelMeter(reading.level, true, Modifier.weight(1f).clearAndSetSemantics {}, 28.dp, scheme.primary)
        Row(Modifier.heightIn(min = 48.dp).clip(CircleShape).background(scheme.secondaryContainer).clickable(role = Role.Button, onClick = reading.stop.onClick).padding(start = 16.dp, end = 18.dp),
            Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            StopMark(scheme.onSecondaryContainer)
            Text(reading.stop.label, color = scheme.onSecondaryContainer, style = flex(15, 20, FontWeight.Medium))
        }
    }
}

@Composable
private fun AskBox(field: TextFieldState, parts: AskParts, modifier: Modifier) = parts.listening?.let { Listening(field, parts, it, modifier) } ?: Column(modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
    AskField(field, parts.words.hint, parts.onSend, flex(18, 26), 6,
        Modifier.weight(1f, fill = false).askFocus(parts).fillMaxWidth().heightIn(min = 48.dp).padding(start = 14.dp, end = 14.dp, top = 11.dp, bottom = 4.dp))
    Attachments(parts, null, Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        AddButton(parts)
        MaterialIconButton(UiSymbol.Settings, parts.words.settings, parts.onSettings, Modifier, true, null, false, Modifier)
        Spacer(Modifier.weight(1f))
        TalkButton(parts)
        EndButton(field, parts, DpSize(60.dp, 48.dp), 40.dp)
    }
}

@Composable
private fun AskField(field: TextFieldState, hint: String, onSend: () -> Unit, style: TextStyle, lines: Int, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    BasicTextField(field, modifier.semantics { contentDescription = hint }, textStyle = style.copy(color = scheme.onSurface), cursorBrush = SolidColor(scheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), onKeyboardAction = { onSend() }, lineLimits = TextFieldLineLimits.MultiLine(1, lines),
        decorator = { inner ->
            Box {
                if (field.text.isEmpty()) Text(hint, Modifier.clearAndSetSemantics {}, color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, style = style)
                inner()
            }
        })
}

@Composable
private fun Sheet(field: TextFieldState, parts: AskParts, modifier: Modifier) = Column(modifier.fillMaxSize()) {
    val scheme = MaterialTheme.colorScheme
    val words = parts.words
    Column(Modifier.fillMaxWidth().handle(parts.pull)) {
        Box(Modifier.fillMaxWidth().height(24.dp), Alignment.Center) { Box(Modifier.size(32.dp, 4.dp).background(scheme.outlineVariant, CircleShape)) }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            val back = parts.onBack
            if (back != null) MaterialIconButton(UiSymbol.Back, words.back, back, Modifier, true, null, false, Modifier)
            else {
                Spacer(Modifier.weight(1f))
                MaterialIconButton(UiSymbol.Edit, words.new, parts.onNew, Modifier, true, null, false, Modifier)
                MaterialIconButton(UiSymbol.Close, words.close, parts.onOutside, Modifier, true, null, false, Modifier)
            }
        }
    }
    val asks = parts.onBack == null
    var foot by remember { mutableIntStateOf(0) }
    Box(Modifier.weight(1f).fillMaxWidth()) {
        // First, though it is on top: the text is as long as this needs from the start, or a place kept at its end would be cut back.
        if (asks) Column(Modifier.zIndex(1f).align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { foot = it.height }
            .background(Brush.verticalGradient(0f to scheme.surfaceContainerLow.copy(alpha = 0f), 0.38f to scheme.surfaceContainerLow))
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars).only(WindowInsetsSides.Bottom))
            .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 8.dp), Arrangement.spacedBy(8.dp)) {
            parts.alert?.let { Box(Modifier.weight(1f, fill = false)) { Alert(it) } }
            val reading = parts.reading
            val listening = parts.listening
            if (listening != null) Listening(field, parts, listening, Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(Corner)).background(scheme.card).holdsTouches())
            else if (reading != null) Reading(reading)
            else FollowUp(field, parts)
        }
        Column(Modifier.fillMaxSize().nestedScroll(parts.pull.scrolling).verticalScroll(parts.scroll)
            .padding(horizontal = 20.dp)) {
            parts.sheet?.invoke(this)
            // Its end can be read above the field, wherever the keyboard has put that.
            if (asks) Spacer(Modifier.layout { gap, _ -> gap.measure(Constraints.fixedHeight(foot + 12.dp.roundToPx())).run { layout(width, height) { place(0, 0) } } })
            else Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars.add(WindowInsets(bottom = 24.dp))))
        }
    }
}

@Composable
private fun Bar(modifier: Modifier, gap: Dp, content: @Composable RowScope.() -> Unit) = Row(modifier.fillMaxWidth().heightIn(min = 60.dp), Arrangement.spacedBy(gap), Alignment.CenterVertically, content)

/** What the bar at the foot of the sheet lies on. */
@Composable
private fun Floating(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(30.dp)).background(MaterialTheme.colorScheme.card).holdsTouches(), content = content)

@Composable
private fun FollowUp(field: TextFieldState, parts: AskParts) = Floating {
    Attachments(parts, null, Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp))
    Bar(Modifier.padding(start = if (parts.adding == null) 20.dp else 6.dp, end = 6.dp), 0.dp) {
        AddButton(parts)
        AskField(field, parts.words.followUpHint, parts.onSend, flex(16, 22), 4, Modifier.weight(1f).askFocus(parts).padding(vertical = 13.dp))
        if (parts.talk == null) Spacer(Modifier.width(8.dp)) else TalkButton(parts)
        EndButton(field, parts, DpSize(48.dp, 48.dp), 48.dp)
    }
}

/** Sends, or stops what is going on. [size] can be touched, and [height] of it is drawn. */
@Composable
private fun EndButton(field: TextFieldState, parts: AskParts, size: DpSize, height: Dp) {
    val scheme = MaterialTheme.colorScheme
    val stop = parts.onStop
    val ready = field.text.isNotBlank()
    val fill by animateColorAsState(if (stop != null) scheme.primaryContainer else if (ready) scheme.primary else scheme.surfaceContainerHighest, MaterialMotion.color(), label = "end")
    val ink by animateColorAsState(if (ready) scheme.onPrimary else scheme.onSurfaceVariant, MaterialMotion.color(), label = "end ink")
    Box(Modifier.size(size).clip(CircleShape).clickable(stop != null || ready, role = Role.Button, onClick = stop ?: parts.onSend), Alignment.Center) {
        Box(Modifier.size(size.width, height).background(fill, CircleShape), Alignment.Center) {
            if (stop != null) Box(Modifier.size(14.dp).background(scheme.onPrimaryContainer, RoundedCornerShape(4.dp)).semantics { contentDescription = parts.words.stop })
            else MaterialSymbol(UiSymbol.Send, parts.words.send, Modifier.size(24.dp), ink)
        }
    }
}

@Composable
internal fun MaterialQuestion(text: String, attachments: List<AskAttachment>, modifier: Modifier) = Column(modifier.fillMaxWidth().padding(top = 4.dp, bottom = 20.dp), Arrangement.spacedBy(6.dp), Alignment.End) {
    val scheme = MaterialTheme.colorScheme
    if (attachments.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End), verticalArrangement = Arrangement.spacedBy(6.dp)) { for (attachment in attachments) Attachment(attachment) }
    Text(text, Modifier.widthIn(max = 270.dp).background(scheme.secondaryContainer, RoundedCornerShape(24.dp, 24.dp, 6.dp, 24.dp))
        .padding(horizontal = 18.dp, vertical = 12.dp).semantics { heading() }, color = scheme.onSecondaryContainer, style = flex(16, 22, FontWeight.Medium))
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Morph(size: Dp) = Box(Modifier.clearAndSetSemantics {}) {
    ContainedLoadingIndicator(Modifier.size(size), containerColor = MaterialTheme.colorScheme.primaryContainer, indicatorColor = MaterialTheme.colorScheme.primary)
}

@Composable
internal fun MaterialSearching(title: String, detail: String?, modifier: Modifier) =
    Column(modifier.fillMaxWidth().padding(top = 56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Morph(96.dp)
        Text(title, Modifier.padding(top = 24.dp).semantics { liveRegion = LiveRegionMode.Polite; progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
            textAlign = TextAlign.Center, style = flex(20, 26, FontWeight.SemiBold))
        // Kept when there is nothing to name yet, so the words above don't jump.
        Text(detail.orEmpty(), Modifier.padding(top = 6.dp).semantics { hideFromAccessibility() }, textAlign = TextAlign.Center,
            maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = flex(14, 20))
    }

@Composable
internal fun MaterialWorking(title: String, detail: String?, found: String, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(top = 12.dp).background(scheme.card, RoundedCornerShape(24.dp)).padding(horizontal = 14.dp, vertical = 9.dp),
        Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Morph(41.dp)
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(title, Modifier.semantics { liveRegion = LiveRegionMode.Polite; progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }, style = flex(16, 21, FontWeight.SemiBold))
            Text(if (detail == null) found else "$found. $detail", color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, style = flex(14, 19))
        }
    }
}
