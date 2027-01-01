package com.gregmking.modemade.design.oneui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*

@Composable
internal fun OneUiText(text: String, modifier: Modifier = Modifier, role: TextRole = TextRole.Body, tone: TextTone = TextTone.Content,
    maxLines: Int = Int.MAX_VALUE, align: TextAlign? = null, matchRanges: List<IntRange> = emptyList()) {
    val t = Modemade.tokens.typography
    val c = Modemade.tokens.colors
    val style = when (role) {
        TextRole.Display -> t.display
        TextRole.Headline -> t.headline
        TextRole.Title -> t.title
        TextRole.Body -> t.body
        TextRole.Supporting -> t.supporting
        TextRole.Label -> t.label
        TextRole.Caption -> t.caption
        TextRole.Section -> t.section
        TextRole.Numeric -> t.numeric
        TextRole.RowTitle -> t.rowTitle
    }
    val fill = LocalOneUiFill.current
    val color = readable(when (tone) {
        TextTone.Content -> LocalOneUiInk.current
        TextTone.Secondary -> c.secondaryText
        TextTone.Accent -> c.accent
        TextTone.Error -> c.error
    }, fill)
    val resolved = style.copy(color = color, textAlign = align ?: style.textAlign)
    if (matchRanges.isEmpty()) BasicText(text, modifier, resolved, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    else BasicText(highlightedMatches(text, matchRanges, matchStyle(c.accent).let { it.copy(color = readable(c.accent, it.background.compositeOver(fill))) }), modifier, resolved, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
}

/** A quiet tint while pressed, and a ring for the keyboard. */
@Composable
internal fun OneUiClickable(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape = CircleShape,
    fill: Color = Color.Transparent, ink: Color = LocalOneUiInk.current, edge: Color? = null, description: String? = null,
    onLongClick: (() -> Unit)? = null, clickLabel: String? = null, longClickLabel: String? = null, event: UiHaptic = UiHaptic.Select, content: UiSlot) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val haptic = rememberUiHaptics()
    val background = if (fill == Color.Transparent) LocalOneUiFill.current else fill.compositeOver(LocalOneUiFill.current)
    val readableInk = readable(if (enabled) ink else Modemade.tokens.colors.secondaryText, background)
    Box(modifier.defaultMinSize(48.dp, 48.dp).clip(shape).background(fill)
        .then(if (edge != null) Modifier.border(1.dp, edge, shape) else Modifier)
        .then(if (pressed && enabled) Modifier.background(readableInk.copy(alpha = 0.1f)) else Modifier)
        .then(if (focused && enabled) Modifier.border(2.dp, readableInk, shape) else Modifier)
        .combinedClickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button, onClickLabel = clickLabel,
            onClick = { haptic(event); onClick() }, onLongClickLabel = longClickLabel, onLongClick = onLongClick)
        .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalOneUiInk provides readableInk, LocalOneUiFill provides background, content = content)
    }
}

/** A sign, or the action's name where it has none. */
@Composable
internal fun OneUiAction(action: LabeledAction, fallback: UiSymbol? = null, modifier: Modifier = Modifier, enabled: Boolean = true) =
    OneUiClickable(action.onClick, modifier, enabled && action.enabled, description = action.label) {
        val icon = action.icon
        if (icon != null) icon()
        else if (fallback != null) OneUiSymbol(fallback, modifier = Modifier.size(24.dp))
        else OneUiText(action.label, Modifier.padding(horizontal = 12.dp), TextRole.Label, align = TextAlign.Center)
    }

@Composable
internal fun OneUiButton(label: String, onClick: () -> Unit, modifier: Modifier, kind: ButtonKind, enabled: Boolean, icon: UiSlot? = null, hint: String? = null) {
    val c = Modemade.tokens.colors
    val main = kind == ButtonKind.Primary
    OneUiClickable(onClick, modifier, enabled,
        fill = if (main && enabled) c.accent else if (main) c.raised else if (kind == ButtonKind.Secondary) c.surface else Color.Transparent,
        ink = if (main && enabled) c.onAccent else if (kind == ButtonKind.Text) (if (LocalOneUiSeed.current == null) c.accent else LocalOneUiInk.current) else c.onSurface,
        edge = c.buttonEdge.takeIf { kind == ButtonKind.Secondary }, clickLabel = hint) {
        Row(Modifier.padding(horizontal = if (kind == ButtonKind.Text) 20.dp else 24.dp, vertical = 12.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            icon?.let { Box(Modifier.size(20.dp), Alignment.Center) { it() } }
            OneUiText(label, Modifier.weight(1f, fill = false), TextRole.Label, align = TextAlign.Center)
        }
    }
}

@Composable
internal fun OneUiToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier, detail: String?, enabled: Boolean,
    leading: UiSlot?, inGroup: Boolean) {
    val c = Modemade.tokens.colors
    val spacing = Modemade.tokens.spacing
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val pressed by source.collectIsPressedAsState()
    val haptic = rememberUiHaptics()
    val shape = RoundedCornerShape(if (inGroup) 0.dp else 20.dp)
    Row(modifier.fillMaxWidth().heightIn(min = 54.dp).then(if (inGroup) Modifier else Modifier.clip(shape))
        .then(if (focused) Modifier.border(2.dp, c.onPage, shape) else Modifier)
        .then(if (pressed && enabled) Modifier.background(c.onPage.copy(alpha = 0.08f)) else Modifier)
        .toggleable(checked, source, null, enabled, Role.Switch) { haptic(UiHaptic.Select); onCheckedChange(it) }
        .padding(horizontal = if (inGroup) spacing.rowInset else spacing.textInset, vertical = 14.dp),
        Arrangement.spacedBy(spacing.iconGap), Alignment.CenterVertically) {
        leading?.invoke()
        Column(Modifier.weight(1f), Arrangement.spacedBy(3.dp)) {
            OneUiText(label, role = TextRole.RowTitle, tone = if (enabled) TextTone.Content else TextTone.Secondary)
            detail?.let { OneUiText(it, role = TextRole.Supporting, tone = TextTone.Secondary) }
        }
        OneUiSwitch(checked, null, Modifier, enabled)
    }
}

/** [onCheckedChange] is null inside a row that toggles as a whole. */
@Composable
internal fun OneUiSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier, enabled: Boolean) {
    val c = Modemade.tokens.colors
    val haptic = rememberUiHaptics()
    val fill by animateColorAsState(if (checked) c.accent else c.track, eased(150), label = "switch")
    val at by animateFloatAsState(if (checked) 1f else -1f, eased(), label = "thumb")
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    Box(modifier.then(if (onCheckedChange == null) Modifier else Modifier.sizeIn(minWidth = 52.dp, minHeight = 48.dp)
        .toggleable(checked, source, null, enabled, Role.Switch) { haptic(UiHaptic.Select); onCheckedChange(it) }), Alignment.Center) {
        Box(Modifier.alpha(if (enabled) 1f else 0.5f).size(48.dp, 28.dp).clip(CircleShape).background(fill)
            .then(if (focused) Modifier.border(2.dp, c.onPage, CircleShape) else Modifier).padding(3.dp), BiasAlignment(at.coerceIn(-1f, 1f), 0f)) {
            Box(Modifier.size(22.dp).shadow(1.dp, CircleShape).background(Color.White, CircleShape))
        }
    }
}

/** One of a few, side by side in one capsule. */
@Composable
internal fun OneUiChoice(options: List<Choice>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    if (options.isEmpty()) return
    val c = Modemade.tokens.colors
    val haptic = rememberUiHaptics()
    // On the page it is a card, and on a card it is let into it.
    val trough = if (LocalOneUiFill.current == c.surface) c.trough else c.surface
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val style = Modemade.tokens.typography.label.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
        val measurer = rememberTextMeasurer()
        val room = with(LocalDensity.current) { ((maxWidth - 8.dp) / options.size - 16.dp).toPx() }
        // No word is cut in two to fit beside the others.
        val stacked = maxWidth < 72.dp * options.size || LocalDensity.current.fontScale >= 1.5f && options.any { !it.iconOnly } ||
            remember(options, room, style, measurer) { options.any { o -> o.icon == null && o.label.split(' ').any { measurer.measure(it, style).size.width > room } } }
        val items: @Composable (@Composable (Int) -> Modifier) -> Unit = { place ->
            options.forEachIndexed { i, option ->
                val selected = i == selectedIndex
                val source = remember { MutableInteractionSource() }
                val focused by source.collectIsFocusedAsState()
                val pressed by source.collectIsPressedAsState()
                val fill = if (selected) c.selected else Color.Transparent
                Box(place(i).heightIn(min = 48.dp).clip(CircleShape).background(fill)
                    .then(if (focused) Modifier.border(2.dp, c.onSurface, CircleShape) else Modifier)
                    .then(if (pressed) Modifier.background(c.onSurface.copy(alpha = 0.1f)) else Modifier)
                    .selectable(selected, source, null, role = Role.RadioButton) { if (!selected) { haptic(UiHaptic.Select); onSelect(i) } }
                    .semantics { if (option.iconOnly) contentDescription = option.label }
                    .padding(8.dp), Alignment.Center) {
                    val under = if (selected) c.selected else trough
                    CompositionLocalProvider(LocalOneUiInk provides if (selected) c.onSelected else readable(c.secondaryText, under), LocalOneUiFill provides under) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            option.icon?.invoke()
                            if (!option.iconOnly || option.icon == null) AppStyledText(option.label, style.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium), color = LocalOneUiInk.current, align = TextAlign.Center)
                        }
                    }
                }
            }
        }
        val capsule = Modifier.clip(RoundedCornerShape(28.dp)).background(trough).padding(4.dp).selectableGroup()
        if (stacked) Column(capsule) { items { Modifier.fillMaxWidth() } } else Row(capsule.fillMaxWidth()) { items { Modifier.weight(1f) } }
    }
}

@Composable
internal fun OneUiActionPair(primary: LabeledAction, secondary: LabeledAction?, modifier: Modifier) = BoxWithConstraints(modifier.fillMaxWidth()) {
    @Composable fun Action(action: LabeledAction, main: Boolean, place: Modifier) =
        OneUiButton(action.label, action.onClick, place, if (main) ButtonKind.Primary else ButtonKind.Secondary, action.enabled, action.icon, action.hint)
    if (secondary == null) Action(primary, true, Modifier.fillMaxWidth())
    else if (maxWidth < 300.dp || LocalDensity.current.fontScale >= 1.5f) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Action(primary, true, Modifier.fillMaxWidth())
        Action(secondary, false, Modifier.fillMaxWidth())
    } else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Action(primary, true, Modifier.weight(1f))
        Action(secondary, false, Modifier.weight(1f))
    }
}

@Composable
internal fun OneUiStatus(kind: StatusKind, title: String, modifier: Modifier, detail: String?, action: LabeledAction?) {
    if (kind == StatusKind.Loading) return OneUiLoading(title, modifier.fillMaxWidth().padding(vertical = 24.dp), detail, null, EmptyScene.Shows)
    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        OneUiText(title, role = if (kind == StatusKind.Error) TextRole.Title else TextRole.RowTitle, tone = if (kind == StatusKind.Error) TextTone.Content else TextTone.Secondary, align = TextAlign.Center)
        detail?.let { OneUiText(it, role = TextRole.Supporting, tone = TextTone.Secondary, align = TextAlign.Center) }
        action?.let { OneUiButton(it.label, it.onClick, Modifier.padding(top = 14.dp), ButtonKind.Secondary, it.enabled, it.icon) }
    }
}

/** A plain sign. One that is on is filled in behind, so that color isn't all that says so. */
@Composable
internal fun OneUiIconButton(symbol: UiSymbol, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, selected: Boolean?, symbolModifier: Modifier) {
    val c = Modemade.tokens.colors
    val haptic = rememberUiHaptics()
    // On a page lit by a cover it is a shade of that.
    val lit = LocalOneUiSeed.current != null
    val ink = if (selected == true && !lit) c.onSelected else LocalOneUiInk.current
    val on = if (lit) ink.copy(alpha = 0.18f) else c.selected
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val pressed by source.collectIsPressedAsState()
    val act = { haptic(UiHaptic.Select); onClick() }
    Box(modifier.size(48.dp).alpha(if (enabled) 1f else 0.4f).clip(CircleShape).background(if (selected == true) on else Color.Transparent)
        .then(if (pressed) Modifier.background(ink.copy(alpha = 0.1f)) else Modifier)
        .then(if (focused) Modifier.border(BorderStroke(2.dp, ink), CircleShape) else Modifier)
        .semantics { contentDescription = label }
        .then(if (selected != null) Modifier.toggleable(selected, source, null, enabled, Role.Checkbox) { act() }
            else Modifier.clickable(source, null, enabled, role = Role.Button, onClick = act)), Alignment.Center) {
        OneUiSymbol(symbol, null, symbolModifier.size(24.dp), ink)
    }
}

/** Signs side by side at the top of a page, as wide as they are. */
@Composable
internal fun OneUiIconGroup(actions: List<PlayerAction>, modifier: Modifier) = Row(modifier) {
    for (action in actions) OneUiIconButton(action.symbol, action.label, action.onClick, Modifier, action.enabled, action.checked, Modifier)
}

/** A short bar for every step, filled up to this one. */
@Composable
internal fun OneUiSteps(step: Int, count: Int, modifier: Modifier) {
    val c = Modemade.tokens.colors
    Row(modifier, Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
        for (i in 1..count) Box(Modifier.size(if (i == step) 20.dp else 8.dp, 8.dp).background(if (i <= step) c.accent else c.track, CircleShape))
    }
}
