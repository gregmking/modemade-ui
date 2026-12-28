package com.gregmking.modemade.design.material

import androidx.compose.animation.togetherWith
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.rememberMiniGestures
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.normalizedProgress
import com.gregmking.modemade.design.api.rememberUiHaptics

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MorphPlay(playing: Boolean, label: String, onClick: () -> Unit, enabled: Boolean, width: Dp, height: Dp, icon: Dp) {
    val haptic = rememberUiHaptics()
    val interaction = remember { MutableInteractionSource() }
    val down by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(
        when { down -> (height * 0.23f); playing -> (height * 0.32f); else -> height / 2 },
        MaterialMotion.component(), label = "play-morph",
    )
    FilledIconButton(
        onClick = { haptic(UiHaptic.Press); onClick() },
        enabled = enabled,
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        interactionSource = interaction,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
        modifier = Modifier.size(width, height).semantics { contentDescription = label },
    ) {
        val pop = MaterialMotion.component<Float>()
        val fade = MaterialMotion.fade<Float>()
        AnimatedContent(playing, label = "play-icon", transitionSpec = {
            (fadeIn(fade) + scaleIn(pop, initialScale = 0.7f)) togetherWith (fadeOut(fade) + scaleOut(fade, targetScale = 0.7f))
        }) { MaterialSymbol(if (it) UiSymbol.Pause else UiSymbol.Play, modifier = Modifier.size(icon)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransportAction(action: LabeledAction, fallback: UiSymbol, enabled: Boolean, width: Dp, height: Dp, tonal: Boolean) {
    val haptic = rememberUiHaptics()
    if (tonal) {
        FilledTonalIconButton(onClick = { haptic(UiHaptic.Select); action.onClick() }, enabled = enabled && action.enabled,
            shapes = IconButtonDefaults.shapes(shape = RoundedCornerShape(26.dp)),
            modifier = Modifier.size(width, height).semantics { contentDescription = action.label }) {
            action.icon?.invoke() ?: MaterialSymbol(fallback, modifier = Modifier.size(32.dp))
        }
    } else {
        IconButton(onClick = { haptic(UiHaptic.Select); action.onClick() }, enabled = enabled && action.enabled,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(width, height).semantics { contentDescription = action.label }) {
            action.icon?.invoke() ?: MaterialSymbol(fallback)
        }
    }
}

/** Time/previous/play/next retain LTR chronology, including inside RTL feature chrome. */
@Composable
internal fun MaterialTransport(playing: Boolean, toggleLabel: String, onToggle: () -> Unit, modifier: Modifier,
    before: LabeledAction?, after: LabeledAction?, enabled: Boolean, leading: LabeledAction?, trailing: LabeledAction?) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val available = maxWidth.coerceAtMost(420.dp)
            val outerCount = listOfNotNull(leading, trailing).size
            val centralCount = 1 + listOfNotNull(before, after).size
            val inline = available >= 48.dp * (centralCount + outerCount) + 8.dp * (centralCount + outerCount)
            val spare = available - if (inline) 56.dp * outerCount else 0.dp
            val gap = 7.dp
            val skipWidth = ((spare - gap * (centralCount - 1)) * 0.27f).coerceIn(48.dp, 76.dp)
            val playWidth = (spare - (skipWidth + gap) * (centralCount - 1)).coerceIn(48.dp, 108.dp)
            Column(Modifier.widthIn(max = 420.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                    if (inline) leading?.let { TransportAction(it, UiSymbol.Shuffle, enabled, 48.dp, 48.dp, tonal = false) }
                    before?.let { TransportAction(it, UiSymbol.Previous, enabled, skipWidth, 76.dp, tonal = true) }
                    MorphPlay(playing, toggleLabel, onToggle, enabled, playWidth, 88.dp, 40.dp)
                    after?.let { TransportAction(it, UiSymbol.Next, enabled, skipWidth, 76.dp, tonal = true) }
                    if (inline) trailing?.let { TransportAction(it, UiSymbol.Queue, enabled, 48.dp, 48.dp, tonal = false) }
                }
                if (!inline && outerCount > 0) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    leading?.let { TransportAction(it, UiSymbol.Shuffle, enabled, 48.dp, 48.dp, tonal = false) }
                    trailing?.let { TransportAction(it, UiSymbol.Queue, enabled, 48.dp, 48.dp, tonal = false) }
                }
            }
        }
    }
}

/** Source-inspired card from the album/show's independently scoped content palette. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MaterialMiniPlayer(title: String, subtitle: String?, artwork: UiSlot, playing: Boolean, toggleLabel: String,
    openLabel: String, onToggle: () -> Unit, onOpen: () -> Unit, modifier: Modifier, progress: (() -> Float?)?,
    extra: LabeledAction?, previous: LabeledAction?, next: LabeledAction?, interactionKey: Any?, toggleEnabled: Boolean) {
    val c = MaterialTheme.colorScheme
    val titleColor = visibleOn(c.primaryContainer, listOf(c.onPrimaryContainer, c.onSurface))
    val artistColor = visibleOn(c.primaryContainer, listOf(c.onSurfaceVariant, titleColor))
    val progressColor = visibleOn(c.primaryContainer, listOf(c.primary, c.onPrimaryContainer, c.onSurface))
    val shape = RoundedCornerShape(22.dp)
    val actions = listOfNotNull(previous, next).filter { it.enabled }
    val gesture = rememberMiniGestures(previous, next, onOpen, interactionKey, MaterialMotion.component<Float>(), shown = title)
    Surface(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), shape = shape, color = c.primaryContainer,
        contentColor = titleColor, shadowElevation = 2.dp) {
        Box {
            Row(Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.weight(1f).clip(shape).then(gesture.modifier).combinedClickable(role = Role.Button, onClickLabel = openLabel, onClick = onOpen)
                    .semantics {
                        if (actions.isNotEmpty()) customActions = actions.map { CustomAccessibilityAction(it.label) { it.onClick(); true } }
                    },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).graphicsLayer { translationX = gesture.offset(); translationY = gesture.lift(); alpha = gesture.alpha() }) { artwork() }
                    Column(Modifier.weight(1f).graphicsLayer { translationX = gesture.offset() * 0.6f; translationY = gesture.lift(); alpha = gesture.alpha() }) {
                        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = artistColor, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
                extra?.let { TransportAction(it, UiSymbol.Next, true, 48.dp, 48.dp, tonal = true) }
                MorphPlay(playing, toggleLabel, onToggle, toggleEnabled, 52.dp, 48.dp, 24.dp)
            }
            if (progress != null) Box(
                Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp).fillMaxWidth().height(3.dp)
                    .clip(RoundedCornerShape(2.dp)).background(progressColor.copy(alpha = 0.26f))
                    .drawBehind {
                        val fraction = normalizedProgress(progress()) ?: 0f
                        if (fraction > 0f) drawRoundRect(progressColor, size = size.copy(width = size.width * fraction), cornerRadius = CornerRadius(2.dp.toPx()))
                    },
            )
        }
    }
}
