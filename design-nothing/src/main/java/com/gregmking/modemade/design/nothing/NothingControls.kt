package com.gregmking.modemade.design.nothing

import androidx.compose.ui.draw.alpha
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import kotlin.math.abs
import com.gregmking.modemade.design.api.*

@Composable
internal fun NothingText(text: String, modifier: Modifier = Modifier, role: TextRole = TextRole.Body,
    tone: TextTone = TextTone.Content, maxLines: Int = Int.MAX_VALUE, align: TextAlign? = null,
    matchRanges: List<IntRange> = emptyList(), highlightAccent: Boolean = true) {
    val t = Modemade.tokens.typography
    val c = Modemade.tokens.colors
    val style = when(role) {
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
    val requested = when(tone) {
        TextTone.Content -> LocalNothingInk.current
        TextTone.Secondary -> c.secondaryText
        TextTone.Accent -> c.accent
        TextTone.Error -> c.error
    }
    val color = contrastingInk(requested, LocalNothingFill.current, LocalNothingInk.current)
    val resolvedStyle = style.copy(color = color, textAlign = align ?: style.textAlign)
    if (matchRanges.isEmpty()) BasicText(text, modifier, resolvedStyle, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    else {
        // A match is bold and in full ink; the words around it can be quieter.
        val emphasis = contrastingInk(if (highlightAccent) LocalNothingInk.current else color, LocalNothingFill.current, color)
        BasicText(highlightedMatches(text, matchRanges, emphasis), modifier, resolvedStyle, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

/** Focus/press states remain explicit without Material ripple or system theme dependency. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun NothingClickable(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    shape: Shape = CircleShape, fill: Color = Color.Transparent, ink: Color = LocalNothingInk.current,
    description: String? = null, onLongClick: (() -> Unit)? = null, clickLabel: String? = null,
    longClickLabel: String? = null, event: UiHaptic = UiHaptic.Select, content: UiSlot) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val haptic = rememberUiHaptics()
    val colors = Modemade.tokens.colors
    val background = if (fill == Color.Transparent) LocalNothingFill.current else fill
    val baseInk = contrastingInk(if(enabled) ink else colors.secondaryText, background, LocalNothingInk.current)
    Box(modifier.defaultMinSize(48.dp,48.dp).clip(shape).background(fill)
        .then(if(pressed && enabled) Modifier.background(baseInk.copy(alpha=.12f)) else Modifier)
        .then(if(focused && enabled) Modifier.border(2.dp, baseInk, shape) else Modifier)
        .combinedClickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button, onClickLabel = clickLabel,
            onClick = { haptic(event); onClick() }, onLongClickLabel = longClickLabel, onLongClick = onLongClick)
        .then(if(description != null) Modifier.semantics { contentDescription = description } else Modifier),
        contentAlignment=Alignment.Center) {
        CompositionLocalProvider(LocalNothingInk provides baseInk, LocalNothingFill provides background, content = content)
    }
}
@Composable
internal fun NothingAction(action: LabeledAction, fallback: UiSymbol? = null,
    modifier: Modifier = Modifier, enabled: Boolean = true, filled: Boolean = false) {
    val c=Modemade.tokens.colors
    NothingClickable(action.onClick,modifier,enabled&&action.enabled,
        fill=if(filled) c.selected else Color.Transparent, ink=if(filled) c.onSelected else LocalNothingInk.current,
        description=action.label) {
        val icon=action.icon
        if(icon != null) icon()
        else if(fallback != null) NothingSymbol(fallback)
        else NothingText(action.label,Modifier.padding(horizontal=12.dp),TextRole.Label,align=TextAlign.Center)
    }
}
@Composable
internal fun NothingButton(label: String, onClick:()->Unit, modifier:Modifier, kind:ButtonKind, enabled:Boolean) {
    val c=Modemade.tokens.colors
    val fill=when(kind){ButtonKind.Primary -> if(enabled)c.selected else c.raised;ButtonKind.Secondary -> c.raised;ButtonKind.Text -> Color.Transparent}
    val ink=when {
        kind==ButtonKind.Text -> LocalNothingInk.current
        kind==ButtonKind.Primary&&enabled -> c.onSelected
        else -> c.onSurface
    }
    NothingClickable(onClick,modifier,enabled,fill=fill,ink=ink) {
        NothingText(label,Modifier.padding(horizontal=20.dp,vertical=12.dp),TextRole.Label,align=TextAlign.Center)
    }
}
@Composable
internal fun NothingToggle(label:String,checked:Boolean,onCheckedChange:(Boolean)->Unit,modifier:Modifier,detail:String?,enabled:Boolean,leading:UiSlot?,inGroup:Boolean) {
    val c=Modemade.tokens.colors
    val source=remember { MutableInteractionSource() }
    val focus by source.collectIsFocusedAsState()
    val press by source.collectIsPressedAsState()
    val haptic=rememberUiHaptics()
    // A row in a group is already cut to its place in it.
    val shape=RoundedCornerShape(if(inGroup)Modemade.tokens.shapes.groupInner else 12.dp)
    Row(modifier.fillMaxWidth().heightIn(min=52.dp).then(if(inGroup)Modifier else Modifier.clip(shape))
        .then(if(focus) Modifier.border(2.dp,c.onPage,shape) else Modifier)
        .then(if(press&&enabled)Modifier.background(c.onPage.copy(alpha=.08f))else Modifier)
        .toggleable(checked,interactionSource=source,indication=null,enabled=enabled,role=Role.Switch){
            haptic(UiHaptic.Select); onCheckedChange(it)
        }.padding(horizontal=if(inGroup)Modemade.tokens.spacing.rowInset else 16.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(if(leading!=null)Modemade.tokens.spacing.iconGap else 16.dp)) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            NothingText(label,role=TextRole.RowTitle,tone=if(enabled)TextTone.Content else TextTone.Secondary)
            detail?.let { NothingText(it,role=TextRole.Supporting,tone=TextTone.Secondary) }
        }
        NothingSwitch(checked,null,Modifier,enabled)
    }
}
/** The one switch. The thumb slides; [onCheckedChange] is null inside a row that toggles as a whole. */
@Composable
internal fun NothingSwitch(checked:Boolean,onCheckedChange:((Boolean)->Unit)?,modifier:Modifier,enabled:Boolean) {
    val c=Modemade.tokens.colors
    val haptic=rememberUiHaptics()
    val fill by animateColorAsState(if(checked&&enabled)c.accent else c.outline,label="nothing-switch")
    val at by animateFloatAsState(if(checked)1f else -1f,Modemade.tokens.motion.componentSpec,label="nothing-thumb")
    val source=remember{MutableInteractionSource()}
    val focus by source.collectIsFocusedAsState()
    Box(modifier.then(if(onCheckedChange!=null)Modifier.sizeIn(minWidth=52.dp,minHeight=48.dp).toggleable(checked,interactionSource=source,
        indication=null,enabled=enabled,role=Role.Switch){haptic(UiHaptic.Select);onCheckedChange(it)} else Modifier),contentAlignment=Alignment.Center) {
        Box(Modifier.alpha(if(enabled)1f else .5f).size(40.dp,28.dp).clip(CircleShape).background(fill)
            .then(if(focus)Modifier.border(2.dp,c.onPage,CircleShape)else Modifier).padding(2.dp),contentAlignment=androidx.compose.ui.BiasAlignment(at.coerceIn(-1f,1f),0f)) {
            Box(Modifier.size(24.dp).background(if(checked&&enabled)c.onAccent else c.surface,CircleShape))
        }
    }
}
/** One capsule for all of them, with the chosen one filled in. */
@Composable
internal fun NothingChoice(options:List<Choice>,selectedIndex:Int,onSelect:(Int)->Unit,modifier:Modifier) {
    if(options.isEmpty())return
    val c=Modemade.tokens.colors
    val haptic=rememberUiHaptics()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val stacked=maxWidth < 72.dp*options.size || (androidx.compose.ui.platform.LocalDensity.current.fontScale>=1.5f && options.any{!it.iconOnly})
        val items: @Composable (Boolean)->Unit = { vertical ->
            options.forEachIndexed { i, option ->
                val selected=i==selectedIndex
                val source=remember { MutableInteractionSource() }
                val focus by source.collectIsFocusedAsState()
                val pressed by source.collectIsPressedAsState()
                val fill=if(selected)c.selected else Color.Transparent
                val ink=if(selected)c.onSelected else c.onSurface
                // Width is provided by the parent or wraps in a single column; labels never disappear.
                Box(Modifier.then(if(vertical)Modifier.fillMaxWidth() else Modifier.width((maxWidth-6.dp)/options.size))
                    .heightIn(min=48.dp).clip(CircleShape).background(fill)
                    .then(if(focus) Modifier.border(2.dp,ink,CircleShape) else Modifier)
                    .then(if(pressed) Modifier.background(ink.copy(alpha=.12f)) else Modifier)
                    .selectable(selected,source,null,role=Role.RadioButton,onClick={if(!selected){haptic(UiHaptic.Select);onSelect(i)}})
                    .semantics { if(option.iconOnly) contentDescription=option.label }
                    .padding(horizontal=8.dp,vertical=8.dp),contentAlignment=Alignment.Center) {
                    CompositionLocalProvider(LocalNothingInk provides ink, LocalNothingFill provides if(selected)c.selected else c.raised) {
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                            option.icon?.invoke()
                            if(!option.iconOnly||option.icon==null) NothingText(option.label,role=TextRole.Label,align=TextAlign.Center)
                        }
                    }
                }
            }
        }
        val track=Modifier.clip(RoundedCornerShape(27.dp)).background(c.raised).padding(3.dp).selectableGroup()
        if(stacked)Column(track){items(true)} else Row(track){items(false)}
    }
}
@Composable
internal fun NothingActionPair(primary:LabeledAction,secondary:LabeledAction?,modifier:Modifier) {
    val c=Modemade.tokens.colors
    @Composable fun Action(action:LabeledAction,main:Boolean,m:Modifier) {
        NothingClickable(action.onClick,m,action.enabled,fill=if(main&&action.enabled)c.selected else c.raised,
            ink=if(main&&action.enabled)c.onSelected else c.onSurface) {
            // Two words side by side need no pictures.
            Box(Modifier.heightIn(min=52.dp).padding(horizontal=14.dp,vertical=12.dp),contentAlignment=Alignment.Center) {
                AppStyledText(action.label,Modemade.tokens.typography.body.copy(fontSize=16.sp,lineHeight=22.sp,fontWeight=FontWeight.SemiBold),
                    color=if(main&&action.enabled)c.onSelected else if(action.enabled)c.onSurface else c.secondaryText,align=TextAlign.Center)
            }
        }
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if(secondary==null)Action(primary,true,Modifier.fillMaxWidth())
        else if(maxWidth<300.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale>=1.5f)
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Action(primary,true,Modifier.fillMaxWidth());Action(secondary,false,Modifier.fillMaxWidth())}
        else Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Action(primary,true,Modifier.weight(1f));Action(secondary,false,Modifier.weight(1f))}
    }
}
@Composable
internal fun NothingDialog(title:String,message:String,confirmLabel:String,dismissLabel:String,onConfirm:()->Unit,onDismiss:()->Unit) {
    val c=Modemade.tokens.colors
    Dialog(onDismissRequest=onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface)
            .verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
            NothingText(title,role=TextRole.Headline)
            NothingText(message,tone=TextTone.Secondary)
            NothingActionPair(LabeledAction(confirmLabel,onConfirm),LabeledAction(dismissLabel,onDismiss),Modifier)
        }
    }
}
/** A small field of dots: a line at rest when there is nothing, an exclamation mark when something went wrong, and a band of light crossing it while working. */
@Composable
internal fun DotStatus(kind: StatusKind, modifier: Modifier = Modifier) {
    val c = Modemade.tokens.colors
    val band = if (kind == StatusKind.Loading) rememberWavePhase(true) else null
    Canvas(modifier.size(108.dp, 42.dp)) {
        val cols = 12
        val rows = 5
        val pitchX = size.width / cols
        val pitchY = size.height / rows
        for (row in 0 until rows) for (col in 0 until cols) {
            val center = Offset((col + .5f) * pitchX, (row + .5f) * pitchY)
            when (kind) {
                StatusKind.Loading -> {
                    val at = (band?.floatValue ?: 0f) * 17f - 4f // from wholly off one side to wholly off the other
                    val lit = abs(col - row * 0.45f - at) < 1.6f
                    drawCircle(if (lit) c.onPage else c.off, (if (lit) 2.5.dp else 1.2.dp).toPx(), center)
                }
                StatusKind.Error -> {
                    val isBang = (col == 5 || col == 6) && (row in 0..2 || row == 4)
                    val isRail = row == 2 && (col in 1..3 || col in 8..10)
                    val color = when {
                        isBang -> c.error
                        isRail -> c.secondaryText
                        else -> c.off
                    }
                    val radius = when {
                        isBang -> 2.7.dp
                        isRail -> 1.7.dp
                        else -> 1.05.dp
                    }
                    drawCircle(color, radius.toPx(), center)
                }
                StatusKind.Empty -> {
                    val horizon = row == 2 && col in 3..8
                    drawCircle(if (horizon) c.secondaryText else c.off, (if (horizon) 1.8.dp else 1.1.dp).toPx(), center)
                }
            }
        }
    }
}
@Composable
internal fun NothingStatus(kind:StatusKind,title:String,modifier:Modifier,detail:String?,action:LabeledAction?) {
    Column(modifier.fillMaxWidth().padding(24.dp).then(if(kind==StatusKind.Loading)Modifier.semantics{progressBarRangeInfo=ProgressBarRangeInfo.Indeterminate} else Modifier),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
        DotStatus(kind)
        NothingText(title,role=TextRole.Title,align=TextAlign.Center)
        detail?.let { NothingText(it,role=TextRole.Supporting,tone=TextTone.Secondary,align=TextAlign.Center) }
        action?.let { NothingButton(it.label,it.onClick,Modifier,ButtonKind.Secondary,it.enabled) }
    }
}
/** A plain sign with nothing behind it. One that is on has a round of its own and a dot, so color isn't the only sign. */
@Composable
internal fun NothingIconButton(symbol:UiSymbol,label:String,onClick:()->Unit,modifier:Modifier,enabled:Boolean,
    selected:Boolean?,symbolModifier:Modifier) {
    val c=Modemade.tokens.colors
    val haptic=rememberUiHaptics()
    val fill=if(selected==true)c.raised else Color.Transparent
    val ink=if(selected==true)c.onRaised else LocalNothingInk.current
    val source=remember{MutableInteractionSource()}
    val focus by source.collectIsFocusedAsState()
    val pressed by source.collectIsPressedAsState()
    val act={haptic(UiHaptic.Select);onClick()}
    val action=if(selected!=null)Modifier.toggleable(selected,source,null,enabled=enabled,role=Role.Checkbox,onValueChange={act()})
        else Modifier.clickable(source,null,enabled=enabled,role=Role.Button,onClick=act)
    Box(modifier.size(48.dp).alpha(if(enabled)1f else .38f).clip(CircleShape).background(fill)
        .then(if(pressed)Modifier.background(ink.copy(alpha=.12f))else Modifier)
        .then(if(focus)Modifier.border(2.dp,ink,CircleShape)else Modifier)
        .semantics{contentDescription=label}.then(action),contentAlignment=Alignment.Center) {
        NothingSymbol(symbol,null,symbolModifier.size(24.dp),ink)
        if(selected==true)Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(6.dp).background(c.onRaised,CircleShape))
    }
}
@Composable
internal fun NothingSteps(step:Int,count:Int,modifier:Modifier)=
    NothingText(stringResource(R.string.modemade_step,step,count),modifier.padding(end=Modemade.tokens.spacing.textInset),TextRole.Numeric)
