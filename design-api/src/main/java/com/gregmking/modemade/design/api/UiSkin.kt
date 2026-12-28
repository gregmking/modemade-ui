package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

typealias UiSlot = @Composable () -> Unit

enum class SurfaceTone { Page, Surface, Raised, Selected }
enum class TextRole { Display, Headline, Title, Body, Supporting, Label }
enum class TextTone { Content, Secondary, Accent, Error }
enum class ButtonKind { Primary, Secondary, Text }
enum class StatusKind { Empty, Loading, Error }
enum class NavigationLayout { Auto, Bottom, Rail }

/** Index-based UI navigation only; the consumer owns routes and any back stack. */
data class NavDestination(val label: String, val icon: UiSlot)
data class LabeledAction(val label: String, val onClick: () -> Unit, val enabled: Boolean = true, val icon: UiSlot? = null)

/** A highlighted region of the normalized timeline (e.g. a chapter or other app-defined region). */
data class SeekRange(val start: Float, val end: Float)

/**
 * A small semantic rendering contract. Skin implementations may change layout, typography,
 * shapes, and motion independently, but must preserve actions, state, and accessibility.
 * Strings, artwork, data and callbacks always belong to the consumer.
 */
interface UiSkin {
    @Composable
    fun Theme(mode: ThemeMode, dynamicColor: Boolean, content: @Composable (UiTokens) -> Unit)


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
    )

    @Composable
    fun Toggle(
        label: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        detail: String?,
        enabled: Boolean,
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
    )

    @Composable
    fun MediaTile(
        title: String,
        artwork: UiSlot,
        onClick: () -> Unit,
        modifier: Modifier,
        subtitle: String?,
        enabled: Boolean,
    )

    @Composable
    fun Dialog(
        title: String,
        message: String,
        confirmLabel: String,
        dismissLabel: String,
        onConfirm: () -> Unit,
        onDismiss: () -> Unit,
    )

    @Composable
    fun Slider(
        value: Float,
        label: String,
        onValueChange: (Float) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
    )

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
    )

    @Composable
    fun Status(
        kind: StatusKind,
        title: String,
        modifier: Modifier,
        detail: String?,
        action: LabeledAction?,
    )
}
