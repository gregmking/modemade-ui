package com.gregmking.modemade.design.material

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.SoundLevels
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.normalizedProgress
import com.gregmking.modemade.design.api.launchLanding
import com.gregmking.modemade.design.api.rememberMiniGestures
import com.gregmking.modemade.design.api.rememberUiHaptics
import com.gregmking.modemade.design.api.rememberWavePhase
import com.gregmking.modemade.design.api.shown

/** Play and pause swap inside a shape that is round at rest and squares up while sound plays. */
@Composable
private fun PlayButton(playing: Boolean, label: String, onClick: () -> Unit, enabled: Boolean, interaction: MutableInteractionSource,
    round: Dp, square: Dp, icon: Dp, container: Color, content: Color, modifier: Modifier) {
    val haptic = rememberUiHaptics()
    val down by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(when { down -> square * 0.7f; playing -> square; else -> round }, MaterialMotion.component(), label = "play-morph")
    Pressable({ haptic(if (playing) UiHaptic.Pause else UiHaptic.Play); onClick() }, label, enabled, interaction,
        RoundedCornerShape(corner.coerceAtLeast(0.dp)), container, content, modifier) {
        val pop = MaterialMotion.component<Float>()
        val fade = MaterialMotion.fade<Float>()
        AnimatedContent(playing, label = "play-icon", transitionSpec = {
            (fadeIn(fade) + scaleIn(pop, initialScale = 0.7f)) togetherWith (fadeOut(fade) + scaleOut(fade, targetScale = 0.7f))
        }) { MaterialSymbol(if (it) UiSymbol.Pause else UiSymbol.Play, modifier = Modifier.size(icon)) }
    }
}

/** The play button by itself: square while playing, round when stopped. */
@Composable
internal fun MaterialPlayButton(playing: Boolean, label: String, onToggle: () -> Unit, modifier: Modifier, enabled: Boolean, icon: Dp) =
    BoxWithConstraints(modifier) {
        val height = if (constraints.hasBoundedHeight) maxHeight else 64.dp
        PlayButton(playing, label, onToggle, enabled, remember { MutableInteractionSource() }, round = height / 2, square = height * 0.375f, icon = icon,
            container = MaterialTheme.colorScheme.primary, content = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.fillMaxSize())
    }

/** A filled piece of the skin's controls. It keeps its look when disabled, only fainter. */
@Composable
internal fun Pressable(onClick: () -> Unit, label: String?, enabled: Boolean, interaction: MutableInteractionSource,
    shape: Shape, container: Color, content: Color, modifier: Modifier, body: UiSlot) {
    Box(modifier.clip(shape).background(container.copy(alpha = container.alpha * if (enabled) 1f else 0.4f))
        .clickable(interaction, LocalIndication.current, enabled, role = Role.Button, onClick = onClick)
        .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides content.copy(alpha = if (enabled) 1f else 0.45f), content = body)
    }
}

private const val PRESSED_GROWTH = 1.22f
private const val YIELD = 0.86f

/** Time, previous, play and next keep their left-to-right order, including inside right-to-left pages. */
@Composable
internal fun MaterialTransport(playing: Boolean, toggleLabel: String, onToggle: () -> Unit, modifier: Modifier,
    before: LabeledAction?, after: LabeledAction?, enabled: Boolean, leading: LabeledAction?, trailing: LabeledAction?) {
    val scheme = MaterialTheme.colorScheme
    val haptic = rememberUiHaptics()
    val interactions = remember { List(3) { MutableInteractionSource() } }
    val down = interactions.map { it.collectIsPressedAsState().value }
    // The pressed button takes room from its neighbors.
    @Composable fun share(index: Int, base: Float) = animateFloatAsState(
        base * when { down[index] -> PRESSED_GROWTH; down.any { it } -> YIELD; else -> 1f }, MaterialMotion.component(), label = "transport-$index")
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val height = if (constraints.hasBoundedHeight) minOf(maxHeight, 104.dp).coerceAtLeast(56.dp) else 104.dp
            Column(Modifier.widthIn(max = 480.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    before?.let {
                        val share by share(0, 1f)
                        Pressable({ haptic(UiHaptic.Press); it.onClick() }, it.label, enabled && it.enabled, interactions[0], RoundedCornerShape(36.dp),
                            scheme.primaryContainer, scheme.onPrimaryContainer, Modifier.weight(share.coerceAtLeast(0.2f)).fillMaxHeight()) {
                            it.icon?.invoke() ?: MaterialSymbol(UiSymbol.Previous, modifier = Modifier.size(34.dp))
                        }
                    }
                    // Skipping by seconds has a sign and a number to fit, so it gets more of the row.
                    val share by share(1, when { before == null && after == null -> 1f; before?.icon != null -> 1.7f; else -> 2.1f })
                    PlayButton(playing, toggleLabel, onToggle, enabled, interactions[1], round = height / 2, square = height / 3, icon = 50.dp,
                        container = scheme.primary, content = scheme.onPrimary, modifier = Modifier.weight(share.coerceAtLeast(0.2f)).fillMaxHeight())
                    after?.let {
                        val next by share(2, 1f)
                        Pressable({ haptic(UiHaptic.Press); it.onClick() }, it.label, enabled && it.enabled, interactions[2], RoundedCornerShape(36.dp),
                            scheme.primaryContainer, scheme.onPrimaryContainer, Modifier.weight(next.coerceAtLeast(0.2f)).fillMaxHeight()) {
                            it.icon?.invoke() ?: MaterialSymbol(UiSymbol.Next, modifier = Modifier.size(34.dp))
                        }
                    }
                }
                if (leading != null || trailing != null) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOfNotNull(leading?.to(UiSymbol.Shuffle), trailing?.to(UiSymbol.Queue)).forEach { (action, symbol) ->
                        Pressable({ haptic(UiHaptic.Press); action.onClick() }, action.label, enabled && action.enabled, remember { MutableInteractionSource() },
                            RoundedCornerShape(24.dp), Color.Transparent, LocalContentColor.current, Modifier.size(48.dp)) {
                            action.icon?.invoke() ?: MaterialSymbol(symbol)
                        }
                    }
                }
            }
        }
    }
}

/** What is playing, as a card in the cover's own strong color. The wave is the progress and the pulse at once. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MaterialMiniPlayer(title: String, subtitle: String?, artwork: UiSlot, playing: Boolean, toggleLabel: String,
    openLabel: String, onToggle: () -> Unit, onOpen: () -> Unit, modifier: Modifier, progress: (() -> Float?)?,
    extra: LabeledAction?, previous: LabeledAction?, next: LabeledAction?, interactionKey: Any?, toggleEnabled: Boolean, levels: SoundLevels?) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    val haptic = rememberUiHaptics()
    val actions = listOfNotNull(previous, next).filter { it.enabled }
    val gesture = rememberMiniGestures(previous, next, onOpen, interactionKey, MaterialMotion.component<Float>(), shown = title)
    Surface(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), shape = shape, color = c.primary, contentColor = c.onPrimary) {
        Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.weight(1f).clip(shape).then(gesture.modifier).combinedClickable(role = Role.Button, onClickLabel = openLabel, onClick = onOpen)
                .semantics(mergeDescendants = true) {
                    if (actions.isNotEmpty()) customActions = actions.map { CustomAccessibilityAction(it.label) { it.onClick(); true } }
                }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).graphicsLayer { translationX = gesture.offset(); translationY = gesture.lift(); alpha = gesture.alpha() }) { artwork() }
                Column(Modifier.weight(1f).graphicsLayer { translationX = gesture.offset() * 0.6f; translationY = gesture.lift(); alpha = gesture.alpha() }) {
                    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (progress != null) MiniWave(progress, playing, levels, Modifier.padding(top = 2.dp).fillMaxWidth().height(20.dp).semantics { subtitle?.let { text = AnnotatedString(it) } })
                    else if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            extra?.let {
                Pressable({ haptic(UiHaptic.Press); it.onClick() }, it.label, it.enabled, remember { MutableInteractionSource() }, RoundedCornerShape(24.dp),
                    Color.Transparent, c.onPrimary, Modifier.size(48.dp)) { it.icon?.invoke() ?: MaterialSymbol(UiSymbol.Next) }
            }
            PlayButton(playing, toggleLabel, onToggle, toggleEnabled, remember { MutableInteractionSource() }, round = 26.dp, square = 18.dp, icon = 28.dp,
                container = c.primaryContainer, content = c.onPrimaryContainer, modifier = Modifier.launchLanding().size(52.dp))
        }
    }
}

@Composable
private fun MiniWave(progress: () -> Float?, playing: Boolean, levels: SoundLevels?, modifier: Modifier) {
    val color = LocalContentColor.current
    val phase = rememberWavePhase(playing)
    val amount = animateFloatAsState(if (playing) 1f else 0f, MaterialMotion.color(), label = "mini-wave")
    val path = remember { Path() }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier) {
            val y = size.height / 2
            val at = 3.dp.toPx() + (size.width - 6.dp.toPx()) * (normalizedProgress(progress()) ?: 0f)
            drawTrack(at + 5.dp.toPx(), size.width, y, color.copy(alpha = 0.4f), 4.dp)
            drawWave(path, 3.dp.toPx(), at, y, color, 4.dp.toPx(), 18.dp.toPx(), phase.floatValue) { x ->
                amount.value * (2.dp.toPx() + 3.dp.toPx() * levels.shown(x / size.width))
            }
            if (at <= 3.dp.toPx()) drawCircle(color, 2.dp.toPx(), Offset(3.dp.toPx(), y))
        }
    }
}
