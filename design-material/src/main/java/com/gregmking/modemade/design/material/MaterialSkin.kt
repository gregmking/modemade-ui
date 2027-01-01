package com.gregmking.modemade.design.material

import android.graphics.Bitmap
import android.window.SplashScreenView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Shape
import androidx.compose.runtime.ReadOnlyComposable
import com.gregmking.modemade.design.api.AnswerBlock
import com.gregmking.modemade.design.api.AnswerSource
import com.gregmking.modemade.design.api.AppAskState
import com.gregmking.modemade.design.api.AskAttachment
import com.gregmking.modemade.design.api.AskParts
import com.gregmking.modemade.design.api.SourceGroup
import com.gregmking.modemade.design.api.EmptyScene
import com.gregmking.modemade.design.api.SettingTone
import com.gregmking.modemade.design.api.ChartLabel
import androidx.compose.material3.LocalTextStyle
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.SoundLevels
import com.gregmking.modemade.design.api.StripCover
import com.gregmking.modemade.design.api.SkinDecisions
import com.gregmking.modemade.design.api.CoverGrid
import androidx.compose.ui.text.TextStyle
import com.gregmking.modemade.design.api.SeekChapter
import com.gregmking.modemade.design.api.PlayerAction
import com.gregmking.modemade.design.api.PageMove
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.gregmking.modemade.design.api.ArtworkShape
import com.gregmking.modemade.design.api.AppSearchState
import com.gregmking.modemade.design.api.GroupPosition
import com.gregmking.modemade.design.api.Choice
import com.gregmking.modemade.design.api.UiSymbol
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Scaffold as M3Scaffold
import androidx.compose.material3.Slider as M3Slider
import androidx.compose.material3.Surface as M3Surface
import androidx.compose.material3.Text as M3Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.NavigationLayout
import com.gregmking.modemade.design.api.RowWords
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.StatusKind
import com.gregmking.modemade.design.api.SurfaceTone
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.api.WidgetColors
import com.gregmking.modemade.design.api.WidgetCover
import com.gregmking.modemade.design.api.WidgetInk
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiTokens
import com.gregmking.modemade.design.api.normalizedProgress

/** Material 3 Expressive rendering, kept out of the neutral API. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
object MaterialSkin : UiSkin {
    override val sectionTone = TextTone.Accent
    override val decisions = SkinDecisions(
        coverGrid = CoverGrid(columns = 2, minimum = 150.dp, gap = 12.dp, rowGap = 16.dp, edge = 16.dp),
        fullBleedCover = false, titleInBar = true, recapFillsScreen = true)
    override val ink: Color @Composable @ReadOnlyComposable get() = LocalContentColor.current

    override fun haptics(event: UiHaptic) = materialHaptics(event)
    override fun pageTransform(move: PageMove, direction: Int) = materialPageTransform(move, direction)
    override fun widgetPalette(cover: Bitmap, dark: Boolean) = materialWidgetPalette(cover, dark)
    override val widgetColors = WidgetColors(R.color.modemade_widget_title, R.color.modemade_widget_subtitle, R.color.modemade_widget_play_bg, R.color.modemade_widget_play_fg,
        R.color.modemade_widget_skip_bg, R.color.modemade_widget_icon, R.color.modemade_widget_rest, R.color.modemade_widget_accent)
    override fun widgetPlayShape(playing: Boolean) = if (playing) R.drawable.modemade_widget_playing else R.drawable.modemade_widget_play
    override fun widgetRowShape(index: Int, count: Int) = when {
        count == 1 -> R.drawable.modemade_widget_row_only
        index == 0 -> R.drawable.modemade_widget_row_first
        index == count - 1 -> R.drawable.modemade_widget_row_last
        else -> R.drawable.modemade_widget_row_middle
    }
    override fun widgetCover(source: Bitmap, size: Int, place: WidgetCover, density: Float) = materialWidgetCover(source, size, place, density)
    override fun widgetProgress(width: Int, height: Int, density: Float, fraction: Float, ink: WidgetInk, level: ((Float) -> Float?)?, marks: List<Float>) =
        materialWidgetProgress(width, height, density, fraction, ink)
    override fun endLaunch(splash: SplashScreenView) = swellLaunchMark(splash)
    override fun portraitShape(index: Int): Shape = PortraitShapes[index.mod(PortraitShapes.size)]

    @Composable
    override fun PlayerActions(actions: List<PlayerAction>, modifier: Modifier) = MaterialPlayerActions(actions, modifier)

    @Composable
    override fun IconGroup(actions: List<PlayerAction>, modifier: Modifier, tinted: Boolean) = MaterialIconGroup(actions, modifier)

    @Composable
    override fun LikeButton(liked: Boolean, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean) =
        MaterialLikeButton(liked, label, onClick, modifier, enabled)

    @Composable
    override fun PlayButton(playing: Boolean, label: String, onToggle: () -> Unit, modifier: Modifier, enabled: Boolean, icon: Dp) =
        MaterialPlayButton(playing, label, onToggle, modifier, enabled, icon)

    @Composable
    override fun CoverStrip(covers: List<StripCover>, modifier: Modifier) = MaterialCoverStrip(covers, modifier)

    @Composable
    override fun RowNumber(number: Int, current: Boolean, playing: Boolean, modifier: Modifier) {
        // The number keeps its room under the mark, so the title beside it doesn't wrap differently when its song plays.
        Box(modifier.widthIn(min = 24.dp), contentAlignment = Alignment.Center) {
            M3Text(number.toString(), if (current) Modifier.alpha(0f).clearAndSetSemantics {} else Modifier, color = Modemade.tokens.colors.secondaryText,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"))
            if (current) CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary) { MaterialWaveMark(playing, Modifier.size(24.dp, 20.dp)) }
        }
    }

    @Composable
    override fun MadeUpCover(title: String, modifier: Modifier) = MaterialMadeUpCover(title, modifier)

    @Composable
    override fun EmptyPage(title: String, detail: String, action: LabeledAction?, modifier: Modifier, mark: Color, scene: EmptyScene) =
        MaterialEmptyPage(title, detail, action, modifier, mark, scene)

    @Composable
    override fun SettingBadge(tone: SettingTone, modifier: Modifier, content: UiSlot) = MaterialSettingBadge(tone, modifier, content)

    @Composable
    override fun AboutCard(name: String, version: String, summary: String?, mark: UiSlot, modifier: Modifier) =
        MaterialAboutCard(name, version, summary, mark, modifier)

    @Composable
    override fun ThemePreview(mode: ThemeMode, onMode: (ThemeMode) -> Unit, labels: List<String>, modifier: Modifier) =
        MaterialThemePreview(mode, onMode, labels, modifier)

    @Composable
    override fun StatsChart(values: List<Long>, highlight: Int?, labels: List<ChartLabel>, description: String, modifier: Modifier, height: Dp, color: Color) =
        MaterialStatsChart(values, highlight, labels, description, modifier, height)

    @Composable
    override fun LevelMeter(level: () -> Float, active: Boolean, modifier: Modifier, height: Dp, color: Color) = MaterialLevelMeter(level, active, modifier, height, color)

    @Composable
    override fun ScrollIndex(section: String, letters: List<String>, fraction: () -> Float, dragging: Boolean, modifier: Modifier) =
        MaterialScrollIndex(section, fraction, dragging, modifier)

    @Composable
    override fun Theme(mode: ThemeMode, dynamicColor: Boolean, content: @Composable (UiTokens) -> Unit) {
        ExpressiveTheme(mode, dynamicColor, content)
    }

    @Composable
    override fun ArtworkTheme(seed: Color?, dark: Boolean?, content: @Composable (UiTokens) -> Unit) {
        ExpressiveArtworkTheme(seed, dark, content = content)
    }

    @Composable
    override fun Scaffold(
        title: String, destinations: List<NavDestination>, selectedIndex: Int,
        onNavigate: (Int) -> Unit, modifier: Modifier, navigationLayout: NavigationLayout,
        actions: UiSlot?, accessory: UiSlot?, showHeader: Boolean, header: UiSlot?, contentBehindDock: Boolean, search: LabeledAction?,
        edgeToEdge: Boolean, content: UiSlot,
    ) {
        if (edgeToEdge) return MaterialEdgeScaffold(destinations, selectedIndex, onNavigate, modifier, navigationLayout, accessory, content)
        val colors = Modemade.tokens.colors
        BoxWithConstraints(modifier.fillMaxSize()) {
            val rail = destinations.isNotEmpty() && roomForRail(navigationLayout, maxWidth)
            val bottom = destinations.isNotEmpty() && !rail
            M3Scaffold(
                containerColor = colors.page,
                contentColor = colors.onPage,
                topBar = {
                    if (showHeader) {
                        if (header != null) {
                            Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) { header() }
                        } else {
                            TopAppBar(
                                title = { M3Text(title, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                actions = { actions?.invoke() },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.page, titleContentColor = colors.onPage),
                            )
                        }
                    }
                },
                bottomBar = {
                    if (accessory != null || bottom) Column {
                        if (accessory != null) Box(
                            Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                                .then(if (bottom) Modifier else Modifier.navigationBarsPadding()),
                        ) { accessory() }
                        if (bottom) MaterialTabs(destinations, selectedIndex, onNavigate)
                    }
                },
            ) { padding ->
                Row(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                    if (rail) MaterialRail(destinations, selectedIndex, onNavigate)
                    Box(Modifier.weight(1f).fillMaxHeight()) { content() }
                }
            }
        }
    }

    @Composable
    override fun Page(title: String, backLabel: String, onBack: (() -> Unit)?, modifier: Modifier, foot: (@Composable ColumnScope.() -> Unit)?,
        above: UiSlot?, aside: UiSlot?, titleStyle: TextStyle, content: @Composable ColumnScope.() -> Unit) =
        MaterialPage(title, backLabel, onBack, modifier, foot, above, aside, titleStyle, content)

    @Composable
    override fun WelcomePage(symbol: UiSymbol, title: String, detail: String, actions: List<LabeledAction>, plain: UiSlot) =
        MaterialWelcomePage(symbol, title, detail, actions)

    @Composable
    override fun Surface(modifier: Modifier, tone: SurfaceTone, content: UiSlot) {
        val colors = Modemade.tokens.colors
        val (color, foreground) = when (tone) {
            SurfaceTone.Page -> colors.page to colors.onPage
            SurfaceTone.Surface -> colors.surface to colors.onSurface
            SurfaceTone.Raised -> colors.raised to colors.onRaised
            SurfaceTone.Selected -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        }
        M3Surface(
            modifier = modifier,
            color = color,
            contentColor = foreground,
            shape = if (tone == SurfaceTone.Page) androidx.compose.ui.graphics.RectangleShape else Modemade.tokens.shapes.surface,
            content = content,
        )
    }

    @Composable
    override fun Text(text: String, modifier: Modifier, role: TextRole, tone: TextTone, maxLines: Int) {
        val type = Modemade.tokens.typography
        val colors = Modemade.tokens.colors
        val style = when (role) {
            TextRole.Display -> type.display
            TextRole.Headline -> type.headline
            TextRole.Title -> type.title
            TextRole.Body -> type.body
            TextRole.Supporting -> type.supporting
            TextRole.Label -> type.label
            TextRole.Caption -> type.caption
            TextRole.Section -> type.section
            TextRole.Numeric -> type.numeric
            TextRole.RowTitle -> type.rowTitle
        }
        val color = when (tone) {
            TextTone.Content -> LocalContentColor.current
            TextTone.Secondary -> colors.secondaryText
            TextTone.Accent -> colors.accent
            TextTone.Error -> colors.error
        }
        M3Text(text, modifier, color = color, style = style, maxLines = maxLines.coerceAtLeast(1),
            overflow = if (maxLines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis)
    }

    @Composable
    override fun Button(label: String, onClick: () -> Unit, modifier: Modifier, kind: ButtonKind, enabled: Boolean, icon: UiSlot?) {
        val content: @Composable RowScope.() -> Unit = {
            icon?.let { Box(Modifier.padding(end = ButtonDefaults.IconSpacing).size(ButtonDefaults.IconSize), Alignment.Center) { it() } }
            M3Text(label)
        }
        when (kind) {
            ButtonKind.Primary -> M3Button(onClick, ButtonDefaults.shapes(), modifier, enabled = enabled, content = content)
            ButtonKind.Secondary -> FilledTonalButton(onClick, ButtonDefaults.shapes(), modifier, enabled = enabled, content = content)
            ButtonKind.Text -> TextButton(onClick, ButtonDefaults.shapes(), modifier, enabled = enabled, content = content)
        }
    }

    @Composable
    override fun Toggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier,
        detail: String?, enabled: Boolean, leading: UiSlot?, inGroup: Boolean) {
        Row(
            modifier.fillMaxWidth().heightIn(min = 56.dp)
                .then(if (inGroup) Modifier else Modifier.clip(Modemade.tokens.shapes.surface))
                .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
                .padding(horizontal = Modemade.tokens.spacing.rowInset, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Modemade.tokens.spacing.iconGap),
        ) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                M3Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f),
                    style = if (inGroup) Modemade.tokens.typography.rowTitle else LocalTextStyle.current)
                detail?.let { M3Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.38f)) }
            }
            MaterialCheckSwitch(checked, null, enabled = enabled)
        }
    }

    @Composable
    override fun ListRow(title: String, modifier: Modifier, subtitle: String?, leading: UiSlot?, trailing: UiSlot?,
        selected: Boolean?, stateDescription: String?, enabled: Boolean, onClick: (() -> Unit)?, onLongClick: (() -> Unit)?,
        groupPosition: GroupPosition, artwork: UiSlot?, artworkSize: Dp, artworkShape: ArtworkShape,
        overline: String?, trailingText: String?, current: Boolean, playing: Boolean, liked: Boolean,
        swipeStart: LabeledAction?, swipeEnd: LabeledAction?, supportingContent: UiSlot?, interactionKey: Any?,
        titleMatchRanges: List<IntRange>, subtitleMatchRanges: List<IntRange>, onLongClickLabel: String?, words: RowWords?) {
        MaterialMediaRow(title, modifier, subtitle, leading, trailing, selected, stateDescription, enabled, onClick, onLongClick,
            groupPosition, artwork, artworkSize, artworkShape, overline, trailingText, current, playing, liked, swipeStart, swipeEnd, supportingContent, interactionKey, titleMatchRanges, subtitleMatchRanges, onLongClickLabel, words)
    }

    @Composable
    override fun MediaTile(title: String, artwork: UiSlot, onClick: () -> Unit, modifier: Modifier, subtitle: String?, enabled: Boolean, onLongClick: (() -> Unit)?, titles: Boolean) {
        val interactions = remember { MutableInteractionSource() }
        val pressed by interactions.collectIsPressedAsState()
        val scale by animateFloatAsState(if (pressed) 0.97f else 1f, MaterialMotion.component(), label = "tile-press")
        M3Surface(
            modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
            // Round where the cover is, and hardly under the words, so none of them is cut.
            shape = RoundedCornerShape(CoverCorner, CoverCorner, 4.dp, 4.dp), color = Color.Transparent, contentColor = Modemade.tokens.colors.onPage,
        ) {
            Column(
                Modifier.combinedClickable(interactionSource = interactions, indication = LocalIndication.current,
                    enabled = enabled, role = Role.Button, onClick = onClick, onLongClick = onLongClick),
            ) {
                Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(CoverCorner))) { artwork() }
                M3Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 4.dp).padding(top = 8.dp))
                subtitle?.let { M3Text(it, style = MaterialTheme.typography.bodyMedium, color = Modemade.tokens.colors.secondaryText,
                    modifier = Modifier.padding(horizontal = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
    }

    @Composable
    override fun Dialog(title: String, message: String, confirmLabel: String, dismissLabel: String,
        onConfirm: () -> Unit, onDismiss: () -> Unit, destructive: Boolean) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { M3Text(title) },
            text = { M3Text(message) },
            confirmButton = { TextButton(onConfirm) { M3Text(confirmLabel) } },
            dismissButton = { TextButton(onDismiss) { M3Text(dismissLabel) } },
        )
    }

    @Composable
    override fun Slider(value: Float, label: String, onValueChange: (Float) -> Unit, modifier: Modifier, enabled: Boolean) {
        val sanitized = normalizedProgress(value)
        M3Slider(
            value = sanitized ?: 0f,
            onValueChange = { normalizedProgress(it)?.let(onValueChange) },
            modifier = modifier.semantics { contentDescription = label },
            enabled = enabled && sanitized != null,
        )
    }

    @Composable
    override fun SeekBar(position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier,
        enabled: Boolean, positionLabel: ((Float) -> String?)?, marks: List<Float>, highlights: List<SeekRange>,
        interactionKey: Any?, onPreviewChange: ((Float?) -> Unit)?, playing: Boolean, onTouchChange: ((Boolean) -> Unit)?,
        levels: SoundLevels?, chapters: List<SeekChapter>) {
        MaterialSeekBar(position, label, onCommit, modifier, enabled, positionLabel, marks, highlights, interactionKey, onPreviewChange, playing, onTouchChange, chapters)
    }

    @Composable
    override fun Segmented(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
        MaterialSegmented(labels, selectedIndex, onSelect, modifier)
    }

    @Composable
    override fun MiniPlayer(title: String, subtitle: String?, artwork: UiSlot, playing: Boolean, toggleLabel: String,
        openLabel: String, onToggle: () -> Unit, onOpen: () -> Unit, modifier: Modifier, progress: (() -> Float?)?,
        extra: LabeledAction?, previous: LabeledAction?, next: LabeledAction?, interactionKey: Any?, toggleEnabled: Boolean,
        levels: SoundLevels?, time: (() -> String)?) {
        MaterialMiniPlayer(title, subtitle, artwork, playing, toggleLabel, openLabel, onToggle, onOpen, modifier, progress, extra, previous, next, interactionKey, toggleEnabled)
    }

    @Composable
    override fun Transport(playing: Boolean, toggleLabel: String, onToggle: () -> Unit, modifier: Modifier,
        before: LabeledAction?, after: LabeledAction?, enabled: Boolean, leading: LabeledAction?, trailing: LabeledAction?) {
        MaterialTransport(playing, toggleLabel, onToggle, modifier, before, after, enabled, leading, trailing)
    }

    @Composable
    override fun Status(kind: StatusKind, title: String, modifier: Modifier, detail: String?, action: LabeledAction?) {
        if (kind == StatusKind.Loading) return MaterialLoading(title, modifier.fillMaxWidth().padding(vertical = 20.dp), detail, null, EmptyScene.Library)
        Column(modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            M3Text(title, style = MaterialTheme.typography.titleLarge,
                color = if (kind == StatusKind.Error) Modemade.tokens.colors.error else LocalContentColor.current,
                textAlign = TextAlign.Center)
            detail?.let { M3Text(it, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center) }
            action?.let { M3Button(it.onClick, enabled = it.enabled) { M3Text(it.label) } }
        }
    }
    @Composable
    override fun Loading(title: String, modifier: Modifier, detail: String?, progress: (() -> Float)?, scene: EmptyScene) =
        MaterialLoading(title, modifier, detail, progress, scene)

    @Composable
    override fun BusyMark(modifier: Modifier, label: String?, progress: (() -> Float)?, size: Dp, color: Color) =
        MaterialBusyMark(modifier, label, progress, size, color)

    @Composable
    override fun ProgressLine(progress: (() -> Float)?, modifier: Modifier) = MaterialProgressLine(progress, modifier)

    @Composable
    override fun Floating(modifier: Modifier, corner: Dp, content: UiSlot) = MaterialFloating(modifier, corner, content)

    @Composable
    override fun ArticleToolbar(listen: PlayerAction?, actions: List<PlayerAction>, modifier: Modifier) = MaterialArticleToolbar(listen, actions, modifier)

    @Composable
    override fun ReadingProgress(progress: () -> Float, modifier: Modifier, small: Boolean) = MaterialReadingProgress(progress, modifier)

    @Composable
    override fun Symbol(symbol: UiSymbol, description: String?, modifier: Modifier, tint: Color) = MaterialSymbol(symbol, description, modifier, tint)

    @Composable
    override fun ActionPair(primary: LabeledAction, secondary: LabeledAction?, modifier: Modifier) =
        MaterialActionPair(primary, secondary, modifier)

    @Composable
    override fun Choice(options: List<Choice>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) =
        MaterialChoice(options, selectedIndex, onSelect, modifier)

    @Composable
    override fun ListGroup(modifier: Modifier, content: UiSlot) = MaterialListGroup(modifier, content)

    @Composable
    override fun Switch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier, enabled: Boolean) =
        MaterialCheckSwitch(checked, onCheckedChange, modifier, enabled)

    @Composable
    override fun Panel(onDismiss: () -> Unit, closeLabel: String, maxWidth: Dp, content: @Composable ColumnScope.() -> Unit) =
        MaterialPanel(onDismiss, maxWidth, content)

    @Composable
    override fun TextField(state: TextFieldState, label: String, modifier: Modifier, secret: Boolean, error: String?,
        keyboardOptions: KeyboardOptions, onKeyboardAction: (() -> Unit)?, enabled: Boolean,
        placeholder: String?, minLines: Int, maxLines: Int, showLabel: Boolean) =
        MaterialTextField(state, label, modifier, secret, error, keyboardOptions, onKeyboardAction, enabled, placeholder, minLines, maxLines, showLabel)

    @Composable
    override fun IconButton(symbol: UiSymbol, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean,
        selected: Boolean?, filled: Boolean, symbolModifier: Modifier) =
        MaterialIconButton(symbol, label, onClick, modifier, enabled, selected, filled, symbolModifier)

    @Composable
    override fun Steps(step: Int, count: Int, modifier: Modifier) =
        Row(modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val colors = Modemade.tokens.colors
            repeat(count) { Box(Modifier.weight(1f).height(4.dp).background(if (it < step) colors.accent else colors.selected, RoundedCornerShape(2.dp))) }
        }

    @Composable
    override fun RowStack(content: UiSlot) = MaterialRowStack(content)

    @Composable
    override fun SearchField(state: AppSearchState, hint: String, modifier: Modifier, actions: UiSlot?) = MaterialSearchField(state, hint, modifier, actions)

    @Composable
    override fun SearchPage(state: AppSearchState, hint: String, backLabel: String, clearLabel: String, onSearch: () -> Unit, resultCount: Int?, content: UiSlot) =
        MaterialSearchPage(state, hint, backLabel, clearLabel, onSearch, content)

    @Composable
    override fun NoResults(title: String, detail: String, primary: LabeledAction, secondary: LabeledAction, modifier: Modifier) =
        MaterialNoResults(title, detail, primary, secondary, modifier)

    @Composable
    override fun AskOverlay(state: AppAskState, parts: AskParts, modifier: Modifier) = MaterialAskOverlay(state, parts, modifier)

    @Composable
    override fun Question(text: String, attachments: List<AskAttachment>, modifier: Modifier) = MaterialQuestion(text, attachments, modifier)

    @Composable
    override fun Searching(title: String, detail: String?, modifier: Modifier) = MaterialSearching(title, detail, modifier)

    @Composable
    override fun Working(title: String, detail: String?, found: String, count: Int, modifier: Modifier) = MaterialWorking(title, detail, found, modifier)

    @Composable
    override fun Answer(blocks: List<AnswerBlock>, sources: List<AnswerSource>, sourcesLabel: String, sourceCount: Int, onSources: () -> Unit, openLabel: String, onSource: (AnswerSource) -> Unit, title: String?, arriving: Boolean) =
        MaterialAnswer(blocks, sources, sourcesLabel, sourceCount, onSources, openLabel, onSource, title, arriving)

    @Composable
    override fun AnswerActions(copy: LabeledAction, copied: Boolean, share: LabeledAction, deeper: LabeledAction?, listen: LabeledAction?, isReading: Boolean, modifier: Modifier) =
        MaterialAnswerActions(copy, copied, share, deeper, listen, isReading, modifier)

    @Composable
    override fun SourceList(title: String, groups: List<SourceGroup>, openLabel: String, onOpen: (AnswerSource) -> Unit, modifier: Modifier) =
        MaterialSourceList(title, groups, openLabel, onOpen, modifier)
}
