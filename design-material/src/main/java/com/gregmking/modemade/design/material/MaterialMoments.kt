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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
import com.gregmking.modemade.design.api.EmptyScene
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

private data class CoverTriad(val base: Color, val mid: Color, val strong: Color)

private val CoverPalettes = listOf(
    CoverTriad(Color(0xFFDDE5FF), Color(0xFF9AB2F5), Color(0xFF3958A6)),
    CoverTriad(Color(0xFFFFDCE5), Color(0xFFF39EB8), Color(0xFF9F395C)),
    CoverTriad(Color(0xFFD2EED8), Color(0xFF7BC893), Color(0xFF1F6B40)),
    CoverTriad(Color(0xFFFFE4B5), Color(0xFFF4B956), Color(0xFF9A650B)),
    CoverTriad(Color(0xFFCDEAF5), Color(0xFF6FBCD6), Color(0xFF1E647B)),
    CoverTriad(Color(0xFFECE0FF), Color(0xFFB398F0), Color(0xFF5D42A6)),
    CoverTriad(Color(0xFFFFE1D2), Color(0xFFF59D74), Color(0xFFB04319)),
    CoverTriad(Color(0xFFDCECC8), Color(0xFF9BC26E), Color(0xFF496B23)),
)

/** Layered Material 3 Expressive 35-shape tonal composition, deterministic from the title. */
@Composable
internal fun MaterialMadeUpCover(title: String, modifier: Modifier) {
    val hash = remember(title) { titleHash(title).toUInt() }
    val path = remember { Path() }
    Canvas(modifier) {
        val (base, mid, strong) = CoverPalettes[(hash % 8u).toInt()]
        fun part(shift: Int) = ((hash shr shift) % 16u).toInt() / 15f
        val u = minOf(size.width, size.height) / 100f
        val cx = (34 + part(8) * 32) * u
        val cy = (36 + part(12) * 30) * u
        val turn = part(16) * 1.4f
        drawRect(base)
        clipRect {
            fun blob(lobes: Int, depth: Float, radius: Float, at: Offset, color: Color, angle: Float = turn) {
                path.reset(); path.lobed(lobes, depth, radius * u, at, angle); drawPath(path, color)
            }
            when (((hash shr 4) % 8u).toInt()) {
                0 -> {
                    blob(4, 0.14f, 42f, Offset((24 + part(8) * 18) * u, (24 + part(12) * 18) * u), mid, turn * 0.5f)
                    blob(12, 0.06f, 36f, Offset(cx + 14 * u, cy + 16 * u), strong)
                    drawCircle(base, 9 * u, Offset(cx + 14 * u, cy + 16 * u))
                }
                1 -> {
                    drawCircle(mid, 32 * u, Offset((18 + part(8) * 20) * u, (20 + part(12) * 20) * u))
                    blob(4, 0.14f, 40f, Offset(cx + 10 * u, cy + 12 * u), strong)
                    drawRoundRect(strong, Offset((8 + part(8) * 16) * u, (62 + part(12) * 14) * u), Size(44 * u, 20 * u), CornerRadius(10 * u))
                }
                2 -> {
                    drawRoundRect(mid, Offset((6 + part(8) * 16) * u, (8 + part(12) * 12) * u), Size(44 * u, 76 * u), CornerRadius(22 * u))
                    blob(8, 0.09f, 32f, Offset(cx + 18 * u, cy - 8 * u), strong)
                    drawCircle(strong, 15 * u, Offset(cx + 18 * u, cy + 28 * u))
                }
                3 -> {
                    blob(9, 0.08f, 44f, Offset(cx, cy), mid)
                    val y0 = (26 + part(12) * 34) * u
                    val y1 = (74 - part(12) * 34) * u
                    drawLine(strong, Offset(10 * u, y0), Offset(90 * u, y1), strokeWidth = 30 * u, cap = StrokeCap.Round)
                }
                4 -> {
                    val top = (6 + part(12) * 14) * u
                    drawArc(mid, 180f, 180f, true, Offset(8 * u, top), Size(84 * u, 84 * u))
                    drawRect(mid, Offset(8 * u, top + 42 * u), Size(84 * u, 54 * u))
                    blob(6, 0.10f, 34f, Offset(cx, cy + 16 * u), strong)
                }
                5 -> {
                    blob(5, 0.11f, 42f, Offset((24 + part(8) * 18) * u, (26 + part(12) * 18) * u), mid)
                    drawCircle(strong, 34 * u, Offset(cx + 16 * u, cy + 18 * u))
                    drawCircle(base, 11 * u, Offset(cx + 16 * u, cy + 18 * u))
                }
                6 -> {
                    drawLine(mid, Offset((20 + part(8) * 18) * u, -6 * u), Offset((48 + part(12) * 18) * u, 106 * u), strokeWidth = 44 * u, cap = StrokeCap.Round)
                    blob(12, 0.055f, 32f, Offset(cx + 18 * u, cy + 4 * u), strong)
                }
                else -> {
                    blob(8, 0.10f, 40f, Offset(cx + 14 * u, cy - 14 * u), mid)
                    drawCircle(strong, 28 * u, Offset(cx - 10 * u, cy + 14 * u), style = Stroke(18 * u))
                    drawCircle(strong, 10 * u, Offset(cx + 22 * u, cy + 24 * u))
                }
            }
        }
    }
}

/** Contextual Material 3 Expressive 35-shape spot illustration for an empty screen. */
@Composable
internal fun MaterialEmptyPage(
    title: String,
    detail: String,
    action: LabeledAction?,
    modifier: Modifier,
    mark: Color,
    scene: EmptyScene = EmptyScene.Default,
) {
    val scheme = MaterialTheme.colorScheme
    val colors = Modemade.tokens.colors
    val accent = mark.takeOrElse { scheme.primary }
    val path = remember { Path() }
    Column(modifier.fillMaxWidth().padding(vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(220.dp, 154.dp).clearAndSetSemantics {}) {
            val u = minOf(size.width / 220f, size.height / 154f)
            when (scene) {
                EmptyScene.Shows -> {
                    path.reset(); path.lobed(4, 0.14f, 62f * u, Offset(102f * u, 78f * u), 0.785f)
                    drawPath(path, scheme.tertiaryContainer)
                    drawRoundRect(scheme.primaryContainer.copy(alpha = 0.88f), Offset(124f * u, 40f * u), Size(56f * u, 74f * u), CornerRadius(28f * u))
                    drawArc(accent.copy(alpha = 0.42f), 145f, 250f, false, Offset(66f * u, 34f * u), Size(88f * u, 88f * u), style = Stroke(5.5f * u, cap = StrokeCap.Round))
                    drawArc(accent, 145f, 250f, false, Offset(80f * u, 48f * u), Size(60f * u, 60f * u), style = Stroke(6.5f * u, cap = StrokeCap.Round))
                    drawCircle(scheme.primary, 13f * u, Offset(110f * u, 76f * u))
                    drawRoundRect(scheme.primary, Offset(102f * u, 92f * u), Size(16f * u, 28f * u), CornerRadius(8f * u))
                }
                EmptyScene.Queue -> {
                    rotate(-3f, Offset(110f * u, 38f * u)) {
                        drawRoundRect(scheme.secondaryContainer, Offset(44f * u, 20f * u), Size(132f * u, 32f * u), CornerRadius(16f * u))
                    }
                    drawRoundRect(scheme.primaryContainer, Offset(36f * u, 58f * u), Size(148f * u, 38f * u), CornerRadius(19f * u))
                    rotate(2.5f, Offset(110f * u, 114f * u)) {
                        drawRoundRect(scheme.tertiaryContainer, Offset(50f * u, 100f * u), Size(120f * u, 28f * u), CornerRadius(14f * u))
                    }
                    drawCircle(accent, 11f * u, Offset(60f * u, 77f * u))
                    drawRoundRect(scheme.onPrimaryContainer.copy(alpha = 0.55f), Offset(82f * u, 71f * u), Size(72f * u, 5.5f * u), CornerRadius(3f * u))
                    drawRoundRect(scheme.onPrimaryContainer.copy(alpha = 0.30f), Offset(82f * u, 81f * u), Size(44f * u, 4.5f * u), CornerRadius(2.5f * u))
                }
                EmptyScene.Search -> {
                    drawCircle(scheme.tertiaryContainer, 34f * u, Offset(142f * u, 52f * u))
                    rotate(-12f, Offset(72f * u, 86f * u)) {
                        drawRoundRect(scheme.primaryContainer, Offset(40f * u, 54f * u), Size(64f * u, 64f * u), CornerRadius(22f * u))
                    }
                    drawCircle(colors.surface, 26f * u, Offset(104f * u, 74f * u))
                    drawCircle(accent, 26f * u, Offset(104f * u, 74f * u), style = Stroke(7f * u))
                    drawLine(accent, Offset(123f * u, 93f * u), Offset(148f * u, 118f * u), strokeWidth = 8.5f * u, cap = StrokeCap.Round)
                }
                EmptyScene.Library, EmptyScene.Default -> {
                    path.reset(); path.lobed(12, 0.06f, 56f * u, Offset(92f * u, 76f * u))
                    drawPath(path, scheme.tertiaryContainer)
                    rotate(9f, Offset(146f * u, 70f * u)) {
                        drawRoundRect(scheme.primaryContainer, Offset(112f * u, 24f * u), Size(66f * u, 92f * u), CornerRadius(22f * u))
                    }
                    drawCircle(scheme.primary, 34f * u, Offset(96f * u, 78f * u))
                    drawCircle(colors.page, 11f * u, Offset(96f * u, 78f * u))
                    drawArc(scheme.onPrimary.copy(alpha = 0.45f), 200f, 75f, false, Offset(75f * u, 57f * u), Size(42f * u, 42f * u), style = Stroke(3.2f * u, cap = StrokeCap.Round))
                    drawCircle(accent, 8.5f * u, Offset(164f * u, 40f * u))
                }
            }
        }
        Column(Modifier.widthIn(max = 480.dp).padding(horizontal = 32.dp).padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, Modifier.semantics { heading() }, textAlign = TextAlign.Center,
                style = Modemade.tokens.typography.hero.copy(fontSize = 34.sp, lineHeight = 40.sp))
            Text(detail, Modifier.padding(top = 12.dp), textAlign = TextAlign.Center, color = Modemade.tokens.colors.secondaryText,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 25.sp))
            action?.let {
                Button(it.onClick, Modifier.padding(top = 24.dp).heightIn(min = 60.dp).widthIn(min = 190.dp), enabled = it.enabled) {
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

private val Badge = LobedShape(9, 0.07f)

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
            .clearAndSetSemantics {}.background(scheme.primary, Badge), contentAlignment = Alignment.Center) {
            Text(section, color = scheme.onPrimary, maxLines = 1, fontSize = if (section.length > 2) 40.sp else 72.sp,
                fontWeight = FontWeight(800), fontFamily = googleSansFlex)
        }
    }
}
