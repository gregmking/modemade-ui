package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

@Composable
internal fun NothingMediaRow(title:String,modifier:Modifier,subtitle:String?,leading:UiSlot?,trailing:UiSlot?,
    selected:Boolean?,description:String?,enabled:Boolean,onClick:(()->Unit)?,onLongClick:(()->Unit)?,
    position:GroupPosition,artwork:UiSlot?,artworkSize:Dp,artworkShape:ArtworkShape,overline:String?,trailingText:String?,
    current:Boolean,playing:Boolean,liked:Boolean,swipeStart:LabeledAction?,swipeEnd:LabeledAction?,
    supportingContent:UiSlot?,interactionKey:Any?,titleMatchRanges:List<IntRange>,subtitleMatchRanges:List<IntRange>,
    onLongClickLabel:String?=null) {
    val c=Modemade.tokens.colors
    val tokens=Modemade.tokens
    // A menu names no places: its rows are cut by the group around them.
    val outer=if(LocalNothingGroup.current&&position.count==1)tokens.shapes.groupInner else tokens.shapes.groupOuter
    val top=if(position.index==0)outer else tokens.shapes.groupInner
    val bottom=if(position.index==position.count-1)outer else tokens.shapes.groupInner
    val shape=RoundedCornerShape(top,top,bottom,bottom)
    val rtl=LocalLayoutDirection.current==LayoutDirection.Rtl
    val latestStart by rememberUpdatedState(swipeStart)
    val latestEnd by rememberUpdatedState(swipeEnd)
    val latestEnabled by rememberUpdatedState(enabled)
    val latestKey by rememberUpdatedState(interactionKey)
    val haptic by rememberUpdatedState(rememberUiHaptics())
    val scope=rememberCoroutineScope()
    val spec=Modemade.tokens.motion.componentSpec
    val settle=remember(interactionKey){Animatable(0f)}
    var raw by remember(interactionKey){mutableFloatStateOf(0f)}
    var held by remember(interactionKey){mutableStateOf(false)}
    var sessionStart by remember(interactionKey){mutableStateOf<LabeledAction?>(null)}
    var sessionEnd by remember(interactionKey){mutableStateOf<LabeledAction?>(null)}
    fun actionFor(offset:Float)=if((offset>0f)!=rtl)sessionStart else sessionEnd
    fun shown()=if(held)raw else settle.value
    val actions=listOfNotNull(swipeStart,swipeEnd).filter{it.enabled}
    val velocity=rememberDragVelocity()
    var width by remember{mutableFloatStateOf(1f)}
    var leaving by remember(interactionKey){mutableStateOf(false)}
    val swipe=if(enabled&&actions.isNotEmpty())Modifier.onSizeChanged{width=it.width.toFloat().coerceAtLeast(1f)}.then(velocity.modifier).pointerInput(interactionKey,rtl,swipeStart?.enabled,swipeEnd?.enabled) {
        var fresh=0f
        var armed=false
        fun finish(commit:Boolean){
            val visible=shown()
            val action=actionFor(raw)
            val speed=if(commit)velocity.x else 0f
            val toward=sign(raw)
            val release=releaseOf(fresh,speed,800.dp.toPx())
            val fire=commit&&(armed&&release!=Release.FlungBack||release==Release.FlungOut)&&latestEnabled&&latestKey==interactionKey&&
                action?.enabled==true&&sign(fresh)==toward
            if(fire&&!armed)haptic(UiHaptic.Threshold)
            held=false;raw=0f;fresh=0f;armed=false
            if(fire&&action.removes) {
                leaving=true
                scope.launch(start=CoroutineStart.UNDISPATCHED) {
                    settle.snapTo(visible)
                    settle.animateTo(toward*width,tween(180),initialVelocity=speed)
                    // The list may have moved on meanwhile; only this item may be removed.
                    if(latestKey!=interactionKey)return@launch
                    (if((toward>0f)!=rtl)latestStart else latestEnd)?.takeIf{it.enabled&&it.removes}?.onClick()
                    // Normally the row is gone by now. If it was refused, bring it back.
                    delay(500)
                    leaving=false
                    settle.animateTo(0f,spec)
                }
                return
            }
            if(fire)action.onClick()
            scope.launch(start=CoroutineStart.UNDISPATCHED){settle.snapTo(visible);settle.animateTo(0f,spec,initialVelocity=speed)}
        }
        try {
            detectHorizontalDragGestures(onDragStart=start@{
                if(leaving)return@start
                sessionStart=latestStart;sessionEnd=latestEnd;raw=settle.value;fresh=0f;held=true;armed=false
                scope.launch(start=CoroutineStart.UNDISPATCHED){settle.stop()}
            },onHorizontalDrag=drag@{change,delta->
                change.consume()
                if(!held)return@drag
                raw+=delta;fresh+=delta
                if(actionFor(raw)?.enabled!=true)raw=0f
                val crossed=abs(fresh)>=64.dp.toPx()&&actionFor(fresh)?.enabled==true&&actionFor(fresh)==actionFor(raw)
                if(crossed&&!armed)haptic(UiHaptic.Threshold)
                armed=crossed
            },onDragEnd={if(held)finish(true)},onDragCancel={if(held)finish(false)})
        } finally {if(held)finish(false)}
    }else Modifier
    val fill=if(selected==true)c.raised else c.row
    val ink=if(selected==true)c.onRaised else c.onSurface
    Box(modifier.fillMaxWidth().clip(shape).then(swipe)) {
        // Which side shows, not how far: only a change of side recomposes the row during a drag.
        val side by remember(interactionKey){derivedStateOf{shown().let{if(abs(it)>1f)sign(it)else 0f}}}
        val action=if(side==0f)null else actionFor(side)
        if(action!=null) {
            val under=if(action.removes)c.error else c.selected
            Box(Modifier.matchParentSize().background(under).padding(horizontal=16.dp),
                contentAlignment=if(side>0)AbsoluteAlignment.CenterLeft else AbsoluteAlignment.CenterRight) {
                CompositionLocalProvider(LocalNothingInk provides contrastingInk(c.onSelected,under,c.page), LocalNothingFill provides under){action.icon?.invoke()?:NothingText(action.label,role=TextRole.Label)}
            }
        }
        val metadata=Modifier.semantics {
            selected?.let { this.selected=it }
            description?.let {stateDescription=it}
            if(enabled&&actions.isNotEmpty())customActions=actions.map{a->CustomAccessibilityAction(a.label){a.onClick();true}}
        }
        val rowContent:UiSlot = {
            Row(Modifier.fillMaxWidth().heightIn(min=if(artwork!=null)64.dp else 52.dp).padding(start=if(artwork!=null&&leading==null)12.dp else tokens.spacing.rowInset,end=tokens.spacing.rowInset).padding(vertical=if(artwork!=null)8.dp else 14.dp),
                horizontalArrangement=Arrangement.spacedBy(Modemade.tokens.spacing.iconGap),verticalAlignment=if(supportingContent==null)Alignment.CenterVertically else Alignment.Top) {
                leading?.invoke()
                artwork?.let{
                    Box(Modifier.size(artworkSize).clip(if(artworkShape==ArtworkShape.Circle)CircleShape else RoundedCornerShape(8.dp))) {
                        it()
                    }
                }
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                    val lines=rowLines(artwork!=null)
                    overline?.let{NothingText(it,role=TextRole.Caption,tone=TextTone.Secondary)}
                    NothingText(title,role=if(artwork!=null)TextRole.Body else TextRole.RowTitle,tone=if(!enabled)TextTone.Secondary else TextTone.Content,maxLines=lines,matchRanges=titleMatchRanges,highlightAccent=enabled)
                    subtitle?.let{NothingText(it,role=TextRole.Supporting,tone=TextTone.Secondary,maxLines=lines,matchRanges=subtitleMatchRanges,highlightAccent=enabled)}
                    supportingContent?.invoke()
                }
                if(liked)NothingSymbol(UiSymbol.LikeFilled,modifier=Modifier.size(18.dp),tint=c.secondaryText)
                trailingText?.let{NothingText(it,role=TextRole.Numeric,tone=if(current)TextTone.Content else TextTone.Secondary)}
                trailing?.invoke()
            }
        }
        Box(Modifier.fillMaxWidth().graphicsLayer{translationX=shown().let{if(leaving)it else it.coerceIn(-size.width/2,size.width/2)}}.background(fill)
            .drawBehind { if(current)drawNowMark(c.now,rtl) }) {
            CompositionLocalProvider(LocalNothingInk provides ink, LocalNothingFill provides fill) {
                if(onClick!=null)NothingClickable(onClick,metadata,enabled,shape,ink=ink,onLongClick=onLongClick,longClickLabel=onLongClickLabel,content=rowContent)
                else Box(metadata.fillMaxWidth().longOnlyClick(enabled, onLongClick, onLongClickLabel)) { rowContent() }
            }
        }
    }
}
/** At the edge of a card: this is the one playing. */
fun DrawScope.drawNowMark(color:Color,rtl:Boolean) {
    val wide=3.dp.toPx()
    drawRect(color,Offset(if(rtl)size.width-wide else 0f,size.height/2-10.dp.toPx()),Size(wide,20.dp.toPx()))
}
/** With no [titles], the cover is all there is, and its name shows on it while it is held. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun NothingMediaTile(title:String,artwork:UiSlot,onClick:()->Unit,modifier:Modifier,subtitle:String?,enabled:Boolean,onLongClick:(()->Unit)?,titles:Boolean) {
    val c=Modemade.tokens.colors
    if(titles)NothingClickable(onClick,modifier,enabled,RoundedCornerShape(8.dp),ink=c.onPage,onLongClick=onLongClick) {
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp))){artwork()}
            Column {
                NothingText(title,role=TextRole.Label,maxLines=1)
                subtitle?.let{NothingText(it,role=TextRole.Supporting,tone=TextTone.Secondary,maxLines=1)}
            }
        }
    } else {
        val source=remember{MutableInteractionSource()}
        val pressed by source.collectIsPressedAsState()
        val focused by source.collectIsFocusedAsState()
        val haptic=rememberUiHaptics()
        Box(modifier.fillMaxWidth().aspectRatio(1f).combinedClickable(source,null,enabled,role=Role.Button,onLongClick=onLongClick,
            onClick={haptic(UiHaptic.Select);onClick()}).semantics{contentDescription=listOfNotNull(title,subtitle).joinToString()}) {
            Box(Modifier.matchParentSize().clearAndSetSemantics{}){artwork()}
            if(pressed||focused)Column(Modifier.matchParentSize().background(Color(0xC7111111)).padding(12.dp).clearAndSetSemantics{},verticalArrangement=Arrangement.Bottom) {
                val style=Modemade.tokens.typography.label.copy(lineHeight=18.sp)
                AppStyledText(title,style.copy(fontWeight=FontWeight.SemiBold),color=Color.White,maxLines=3)
                subtitle?.let{AppStyledText(it,style.copy(fontWeight=FontWeight.Normal),color=Color.White,maxLines=2)}
            }
        }
    }
}

/** Skips stay bare; play is always the same ink circle, and only its sign changes. */
@Composable
internal fun NothingTransport(playing:Boolean,label:String,onToggle:()->Unit,modifier:Modifier,before:LabeledAction?,after:LabeledAction?,
    enabled:Boolean,leading:LabeledAction?,trailing:LabeledAction?) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.fillMaxWidth(),contentAlignment=Alignment.Center) {
            val play=if(constraints.hasBoundedHeight)minOf(maxHeight,88.dp).coerceAtLeast(56.dp) else 88.dp
            val skip=if(maxWidth<play+128.dp)48.dp else 64.dp
            val gap=((maxWidth-play-skip*2)/2).coerceIn(4.dp,30.dp)
            @Composable fun Skip(action:LabeledAction,symbol:UiSymbol) = NothingClickable(action.onClick,Modifier.size(skip),enabled&&action.enabled,
                description=action.label,event=UiHaptic.Press) {
                action.icon?.invoke()?:NothingSymbol(symbol,modifier=Modifier.size(30.dp))
            }
            Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement=Arrangement.spacedBy(gap),verticalAlignment=Alignment.CenterVertically) {
                    before?.let{Skip(it,UiSymbol.Previous)}
                    NothingPlay(playing,label,onToggle,Modifier.size(play),enabled,play*.36f)
                    after?.let{Skip(it,UiSymbol.Next)}
                }
                if(leading!=null||trailing!=null)Row(horizontalArrangement=Arrangement.spacedBy(24.dp)){
                    leading?.let{NothingAction(it,UiSymbol.Shuffle,enabled=enabled)}
                    trailing?.let{NothingAction(it,UiSymbol.Queue,enabled=enabled)}
                }
            }
        }
    }
}

@Composable
internal fun NothingPlay(playing:Boolean,label:String,onToggle:()->Unit,modifier:Modifier,enabled:Boolean,icon:Dp) {
    val c=Modemade.tokens.colors
    NothingClickable(onToggle,modifier,enabled,CircleShape,if(enabled)c.selected else c.raised,if(enabled)c.onSelected else c.secondaryText,label,
        event=if(playing)UiHaptic.Pause else UiHaptic.Play) {
        val ink=LocalNothingInk.current
        // Plain solid signs, drawn to the same optical size.
        Canvas(Modifier.size(icon)) {
            val u=size.width/30
            if(playing) {
                drawRect(ink,Offset(6*u,3*u),Size(6*u,24*u))
                drawRect(ink,Offset(18*u,3*u),Size(6*u,24*u))
            } else drawPath(Path().apply{moveTo(7*u,2.5f*u);lineTo(27*u,15*u);lineTo(7*u,27.5f*u);close()},ink)
        }
    }
}

@Composable
internal fun NothingMiniPlayer(title:String,subtitle:String?,artwork:UiSlot,playing:Boolean,toggleLabel:String,openLabel:String,
    onToggle:()->Unit,onOpen:()->Unit,modifier:Modifier,progress:(()->Float?)?,extra:LabeledAction?,
    previous:LabeledAction?,next:LabeledAction?,interactionKey:Any?,toggleEnabled:Boolean,time:(()->String)?) {
    val c=Modemade.tokens.colors
    val shape=RoundedCornerShape(16.dp)
    val gestures=rememberMiniGestures(previous,next,onOpen,interactionKey,Modemade.tokens.motion.componentSpec,shown=title)
    val actions=listOfNotNull(previous,next).filter{it.enabled}
    CompositionLocalProvider(LocalNothingInk provides c.onSurface,LocalNothingFill provides c.surface) {
        Row(modifier.fillMaxWidth().nothingGlass(shape).heightIn(min=62.dp).padding(horizontal=9.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            NothingClickable(onOpen,Modifier.weight(1f).then(gestures.modifier).semantics{
                if(actions.isNotEmpty())customActions=actions.map{CustomAccessibilityAction(it.label){it.onClick();true}}
            },shape=RoundedCornerShape(12.dp),clickLabel=openLabel) {
                Row(Modifier.fillMaxWidth().padding(vertical=6.dp).graphicsLayer{translationX=gestures.offset();translationY=gestures.lift();alpha=gestures.alpha()},
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))){artwork()}
                    Column(Modifier.weight(1f)) {
                        AppStyledText(title,Modemade.tokens.typography.label.copy(fontSize=15.sp,lineHeight=20.sp),maxLines=1)
                        if(progress!=null)CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Canvas(Modifier.padding(top=3.dp).fillMaxWidth().height(12.dp).semantics{subtitle?.let{this.text=androidx.compose.ui.text.AnnotatedString(it)}}) {
                                drawThinLine(c,size.width*(normalizedProgress(progress())?:0f),size.height/2,c.now,6.dp.toPx())
                            }
                        } else subtitle?.let{NothingText(it,role=TextRole.Caption,tone=TextTone.Secondary,maxLines=1)}
                    }
                    time?.let{Elapsed(it)}
                }
            }
            extra?.let{NothingAction(it,UiSymbol.Next,Modifier.size(48.dp))}
            NothingPlay(playing,toggleLabel,onToggle,Modifier.size(48.dp),toggleEnabled,18.dp)
        }
    }
}

/** On its own, so a tick of the clock redraws four figures and nothing else. */
@Composable
private fun Elapsed(time:()->String) = AppStyledText(time(),Modemade.tokens.typography.numeric,Modifier.clearAndSetSemantics{},maxLines=1)
