@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.gregmking.modemade.design.material

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.luminance
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.PlayerAction
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.rememberUiHaptics
import kotlin.math.abs

// What the apps' own Pixel screens are put together from, so that a page in one looks like the same page in another.

/** The corners of a cover in a grid, and of the one in the player. */
val CoverCorner = 20.dp
val PlayerCorner = 28.dp

/** The name of a tab. */
val tabTitle: TextStyle @Composable get() = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium)

/** The name of what is playing, or of the one thing a page is about. */
val playerTitle: TextStyle @Composable get() = MaterialTheme.typography.headlineSmall.copy(lineHeight = 30.sp)

/** The main container color. Some wallpapers make it nearly the main color at night, where neither would show on the other: then a dark shade of it. */
val quietContainer: Color @Composable get() {
    val scheme = MaterialTheme.colorScheme
    val full = scheme.primaryContainer
    return if (abs(scheme.primary.luminance() - full.luminance()) < 0.2f) lerp(Modemade.tokens.colors.page, full, 0.35f) else full
}

/** The color of words on [quietContainer], whichever of the two it is. */
val onQuietContainer: Color @Composable get() = MaterialTheme.colorScheme.let { if (quietContainer == it.primaryContainer) it.onPrimaryContainer else it.onSurface }

/** The page behind the player: the app's own, with some of the cover's color in it. */
val playerPage: Color @Composable get() = lerp(Modemade.tokens.colors.page, quietContainer, 0.4f)

/** Buttons that stand on a colored card, in a [main] color that shows on it. */
@Composable
fun MaterialOnCard(main: Color, onMain: Color, content: UiSlot) = MaterialTheme(MaterialTheme.colorScheme.copy(primary = main, onPrimary = onMain)) { content() }

/** Keeps a full-height sheet clear of the status bar. Room made for it inside the sheet would grow as it opens, and its animation would never end. */
fun Modifier.belowStatusBar(): Modifier = statusBarsPadding()

/** A switch with a tick in it when on. A null [onCheckedChange] leaves the touch to its row. The tick has the track's color, which always stands out from the thumb: Material's own, onPrimaryContainer, can be as dark as the thumb in wallpaper colors. */
@Composable
fun MaterialCheckSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) =
    Switch(checked, onCheckedChange, modifier, enabled = enabled, colors = SwitchDefaults.colors(checkedIconColor = MaterialTheme.colorScheme.primary),
        thumbContent = if (checked) ({ MaterialSymbol(UiSymbol.Check, modifier = Modifier.size(SwitchDefaults.IconSize)) }) else null)

/** A tab's name with its buttons beside it, or under it in large text. */
@Composable
fun MaterialTabHead(title: String, modifier: Modifier = Modifier, action: LabeledAction? = null, menu: UiSlot? = null) {
    val haptic = rememberUiHaptics()
    val name: @Composable (Modifier) -> Unit = { Text(title, it.semantics { heading() }, style = tabTitle) }
    val buttons: UiSlot = {
        action?.let {
            FilledTonalButton({ haptic(UiHaptic.Press); it.onClick() }, ButtonDefaults.shapes(), enabled = it.enabled,
                contentPadding = ButtonDefaults.contentPaddingFor(40.dp, hasStartIcon = true)) {
                it.icon?.let { icon -> Box(Modifier.size(20.dp)) { icon() }; Spacer(Modifier.width(8.dp)) }
                Text(it.label)
            }
        }
        menu?.invoke()
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (LocalDensity.current.fontScale >= 1.3f || maxWidth < 320.dp) Column {
            name(Modifier.fillMaxWidth())
            if (action != null || menu != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { buttons() }
        } else Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) { name(Modifier.weight(1f)); buttons() }
    }
}

/** A button beside a tab's name that opens a menu. */
@Composable
fun MaterialMenuButton(symbol: UiSymbol, label: String, onClick: () -> Unit) =
    FilledTonalIconButton(onClick, IconButtonDefaults.shapes()) { MaterialSymbol(symbol, label) }

/** The heading over a group. */
@Composable
fun MaterialSection(title: String, modifier: Modifier = Modifier) = Text(title, modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp).semantics { heading() },
    color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))

/** One album, artist or show: its picture with the name beside it, and what to do with it underneath. */
@Composable
fun MaterialCoverHead(title: String, cover: @Composable (Dp) -> Unit, modifier: Modifier = Modifier, titleModifier: Modifier = Modifier,
    lines: @Composable ColumnScope.() -> Unit, actions: UiSlot) = Column(modifier.fillMaxWidth(), Arrangement.spacedBy(20.dp)) {
    val words: @Composable (Modifier) -> Unit = { m ->
        Column(m, Arrangement.spacedBy(4.dp)) {
            // A long name gets a smaller size before it gets cut.
            val style = if (title.length > 26) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, lineHeight = 32.sp)
            Text(title, titleModifier.semantics { heading() }, style = style, maxLines = 4, overflow = TextOverflow.Ellipsis)
            lines()
        }
    }
    if (LocalDensity.current.fontScale >= 1.3f) { cover(144.dp); words(Modifier.fillMaxWidth()) }
    else Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) { cover(144.dp); words(Modifier.weight(1f)) }
    actions()
}

/** A sheet from the bottom edge: its handle, a title and what is in it. */
@Composable
fun MaterialSheet(title: String, onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) = ModalBottomSheet(
    onDismissRequest = onDismiss, modifier = Modifier.belowStatusBar(), containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
) {
    Column(modifier.widthIn(max = 640.dp).fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp), Arrangement.spacedBy(8.dp)) {
        Text(title, Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        content()
    }
}

/** The player: buttons at the top, [stage] in the room that's left, then the controls and a floating toolbar. */
@Composable
fun MaterialPlayer(top: UiSlot, stage: @Composable ColumnScope.() -> Unit, controls: @Composable ColumnScope.() -> Unit, tools: UiSlot, modifier: Modifier = Modifier) =
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), Arrangement.SpaceBetween) { top() }
        Column(Modifier.weight(1f).fillMaxWidth(), content = stage)
        Column(Modifier.widthIn(max = 480.dp).padding(horizontal = 24.dp).padding(top = 20.dp), content = controls)
        Box(Modifier.padding(top = 20.dp, bottom = 16.dp)) { tools() }
    }

/** What is playing: its framed cover, and its name and maker in as many lines as they need. */
@Composable
fun ColumnScope.MaterialPlayerStage(title: String, cover: @Composable (Dp) -> Unit, beside: UiSlot? = null, titleModifier: Modifier = Modifier, detail: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) { cover(minOf(maxWidth - 48.dp, maxHeight)) }
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, titleModifier.semantics { heading() }, style = playerTitle, maxLines = 2, overflow = TextOverflow.Ellipsis)
            detail()
        }
        beside?.invoke()
    }
}

/** The floating row of tools under the player. */
@Composable
fun MaterialToolbar(tools: UiSlot) = HorizontalFloatingToolbar(expanded = true, colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
    toolbarContainerColor = MaterialTheme.colorScheme.surfaceBright)) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) { tools() }
}

/** One of a player's tools. What is on fills with the main color. */
@Composable
fun MaterialTool(action: PlayerAction, content: UiSlot = { MaterialSymbol(action.symbol) }) {
    val scheme = MaterialTheme.colorScheme
    val haptic = rememberUiHaptics()
    val on = action.checked == true
    val fill by animateColorAsState(if (on) scheme.primary else Color.Transparent, MaterialMotion.fade(), label = "tool-fill")
    val ink by animateColorAsState((if (on) scheme.onPrimary else scheme.onSurface).copy(alpha = if (action.enabled) 1f else 0.38f), MaterialMotion.fade(), label = "tool-ink")
    val press = { haptic(UiHaptic.Press); action.onClick() }
    Row(Modifier.clip(CircleShape).then(action.checked?.let { Modifier.toggleable(it, action.enabled, Role.Switch) { press() } }
        ?: Modifier.clickable(action.enabled, role = Role.Button, onClick = press)).semantics { contentDescription = action.label }
        .background(fill).widthIn(min = 56.dp).heightIn(min = 48.dp).padding(horizontal = 12.dp),
        Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
        CompositionLocalProvider(LocalContentColor provides ink, content = content)
    }
}
