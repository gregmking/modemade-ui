package com.gregmking.modemade.design.nothing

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
    header:UiSlot?,contentBehindDock:Boolean,content:UiSlot) {
    val c=Modemade.tokens.colors
    BoxWithConstraints(modifier.fillMaxSize().background(c.page).windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))) {
        val rail=destinations.isNotEmpty()&&(navigationLayout==NavigationLayout.Rail||
            navigationLayout==NavigationLayout.Auto&&maxWidth>=600.dp)
        val tabWidth = minOf(maxWidth - 24.dp, 540.dp) - 12.dp
        Column(Modifier.fillMaxSize()) {
            if(showHeader) {
                if(header!=null)Box(Modifier.fillMaxWidth()){header()}
                else Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    NothingText(title,Modifier.weight(1f),TextRole.Display,maxLines=2)
                    actions?.invoke()
                }
            }
            val under=contentBehindDock&&!rail
            val frosted=rememberFrosted()
            val backdrop=rememberGraphicsLayer().takeIf{under&&frosted}
            var dockHeight by remember { mutableIntStateOf(0) }
            val dockPadding=if(under)with(LocalDensity.current){dockHeight.toDp()} else 0.dp
            // The page keeps its place in the composition when the window changes between rail and dock.
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Row(Modifier.fillMaxSize().then(if(backdrop!=null)Modifier.dockBackdrop(backdrop) else Modifier)) {
                    if(rail)Box(Modifier.width(92.dp).fillMaxHeight().padding(start=8.dp,end=4.dp),contentAlignment=Alignment.Center) {
                        Column(Modifier.shadow(2.dp,RoundedCornerShape(40.dp)).clip(RoundedCornerShape(40.dp))
                            .background(c.surface).verticalScroll(rememberScrollState()).padding(6.dp).selectableGroup(),
                            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            destinations.forEachIndexed { i,d->NothingNavItem(d,i==selectedIndex,{onNavigate(i)},Modifier.fillMaxWidth()) }
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        CompositionLocalProvider(LocalDockPadding provides dockPadding,content=content)
                    }
                }
                if(under)NothingDock(backdrop,Modifier.align(Alignment.BottomCenter).onSizeChanged{dockHeight=it.height}) {
                    accessory?.invoke()
                    if(destinations.isNotEmpty())NothingTabs(destinations,selectedIndex,onNavigate,tabWidth)
                }
            }
            if(!under) {
                accessory?.let { Box(Modifier.fillMaxWidth()){it()} }
                if(destinations.isNotEmpty()&&!rail)Box(Modifier.align(Alignment.CenterHorizontally).padding(horizontal=12.dp,vertical=8.dp)
                    .widthIn(max=540.dp).shadow(3.dp,RoundedCornerShape(40.dp))
                    .clip(RoundedCornerShape(40.dp)).background(c.surface)
                    .border(1.dp,c.outline.copy(alpha=.22f),RoundedCornerShape(40.dp))) {
                    NothingTabs(destinations,selectedIndex,onNavigate,tabWidth)
                }
            }
        }
    }
}
@Composable
private fun NothingTabs(destinations:List<NavDestination>,selectedIndex:Int,onNavigate:(Int)->Unit,tabWidth:Dp) {
    // Use spare space from shorter captions before ellipsizing a long translation.
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val caption = Modemade.tokens.typography.caption
    val widths = destinations.map {
        val text = measurer.measure(it.label, style = caption, maxLines = 1).size.width
        with(density) { maxOf(48.dp.toPx(), text + 4.dp.toPx()) }
    }
    val available = with(density) { tabWidth.toPx() }
    val minimum = with(density) { 48.dp.toPx() }
    val extra = widths.sum() - minimum * widths.size
    val weights = when {
        widths.max() * widths.size <= available || extra <= 0 -> List(widths.size) { 1f }
        widths.sum() <= available -> widths.map { it + (available - widths.sum()) / widths.size }
        else -> widths.map { minimum + (it - minimum) * (available - minimum * widths.size).coerceAtLeast(0f) / extra }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal=6.dp,vertical=4.dp).selectableGroup(),verticalAlignment=Alignment.CenterVertically) {
        destinations.forEachIndexed { i,d->NothingNavItem(d,i==selectedIndex,{onNavigate(i)},Modifier.weight(weights[i])) }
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
@Composable
internal fun NothingSearchBar(field:TextFieldState,hint:String,backLabel:String,clearLabel:String,onSearch:()->Unit,
    modifier:Modifier,actions:UiSlot?,openRequest:Long,results:@Composable (()->Unit)->Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    ConsumeSearchOpenRequest(openRequest) { expanded = true }
    val c=Modemade.tokens.colors
    Row(modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        NothingClickable({expanded=true},Modifier.weight(1f).heightIn(min=52.dp).semantics{
            // What was typed is still there; say so, rather than only naming the field.
            if(field.text.isNotEmpty())stateDescription=field.text.toString()
        },fill=c.raised,description=hint) {
            Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                NothingSymbol(UiSymbol.Search)
                NothingText(field.text.toString().ifBlank{hint},Modifier.weight(1f),tone=TextTone.Secondary,maxLines=1)
            }
        }
        actions?.invoke()
    }
    if(expanded) {
        Dialog(onDismissRequest={expanded=false},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)) {
            val keyboard=LocalSoftwareKeyboardController.current
            val requester=remember { FocusRequester() }
            val close={keyboard?.hide();expanded=false;Unit}
            Column(Modifier.fillMaxSize().background(c.page).safeDrawingPadding()) {
                Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    NothingAction(LabeledAction(backLabel,close),UiSymbol.Back)
                    Row(Modifier.weight(1f).heightIn(min=52.dp).clip(CircleShape).background(c.surface).padding(horizontal=12.dp),
                        verticalAlignment=Alignment.CenterVertically) {
                        BasicTextField(state=field, modifier=Modifier.weight(1f).focusRequester(requester).semantics{contentDescription=hint},
                            textStyle=Modemade.tokens.typography.body.copy(color=c.onPage),cursorBrush=SolidColor(c.accent),
                            lineLimits=TextFieldLineLimits.SingleLine,keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),
                            onKeyboardAction={keyboard?.hide();onSearch()},
                            decorator={inner->
                                Box { if(field.text.isEmpty())NothingText(hint,tone=TextTone.Secondary,maxLines=1);inner() }
                            })
                        if(field.text.isNotEmpty()) NothingAction(LabeledAction(clearLabel,{field.clearText()}),UiSymbol.Close)
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth()){results(close)}
            }
            LaunchedEffect(Unit){requester.requestFocus();keyboard?.show()}
        }
    }
}
