package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.rememberUiHaptics

/** A line of an [OneUiMenu]. [selected] is null for one that does something, rather than being one of a few. One that [toggles] is on or off by itself. */
class OneUiMenuItem(val label: String, val onClick: () -> Unit, val selected: Boolean? = null, val removes: Boolean = false, val enabled: Boolean = true,
    /** A quieter line under it. */
    val detail: String? = null, val toggles: Boolean = false)

private val MenuShape = RoundedCornerShape(26.dp)
/** Room for the shadow, which the menu's window would cut off. */
private val Around = 14.dp

/**
 * A card of plain words over the button that opened it. Put it in a box with that button; [alignment] says from which of
 * its corners it opens. Choosing something leaves it open until the caller takes it away.
 */
@Composable
fun OneUiMenu(items: List<List<OneUiMenuItem>>, onDismiss: () -> Unit, alignment: Alignment = Alignment.TopEnd) =
    Popup(alignment, onDismissRequest = onDismiss, properties = PopupProperties(focusable = true)) {
        val c = Modemade.tokens.colors
        val latestDismiss by rememberUpdatedState(onDismiss)
        CompositionLocalProvider(LocalOneUiInk provides c.onSurface, LocalOneUiFill provides c.surface, LocalOneUiSeed provides null) {
            // Beside the card is outside it.
            Column(Modifier.pointerInput(Unit) { detectTapGestures { latestDismiss() } }.padding(Around).widthIn(min = 206.dp, max = 300.dp).width(IntrinsicSize.Max).oneUiFloating(MenuShape).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                items.filter { it.isNotEmpty() }.forEachIndexed { i, group ->
                    if (i > 0) Box(Modifier.padding(horizontal = 22.dp, vertical = 4.dp).fillMaxWidth().height(1.dp).background(c.line))
                    Column(if (group.any { it.selected != null && !it.toggles }) Modifier.selectableGroup() else Modifier) { for (item in group) MenuLine(item) }
                }
            }
        }
    }

@Composable
private fun MenuLine(item: OneUiMenuItem) {
    val haptic = rememberUiHaptics()
    val onClick = { haptic(UiHaptic.Select); item.onClick() }
    val c = Modemade.tokens.colors
    val ink: Color = if (!item.enabled) c.secondaryText else if (item.removes) c.error else if (item.selected == true) c.accent else c.onSurface
    val touch = if (item.selected == null) Modifier.clickable(item.enabled, role = Role.Button, onClick = onClick)
        else if (item.toggles) Modifier.toggleable(item.selected, enabled = item.enabled, role = Role.Checkbox) { onClick() }
        else Modifier.selectable(item.selected, enabled = item.enabled, role = Role.RadioButton, onClick = onClick)
    Row(Modifier.fillMaxWidth().then(touch).heightIn(min = 50.dp).padding(horizontal = 22.dp, vertical = 6.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            AppStyledText(item.label, Modemade.tokens.typography.body.copy(fontWeight = FontWeight.Medium), color = ink)
            item.detail?.let { AppStyledText(it, Modemade.tokens.typography.caption, color = c.secondaryText, maxLines = 1) }
        }
        // The sign has its room in every line of a choice, so that none is wider when it is chosen.
        if (item.selected != null) Box(Modifier.size(20.dp)) { if (item.selected) OneUiSymbol(UiSymbol.Check, null, Modifier.size(20.dp), ink) }
    }
}
