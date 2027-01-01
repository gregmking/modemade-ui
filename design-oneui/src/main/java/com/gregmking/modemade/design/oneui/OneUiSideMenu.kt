package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.rememberUiHaptics

/** A page in an [OneUiSideMenu]. [detail] is for something that waits there. */
class OneUiSideMenuItem(val label: String, val icon: UiSlot, val selected: Boolean, val detail: String? = null, val onClick: () -> Unit)

private val LineShape = RoundedCornerShape(18.dp)

/** The app's pages in a list at the side of a large screen, under its name, as in Samsung's Settings. The page that is open stands beside it, with `LocalPageBeside`. */
@Composable
fun OneUiSideMenu(title: String, items: List<OneUiSideMenuItem>, modifier: Modifier = Modifier) = BoxWithConstraints(modifier.background(Modemade.tokens.colors.page)
    .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))) {
    // Room above the name, as long as the list doesn't need it. The keyboard only shortens what is seen of the list, and moves nothing.
    val tall = maxHeight >= 680.dp
    Column(Modifier.imePadding().fillMaxHeight().verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, bottom = 16.dp)) {
        AppStyledText(title, Modemade.tokens.typography.hero, Modifier.fillMaxWidth().padding(top = if (tall) 96.dp else 24.dp, bottom = if (tall) 54.dp else 20.dp).semantics { heading() }, align = TextAlign.Center)
        Column(Modifier.selectableGroup()) { items.forEach { Line(it) } }
    }
}

@Composable
private fun Line(item: OneUiSideMenuItem) {
    val haptic = rememberUiHaptics()
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    val plain = type.body.copy(fontSize = 17.sp, fontWeight = FontWeight.Medium)
    val bold = plain.copy(fontWeight = FontWeight.Bold)
    Row(Modifier.fillMaxWidth().clip(LineShape).then(if (item.selected) Modifier.background(c.selected) else Modifier)
        .selectable(item.selected, role = Role.Tab) { haptic(UiHaptic.Select); item.onClick() }
        .heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 8.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Box(Modifier.size(24.dp), Alignment.Center) { item.icon() }
        Column(Modifier.weight(1f)) {
            Box {
                // The room the name takes when it is chosen, so that no line below it moves.
                AppStyledText(item.label, bold, Modifier.alpha(0f).clearAndSetSemantics {})
                AppStyledText(item.label, if (item.selected) bold else plain, color = if (item.selected) c.onSelected else c.onPage)
            }
            item.detail?.let { AppStyledText(it, type.caption, color = if (item.selected) c.onSelected else c.secondaryText) }
        }
    }
}
