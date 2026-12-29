package com.gregmking.modemade.design.nothing

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.Layout
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gregmking.modemade.design.api.*

@Composable
internal fun NothingScaffold(title:String,destinations:List<NavDestination>,selectedIndex:Int,onNavigate:(Int)->Unit,
    modifier:Modifier,navigationLayout:NavigationLayout, actions:UiSlot?,accessory:UiSlot?,showHeader:Boolean,
    header:UiSlot?,contentBehindDock:Boolean,search:LabeledAction?,edgeToEdge:Boolean,content:UiSlot) {
    val c=Modemade.tokens.colors
    val bars=WindowInsets.systemBars.union(WindowInsets.displayCutout)
    // A page that runs to every edge keeps only the sides clear, and pads its own top and bottom.
    BoxWithConstraints(modifier.fillMaxSize().background(c.page).windowInsetsPadding(if(edgeToEdge)bars.only(WindowInsetsSides.Horizontal) else bars)) {
        val rail=destinations.isNotEmpty()&&(navigationLayout==NavigationLayout.Rail||
            navigationLayout==NavigationLayout.Auto&&maxWidth>=600.dp)
        Column(Modifier.fillMaxSize()) {
            if(showHeader&&!edgeToEdge) {
                if(header!=null)Box(Modifier.fillMaxWidth()){header()}
                else Row(Modifier.fillMaxWidth().padding(horizontal=24.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    NothingText(title,Modifier.weight(1f),TextRole.Display,maxLines=2)
                    actions?.invoke()
                }
            }
            val under=contentBehindDock&&(!rail||edgeToEdge)
            val frosted=rememberFrosted()
            val layer=rememberGraphicsLayer()
            val backdrop=remember(layer){NothingBackdrop(layer)}.takeIf{under&&frosted}
            var dockHeight by remember { mutableIntStateOf(0) }
            val dockPadding=if(under)with(LocalDensity.current){dockHeight.toDp()} else 0.dp
            val tabs:UiSlot={
                if(!rail&&(destinations.isNotEmpty()||search!=null))Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp,Alignment.End),
                    verticalAlignment=Alignment.CenterVertically) {
                    if(destinations.isNotEmpty())NothingTabs(destinations,selectedIndex,onNavigate,Modifier.weight(1f))
                    search?.let{DockSearch(it,Modifier.size(60.dp))}
                }
            }
            // The page keeps its place in the composition when the window changes between rail and dock.
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Row(Modifier.fillMaxSize().then(if(backdrop!=null)Modifier.recordBackdrop(backdrop) else Modifier)) {
                    if(rail)Column(Modifier.width(92.dp).fillMaxHeight().padding(start=8.dp,end=4.dp),
                        verticalArrangement=Arrangement.spacedBy(12.dp,Alignment.CenterVertically),horizontalAlignment=Alignment.CenterHorizontally) {
                        Column(Modifier.weight(1f,fill=false).clip(RoundedCornerShape(40.dp))
                            .background(c.surface).verticalScroll(rememberScrollState()).padding(6.dp).selectableGroup(),
                            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            destinations.forEachIndexed { i,d->NothingNavItem(d,i==selectedIndex,{onNavigate(i)},Modifier.fillMaxWidth()) }
                        }
                        search?.let{DockSearch(it,Modifier.size(60.dp))}
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        CompositionLocalProvider(LocalDockPadding provides dockPadding,content=content)
                    }
                }
                if(under)CompositionLocalProvider(LocalNothingBackdrop provides backdrop) {
                    DockColumn(Modifier.align(Alignment.BottomCenter).onSizeChanged{dockHeight=it.height}.then(if(edgeToEdge)Modifier.navigationBarsPadding() else Modifier)) {accessory?.invoke();tabs()}
                }
            }
            if(!under)DockColumn(Modifier.align(Alignment.CenterHorizontally)){accessory?.invoke();tabs()}
        }
    }
}

/** The floating pieces, one over the other. Their margin goes when there are none. */
@Composable
private fun DockColumn(modifier:Modifier,content:UiSlot) = Column(modifier.layout { measurable, constraints ->
    val side=16.dp.roundToPx()
    val pieces=measurable.measure(constraints.offset(horizontal=-2*side))
    if(pieces.height==0)layout(constraints.minWidth,0){}
    else layout(constraints.constrainWidth(pieces.width+2*side),pieces.height+8.dp.roundToPx()+8.dp.roundToPx()){pieces.place(side,8.dp.roundToPx())}
}.widthIn(max=540.dp).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {content()}

@Composable
private fun DockSearch(action:LabeledAction,modifier:Modifier) = NothingClickable(action.onClick,modifier.nothingGlass(CircleShape),action.enabled,CircleShape,
    ink=Modemade.tokens.colors.onSurface,description=action.label) { action.icon?.invoke()?:NothingSymbol(UiSymbol.Search,modifier=Modifier.size(24.dp)) }

/** Only the tab you are on says its name; it takes the room the others don't need. */
@Composable
private fun NothingTabs(destinations:List<NavDestination>,selectedIndex:Int,onNavigate:(Int)->Unit,modifier:Modifier) {
    val c=Modemade.tokens.colors
    val haptic=rememberUiHaptics()
    val open=List(destinations.size){animateFloatAsState(if(it==selectedIndex)1f else 0f,straight(),label="tab-$it")}
    Layout(modifier=modifier.nothingGlass(RoundedCornerShape(30.dp)).padding(6.dp).selectableGroup(),content={
        destinations.forEachIndexed { i,d ->
            val selected=i==selectedIndex
            val source=remember{MutableInteractionSource()}
            val focused by source.collectIsFocusedAsState()
            val pressed by source.collectIsPressedAsState()
            Row(Modifier.clip(CircleShape).background(if(selected)c.selected else Color.Transparent)
                .then(if(focused)Modifier.border(2.dp,if(selected)c.accent else c.onSurface,CircleShape)else Modifier)
                .then(if(pressed)Modifier.background((if(selected)c.onSelected else c.onSurface).copy(alpha=.12f))else Modifier)
                .selectable(selected,source,null,role=Role.Tab,onClick={if(!selected)haptic(UiHaptic.Select);onNavigate(i)})
                .semantics{text=androidx.compose.ui.text.AnnotatedString(d.label)}.padding(horizontal=6.dp),
                horizontalArrangement=Arrangement.spacedBy(8.dp,Alignment.CenterHorizontally),verticalAlignment=Alignment.CenterVertically) {
                CompositionLocalProvider(LocalNothingInk provides if(selected)c.onSelected else c.onSurface,LocalNothingFill provides if(selected)c.selected else c.surface) {
                    Box(Modifier.size(22.dp),contentAlignment=Alignment.Center){(if(selected)d.selectedIcon?:d.icon else d.icon).invoke()}
                    if(selected)AppStyledText(d.label,Modemade.tokens.typography.label.copy(fontWeight=FontWeight.SemiBold),Modifier.weight(1f,fill=false).clearAndSetSemantics{},
                        color=c.onSelected,maxLines=1)
                }
            }
        }
    }) { items,constraints ->
        val count=items.size.coerceAtLeast(1)
        val closed=minOf(54.dp.roundToPx(),constraints.maxWidth/count)
        val spare=constraints.maxWidth-closed*count
        val widths=items.indices.map{closed+(spare*open[it].value).toInt()}
        val height=maxOf(48.dp.roundToPx(),constraints.minHeight)
        val placed=items.mapIndexed{i,item->item.measure(androidx.compose.ui.unit.Constraints.fixed(widths[i].coerceAtLeast(0),height))}
        layout(constraints.maxWidth,height){var x=0;placed.forEach{it.placeRelative(x,0);x+=it.width}}
    }
}
@Composable
private fun NothingNavItem(d:NavDestination,selected:Boolean,onClick:()->Unit,modifier:Modifier) {
    val c=Modemade.tokens.colors
    val source=remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val pressed by source.collectIsPressedAsState()
    val haptic=rememberUiHaptics()
    Column(modifier.heightIn(min=64.dp).clip(RoundedCornerShape(28.dp))
        .then(if(focused)Modifier.border(2.dp,c.onSurface,RoundedCornerShape(28.dp))else Modifier)
        .then(if(pressed)Modifier.background(c.onSurface.copy(alpha=.08f))else Modifier)
        .selectable(selected,source,null,role=Role.Tab,onClick={if(!selected)haptic(UiHaptic.Select);onClick()})
        .padding(2.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
        Box(Modifier.size(40.dp).background(if(selected)c.selected else Color.Transparent,CircleShape),contentAlignment=Alignment.Center) {
            CompositionLocalProvider(LocalNothingInk provides if(selected)c.onSelected else c.onSurface,
                LocalNothingFill provides if(selected)c.selected else c.surface) {
                (if(selected)d.selectedIcon?:d.icon else d.icon).invoke()
            }
        }
        // Keep the full semantic label when the scaled caption exceeds the tab width.
        NothingText(d.label,role=TextRole.Caption,maxLines=1,align=TextAlign.Center)
    }
}
/**
 * Search lives in the dock, so there is no field on the page. Opened, the page is what was found,
 * headed by what was typed, and the field stays under the thumb.
 */
@Composable
internal fun NothingSearchBar(field:TextFieldState,hint:String,backLabel:String,clearLabel:String,onSearch:()->Unit,
    openRequest:Long,resultCount:Int?,results:@Composable (()->Unit)->Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    ConsumeSearchOpenRequest(openRequest) { expanded = true }
    val c=Modemade.tokens.colors
    if(expanded) {
        Dialog(onDismissRequest={expanded=false},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
            val keyboard=LocalSoftwareKeyboardController.current
            val requester=remember { FocusRequester() }
            val close={keyboard?.hide();expanded=false;Unit}
            Column(Modifier.fillMaxSize().background(c.page).safeDrawingPadding()) {
                val typed=field.text.toString().trim()
                AppStyledText(typed.ifBlank{hint},Modemade.tokens.typography.hero.copy(fontSize=if(typed.length in 1..9)64.sp else 40.sp,
                    lineHeight=if(typed.length in 1..9)72.sp else 46.sp,letterSpacing=(-1.2).sp),
                    Modifier.padding(horizontal=24.dp).padding(top=8.dp,bottom=6.dp).then(if(typed.isEmpty())Modifier.clearAndSetSemantics{} else Modifier.semantics{heading()}),
                    color=if(typed.isEmpty())c.secondaryText else c.onPage,maxLines=1)
                Box(Modifier.weight(1f).fillMaxWidth()){results(close)}
                Row(Modifier.padding(horizontal=16.dp,vertical=8.dp).fillMaxWidth().heightIn(min=60.dp).clip(RoundedCornerShape(30.dp)).background(c.surface)
                    .border(1.dp,c.onSurface.copy(alpha=.07f),RoundedCornerShape(30.dp)).padding(start=20.dp,end=6.dp),
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    NothingSymbol(UiSymbol.Search,modifier=Modifier.size(22.dp),tint=c.onSurface)
                    BasicTextField(state=field, modifier=Modifier.weight(1f).focusRequester(requester).semantics{contentDescription=hint},
                        textStyle=Modemade.tokens.typography.body.copy(color=c.onSurface,fontSize=17.sp),cursorBrush=SolidColor(c.now),
                        lineLimits=TextFieldLineLimits.SingleLine,keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),
                        onKeyboardAction={keyboard?.hide();onSearch()},
                        decorator={inner->
                            Box { if(field.text.isEmpty())NothingText(hint,tone=TextTone.Secondary,maxLines=1);inner() }
                        })
                    if(typed.isNotEmpty())resultCount?.let{NothingText(it.toString(),role=TextRole.Numeric,tone=TextTone.Secondary)}
                    // One button: first it empties the field, then it leaves. Back always leaves.
                    NothingAction(if(field.text.isNotEmpty())LabeledAction(clearLabel,{field.clearText()}) else LabeledAction(backLabel,close),UiSymbol.Close,filled=true)
                }
            }
            LaunchedEffect(Unit){requester.requestFocus();keyboard?.show()}
        }
    }
}
