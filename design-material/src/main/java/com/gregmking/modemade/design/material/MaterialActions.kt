package com.gregmking.modemade.design.material

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.Choice
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.rememberUiHaptics

/** Connected paired actions: source-inspired spring weighting, never undersize text or targets. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialActionPair(primary: LabeledAction, secondary: LabeledAction?, modifier: Modifier) {
    val haptic = rememberUiHaptics()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val stack = LocalDensity.current.fontScale >= 1.3f || maxWidth < 300.dp
        if (stack || secondary == null) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button({ haptic(UiHaptic.Press); primary.onClick() }, Modifier.fillMaxWidth().heightIn(min = 64.dp), enabled = primary.enabled) {
                    ActionContent(primary)
                }
                secondary?.let {
                    FilledTonalButton({ haptic(UiHaptic.Press); it.onClick() }, Modifier.fillMaxWidth().heightIn(min = 64.dp), enabled = it.enabled) {
                        ActionContent(it)
                    }
                }
            }
        } else {
            val first = remember { MutableInteractionSource() }
            val second = remember { MutableInteractionSource() }
            val firstDown by first.collectIsPressedAsState()
            val secondDown by second.collectIsPressedAsState()
            val w1 by animateFloatAsState(1.35f + if (firstDown) 0.08f else if (secondDown) -0.08f else 0f, MaterialMotion.component(), label = "action-primary")
            val w2 by animateFloatAsState(1f + if (secondDown) 0.06f else if (firstDown) -0.06f else 0f, MaterialMotion.component(), label = "action-secondary")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = { haptic(UiHaptic.Press); primary.onClick() }, enabled = primary.enabled,
                    shapes = ButtonShapes(RoundedCornerShape(32.dp, 12.dp, 12.dp, 32.dp), RoundedCornerShape(16.dp)),
                    interactionSource = first, modifier = Modifier.weight(w1).heightIn(min = 64.dp)) { ActionContent(primary) }
                FilledTonalButton(onClick = { haptic(UiHaptic.Press); secondary.onClick() }, enabled = secondary.enabled,
                    shapes = ButtonShapes(RoundedCornerShape(12.dp, 32.dp, 32.dp, 12.dp), RoundedCornerShape(16.dp)),
                    interactionSource = second, modifier = Modifier.weight(w2).heightIn(min = 64.dp)) { ActionContent(secondary) }
            }
        }
    }
}

@Composable
private fun ActionContent(action: LabeledAction) {
    action.icon?.let { it(); Spacer(Modifier.width(8.dp)) }
    Text(action.label, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight(720)))
}

/** Two or three short choices that decide something for the whole page, across its width. Any more, or large text, and it is a [MaterialChoice]. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialSegmented(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    if (labels.size > 3 || LocalDensity.current.fontScale >= 1.3f) return MaterialChoice(labels.map { Choice(it) }, selectedIndex, onSelect, modifier)
    val haptic = rememberUiHaptics()
    val scheme = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        labels.forEachIndexed { index, label ->
            val checked = index == selectedIndex
            ToggleButton(
                checked = checked, onCheckedChange = { if (!checked) { haptic(UiHaptic.Select); onSelect(index) } },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    labels.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(containerColor = scheme.secondaryContainer, contentColor = scheme.onSecondaryContainer),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.weight(1f).heightIn(min = 52.dp).semantics { role = Role.RadioButton; selected = checked },
            ) { Text(label, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), maxLines = 2, textAlign = TextAlign.Center) }
        }
    }
}

/** Native connected toggle group, with wrapped stand-alone choices for large text. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun MaterialChoice(options: List<Choice>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    if (options.isEmpty()) return
    val haptic = rememberUiHaptics()
    val largeText = LocalDensity.current.fontScale >= 1.3f
    if (largeText) {
        FlowRow(modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEachIndexed { index, option ->
                ChoiceButton(option, index, options.size, index == selectedIndex, connected = false) {
                    if (index != selectedIndex) { haptic(UiHaptic.Select); onSelect(index) }
                }
            }
        }
    } else {
        Row(modifier.selectableGroup().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            options.forEachIndexed { index, option ->
                ChoiceButton(option, index, options.size, index == selectedIndex, connected = true) {
                    if (index != selectedIndex) { haptic(UiHaptic.Select); onSelect(index) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChoiceButton(option: Choice, index: Int, count: Int, checked: Boolean, connected: Boolean, onSelect: () -> Unit) {
    val iconOnly = option.icon != null && option.iconOnly
    ToggleButton(
        checked = checked, onCheckedChange = { if (!checked) onSelect() },
        shapes = when {
            !connected || count == 1 -> ToggleButtonDefaults.shapesFor(48.dp)
            index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            index == count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        },
        colors = ToggleButtonDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        contentPadding = PaddingValues(horizontal = if (iconOnly) 12.dp else 14.dp, vertical = 8.dp),
        modifier = (if (iconOnly) Modifier.size(48.dp) else Modifier.heightIn(min = 48.dp)).semantics {
            role = Role.RadioButton; selected = checked
            if (iconOnly) contentDescription = option.label
        },
    ) {
        option.icon?.invoke()
        if (option.icon != null && !iconOnly) Spacer(Modifier.width(6.dp))
        if (!iconOnly) Text(option.label)
    }
}
