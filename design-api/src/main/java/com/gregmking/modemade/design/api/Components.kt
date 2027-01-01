package com.gregmking.modemade.design.api

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Skin-owned app chrome. Content is inside the safe inset and chrome bounds, owns IME handling/scrolling. Empty destinations omit navigation. For a custom header within safe insets provide header, or hide it and compose in the feature screen; full-screen overlays can omit scaffold. */
@Composable
fun AppScaffold(
    title: String,
    destinations: List<NavDestination>,
    selectedIndex: Int,
    onNavigate: (Int) -> Unit,
    modifier: Modifier = Modifier,
    navigationLayout: NavigationLayout = NavigationLayout.Auto,
    actions: UiSlot? = null,
    accessory: UiSlot? = null,
    showHeader: Boolean = true,
    header: UiSlot? = null,
    /** The caller pads its pages by [LocalDockPadding], so a skin may let them show through its dock. */
    contentBehindDock: Boolean = false,
    /** Opens search. Only a skin that decided on [SearchPlacement.Dock] draws it, beside its tabs. */
    search: LabeledAction? = null,
    /** The content runs to every edge of the screen, under the status bar, the mini player and the tabs. Pages start with [AppPageTop] and pad by [LocalDockPadding]. */
    edgeToEdge: Boolean = false,
    content: UiSlot,
) = Modemade.skin.Scaffold(title, destinations, selectedIndex, onNavigate, modifier, navigationLayout, actions, accessory, showHeader, header, contentBehindDock, search, edgeToEdge, content)

@Composable
fun AppSurface(
    modifier: Modifier = Modifier,
    tone: SurfaceTone = SurfaceTone.Surface,
    content: UiSlot,
) = Modemade.skin.Surface(modifier, tone, content)

@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    role: TextRole = TextRole.Body,
    tone: TextTone = TextTone.Content,
    maxLines: Int = Int.MAX_VALUE,
) = Modemade.skin.Text(text, modifier, role, tone, maxLines)

@Composable
fun AppButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    enabled: Boolean = true,
    /** Before the label. A skin whose buttons are only words leaves it out. */
    icon: UiSlot? = null,
) = Modemade.skin.Button(label, onClick, modifier, kind, enabled, icon)

@Composable
fun AppToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    enabled: Boolean = true,
    /** Its place in a group of rows. Null stands on whatever is behind it. */
    groupPosition: GroupPosition? = null,
    leading: UiSlot? = null,
) = Modemade.skin.Toggle(label, checked, onCheckedChange, if (groupPosition == null) modifier else modifier.groupRow(groupPosition), detail, enabled, leading, groupPosition != null)

/** Group positions describe adjacent rows, not app identity. Omit onClick for non-clickable rows. Artwork, trailing actions, swipe actions and selected/current/liked/playing are distinct. Provide localized stateDescription for current/liked/playing; trailing actions remain independent. */
@Composable
fun AppListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: UiSlot? = null,
    trailing: UiSlot? = null,
    selected: Boolean? = null,
    stateDescription: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    groupPosition: GroupPosition = GroupPosition.Single,
    artwork: UiSlot? = null,
    artworkSize: Dp = 56.dp,
    artworkShape: ArtworkShape = ArtworkShape.Rounded,
    overline: String? = null,
    trailingText: String? = null,
    current: Boolean = false,
    playing: Boolean = false,
    liked: Boolean = false,
    swipeStart: LabeledAction? = null,
    swipeEnd: LabeledAction? = null,
    supportingContent: UiSlot? = null,
    interactionKey: Any? = null,
    titleMatchRanges: List<IntRange> = emptyList(),
    subtitleMatchRanges: List<IntRange> = emptyList(),
    onLongClickLabel: String? = null,
    words: RowWords? = null,
) = Modemade.skin.ListRow(title, modifier, subtitle, leading, trailing, selected, stateDescription, enabled, onClick, onLongClick, groupPosition, artwork, artworkSize, artworkShape, overline, trailingText, current, playing, liked, swipeStart, swipeEnd, supportingContent, interactionKey, titleMatchRanges, subtitleMatchRanges, onLongClickLabel, words)

@Composable
fun AppMediaTile(
    title: String,
    artwork: UiSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    /** False for a wall of covers in a skin whose [CoverGrid] has no titles; they then show while held. */
    titles: Boolean = true,
) = Modemade.skin.MediaTile(title, artwork, onClick, modifier, subtitle, enabled, onLongClick, titles)

/** A question with two answers. [destructive] says that confirming takes something away, which a skin may show. */
@Composable
fun AppDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) = Modemade.skin.Dialog(title, message, confirmLabel, dismissLabel, onConfirm, onDismiss, destructive)

/** A dialog with something to fill in, such as an [AppTextField]. It stays open until the caller takes it away. */
@Composable
fun AppFormDialog(title: String, confirm: LabeledAction, dismiss: LabeledAction, content: @Composable ColumnScope.() -> Unit) =
    Modemade.skin.FormDialog(title, confirm, dismiss, content)

/**
 * Continuous normalized 0..1 setting; consumer owns value. [onValueChange] is never called for a
 * touch that turns into a vertical scroll, so it may apply its value at once (volume, speed).
 */
@Composable
fun AppSlider(
    value: Float,
    label: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = Modemade.skin.Slider(value, label, onValueChange, modifier, enabled)

/** Normalized position (null/non-finite unavailable), LTR chronology. One commit on successful release/key/accessibility action; stable interactionKey retires sessions. onPreviewChange returns normalized touch preview or null; it is speculative (it starts on touch-down, and a scroll or cancel only sends null), so use it for display and never for side effects. For a live setting such as volume use AppSlider; onTouchChange independently reports pointer ownership. playing is rendering state, not a media command. */
@Composable
fun AppSeekBar(
    position: () -> Float?,
    label: String,
    onCommit: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    positionLabel: ((Float) -> String?)? = null,
    marks: List<Float> = emptyList(),
    highlights: List<SeekRange> = emptyList(),
    interactionKey: Any? = null,
    onPreviewChange: ((Float?) -> Unit)? = null,
    playing: Boolean = false,
    onTouchChange: ((Boolean) -> Unit)? = null,
    /** How loud it is. With none, the bar keeps an even height. */
    levels: SoundLevels? = null,
    /** Two or more turn the bar into one made of chapters. */
    chapters: List<SeekChapter> = emptyList(),
) = Modemade.skin.SeekBar(position, label, onCommit, modifier, enabled, positionLabel, marks, highlights, interactionKey, onPreviewChange, playing, onTouchChange, levels, chapters)

/** A setting with a value along a line, such as how long a fade is. [onCommit] comes once, when it is let go of; [onPreviewChange] says where it is until then, and null after. [positionLabel] is read out. */
@Composable
fun AppValueBar(
    position: () -> Float?,
    label: String,
    onCommit: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    positionLabel: ((Float) -> String?)? = null,
    onPreviewChange: ((Float?) -> Unit)? = null,
) = Modemade.skin.ValueBar(position, label, onCommit, modifier, enabled, positionLabel, onPreviewChange)

@Composable
fun AppSegmented(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) = Modemade.skin.Segmented(labels, selectedIndex, onSelect, modifier)

@Composable
fun AppMiniPlayer(
    title: String,
    subtitle: String?,
    artwork: UiSlot,
    playing: Boolean,
    toggleLabel: String,
    openLabel: String,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    progress: (() -> Float?)? = null,
    extra: LabeledAction? = null,
    previous: LabeledAction? = null,
    next: LabeledAction? = null,
    interactionKey: Any? = null,
    toggleEnabled: Boolean = true,
    levels: SoundLevels? = null,
    /** The time played, for a skin that writes it. */
    time: (() -> String)? = null,
) = Modemade.skin.MiniPlayer(title, subtitle, artwork, playing, toggleLabel, openLabel, onToggle, onOpen, modifier, progress, extra, previous, next, interactionKey, toggleEnabled, levels, time)

/** Optional before/after actions default to previous/next glyphs. Leading/trailing are independent supplemental modes (e.g. speed/queue), labels/icons caller-supplied. Time-based transport chronology is LTR even in RTL. */
@Composable
fun AppTransport(
    playing: Boolean,
    toggleLabel: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    before: LabeledAction? = null,
    after: LabeledAction? = null,
    enabled: Boolean = true,
    leading: LabeledAction? = null,
    trailing: LabeledAction? = null,
) = Modemade.skin.Transport(playing, toggleLabel, onToggle, modifier, before, after, enabled, leading, trailing)

@Composable
fun AppStatus(
    kind: StatusKind,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    action: LabeledAction? = null,
) = Modemade.skin.Status(kind, title, modifier, detail, action)

@Composable
fun AppSymbol(
    symbol: UiSymbol,
    description: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) = Modemade.skin.Symbol(symbol, description, modifier, tint)

/** Two related actions, primary and optional secondary; skin may use a connected pair or a responsive stacked arrangement. */
@Composable
fun AppActionPair(
    primary: LabeledAction,
    secondary: LabeledAction? = null,
    modifier: Modifier = Modifier,
) = Modemade.skin.ActionPair(primary, secondary, modifier)

/** A single choice among a small list of options; caller owns selection, labels and icons. */
@Composable
fun AppChoice(
    options: List<Choice>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) = Modemade.skin.Choice(options, selectedIndex, onSelect, modifier)

/** Scope connected/grouped rows with independent row actions; app owns data and selection. */
@Composable
fun AppListGroup(
    modifier: Modifier = Modifier,
    content: UiSlot,
) = Modemade.skin.ListGroup(modifier, content)

/**
 * Wrap a LazyColumn of grouped rows in this so that neighbours respond to a swipe, as they do
 * inside [AppListGroup]. Rows are matched by their GroupPosition.
 */
@Composable
fun AppRowStack(content: UiSlot) = Modemade.skin.RowStack(content)

/** Only the switch: pass a null [onCheckedChange] when the row around it toggles, so it isn't a second target. */
@Composable
fun AppSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    Modemade.skin.Switch(checked, onCheckedChange, modifier, enabled)

/**
 * A panel from the bottom edge for lists and choices; use [AppDialog] for a short question. It
 * follows the finger, and closes by drag, Back, or a tap outside. [closeLabel] says so aloud.
 */
@Composable
fun AppPanel(onDismiss: () -> Unit, closeLabel: String, maxWidth: Dp = 640.dp, content: @Composable ColumnScope.() -> Unit) =
    Modemade.skin.Panel(onDismiss, closeLabel, maxWidth, content)

/**
 * Text with a visible [label], or one that is only read out if the page already says it ([showLabel]).
 * It takes one line unless [maxLines] is more. [secret] hides it and keeps it out of suggestions.
 * [error] is shown under the field and read out. Put autofill semantics on [modifier].
 */
@Composable
fun AppTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    secret: Boolean = false,
    error: String? = null,
    keyboardOptions: KeyboardOptions = if (secret) SecretKeyboard else KeyboardOptions.Default,
    onKeyboardAction: (() -> Unit)? = null,
    enabled: Boolean = true,
    placeholder: String? = null,
    minLines: Int = 1,
    maxLines: Int = minLines,
    showLabel: Boolean = true,
) = Modemade.skin.TextField(state, label, modifier, secret, error, keyboardOptions, onKeyboardAction, enabled, placeholder, minLines, maxLines, showLabel)

private val SecretKeyboard = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)

/** An icon to tap, with its [label] read out. Give [selected] when it stays on or off. */
@Composable
fun AppIconButton(
    symbol: UiSymbol,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean? = null,
    filled: Boolean = false,
    symbolModifier: Modifier = Modifier,
) = Modemade.skin.IconButton(symbol, label, onClick, modifier, enabled, selected, filled, symbolModifier)

/** How far along a short setup is, from 1. [description] is read out, such as "Step 2 of 4". */
@Composable
fun AppSteps(step: Int, count: Int, description: String, modifier: Modifier = Modifier) =
    Modemade.skin.Steps(step, count, modifier.clearAndSetSemantics { contentDescription = description })
