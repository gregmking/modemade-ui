package com.gregmking.modemade.design.nothing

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
    val top=if(position.index==0)12.dp else 0.dp
    val bottom=if(position.index==position.count-1)12.dp else 0.dp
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
    val fill=if(selected==true)c.raised else c.surface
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
            Row(Modifier.fillMaxWidth().heightIn(min=56.dp).padding(horizontal=12.dp,vertical=10.dp),
                horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=if(supportingContent==null)Alignment.CenterVertically else Alignment.Top) {
                leading?.invoke()
                artwork?.let{
                    Box(Modifier.size(artworkSize).clip(if(artworkShape==ArtworkShape.Circle)CircleShape else RoundedCornerShape(8.dp))) {
                        it()
                        if(current) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha=.55f)),contentAlignment=Alignment.Center) {
                            NothingSymbol(if(playing)UiSymbol.Equalizer else UiSymbol.Pause,tint=Color.White)
                        }
                    }
                }
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                    overline?.let{NothingText(it,role=TextRole.Caption,tone=TextTone.Secondary)}
                    NothingText(title,role=TextRole.Body,tone=if(current)TextTone.Accent else if(!enabled)TextTone.Secondary else TextTone.Content,maxLines=2,matchRanges=titleMatchRanges,highlightAccent=enabled)
                    subtitle?.let{NothingText(it,role=TextRole.Supporting,tone=TextTone.Secondary,maxLines=2,matchRanges=subtitleMatchRanges,highlightAccent=enabled)}
                    supportingContent?.invoke()
                }
                if(liked)NothingSymbol(UiSymbol.LikeFilled,modifier=Modifier.size(18.dp),tint=c.accent)
                trailingText?.let{NothingText(it,role=TextRole.Numeric,tone=TextTone.Secondary)}
                trailing?.invoke()
            }
        }
        Box(Modifier.fillMaxWidth().graphicsLayer{translationX=shown().let{if(leaving)it else it.coerceIn(-size.width/2,size.width/2)}}.background(fill)
            .drawBehind {
                if(position.index<position.count-1)drawLine(c.outline.copy(alpha=.22f),
                    androidx.compose.ui.geometry.Offset(12.dp.toPx(),size.height-0.5.dp.toPx()),
                    androidx.compose.ui.geometry.Offset(size.width-12.dp.toPx(),size.height-0.5.dp.toPx()),1.dp.toPx())
            }) {
            CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides fill) {
                if(onClick!=null)NothingClickable(onClick,metadata,enabled,shape,ink=c.onSurface,onLongClick=onLongClick,longClickLabel=onLongClickLabel,content=rowContent)
                else Box(metadata.fillMaxWidth().longOnlyClick(enabled, onLongClick, onLongClickLabel)) { rowContent() }
            }
        }
    }
}
@Composable
internal fun NothingMediaTile(title:String,artwork:UiSlot,onClick:()->Unit,modifier:Modifier,subtitle:String?,enabled:Boolean,onLongClick:(()->Unit)?) {
    val c=Modemade.tokens.colors
    NothingClickable(onClick,modifier,enabled,RoundedCornerShape(10.dp),ink=c.onPage,onLongClick=onLongClick) {
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp))){artwork()}
            NothingText(title,role=TextRole.Section,maxLines=2)
            subtitle?.let{NothingText(it,role=TextRole.Supporting,tone=TextTone.Secondary,maxLines=2)}
        }
    }
}
@Composable
internal fun NothingTransport(playing:Boolean,label:String,onToggle:()->Unit,modifier:Modifier,before:LabeledAction?,after:LabeledAction?,
    enabled:Boolean,leading:LabeledAction?,trailing:LabeledAction?) {
    val c=Modemade.tokens.colors
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.fillMaxWidth(),contentAlignment=Alignment.Center) {
            val outerCount=listOfNotNull(leading,trailing).size
            val centralCount=1+listOfNotNull(before,after).size
            val count=outerCount+centralCount
            val inline=maxWidth >= 76.dp+48.dp*(count-1)+8.dp*(count-1) &&
                (outerCount==0 || androidx.compose.ui.platform.LocalDensity.current.fontScale<1.5f)
            Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically) {
                    if(inline)leading?.let{NothingAction(it,UiSymbol.Shuffle,enabled=enabled)}
                    before?.let{NothingAction(it,UiSymbol.Previous,Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp),enabled)}
                    NothingClickable(onToggle,Modifier.size(76.dp),enabled,CircleShape,if(enabled)c.selected else c.raised,
                        if(enabled)c.onSelected else c.secondaryText,label) {
                        NothingSymbol(if(playing)UiSymbol.Pause else UiSymbol.Play,modifier=Modifier.size(36.dp))
                    }
                    after?.let{NothingAction(it,UiSymbol.Next,Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp),enabled)}
                    if(inline)trailing?.let{NothingAction(it,UiSymbol.Queue,enabled=enabled)}
                }
                if(!inline&&(leading!=null||trailing!=null))Row(horizontalArrangement=Arrangement.spacedBy(24.dp)){
                    leading?.let{NothingAction(it,UiSymbol.Shuffle,enabled=enabled)}
                    trailing?.let{NothingAction(it,UiSymbol.Queue,enabled=enabled)}
                }
            }
        }
    }
}
@Composable
internal fun NothingMiniPlayer(title:String,subtitle:String?,artwork:UiSlot,playing:Boolean,toggleLabel:String,openLabel:String,
    onToggle:()->Unit,onOpen:()->Unit,modifier:Modifier,progress:(()->Float?)?,extra:LabeledAction?,
    previous:LabeledAction?,next:LabeledAction?,interactionKey:Any?,toggleEnabled:Boolean) {
    // In the dock, the dock is its card.
    val docked=LocalNothingDock.current
    val c=Modemade.tokens.colors
    val shape=RoundedCornerShape(16.dp)
    val gestures=rememberMiniGestures(previous,next,onOpen,interactionKey,Modemade.tokens.motion.componentSpec,shown=title)
    val actions=listOfNotNull(previous,next).filter{it.enabled}
    Box(modifier.fillMaxWidth().then(if(docked)Modifier.padding(horizontal=6.dp) else Modifier.padding(horizontal=12.dp,vertical=4.dp).clip(shape)
        .background(c.surface).border(1.dp,c.outline.copy(alpha=.24f),shape))) {
        Row(Modifier.fillMaxWidth().heightIn(min=68.dp).padding(horizontal=8.dp,vertical=6.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            NothingClickable(onOpen,Modifier.weight(1f).then(gestures.modifier).semantics{
                if(actions.isNotEmpty())customActions=actions.map{CustomAccessibilityAction(it.label){it.onClick();true}}
            },shape=RoundedCornerShape(12.dp),clickLabel=openLabel) {
                Row(Modifier.fillMaxWidth().graphicsLayer{translationX=gestures.offset();translationY=gestures.lift();alpha=gestures.alpha()},
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))){artwork()}
                    Column(Modifier.weight(1f)) {
                        NothingText(title,role=TextRole.Section,maxLines=1)
                        subtitle?.let{NothingText(it,role=TextRole.Caption,tone=TextTone.Secondary,maxLines=1)}
                    }
                }
            }
            extra?.let{NothingAction(it,UiSymbol.Next,Modifier.size(48.dp))}
            NothingClickable(onToggle,Modifier.size(48.dp),enabled=toggleEnabled,fill=if(toggleEnabled)c.selected else c.raised,ink=if(toggleEnabled)c.onSelected else c.onRaised,description=toggleLabel) {
                NothingSymbol(if(playing)UiSymbol.Pause else UiSymbol.Play)
            }
        }
        if(progress!=null)Box(Modifier.align(Alignment.BottomCenter).padding(horizontal=12.dp).fillMaxWidth().height(2.dp).background(c.outline)
            .drawBehind{
                val fraction=normalizedProgress(progress())?:0f
                if(fraction>0)drawRect(c.accent,size=size.copy(width=size.width*fraction))
            })
    }
}
