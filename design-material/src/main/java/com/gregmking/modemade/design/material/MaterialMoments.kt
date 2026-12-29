package com.gregmking.modemade.design.material

import androidx.compose.ui.graphics.takeOrElse
import kotlin.math.sin
import kotlin.math.abs
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.HapticBeat
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.PageMove
import com.gregmking.modemade.design.api.PlayerAction
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.defaultHaptics
import com.gregmking.modemade.design.api.rememberUiHaptics
import com.gregmking.modemade.design.api.rememberWavePhase
import com.gregmking.modemade.design.api.titleHash
import kotlin.math.exp

/** Things rise and settle: a soft start, then the click. */
internal fun materialHaptics(event: UiHaptic): List<HapticBeat> = when (event) {
    UiHaptic.Play -> listOf(HapticBeat(HapticFeedbackType.SegmentFrequentTick), HapticBeat(HapticFeedbackType.SegmentTick, 28), HapticBeat(HapticFeedbackType.ContextClick, 62))
    UiHaptic.Pause -> listOf(HapticBeat(HapticFeedbackType.GestureEnd))
    UiHaptic.Like -> listOf(HapticBeat(HapticFeedbackType.SegmentTick), HapticBeat(HapticFeedbackType.Confirm, 52))
    else -> defaultHaptics(event)
}

/** A page grows out of what was tapped and the old one steps back; tabs slide a little past each other. */
internal fun materialPageTransform(move: PageMove, direction: Int): ContentTransform {
    val spatial = spring<Float>(dampingRatio = 0.8f, stiffness = 380f)
    val into = fadeIn(tween(180, delayMillis = 60))
    val away = fadeOut(tween(110))
    return when (move) {
        PageMove.Open -> (into + scaleIn(spatial, initialScale = 0.92f)) togetherWith (away + scaleOut(tween(220), targetScale = 0.94f))
        PageMove.Close -> (into + scaleIn(tween(260), initialScale = 0.94f)) togetherWith (away + scaleOut(tween(200), targetScale = 0.9f))
        PageMove.Sideways -> (into + slideInHorizontally(spring(0.85f, Spring.StiffnessMediumLow)) { it / 12 * direction }) togetherWith
            (away + slideOutHorizontally(tween(160)) { -it / 16 * direction })
    }
}

/** Joined buttons; what is on fills with the main color. */
@Composable
internal fun MaterialPlayerActions(actions: List<PlayerAction>, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val haptic = rememberUiHaptics()
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(Modifier.widthIn(max = 480.dp).fillMaxWidth().height(52.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            actions.forEachIndexed { index, action ->
                val on = action.checked == true
                val fill by animateColorAsState(if (on) scheme.primary else scheme.primaryContainer.copy(alpha = 0.72f), MaterialMotion.fade(), label = "action-fill")
                val ink by animateColorAsState(if (on) scheme.onPrimary else scheme.onPrimaryContainer, MaterialMotion.fade(), label = "action-ink")
                Pressable({ haptic(UiHaptic.Press); action.onClick() }, action.label, action.enabled, remember { MutableInteractionSource() },
                    joined(index, actions.size, 26.dp, 10.dp), fill, ink,
                    Modifier.weight(1f).fillMaxHeight().then(action.checked?.let { c -> Modifier.semantics { toggleableState = ToggleableState(c) } } ?: Modifier)) {
                    if (action.showValue && action.value != null) Text(action.value.orEmpty(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                    else MaterialSymbol(action.symbol)
                }
            }
        }
    }
}

private fun joined(index: Int, count: Int, outer: Dp, inner: Dp): RoundedCornerShape {
    val start = if (index == 0) outer else inner
    val end = if (index == count - 1) outer else inner
    return RoundedCornerShape(topStart = start, bottomStart = start, topEnd = end, bottomEnd = end)
}

@Composable
internal fun MaterialIconGroup(actions: List<PlayerAction>, modifier: Modifier, tinted: Boolean) {
    val colors = Modemade.tokens.colors
    val scheme = MaterialTheme.colorScheme
    val fill = if (tinted) scheme.primaryContainer else colors.page
    val ink = if (tinted) scheme.onPrimaryContainer else colors.onPage
    val haptic = rememberUiHaptics()
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        actions.forEachIndexed { index, action ->
            val on = action.checked == true
            Pressable({ haptic(UiHaptic.Press); action.onClick() }, action.label, action.enabled, remember { MutableInteractionSource() },
                joined(index, actions.size, 24.dp, 10.dp), if (on) colors.accent else fill, if (on) colors.onAccent else ink,
                Modifier.size(if (index == 0 && actions.size > 1) 52.dp else 48.dp, 48.dp)
                    .then(action.checked?.let { c -> Modifier.semantics { toggleableState = ToggleableState(c) } } ?: Modifier)) {
                MaterialSymbol(action.symbol)
            }
        }
    }
}

/** A circle that squares up, tilts and pops when liked. */
@Composable
internal fun MaterialLikeButton(liked: Boolean, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val haptic = rememberUiHaptics()
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val bounce = spring<Float>(dampingRatio = 0.42f, stiffness = 420f)
    val corner by animateDpAsState(if (liked) 20.dp else 28.dp, MaterialMotion.component(), label = "like-shape")
    val turn by animateFloatAsState(if (liked) -6f else 0f, bounce, label = "like-turn")
    var popped by remember { mutableStateOf(false) }
    LaunchedEffect(popped) { if (popped) { kotlinx.coroutines.delay(90); popped = false } }
    val scale by animateFloatAsState(when { popped -> 1.18f; down -> 0.9f; else -> 1f }, bounce, label = "like-pop")
    val fill by animateColorAsState(if (liked) scheme.primary else scheme.primaryContainer, MaterialMotion.fade(), label = "like-fill")
    val ink by animateColorAsState(if (liked) scheme.onPrimary else scheme.onPrimaryContainer, MaterialMotion.fade(), label = "like-ink")
    Pressable({ haptic(if (liked) UiHaptic.Select else UiHaptic.Like); if (!liked) popped = true; onClick() }, label, enabled, source,
        RoundedCornerShape(corner.coerceAtLeast(0.dp)), fill, ink,
        modifier.size(56.dp).graphicsLayer { rotationZ = turn; scaleX = scale; scaleY = scale }.semantics { toggleableState = ToggleableState(liked) }) {
        MaterialSymbol(if (liked) UiSymbol.LikeFilled else UiSymbol.Like, modifier = Modifier.size(26.dp))
    }
}

private val CoverColors = listOf(
    0xFFD9E2FF to 0xFF5B74B3, 0xFFFFD9E2 to 0xFFA85472, 0xFFCDEBD0 to 0xFF437A4E, 0xFFFFE0A8 to 0xFFA87411,
    0xFFC9E8F4 to 0xFF2F7288, 0xFFE9DDFF to 0xFF7A62B8, 0xFFFFDBC9 to 0xFFB5602F, 0xFFD6E9C2 to 0xFF5F7A33,
).map { (light, strong) -> Color(light) to Color(strong) }

/** One big soft shape in two tones, picked and placed by the title. */
@Composable
internal fun MaterialMadeUpCover(title: String, modifier: Modifier) {
    val hash = remember(title) { titleHash(title).toUInt() }
    val path = remember { Path() }
    Canvas(modifier) {
        val (light, strong) = CoverColors[(hash % 8u).toInt()]
        fun part(shift: Int) = ((hash shr shift) % 16u).toInt() / 15f
        val u = minOf(size.width, size.height) / 100f
        val center = Offset((30 + part(8) * 40) * u, (34 + part(12) * 36) * u)
        val turn = part(16) * 1.5f
        drawRect(light)
        clipRect {
            fun blob(lobes: Int, depth: Float, radius: Float) {
                path.reset(); path.lobed(lobes, depth, radius * u, center, turn); drawPath(path, strong)
            }
            when (((hash shr 4) % 8u).toInt()) {
                0 -> blob(12, 0.05f, 52f)
                1 -> blob(4, 0.15f, 54f)
                2 -> rotate(if (part(16) > 0.5f) -38f else 32f, Offset(50 * u, 50 * u)) {
                    drawRoundRect(strong, Offset((-20 + part(8) * 24) * u, (26 + part(12) * 22) * u), Size(116 * u, 54 * u), CornerRadius(27 * u))
                }
                3 -> blob(8, 0.1f, 52f)
                4 -> {
                    val left = (8 + part(8) * 18) * u
                    drawRoundRect(strong, Offset(left, 20 * u), Size(68 * u, 120 * u), CornerRadius(34 * u))
                }
                5 -> blob(5, 0.12f, 54f)
                6 -> {
                    val top = (40 + part(12) * 20) * u
                    drawCircle(strong, 54 * u, Offset(50 * u, top - 20 * u), alpha = 0f)
                    drawArc(strong, 180f, 180f, true, Offset(-4 * u, top - 54 * u), Size(108 * u, 108 * u))
                    drawRoundRect(strong, Offset(-4 * u, top + 6 * u), Size(70 * u, 26 * u), CornerRadius(13 * u))
                }
                else -> drawCircle(strong, 36 * u, center, style = Stroke(26 * u))
            }
        }
    }
}

/** The app's wave with nothing to carry yet: a ripple that rises and dies away. */
@Composable
internal fun MaterialEmptyPage(title: String, detail: String, action: LabeledAction?, modifier: Modifier, mark: Color) {
    val color = mark.takeOrElse { MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) }
    val phase = rememberWavePhase(true)
    val path = remember { Path() }
    Column(modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            val middle = size.width / 2
            val spread = 92.dp.toPx()
            clipRect(top = -size.height) {
                drawWave(path, -20.dp.toPx(), size.width + 20.dp.toPx(), size.height / 2, color, 20.dp.toPx(), 92.dp.toPx(), phase.floatValue) { x ->
                    val d = (x - middle) / spread
                    46.dp.toPx() * exp(-d * d)
                }
            }
        }
        Column(Modifier.widthIn(max = 480.dp).padding(horizontal = 32.dp).padding(top = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, Modifier.semantics { heading() }, textAlign = TextAlign.Center,
                style = Modemade.tokens.typography.hero.copy(fontSize = 36.sp, lineHeight = 42.sp))
            Text(detail, Modifier.padding(top = 12.dp), textAlign = TextAlign.Center, color = Modemade.tokens.colors.secondaryText,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 25.sp))
            action?.let {
                Button(it.onClick, Modifier.padding(top = 28.dp).heightIn(min = 60.dp).widthIn(min = 190.dp), enabled = it.enabled) {
                    Text(it.label, style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

/** A wave as tall as the sound is right now. In silence it only ripples. */
@Composable
internal fun MaterialLevelMeter(level: () -> Float, active: Boolean, modifier: Modifier, height: Dp, ink: Color) {
    val color = ink.takeOrElse { LocalContentColor.current }
    val phase = rememberWavePhase(active)
    val amount = animateFloatAsState(if (active) 1f else 0f, MaterialMotion.color(), label = "meter")
    val latest by rememberUpdatedState(level)
    // Sound is measured a few times a second. The wave follows it on every frame.
    val shown = remember { mutableFloatStateOf(level().coerceIn(0f, 1f)) }
    LaunchedEffect(active) {
        var before = withFrameNanos { it }
        while (active) withFrameNanos { now ->
            val passed = ((now - before) / 1e9f).coerceIn(0f, 0.05f)
            before = now
            shown.floatValue += (latest().coerceIn(0f, 1f) - shown.floatValue) * (passed * 12)
        }
    }
    val path = remember { Path() }
    Canvas(modifier.fillMaxWidth().height(height)) {
        val stroke = (size.height * 0.16f).coerceIn(4.dp.toPx(), 16.dp.toPx())
        val reach = (size.height - stroke) / 2 * 0.62f
        val swell = 47.dp.toPx()
        drawWave(path, stroke / 2, size.width - stroke / 2, size.height / 2, color, stroke, stroke * 3.65f, phase.floatValue) { x ->
            // Uneven, and never the same twice, so it reads as a voice and not as a pattern.
            amount.value * reach * (0.08f + 0.92f * shown.floatValue) * (0.45f + 0.55f * abs(sin(x / swell + phase.floatValue * 0.7f)))
        }
    }
}

/** A slim thumb; under the finger, the letter in a soft-edged badge. */
@Composable
internal fun MaterialScrollIndex(section: String, fraction: () -> Float, dragging: Boolean, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val width by animateDpAsState(if (dragging) 8.dp else 5.dp, MaterialMotion.component(), label = "thumb")
    val pop by animateFloatAsState(if (dragging && section.isNotBlank()) 1f else 0f, spring(0.6f, 500f), label = "letter")
    // The letter stays on the badge while it shrinks away.
    BoxWithConstraints(modifier) {
        val track = constraints.maxHeight
        fun top(size: Dp) = with(density) { ((track - 72.dp.toPx()) * fraction() + 36.dp.toPx() - size.toPx() / 2).coerceIn(0f, (track - size.toPx()).coerceAtLeast(0f)) }
        Box(Modifier.align(Alignment.TopEnd).padding(end = 6.dp).offset { IntOffset(0, top(72.dp).toInt()) }.width(width.coerceAtLeast(1.dp)).height(72.dp)
            .clip(CircleShape).background(if (dragging) scheme.primary else scheme.outlineVariant))
        if (pop > 0.01f) Box(Modifier.align(Alignment.TopEnd).padding(end = 26.dp).offset { IntOffset(0, top(140.dp).toInt()) }.size(140.dp)
            .graphicsLayer { scaleX = pop; scaleY = pop; alpha = pop.coerceIn(0f, 1f); transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 0.5f) }
            .clearAndSetSemantics {}.drawBehind {
                drawPath(Path().apply { lobed(9, 0.07f, size.minDimension / 2, Offset(size.width / 2, size.height / 2)) }, scheme.primary)
            }, contentAlignment = Alignment.Center) {
            Text(section, color = scheme.onPrimary, maxLines = 1, fontSize = if (section.length > 2) 40.sp else 72.sp,
                fontWeight = FontWeight(800), fontFamily = googleSansFlex)
        }
    }
}
