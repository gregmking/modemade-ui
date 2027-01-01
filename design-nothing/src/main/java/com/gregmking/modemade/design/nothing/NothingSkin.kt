package com.gregmking.modemade.design.nothing

import android.graphics.Bitmap
import android.window.SplashScreenView
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.ReadOnlyComposable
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
    override val sectionTone=TextTone.Secondary
    override val decisions=SkinDecisions(
        search=SearchPlacement.Dock,
        libraryHeader=LibraryHeader.Count,
        coverGrid=CoverGrid(columns=3,minimum=112.dp,gap=2.dp,rowGap=2.dp,edge=0.dp,titles=false),
        recentStrip=false,
        searchGallery=false,
        coverColors=false,
        paddedNumbers=true,
        lineTimes=true,
        fullBleedCover=false,
        aboutCard=false,
        articles=ArticleLook(wall=true,pictureCorner=8.dp,heroHeadlines=true,header=ArticleHeader.Ledger,quote=QuoteLook.Lines,spoken=SpokenLook.Ink,edge=20.dp,groupedSettings=false),
    )
    override val ink:Color @Composable @ReadOnlyComposable get()=LocalNothingInk.current
    override fun haptics(event:UiHaptic)=nothingHaptics(event)
    override fun pageTransform(move:PageMove,direction:Int)=nothingPageTransform()
    @Composable override fun PlayerActions(actions:List<PlayerAction>,modifier:Modifier)=NothingPlayerActions(actions,modifier)
    @Composable override fun IconGroup(actions:List<PlayerAction>,modifier:Modifier,tinted:Boolean)=NothingIconGroup(actions,modifier)
    @Composable override fun LikeButton(liked:Boolean,label:String,onClick:()->Unit,modifier:Modifier,enabled:Boolean)=NothingLikeButton(liked,label,onClick,modifier,enabled)
    @Composable override fun PlayButton(playing:Boolean,label:String,onToggle:()->Unit,modifier:Modifier,enabled:Boolean,icon:Dp)=NothingPlay(playing,label,onToggle,modifier,enabled,icon)
    @Composable override fun MadeUpCover(title:String,modifier:Modifier)=NothingMadeUpCover(title,modifier)
    @Composable override fun EmptyPage(title:String,detail:String,action:LabeledAction?,modifier:Modifier,mark:Color,scene:EmptyScene)=
        NothingEmptyPage(title,detail,action,modifier,scene)
    /** Settings are words alone here. */
    @Composable override fun SettingBadge(tone:SettingTone,modifier:Modifier,content:UiSlot)=Unit
    @Composable override fun StatsChart(values:List<Long>,highlight:Int?,labels:List<ChartLabel>,description:String,modifier:Modifier,height:Dp,color:Color)=
        NothingStatsChart(values,highlight,labels,description,modifier,height)
    @Composable override fun LevelMeter(level:()->Float,active:Boolean,modifier:Modifier,height:Dp,color:Color)=NothingLevelMeter(level,active,modifier,height,color)
    @Composable override fun ScrollIndex(section:String,letters:List<String>,fraction:()->Float,dragging:Boolean,modifier:Modifier)=
        NothingScrollIndex(section,letters,fraction,dragging,modifier)

    @Composable override fun Theme(mode:ThemeMode,dynamicColor:Boolean,content:@Composable (UiTokens)->Unit)=NothingTheme(mode,dynamicColor,content)
    @Composable override fun ArtworkTheme(seed:Color?,dark:Boolean?,content:@Composable (UiTokens)->Unit)=NothingArtworkTheme(dark,content)
    @Composable override fun Scaffold(title:String,destinations:List<NavDestination>,selectedIndex:Int,onNavigate:(Int)->Unit,
        modifier:Modifier,navigationLayout:NavigationLayout,actions:UiSlot?,accessory:UiSlot?,showHeader:Boolean,header:UiSlot?,contentBehindDock:Boolean,search:LabeledAction?,edgeToEdge:Boolean,content:UiSlot)=
        NothingScaffold(title,destinations,selectedIndex,onNavigate,modifier,navigationLayout,actions,accessory,showHeader,header,contentBehindDock||edgeToEdge,search,edgeToEdge,content)

    @Composable override fun Surface(modifier:Modifier,tone:SurfaceTone,content:UiSlot) {
        val c=Modemade.tokens.colors
        val fill=when(tone){SurfaceTone.Page->c.page;SurfaceTone.Surface->c.surface;SurfaceTone.Raised->c.raised;SurfaceTone.Selected->c.selected}
        val ink=when(tone){SurfaceTone.Page->c.onPage;SurfaceTone.Surface->c.onSurface;SurfaceTone.Raised->c.onRaised;SurfaceTone.Selected->c.onSelected}
        Box(modifier.then(if(tone==SurfaceTone.Page)Modifier else Modifier.clip(Modemade.tokens.shapes.surface)).background(fill)) {
            CompositionLocalProvider(LocalNothingInk provides ink, LocalNothingFill provides fill, content=content)
        }
    }
    @Composable override fun Text(text:String,modifier:Modifier,role:TextRole,tone:TextTone,maxLines:Int)=NothingText(text,modifier,role,tone,maxLines)
    @Composable override fun Button(label:String,onClick:()->Unit,modifier:Modifier,kind:ButtonKind,enabled:Boolean,icon:UiSlot?)=NothingButton(label,onClick,modifier,kind,enabled)
    @Composable override fun Toggle(label:String,checked:Boolean,onCheckedChange:(Boolean)->Unit,modifier:Modifier,detail:String?,enabled:Boolean,leading:UiSlot?,inGroup:Boolean)=
        NothingToggle(label,checked,onCheckedChange,modifier,detail,enabled,leading,inGroup)
    @Composable override fun ListRow(title:String,modifier:Modifier,subtitle:String?,leading:UiSlot?,trailing:UiSlot?,selected:Boolean?,
        stateDescription:String?,enabled:Boolean,onClick:(()->Unit)?,onLongClick:(()->Unit)?,groupPosition:GroupPosition,artwork:UiSlot?,
        artworkSize:Dp,artworkShape:ArtworkShape,overline:String?,trailingText:String?,current:Boolean,playing:Boolean,liked:Boolean,
        swipeStart:LabeledAction?,swipeEnd:LabeledAction?,supportingContent:UiSlot?,interactionKey:Any?,titleMatchRanges:List<IntRange>,subtitleMatchRanges:List<IntRange>,
        onLongClickLabel:String?,words:RowWords?)=
        NothingMediaRow(title,modifier,subtitle,leading,trailing,selected,stateDescription,enabled,onClick,onLongClick,groupPosition,artwork,
            artworkSize,artworkShape,overline,trailingText,current,playing,liked,swipeStart,swipeEnd,supportingContent,interactionKey,titleMatchRanges,subtitleMatchRanges,onLongClickLabel,words)

    @Composable override fun MediaTile(title:String,artwork:UiSlot,onClick:()->Unit,modifier:Modifier,subtitle:String?,enabled:Boolean,onLongClick:(()->Unit)?,titles:Boolean)=
        NothingMediaTile(title,artwork,onClick,modifier,subtitle,enabled,onLongClick,titles)
    @Composable override fun Dialog(title:String,message:String,confirmLabel:String,dismissLabel:String,onConfirm:()->Unit,onDismiss:()->Unit,destructive:Boolean)=
        NothingDialog(title,message,confirmLabel,dismissLabel,onConfirm,onDismiss)
    override val widgetColors=WidgetColors(R.color.modemade_widget_title, R.color.modemade_widget_subtitle, R.color.modemade_widget_play_bg, R.color.modemade_widget_play_fg,
        R.color.modemade_widget_skip_bg, R.color.modemade_widget_icon, R.color.modemade_widget_rest, R.color.modemade_widget_accent)
    override val widgetProgressHeight=30
    override fun widgetCover(source:Bitmap,size:Int,place:WidgetCover,density:Float)=nothingWidgetCover(source,size,place,density)
    override fun widgetProgress(width:Int,height:Int,density:Float,fraction:Float,ink:WidgetInk,level:((Float)->Float?)?,marks:List<Float>)=
        nothingWidgetProgress(width,height,density,fraction,ink,level,marks)
    override fun widgetRing(size:Int,density:Float,fraction:Float,ink:WidgetInk)=nothingWidgetRing(size,density,fraction,ink)
    /** A cut, on the frame the last dots light. */
    override fun endLaunch(splash:SplashScreenView)=splash.remove()
    @Composable override fun Slider(value:Float,label:String,onValueChange:(Float)->Unit,modifier:Modifier,enabled:Boolean)=
        NothingSlider(value,label,onValueChange,modifier,enabled)
    @Composable override fun SeekBar(position:()->Float?,label:String,onCommit:(Float)->Unit,modifier:Modifier,enabled:Boolean,
        positionLabel:((Float)->String?)?,marks:List<Float>,highlights:List<SeekRange>,interactionKey:Any?,
        onPreviewChange:((Float?)->Unit)?,playing:Boolean,onTouchChange:((Boolean)->Unit)?,levels:SoundLevels?,chapters:List<SeekChapter>)=
        NothingSeekBar(position,label,onCommit,modifier,enabled,positionLabel,marks,highlights,interactionKey,onPreviewChange,playing,onTouchChange,levels,chapters)
    @Composable override fun Segmented(labels:List<String>,selectedIndex:Int,onSelect:(Int)->Unit,modifier:Modifier)=
        NothingChoice(labels.map{Choice(it)},selectedIndex,onSelect,modifier)
    @Composable override fun MiniPlayer(title:String,subtitle:String?,artwork:UiSlot,playing:Boolean,toggleLabel:String,openLabel:String,
        onToggle:()->Unit,onOpen:()->Unit,modifier:Modifier,progress:(()->Float?)?,extra:LabeledAction?,previous:LabeledAction?,next:LabeledAction?,interactionKey:Any?,toggleEnabled:Boolean,levels:SoundLevels?,time:(()->String)?)=
        NothingMiniPlayer(title,subtitle,artwork,playing,toggleLabel,openLabel,onToggle,onOpen,modifier,progress,extra,previous,next,interactionKey,toggleEnabled,time)
    @Composable override fun Transport(playing:Boolean,toggleLabel:String,onToggle:()->Unit,modifier:Modifier,before:LabeledAction?,after:LabeledAction?,
        enabled:Boolean,leading:LabeledAction?,trailing:LabeledAction?)=
        NothingTransport(playing,toggleLabel,onToggle,modifier,before,after,enabled,leading,trailing)
    @Composable override fun Status(kind:StatusKind,title:String,modifier:Modifier,detail:String?,action:LabeledAction?)=
        NothingStatus(kind,title,modifier,detail,action)
    @Composable override fun Loading(title:String,modifier:Modifier,detail:String?,progress:(()->Float)?,scene:EmptyScene)=
        NothingLoading(title,modifier,detail,progress,scene)
    @Composable override fun BusyMark(modifier:Modifier,label:String?,progress:(()->Float)?,size:Dp,color:Color)=
        NothingBusyMark(modifier,label,progress,size,color)
    override val readingFonts get()=ReadingFonts(typography.hero.fontFamily!!,mono)
    @Composable override fun Floating(modifier:Modifier,corner:Dp,content:UiSlot)=NothingFloating(modifier,corner,content)
    @Composable override fun ArticleToolbar(listen:PlayerAction?,actions:List<PlayerAction>,modifier:Modifier)=NothingArticleToolbar(listen,actions,modifier)
    @Composable override fun ProgressLine(progress:(()->Float)?,modifier:Modifier)=NothingProgressLine(progress,modifier)
    @Composable override fun ReadingProgress(progress:()->Float,modifier:Modifier,small:Boolean)=if(small)NothingProgressLine(progress,modifier) else NothingReadingProgress(progress,modifier)
    @Composable override fun Symbol(symbol:UiSymbol,description:String?,modifier:Modifier,tint:Color)=
        NothingSymbol(symbol,description,modifier,tint.takeOrElse{LocalNothingInk.current})
    @Composable override fun ActionPair(primary:LabeledAction,secondary:LabeledAction?,modifier:Modifier)=NothingActionPair(primary,secondary,modifier)
    @Composable override fun Choice(options:List<Choice>,selectedIndex:Int,onSelect:(Int)->Unit,modifier:Modifier)=NothingChoice(options,selectedIndex,onSelect,modifier)
    @Composable override fun ListGroup(modifier:Modifier,content:UiSlot)=NothingGroup(modifier,content)
    @Composable override fun Switch(checked:Boolean,onCheckedChange:((Boolean)->Unit)?,modifier:Modifier,enabled:Boolean)=
        NothingSwitch(checked,onCheckedChange,modifier,enabled)
    @Composable override fun Panel(onDismiss:()->Unit,closeLabel:String,maxWidth:Dp,content:@Composable ColumnScope.()->Unit)=
        NothingPanel(onDismiss,closeLabel,maxWidth,content)
    @Composable override fun TextField(state:TextFieldState,label:String,modifier:Modifier,secret:Boolean,error:String?,
        keyboardOptions:KeyboardOptions,onKeyboardAction:(()->Unit)?,enabled:Boolean,placeholder:String?,minLines:Int,maxLines:Int,showLabel:Boolean)=
        NothingTextField(state,label,modifier,secret,error,keyboardOptions,onKeyboardAction,enabled,placeholder,minLines,maxLines,showLabel)
    @Composable override fun IconButton(symbol:UiSymbol,label:String,onClick:()->Unit,modifier:Modifier,enabled:Boolean,
        selected:Boolean?,filled:Boolean,symbolModifier:Modifier)=NothingIconButton(symbol,label,onClick,modifier,enabled,selected,symbolModifier)
    @Composable override fun Steps(step:Int,count:Int,modifier:Modifier)=NothingSteps(step,count,modifier)
    @Composable override fun RowStack(content:UiSlot)=content()
    /** Search opens from the dock. */
    @Composable override fun SearchField(state:AppSearchState,hint:String,modifier:Modifier,actions:UiSlot?){}
    @Composable override fun SearchPage(state:AppSearchState,hint:String,backLabel:String,clearLabel:String,onSearch:()->Unit,resultCount:Int?,content:UiSlot)=
        NothingSearchPage(state,hint,backLabel,clearLabel,onSearch,resultCount,content)
    @Composable override fun NoResults(title:String,detail:String,primary:LabeledAction,secondary:LabeledAction,modifier:Modifier)=
        NothingNoResults(title,detail,primary,secondary,modifier)
    @Composable override fun AskOverlay(state:AppAskState,parts:AskParts,modifier:Modifier)=NothingAskOverlay(state,parts,modifier)
    @Composable override fun Question(text:String,attachments:List<AskAttachment>,modifier:Modifier)=NothingQuestion(text,attachments,modifier)
    @Composable override fun Searching(title:String,detail:String?,modifier:Modifier)=NothingSearching(title,detail,modifier)
    @Composable override fun Working(title:String,detail:String?,found:String,count:Int,modifier:Modifier)=NothingWorking(title,detail,found,count,modifier)
    @Composable override fun Answer(blocks:List<AnswerBlock>,sources:List<AnswerSource>,sourcesLabel:String,sourceCount:Int,onSources:()->Unit,openLabel:String,onSource:(AnswerSource)->Unit,title:String?,arriving:Boolean)=
        NothingAnswer(blocks,sources,sourcesLabel,sourceCount,onSources,openLabel,onSource,title,arriving)
    /** The word on the button says it was copied. */
    @Composable override fun AnswerActions(copy:LabeledAction,copied:Boolean,share:LabeledAction,deeper:LabeledAction?,listen:LabeledAction?,isReading:Boolean,modifier:Modifier)=
        NothingAnswerActions(copy,share,deeper,listen,modifier)
    @Composable override fun SourceList(title:String,groups:List<SourceGroup>,openLabel:String,onOpen:(AnswerSource)->Unit,modifier:Modifier)=
        NothingSourceList(title,groups,openLabel,onOpen,modifier)
}
