package com.gregmking.modemade.design.oneui

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*

/** After One UI 9.5, in Foundation only. No Samsung code, icons or fonts. */
object OneUiSkin : UiSkin {
    override val defaultDynamicColor = false
    override val sectionTone = TextTone.Secondary
    override val decisions = SkinDecisions(recentStrip = false, searchGallery = false, resultFigures = false, playerInSearch = true, coverColors = false,
        fullBleedCover = false, aboutCard = false, titleInBar = true, recapFillsScreen = true, centeredIntro = true, rowAction = ButtonKind.Text, listsInPlayer = true, loadsAsRows = true,
        coverGrid = CoverGrid(columns = 2, minimum = 160.dp, gap = 16.dp, rowGap = 16.dp, edge = 24.dp),
        articles = ArticleLook(leadApart = true, leadInset = 0.dp, markCorner = 32, header = ArticleHeader.Deck, quote = QuoteLook.Card,
            spoken = SpokenLook.Accent, groupedSettings = false, outlinedChoice = true))
    override val ink: Color @Composable @ReadOnlyComposable get() = LocalOneUiInk.current
    override val widgetColors = WidgetColors(R.color.modemade_widget_title, R.color.modemade_widget_subtitle, R.color.modemade_widget_play_bg, R.color.modemade_widget_play_fg,
        R.color.modemade_widget_skip_bg, R.color.modemade_widget_icon, R.color.modemade_widget_rest, R.color.modemade_widget_accent)

    @Composable override fun Surface(modifier: Modifier, tone: SurfaceTone, content: UiSlot) {
        val c = Modemade.tokens.colors
        val (fill, ink) = when (tone) {
            SurfaceTone.Page -> c.page to c.onPage
            SurfaceTone.Surface -> c.surface to c.onSurface
            SurfaceTone.Raised -> c.raised to c.onRaised
            SurfaceTone.Selected -> c.selected to c.onSelected
        }
        Box(modifier.then(if (tone == SurfaceTone.Page) Modifier else Modifier.clip(Modemade.tokens.shapes.surface)).background(fill)) {
            CompositionLocalProvider(LocalOneUiInk provides ink, LocalOneUiFill provides fill, content = content)
        }
    }

    @Composable override fun Theme(mode: ThemeMode, dynamicColor: Boolean, content: @Composable (UiTokens) -> Unit) = OneUiTheme(mode, content)
    @Composable override fun ArtworkTheme(seed: Color?, dark: Boolean?, content: @Composable (UiTokens) -> Unit) = OneUiArtworkTheme(seed, dark, content)
    @Composable override fun Scaffold(title: String, destinations: List<NavDestination>, selectedIndex: Int, onNavigate: (Int) -> Unit,
        modifier: Modifier, navigationLayout: NavigationLayout, actions: UiSlot?, accessory: UiSlot?, showHeader: Boolean, header: UiSlot?,
        contentBehindDock: Boolean, search: LabeledAction?, edgeToEdge: Boolean, content: UiSlot) =
        OneUiScaffold(title, destinations, selectedIndex, onNavigate, modifier, navigationLayout, actions, accessory, showHeader, header, contentBehindDock, edgeToEdge, content)
    @Composable override fun Text(text: String, modifier: Modifier, role: TextRole, tone: TextTone, maxLines: Int) = OneUiText(text, modifier, role, tone, maxLines)
    @Composable override fun Button(label: String, onClick: () -> Unit, modifier: Modifier, kind: ButtonKind, enabled: Boolean, icon: UiSlot?) =
        OneUiButton(label, onClick, modifier, kind, enabled, icon)
    @Composable override fun Toggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier, detail: String?,
        enabled: Boolean, leading: UiSlot?, inGroup: Boolean) =
        OneUiToggle(label, checked, onCheckedChange, modifier, detail, enabled, leading, inGroup)
    @Composable override fun ListRow(title: String, modifier: Modifier, subtitle: String?, leading: UiSlot?, trailing: UiSlot?, selected: Boolean?,
        stateDescription: String?, enabled: Boolean, onClick: (() -> Unit)?, onLongClick: (() -> Unit)?, groupPosition: GroupPosition,
        artwork: UiSlot?, artworkSize: Dp, artworkShape: ArtworkShape, overline: String?, trailingText: String?, current: Boolean, playing: Boolean,
        liked: Boolean, swipeStart: LabeledAction?, swipeEnd: LabeledAction?, supportingContent: UiSlot?, interactionKey: Any?,
        titleMatchRanges: List<IntRange>, subtitleMatchRanges: List<IntRange>, onLongClickLabel: String?, words: RowWords?) =
        OneUiMediaRow(title, modifier, subtitle, leading, trailing, selected, stateDescription, enabled, onClick, onLongClick, groupPosition, artwork, artworkSize, artworkShape,
            overline, trailingText, current, liked, swipeStart, swipeEnd, supportingContent, interactionKey, titleMatchRanges, subtitleMatchRanges, onLongClickLabel, words)
    @Composable override fun MediaTile(title: String, artwork: UiSlot, onClick: () -> Unit, modifier: Modifier, subtitle: String?, enabled: Boolean,
        onLongClick: (() -> Unit)?, titles: Boolean) =
        OneUiMediaTile(title, artwork, onClick, modifier, subtitle, enabled, onLongClick, titles)
    @Composable override fun Dialog(title: String, message: String, confirmLabel: String, dismissLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit, destructive: Boolean) =
        OneUiDialog(title, message, confirmLabel, dismissLabel, onConfirm, onDismiss, destructive)
    @Composable override fun FormDialog(title: String, confirm: LabeledAction, dismiss: LabeledAction, content: @Composable ColumnScope.() -> Unit) =
        OneUiFormDialog(title, confirm, dismiss, content)
    @Composable override fun ValueBar(position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier, enabled: Boolean,
        positionLabel: ((Float) -> String?)?, onPreviewChange: ((Float?) -> Unit)?) =
        OneUiValueBar(position, label, onCommit, modifier, enabled, positionLabel, onPreviewChange)
    @Composable override fun Slider(value: Float, label: String, onValueChange: (Float) -> Unit, modifier: Modifier, enabled: Boolean) =
        OneUiSlider(value, label, onValueChange, modifier, enabled)
    @Composable override fun SeekBar(position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier, enabled: Boolean,
        positionLabel: ((Float) -> String?)?, marks: List<Float>, highlights: List<SeekRange>, interactionKey: Any?,
        onPreviewChange: ((Float?) -> Unit)?, playing: Boolean, onTouchChange: ((Boolean) -> Unit)?, levels: SoundLevels?,
        chapters: List<SeekChapter>) =
        OneUiSeekBar(position, label, onCommit, modifier, enabled, positionLabel, marks, highlights, interactionKey, onPreviewChange, onTouchChange, chapters)
    @Composable override fun Segmented(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) =
        OneUiChoice(labels.map { Choice(it) }, selectedIndex, onSelect, modifier)
    @Composable override fun MiniPlayer(title: String, subtitle: String?, artwork: UiSlot, playing: Boolean, toggleLabel: String, openLabel: String,
        onToggle: () -> Unit, onOpen: () -> Unit, modifier: Modifier, progress: (() -> Float?)?, extra: LabeledAction?, previous: LabeledAction?,
        next: LabeledAction?, interactionKey: Any?, toggleEnabled: Boolean, levels: SoundLevels?, time: (() -> String)?) =
        OneUiMiniPlayer(title, subtitle, artwork, playing, toggleLabel, openLabel, onToggle, onOpen, modifier, extra, previous, next, interactionKey, toggleEnabled)
    @Composable override fun Transport(playing: Boolean, toggleLabel: String, onToggle: () -> Unit, modifier: Modifier, before: LabeledAction?,
        after: LabeledAction?, enabled: Boolean, leading: LabeledAction?, trailing: LabeledAction?) =
        OneUiTransport(playing, toggleLabel, onToggle, modifier, before, after, enabled, leading, trailing)
    @Composable override fun Status(kind: StatusKind, title: String, modifier: Modifier, detail: String?, action: LabeledAction?) =
        OneUiStatus(kind, title, modifier, detail, action)
    @Composable override fun Loading(title: String, modifier: Modifier, detail: String?, progress: (() -> Float)?, scene: EmptyScene) =
        OneUiLoading(title, modifier, detail, progress, scene)
    @Composable override fun BusyMark(modifier: Modifier, label: String?, progress: (() -> Float)?, size: Dp, color: Color) =
        OneUiBusyMark(modifier, label, progress, size, color)
    @Composable override fun Floating(modifier: Modifier, corner: Dp, content: UiSlot) = OneUiFloating(modifier, corner, content)
    @Composable override fun ArticleToolbar(listen: PlayerAction?, actions: List<PlayerAction>, modifier: Modifier) = OneUiArticleToolbar(listen, actions, modifier)
    @Composable override fun ProgressLine(progress: (() -> Float)?, modifier: Modifier) = OneUiProgressLine(progress, modifier)
    @Composable override fun Symbol(symbol: UiSymbol, description: String?, modifier: Modifier, tint: Color) =
        OneUiSymbol(symbol, description, modifier, tint.takeOrElse { LocalOneUiInk.current })
    @Composable override fun ActionPair(primary: LabeledAction, secondary: LabeledAction?, modifier: Modifier) = OneUiActionPair(primary, secondary, modifier)
    @Composable override fun Choice(options: List<Choice>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) =
        OneUiChoice(options, selectedIndex, onSelect, modifier)
    @Composable override fun ListGroup(modifier: Modifier, content: UiSlot) = OneUiGroup(modifier, content)
    @Composable override fun Switch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier, enabled: Boolean) =
        OneUiSwitch(checked, onCheckedChange, modifier, enabled)
    @Composable override fun Panel(onDismiss: () -> Unit, closeLabel: String, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit) =
        OneUiPanel(onDismiss, closeLabel, maxWidth, content)
    @Composable override fun TextField(state: TextFieldState, label: String, modifier: Modifier, secret: Boolean, error: String?,
        keyboardOptions: KeyboardOptions, onKeyboardAction: (() -> Unit)?, enabled: Boolean, placeholder: String?, minLines: Int, maxLines: Int,
        showLabel: Boolean) =
        OneUiTextField(state, label, modifier, secret, error, keyboardOptions, onKeyboardAction, enabled, placeholder, minLines, maxLines, showLabel)
    @Composable override fun IconButton(symbol: UiSymbol, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean,
        selected: Boolean?, filled: Boolean, symbolModifier: Modifier) =
        OneUiIconButton(symbol, label, onClick, modifier, enabled, selected, symbolModifier)
    @Composable override fun Steps(step: Int, count: Int, modifier: Modifier) = OneUiSteps(step, count, modifier)
    @Composable override fun RowStack(content: UiSlot) = content()
    @Composable override fun SearchField(state: AppSearchState, hint: String, modifier: Modifier, actions: UiSlot?) = OneUiSearchField(state, hint, modifier, actions)
    @Composable override fun SearchPage(state: AppSearchState, hint: String, backLabel: String, clearLabel: String, onSearch: () -> Unit,
        resultCount: Int?, content: UiSlot) =
        OneUiSearchPage(state, hint, backLabel, clearLabel, onSearch, resultCount, content)
    @Composable override fun NoResults(title: String, detail: String, primary: LabeledAction, secondary: LabeledAction, modifier: Modifier) =
        OneUiNoResults(title, detail, primary, secondary, modifier)
    @Composable override fun AskOverlay(state: AppAskState, parts: AskParts, modifier: Modifier) = OneUiAskOverlay(state, parts, modifier)
    @Composable override fun Question(text: String, attachments: List<AskAttachment>, modifier: Modifier) = OneUiQuestion(text, attachments, modifier)
    @Composable override fun Searching(title: String, detail: String?, modifier: Modifier) = OneUiSearching(title, detail, modifier)
    @Composable override fun Working(title: String, detail: String?, found: String, count: Int, modifier: Modifier) =
        OneUiWorking(title, detail, found, count, modifier)
    @Composable override fun Answer(blocks: List<AnswerBlock>, sources: List<AnswerSource>, sourcesLabel: String, sourceCount: Int,
        onSources: () -> Unit, openLabel: String, onSource: (AnswerSource) -> Unit, title: String?, arriving: Boolean) =
        OneUiAnswer(blocks, sources, sourcesLabel, sourceCount, onSources, openLabel, onSource, title, arriving)
    @Composable override fun AnswerActions(copy: LabeledAction, copied: Boolean, share: LabeledAction, deeper: LabeledAction?,
        listen: LabeledAction?, isReading: Boolean, modifier: Modifier) =
        OneUiAnswerActions(copy, copied, share, deeper, listen, isReading, modifier)
    @Composable override fun SourceList(title: String, groups: List<SourceGroup>, openLabel: String, onOpen: (AnswerSource) -> Unit,
        modifier: Modifier) =
        OneUiSourceList(title, groups, openLabel, onOpen, modifier)
    @Composable override fun LevelMeter(level: () -> Float, active: Boolean, modifier: Modifier, height: Dp, color: Color) = OneUiLevelMeter(level, active, modifier, height, color)
    @Composable override fun PlayButton(playing: Boolean, label: String, onToggle: () -> Unit, modifier: Modifier, enabled: Boolean, icon: Dp) =
        OneUiPlay(playing, label, onToggle, modifier, enabled, icon)
    @Composable override fun IconGroup(actions: List<PlayerAction>, modifier: Modifier, tinted: Boolean) = OneUiIconGroup(actions, modifier)
    @Composable override fun LikeButton(liked: Boolean, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean) =
        OneUiLikeButton(liked, label, onClick, modifier, enabled)
    @Composable override fun MadeUpCover(title: String, modifier: Modifier) = OneUiMadeUpCover(title, modifier)
    @Composable override fun SettingBadge(tone: SettingTone, modifier: Modifier, content: UiSlot) = Unit
    @Composable override fun StatsChart(values: List<Long>, highlight: Int?, labels: List<ChartLabel>, description: String, modifier: Modifier, height: Dp, color: Color) =
        OneUiStatsChart(values, highlight, labels, description, modifier, height, color)
    @Composable override fun ScrollIndex(section: String, letters: List<String>, fraction: () -> Float, dragging: Boolean, modifier: Modifier) =
        OneUiScrollIndex(section, fraction, dragging, modifier)
    @Composable override fun Page(title: String, backLabel: String, onBack: (() -> Unit)?, modifier: Modifier, foot: (@Composable ColumnScope.() -> Unit)?,
        above: UiSlot?, aside: UiSlot?, titleStyle: TextStyle, content: @Composable ColumnScope.() -> Unit) =
        OneUiPage(title, backLabel, onBack, modifier, foot, above, aside, titleStyle, content)
    override fun widgetPalette(cover: Bitmap, dark: Boolean) = oneUiWidgetPalette(cover)
    override fun widgetCover(source: Bitmap, size: Int, place: WidgetCover, density: Float) = oneUiWidgetCover(source, size, place, density)
    /** A pause is a lighter tap than a start. */
    override fun haptics(event: UiHaptic): List<HapticBeat> =
        if (event == UiHaptic.Pause) listOf(HapticBeat(HapticFeedbackType.KeyboardTap)) else defaultHaptics(event)
}
