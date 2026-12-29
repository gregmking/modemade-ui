package com.gregmking.modemade.design.nothing

import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.gregmking.modemade.design.api.*

/** Independent, Foundation-only OS5-inspired skin. No Material widgets or OEM assets. */
object NothingSkin:UiSkin {
    override val defaultDynamicColor=false

    @Composable override fun Theme(mode:ThemeMode,dynamicColor:Boolean,content:@Composable (UiTokens)->Unit)=NothingTheme(mode,dynamicColor,content)
    @Composable override fun ArtworkTheme(seed:Color?,dark:Boolean?,content:@Composable (UiTokens)->Unit)=NothingArtworkTheme(dark,content)
    @Composable override fun Scaffold(title:String,destinations:List<NavDestination>,selectedIndex:Int,onNavigate:(Int)->Unit,
        modifier:Modifier,navigationLayout:NavigationLayout,actions:UiSlot?,accessory:UiSlot?,showHeader:Boolean,header:UiSlot?,contentBehindDock:Boolean,content:UiSlot)=
        NothingScaffold(title,destinations,selectedIndex,onNavigate,modifier,navigationLayout,actions,accessory,showHeader,header,contentBehindDock,content)

    @Composable override fun Surface(modifier:Modifier,tone:SurfaceTone,content:UiSlot) {
        val c=Modemade.tokens.colors
        val fill=when(tone){SurfaceTone.Page->c.page;SurfaceTone.Surface->c.surface;SurfaceTone.Raised->c.raised;SurfaceTone.Selected->c.selected}
        val ink=when(tone){SurfaceTone.Page->c.onPage;SurfaceTone.Surface->c.onSurface;SurfaceTone.Raised->c.onRaised;SurfaceTone.Selected->c.onSelected}
        Box(modifier.then(if(tone==SurfaceTone.Page)Modifier else Modifier.clip(Modemade.tokens.shapes.surface)).background(fill)) {
            CompositionLocalProvider(LocalNothingInk provides ink, LocalNothingFill provides fill, content=content)
        }
    }
    @Composable override fun Text(text:String,modifier:Modifier,role:TextRole,tone:TextTone,maxLines:Int)=NothingText(text,modifier,role,tone,maxLines)
    @Composable override fun Button(label:String,onClick:()->Unit,modifier:Modifier,kind:ButtonKind,enabled:Boolean)=NothingButton(label,onClick,modifier,kind,enabled)
    @Composable override fun Toggle(label:String,checked:Boolean,onCheckedChange:(Boolean)->Unit,modifier:Modifier,detail:String?,enabled:Boolean)=
        NothingToggle(label,checked,onCheckedChange,modifier,detail,enabled)
    @Composable override fun ListRow(title:String,modifier:Modifier,subtitle:String?,leading:UiSlot?,trailing:UiSlot?,selected:Boolean?,
        stateDescription:String?,enabled:Boolean,onClick:(()->Unit)?,onLongClick:(()->Unit)?,groupPosition:GroupPosition,artwork:UiSlot?,
        artworkSize:Dp,artworkShape:ArtworkShape,overline:String?,trailingText:String?,current:Boolean,playing:Boolean,liked:Boolean,
        swipeStart:LabeledAction?,swipeEnd:LabeledAction?,supportingContent:UiSlot?,interactionKey:Any?,titleMatchRanges:List<IntRange>,subtitleMatchRanges:List<IntRange>,
        onLongClickLabel:String?)=
        NothingMediaRow(title,modifier,subtitle,leading,trailing,selected,stateDescription,enabled,onClick,onLongClick,groupPosition,artwork,
            artworkSize,artworkShape,overline,trailingText,current,playing,liked,swipeStart,swipeEnd,supportingContent,interactionKey,titleMatchRanges,subtitleMatchRanges,onLongClickLabel)

    @Composable override fun MediaTile(title:String,artwork:UiSlot,onClick:()->Unit,modifier:Modifier,subtitle:String?,enabled:Boolean,onLongClick:(()->Unit)?)=
        NothingMediaTile(title,artwork,onClick,modifier,subtitle,enabled,onLongClick)
    @Composable override fun Dialog(title:String,message:String,confirmLabel:String,dismissLabel:String,onConfirm:()->Unit,onDismiss:()->Unit)=
        NothingDialog(title,message,confirmLabel,dismissLabel,onConfirm,onDismiss)
    @Composable override fun Slider(value:Float,label:String,onValueChange:(Float)->Unit,modifier:Modifier,enabled:Boolean)=
        NothingSeekBar({value},label,onValueChange,modifier,enabled,null,emptyList(),emptyList(),null,null,null,onContinuousChange=onValueChange)
    @Composable override fun SeekBar(position:()->Float?,label:String,onCommit:(Float)->Unit,modifier:Modifier,enabled:Boolean,
        positionLabel:((Float)->String?)?,marks:List<Float>,highlights:List<SeekRange>,interactionKey:Any?,
        onPreviewChange:((Float?)->Unit)?,playing:Boolean,onTouchChange:((Boolean)->Unit)?)=
        NothingSeekBar(position,label,onCommit,modifier,enabled,positionLabel,marks,highlights,interactionKey,onPreviewChange,onTouchChange)
    @Composable override fun Segmented(labels:List<String>,selectedIndex:Int,onSelect:(Int)->Unit,modifier:Modifier)=
        NothingChoice(labels.map{Choice(it)},selectedIndex,onSelect,modifier)
    @Composable override fun MiniPlayer(title:String,subtitle:String?,artwork:UiSlot,playing:Boolean,toggleLabel:String,openLabel:String,
        onToggle:()->Unit,onOpen:()->Unit,modifier:Modifier,progress:(()->Float?)?,extra:LabeledAction?,previous:LabeledAction?,next:LabeledAction?,interactionKey:Any?,toggleEnabled:Boolean)=
        NothingMiniPlayer(title,subtitle,artwork,playing,toggleLabel,openLabel,onToggle,onOpen,modifier,progress,extra,previous,next,interactionKey,toggleEnabled)
    @Composable override fun Transport(playing:Boolean,toggleLabel:String,onToggle:()->Unit,modifier:Modifier,before:LabeledAction?,after:LabeledAction?,
        enabled:Boolean,leading:LabeledAction?,trailing:LabeledAction?)=
        NothingTransport(playing,toggleLabel,onToggle,modifier,before,after,enabled,leading,trailing)
    @Composable override fun Status(kind:StatusKind,title:String,modifier:Modifier,detail:String?,action:LabeledAction?)=
        NothingStatus(kind,title,modifier,detail,action)
    @Composable override fun Symbol(symbol:UiSymbol,description:String?,modifier:Modifier,tint:Color)=
        NothingSymbol(symbol,description,modifier,tint.takeOrElse{LocalNothingInk.current})
    @Composable override fun ActionPair(primary:LabeledAction,secondary:LabeledAction?,modifier:Modifier)=NothingActionPair(primary,secondary,modifier)
    @Composable override fun Choice(options:List<Choice>,selectedIndex:Int,onSelect:(Int)->Unit,modifier:Modifier)=NothingChoice(options,selectedIndex,onSelect,modifier)
    @Composable override fun ListGroup(modifier:Modifier,content:UiSlot){Column(modifier.fillMaxWidth()){content()}}
    @Composable override fun Switch(checked:Boolean,onCheckedChange:((Boolean)->Unit)?,modifier:Modifier,enabled:Boolean)=
        NothingSwitch(checked,onCheckedChange,modifier,enabled)
    @Composable override fun Panel(onDismiss:()->Unit,closeLabel:String,maxWidth:Dp,content:@Composable ColumnScope.()->Unit)=
        NothingPanel(onDismiss,closeLabel,maxWidth,content)
    @Composable override fun TextField(state:TextFieldState,label:String,modifier:Modifier,secret:Boolean,error:String?,
        keyboardOptions:KeyboardOptions,onKeyboardAction:(()->Unit)?,enabled:Boolean,placeholder:String?,minLines:Int,maxLines:Int,showLabel:Boolean)=
        NothingTextField(state,label,modifier,secret,error,keyboardOptions,onKeyboardAction,enabled,placeholder,minLines,maxLines,showLabel)
    @Composable override fun IconButton(symbol:UiSymbol,label:String,onClick:()->Unit,modifier:Modifier,enabled:Boolean,
        selected:Boolean?,filled:Boolean,symbolModifier:Modifier)=NothingIconButton(symbol,label,onClick,modifier,enabled,selected,filled,symbolModifier)
    @Composable override fun Steps(step:Int,count:Int,modifier:Modifier)=NothingSteps(step,count,modifier)
    @Composable override fun RowStack(content:UiSlot)=content()
    @Composable override fun SearchBar(field:TextFieldState,hint:String,backLabel:String,clearLabel:String,onSearch:()->Unit,modifier:Modifier,
        actions:UiSlot?,openRequest:Long,results:@Composable (()->Unit)->Unit)=NothingSearchBar(field,hint,backLabel,clearLabel,onSearch,modifier,actions,openRequest,results)
}
