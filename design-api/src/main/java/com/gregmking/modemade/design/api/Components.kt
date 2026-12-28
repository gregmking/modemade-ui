package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Skin-owned app chrome. Content is inside the safe inset and chrome bounds; content owns IME handling and scrolling. Supply no destinations for a chrome without navigation; app-owned full-screen overlays can omit this scaffold. */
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
    content: UiSlot,
) = Modemade.skin.Scaffold(title, destinations, selectedIndex, onNavigate, modifier, navigationLayout, actions, accessory, content)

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
) = Modemade.skin.Button(label, onClick, modifier, kind, enabled)

@Composable
fun AppToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    enabled: Boolean = true,
) = Modemade.skin.Toggle(label, checked, onCheckedChange, modifier, detail, enabled)

/** Omit onClick for a non-clickable row; trailing controls remain independent. State descriptions (playing, liked, etc.) are caller localized and distinct from selection. A long press is available on clickable rows. */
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
) = Modemade.skin.ListRow(title, modifier, subtitle, leading, trailing, selected, stateDescription, enabled, onClick, onLongClick)

@Composable
fun AppMediaTile(
    title: String,
    artwork: UiSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) = Modemade.skin.MediaTile(title, artwork, onClick, modifier, subtitle, enabled)

@Composable
fun AppDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) = Modemade.skin.Dialog(title, message, confirmLabel, dismissLabel, onConfirm, onDismiss)

/** A continuous, normalized 0..1 setting. Consumers own and update the value. */
@Composable
fun AppSlider(
    value: Float,
    label: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = Modemade.skin.Slider(value, label, onValueChange, modifier, enabled)

/** Normalized elapsed position, read via provider for frequent updates (null, non-finite = unavailable). Commit once on successful tap/drag/key/accessibility action, never on cancellation. Timeline chronology is left-to-right in RTL too. Optional marks/highlights use normalized fractions; invalid values are ignored. Supply a stable interactionKey for the current media item so a change cancels an active gesture. onPreviewChange reports transient normalized touch position and null when the interaction ends; positionLabel formats the displayed fraction. */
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
) = Modemade.skin.SeekBar(position, label, onCommit, modifier, enabled, positionLabel, marks, highlights, interactionKey, onPreviewChange)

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
) = Modemade.skin.MiniPlayer(title, subtitle, artwork, playing, toggleLabel, openLabel, onToggle, onOpen, modifier)

/** Optional before/after actions default to previous/next glyphs; provide custom icons for alternate actions such as time skips. Labels are always supplied by the caller. */
@Composable
fun AppTransport(
    playing: Boolean,
    toggleLabel: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    before: LabeledAction? = null,
    after: LabeledAction? = null,
    enabled: Boolean = true,
) = Modemade.skin.Transport(playing, toggleLabel, onToggle, modifier, before, after, enabled)

@Composable
fun AppStatus(
    kind: StatusKind,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    action: LabeledAction? = null,
) = Modemade.skin.Status(kind, title, modifier, detail, action)
