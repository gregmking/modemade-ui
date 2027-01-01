package com.gregmking.modemade.design.api

import android.graphics.Bitmap
import android.window.SplashScreenView
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.animation.ContentTransform
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

typealias UiSlot = @Composable () -> Unit

enum class SurfaceTone { Page, Surface, Raised, Selected }
enum class TextRole { Display, Headline, Title, Body, Supporting, Label, Caption, Section, Numeric, RowTitle }
enum class TextTone { Content, Secondary, Accent, Error }
enum class ButtonKind { Primary, Secondary, Text }
enum class StatusKind { Empty, Loading, Error }
enum class NavigationLayout { Auto, Bottom, Rail }
enum class ArtworkShape { Rounded, Circle }

/** Adjacent rows with one explicit group. No domain identifiers or routing. */
data class GroupPosition(val index: Int, val count: Int) {
    init { require(count > 0 && index in 0 until count) }
    companion object { val Single = GroupPosition(0, 1) }
}

/** For a skin: how many lines a row's words may take. In large text a setting is read whole. What has a cover is known by that. */
@Composable
fun rowLines(hasCover: Boolean): Int = if (!hasCover && LocalDensity.current.fontScale >= 1.3f) Int.MAX_VALUE else 2

/** A row whose title is a sentence and not a name, such as a headline. [above] goes over it, and a [quiet] one has been dealt with. */
class RowWords(val above: UiSlot? = null, val quiet: Boolean = false)

/** For a skin: how many lines the title of a row with [RowWords] may take. */
@Composable
fun sentenceLines(): Int = if (LocalDensity.current.fontScale >= 1.3f) Int.MAX_VALUE else 3

/** Semantic icon vocabulary; skin supplies glyph. Apps may also supply arbitrary icon slots. */
enum class UiSymbol {
    Albums, AlbumsSelected, Artists, ArtistsSelected, Songs, SongsSelected, Playlists, PlaylistsSelected,
    Podcast, Shows, ShowsSelected, New, NewSelected, History, HistorySelected, Search, Settings, Palette, Back, ChevronRight, More,
    Grid, List, Play, Pause, Shuffle, Previous, Next, Like, LikeFilled, Repeat, RepeatOne, Queue, UpNext, Transcript, Output,
    Timer, Down, Lyrics, Download, Downloaded, Bookmark, BookmarkFilled, Chapters, Info, Check, Close,
    SkipBack, SkipForward, Volume, Sort, Add, Headphones, Folder, Video, Cast, PlaylistsAdd, Equalizer,
    Remove, Muted, Share, Delete, OpenLink, QueueRemove, DragHandle, Refresh, Fullscreen, FullscreenExit,
    Copy, Key, Keyboard, Shield, Undo, Edit, Link, Send, Mic, Photo, File, Screen,
    Sites, Archive, MarkAllRead, TextSettings, Notify,
}

/** Index-based UI navigation only; caller owns routes and separately supplies selected icon. */
data class NavDestination(val label: String, val icon: UiSlot, val selectedIcon: UiSlot? = null)
/**
 * [removes]: as a row swipe, takes the row out of its list, so the row leaves before the action runs. [hint] is what a tap does,
 * for a screen reader, where [label] says something else, such as how long is left. One UI's buttons say it.
 */
data class LabeledAction(val label: String, val onClick: () -> Unit, val enabled: Boolean = true, val icon: UiSlot? = null,
    val removes: Boolean = false, val hint: String? = null)
data class Choice(val label: String, val icon: UiSlot? = null, val iconOnly: Boolean = false)

data class SeekRange(val start: Float, val end: Float)

/** Small skin-owned semantic renderer; layouts may genuinely differ between implementations. */
interface UiSkin {
    /** Skin-specific default; apps may persist and override the preference. */
    val defaultDynamicColor: Boolean get() = true
    /** The color of a heading above a group of rows. */
    val sectionTone: TextTone get() = TextTone.Content
    /** How shared pages are put together. */
    val decisions: SkinDecisions get() = SkinDecisions()
    /** The color of text and icons where this is read. */
    val ink: Color @Composable @ReadOnlyComposable get() = Modemade.tokens.colors.onPage

    /** What an event feels like, with platform touch feedback only. */
    fun haptics(event: UiHaptic): List<HapticBeat> = defaultHaptics(event)

    @Composable
    fun Theme(mode: ThemeMode, dynamicColor: Boolean, content: @Composable (UiTokens) -> Unit)

    @Composable
    fun ArtworkTheme(seed: Color?, dark: Boolean?, content: @Composable (UiTokens) -> Unit)

    @Composable
    fun Scaffold(
        title: String,
        destinations: List<NavDestination>,
        selectedIndex: Int,
        onNavigate: (Int) -> Unit,
        modifier: Modifier,
        navigationLayout: NavigationLayout,
        actions: UiSlot?,
        accessory: UiSlot?,
        showHeader: Boolean,
        header: UiSlot?,
        contentBehindDock: Boolean,
        search: LabeledAction?,
        edgeToEdge: Boolean,
        content: UiSlot,
    )

    @Composable
    fun Surface(
        modifier: Modifier,
        tone: SurfaceTone,
        content: UiSlot,
    )

    @Composable
    fun Text(
        text: String,
        modifier: Modifier,
        role: TextRole,
        tone: TextTone,
        maxLines: Int,
    )

    @Composable
    fun Button(
        label: String,
        onClick: () -> Unit,
        modifier: Modifier,
        kind: ButtonKind,
        enabled: Boolean,
        icon: UiSlot? = null,
    )

    @Composable
    fun Toggle(
        label: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        detail: String?,
        enabled: Boolean,
        leading: UiSlot?,
        /** It is a row among others, so its icon and words line up with theirs. */
        inGroup: Boolean,
    )

    @Composable
    fun ListRow(
        title: String,
        modifier: Modifier,
        subtitle: String?,
        leading: UiSlot?,
        trailing: UiSlot?,
        selected: Boolean?,
        stateDescription: String?,
        enabled: Boolean,
        onClick: (() -> Unit)?,
        onLongClick: (() -> Unit)?,
        groupPosition: GroupPosition,
        artwork: UiSlot?,
        artworkSize: Dp,
        artworkShape: ArtworkShape,
        overline: String?,
        trailingText: String?,
        current: Boolean,
        playing: Boolean,
        liked: Boolean,
        swipeStart: LabeledAction?,
        swipeEnd: LabeledAction?,
        supportingContent: UiSlot?,
        interactionKey: Any?,
        titleMatchRanges: List<IntRange> = emptyList(),
        subtitleMatchRanges: List<IntRange> = emptyList(),
        onLongClickLabel: String? = null,
        words: RowWords? = null,
    )

    @Composable
    fun MediaTile(
        title: String,
        artwork: UiSlot,
        onClick: () -> Unit,
        modifier: Modifier,
        subtitle: String?,
        enabled: Boolean,
        onLongClick: (() -> Unit)?,
        titles: Boolean,
    )

    @Composable
    fun Dialog(
        title: String,
        message: String,
        confirmLabel: String,
        dismissLabel: String,
        onConfirm: () -> Unit,
        onDismiss: () -> Unit,
        destructive: Boolean,
    )

    @Composable
    fun FormDialog(title: String, confirm: LabeledAction, dismiss: LabeledAction, content: @Composable ColumnScope.() -> Unit) =
        DefaultFormDialog(title, confirm, dismiss, content)

    @Composable
    fun Slider(
        value: Float,
        label: String,
        onValueChange: (Float) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
    )

    /** Drawn as the bar that seeks through audio, unless a skin tells the two apart. */
    @Composable
    fun ValueBar(position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier, enabled: Boolean,
        positionLabel: ((Float) -> String?)?, onPreviewChange: ((Float?) -> Unit)?) =
        SeekBar(position, label, onCommit, modifier, enabled, positionLabel, emptyList(), emptyList(), null, onPreviewChange, false, null, null, emptyList())

    @Composable
    fun SeekBar(
        position: () -> Float?,
        label: String,
        onCommit: (Float) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        positionLabel: ((Float) -> String?)?,
        marks: List<Float>,
        highlights: List<SeekRange>,
        interactionKey: Any?,
        onPreviewChange: ((Float?) -> Unit)?,
        playing: Boolean,
        onTouchChange: ((Boolean) -> Unit)?,
        levels: SoundLevels?,
        chapters: List<SeekChapter>,
    )

    @Composable
    fun Segmented(
        labels: List<String>,
        selectedIndex: Int,
        onSelect: (Int) -> Unit,
        modifier: Modifier,
    )

    @Composable
    fun MiniPlayer(
        title: String,
        subtitle: String?,
        artwork: UiSlot,
        playing: Boolean,
        toggleLabel: String,
        openLabel: String,
        onToggle: () -> Unit,
        onOpen: () -> Unit,
        modifier: Modifier,
        progress: (() -> Float?)?,
        extra: LabeledAction?,
        previous: LabeledAction?,
        next: LabeledAction?,
        interactionKey: Any?,
        toggleEnabled: Boolean,
        levels: SoundLevels?,
        time: (() -> String)?,
    )

    @Composable
    fun Transport(
        playing: Boolean,
        toggleLabel: String,
        onToggle: () -> Unit,
        modifier: Modifier,
        before: LabeledAction?,
        after: LabeledAction?,
        enabled: Boolean,
        leading: LabeledAction?,
        trailing: LabeledAction?,
    )

    @Composable
    fun Status(
        kind: StatusKind,
        title: String,
        modifier: Modifier,
        detail: String?,
        action: LabeledAction?,
    )

    /** A wait, in the middle of the space it's given. See [AppLoading]. */
    @Composable
    fun Loading(title: String, modifier: Modifier, detail: String?, progress: (() -> Float)?, scene: EmptyScene)

    /** See [AppBusyMark]. */
    @Composable
    fun BusyMark(modifier: Modifier, label: String?, progress: (() -> Float)?, size: Dp, color: Color)

    /** See [AppProgressLine]. */
    @Composable
    fun ProgressLine(progress: (() -> Float)?, modifier: Modifier)

    /** See [AppReadingProgress]. */
    @Composable
    fun ReadingProgress(progress: () -> Float, modifier: Modifier, small: Boolean) = ProgressLine(progress, modifier)

    @Composable
    fun Symbol(
        symbol: UiSymbol,
        description: String?,
        modifier: Modifier,
        tint: Color,
    )

    @Composable
    fun ActionPair(
        primary: LabeledAction,
        secondary: LabeledAction?,
        modifier: Modifier,
    )

    @Composable
    fun Choice(
        options: List<Choice>,
        selectedIndex: Int,
        onSelect: (Int) -> Unit,
        modifier: Modifier,
    )

    @Composable
    fun ListGroup(
        modifier: Modifier,
        content: UiSlot,
    )

    /** Just the switch. A null [onCheckedChange] draws it inside a row that does the toggling. */
    @Composable
    fun Switch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier, enabled: Boolean)

    @Composable
    fun Panel(onDismiss: () -> Unit, closeLabel: String, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit)

    @Composable
    fun TextField(
        state: TextFieldState, label: String, modifier: Modifier, secret: Boolean, error: String?,
        keyboardOptions: KeyboardOptions, onKeyboardAction: (() -> Unit)?, enabled: Boolean,
        placeholder: String?, minLines: Int, maxLines: Int, showLabel: Boolean,
    )

    /** [selected] is null for a plain button. [filled] sits on its own background. */
    @Composable
    fun IconButton(symbol: UiSymbol, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean,
        selected: Boolean?, filled: Boolean, symbolModifier: Modifier)

    /** One of a few numbered steps. The caller describes it aloud. */
    @Composable
    fun Steps(step: Int, count: Int, modifier: Modifier)

    /** The fonts an article can be read in, besides the skin's own. The phone's, unless the skin has some. */
    val readingFonts: ReadingFonts get() = ReadingFonts(FontFamily.Serif, FontFamily.Monospace)

    /** A piece that floats over a page, such as [AppReadingPlayer]. */
    @Composable
    fun Floating(modifier: Modifier, corner: Dp, content: UiSlot) =
        Surface(modifier.shadow(8.dp, RoundedCornerShape(corner)).clip(RoundedCornerShape(corner)), SurfaceTone.Raised, content)

    /** See [AppArticleToolbar]. */
    @Composable
    fun ArticleToolbar(listen: PlayerAction?, actions: List<PlayerAction>, modifier: Modifier) =
        Floating(modifier, 28.dp) { Row(Modifier.padding(4.dp)) { for (it in listOfNotNull(listen) + actions) AppIconButton(it.symbol, it.label, it.onClick, enabled = it.enabled, selected = it.checked) } }

    /** Lets the grouped rows of a lazy list respond to each other's swipes. Draws nothing. */
    @Composable
    fun RowStack(content: UiSlot)

    @Composable
    fun SearchField(state: AppSearchState, hint: String, modifier: Modifier, actions: UiSlot?)

    @Composable
    fun SearchPage(state: AppSearchState, hint: String, backLabel: String, clearLabel: String, onSearch: () -> Unit, resultCount: Int?, content: UiSlot)

    @Composable
    fun NoResults(title: String, detail: String, primary: LabeledAction, secondary: LabeledAction, modifier: Modifier)

    /** See [AppAskOverlay]. */
    @Composable
    fun AskOverlay(state: AppAskState, parts: AskParts, modifier: Modifier)

    @Composable
    fun Question(text: String, attachments: List<AskAttachment>, modifier: Modifier)

    @Composable
    fun Searching(title: String, detail: String?, modifier: Modifier)

    @Composable
    fun Working(title: String, detail: String?, found: String, count: Int, modifier: Modifier)

    /** See [AppAnswer]. [AnswerWords] sets the text. */
    @Composable
    fun Answer(blocks: List<AnswerBlock>, sources: List<AnswerSource>, sourcesLabel: String, sourceCount: Int, onSources: () -> Unit, openLabel: String, onSource: (AnswerSource) -> Unit, title: String?, arriving: Boolean)

    /** [copy] already says what it should. [copied] is on for the moment after it was used. */
    @Composable
    fun AnswerActions(copy: LabeledAction, copied: Boolean, share: LabeledAction, deeper: LabeledAction?, listen: LabeledAction?, isReading: Boolean, modifier: Modifier)

    @Composable
    fun SourceList(title: String, groups: List<SourceGroup>, openLabel: String, onOpen: (AnswerSource) -> Unit, modifier: Modifier)

    // What follows has a plain default built from the pieces above, so a new skin can leave it for later.

    @Composable
    fun PlayerActions(actions: List<PlayerAction>, modifier: Modifier) = DefaultPlayerActions(actions, modifier)

    @Composable
    fun IconGroup(actions: List<PlayerAction>, modifier: Modifier, tinted: Boolean) = DefaultPlayerActions(actions, modifier)

    @Composable
    fun LikeButton(liked: Boolean, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean) =
        IconButton(if (liked) UiSymbol.LikeFilled else UiSymbol.Like, label, onClick, modifier, enabled, liked, false, Modifier)

    @Composable
    fun PlayButton(playing: Boolean, label: String, onToggle: () -> Unit, modifier: Modifier, enabled: Boolean, icon: Dp) =
        IconButton(if (playing) UiSymbol.Pause else UiSymbol.Play, label, onToggle, modifier, enabled, null, true, Modifier.size(icon))

    @Composable
    fun MadeUpCover(title: String, modifier: Modifier) = DefaultMadeUpCover(title, modifier)

    @Composable
    fun CoverStrip(covers: List<StripCover>, modifier: Modifier) = DefaultCoverStrip(covers, modifier)

    /** A row's place in its list, or a sign that it's the one playing. */
    @Composable
    fun RowNumber(number: Int, current: Boolean, playing: Boolean, modifier: Modifier) =
        Text(if (decisions.paddedNumbers) number.toString().padStart(2, '0') else number.toString(), modifier, TextRole.Numeric,
            if (current) TextTone.Content else TextTone.Secondary, 1)

    /**
     * Takes the launch mark off the finished page. Must end by removing [splash]. Not called with
     * animations off.
     */
    fun endLaunch(splash: SplashScreenView) = fadeLaunch(splash)

    /** Widget colors from a cover, or null where the skin keeps its own colors around every cover. */
    fun widgetPalette(cover: Bitmap, dark: Boolean): WidgetPalette? = null

    /** A cover for a home screen widget, [size] pixels square. */
    fun widgetCover(source: Bitmap, size: Int, place: WidgetCover, density: Float): Bitmap = plainWidgetCover(source, size, density)

    /**
     * How far along the audio is, for a home screen widget. [level] is how loud each place in it is, when that's
     * known, and [marks] are where its chapters start.
     */
    fun widgetProgress(width: Int, height: Int, density: Float, fraction: Float, ink: WidgetInk, level: ((Float) -> Float?)? = null,
        marks: List<Float> = emptyList()): Bitmap = plainWidgetProgress(width, height, density, fraction, ink)

    /** The skin's own widget colors, as resources. */
    val widgetColors: WidgetColors

    /** How high the progress in a widget is drawn, in dp, where there's room for it. */
    val widgetProgressHeight: Int get() = 16

    /** The background of a widget's main play button, for a skin whose button changes shape while something plays. Null keeps the layout's. */
    fun widgetPlayShape(playing: Boolean): Int? = null

    /** The background of row [index] of [count] in a widget's list, for a skin whose rows change shape with their place. Null keeps the layout's. */
    fun widgetRowShape(index: Int, count: Int): Int? = null

    /** How far along the audio is, around a cover of [size] pixels, for a skin that shows it there. A negative [fraction] is no audio. */
    fun widgetRing(size: Int, density: Float, fraction: Float, ink: WidgetInk): Bitmap? = null

    /** The outline of the [index]th person's picture in a row. */
    fun portraitShape(index: Int): Shape = CircleShape

    /** [mark] is the app's own color, for a skin that draws in it. Unspecified where the app gave none. */
    @Composable
    fun EmptyPage(title: String, detail: String, action: LabeledAction?, modifier: Modifier, mark: Color, scene: EmptyScene) =
        Status(StatusKind.Empty, title, modifier, detail, action)

    @Composable
    fun SettingBadge(tone: SettingTone, modifier: Modifier, content: UiSlot) = DefaultSettingBadge(modifier, content)

    @Composable
    fun AboutCard(name: String, version: String, summary: String?, mark: UiSlot, modifier: Modifier) =
        DefaultAboutCard(name, version, summary, mark, modifier)

    @Composable
    fun ThemePreview(mode: ThemeMode, onMode: (ThemeMode) -> Unit, labels: List<String>, modifier: Modifier) =
        DefaultThemePreview(mode, onMode, labels, modifier)

    @Composable
    fun StatsChart(values: List<Long>, highlight: Int?, labels: List<ChartLabel>, description: String, modifier: Modifier, height: Dp, color: Color) =
        DefaultStatsChart(values, highlight, labels, description, modifier, height)

    @Composable
    fun LevelMeter(level: () -> Float, active: Boolean, modifier: Modifier, height: Dp, color: Color) = DefaultLevelMeter(level, active, modifier, height, color)

    /** The index beside a long list. [section] is the current label, [letters] every label in order. */
    @Composable
    fun ScrollIndex(section: String, letters: List<String>, fraction: () -> Float, dragging: Boolean, modifier: Modifier) =
        DefaultScrollIndex(section, fraction, dragging, modifier)

    /** A page of text, rows and buttons. See [AppPage]. */
    @Composable
    fun Page(title: String, backLabel: String, onBack: (() -> Unit)?, modifier: Modifier, foot: (@Composable ColumnScope.() -> Unit)?,
        above: UiSlot?, aside: UiSlot?, titleStyle: TextStyle, content: @Composable ColumnScope.() -> Unit) =
        DefaultPage(title, backLabel, onBack, modifier, foot, above, aside, titleStyle, content)

    /** The first page of an app, for a skin with a page of its own for it. Otherwise it is [plain]. The first of [actions] is the one to take. */
    @Composable
    fun WelcomePage(symbol: UiSymbol, title: String, detail: String, actions: List<LabeledAction>, plain: UiSlot) = plain()

    /** How a page arrives and leaves. [direction] is 1 to the next tab and -1 to the previous one. */
    fun pageTransform(move: PageMove, direction: Int): ContentTransform = defaultPageTransform()
}
