package com.gregmking.modemade.design.nothing

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.EmptyScene
import com.gregmking.modemade.design.api.HapticBeat
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.PlayerAction
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.defaultHaptics
import com.gregmking.modemade.design.api.titleHash
import com.gregmking.modemade.design.api.titleInitials
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** Like a mechanical switch: one clean click, or two quick ones, never a swell. */
internal fun nothingHaptics(event: UiHaptic): List<HapticBeat> = when (event) {
    UiHaptic.Play -> listOf(HapticBeat(HapticFeedbackType.ContextClick))
    UiHaptic.Pause -> listOf(HapticBeat(HapticFeedbackType.KeyboardTap))
    UiHaptic.Like -> listOf(HapticBeat(HapticFeedbackType.SegmentTick), HapticBeat(HapticFeedbackType.SegmentTick, 60))
    UiHaptic.ScrubTick -> listOf(HapticBeat(HapticFeedbackType.SegmentTick))
    UiHaptic.Chapter, UiHaptic.Threshold -> listOf(HapticBeat(HapticFeedbackType.ContextClick))
    UiHaptic.ListEnd -> listOf(HapticBeat(HapticFeedbackType.SegmentFrequentTick), HapticBeat(HapticFeedbackType.SegmentFrequentTick, 46))
    else -> defaultHaptics(event)
}

/** Pages are cut, not moved: the old one goes, then the new one is there. Only a cover travels. */
internal fun nothingPageTransform(): ContentTransform =
    fadeIn(tween(90, 90, LinearEasing)) togetherWith fadeOut(tween(90, easing = LinearEasing))

/** Settings written out as words. What each is set to is the bold part. */
@Composable
internal fun NothingPlayerActions(actions: List<PlayerAction>, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    FlowRow(modifier.fillMaxWidth().drawBehind { drawLine(c.line, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) },
        horizontalArrangement = Arrangement.SpaceBetween) {
        actions.forEach { action ->
            NothingClickable(action.onClick, Modifier.semantics {
                action.checked?.let { toggleableState = ToggleableState(it) }
                action.value?.let { stateDescription = it }
            }, action.enabled, RoundedCornerShape(12.dp), description = action.label, event = UiHaptic.Press) {
                Row(Modifier.heightIn(min = 48.dp).clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    val value = action.value
                    val strong = type.label.copy(fontWeight = FontWeight.SemiBold)
                    AppStyledText(action.name, if (value == null) strong else type.supporting, color = if (value == null || !action.enabled) LocalNothingInk.current else c.secondaryText)
                    if (value != null) AppStyledText(value, if (value.any(Char::isDigit)) type.numeric.copy(fontWeight = FontWeight.SemiBold) else strong)
                }
            }
        }
    }
}

/** Buttons that share one capsule. */
@Composable
internal fun NothingIconGroup(actions: List<PlayerAction>, modifier: Modifier) {
    val c = Modemade.tokens.colors
    CompositionLocalProvider(LocalNothingInk provides c.onSurface, LocalNothingFill provides c.surface) {
        Row(modifier.clip(CircleShape).background(c.surface).padding(horizontal = if (actions.size > 1) 4.dp else 0.dp)) {
            actions.forEach { action ->
                val on = action.checked == true
                NothingClickable(action.onClick, Modifier.size(48.dp).then(action.checked?.let { v -> Modifier.semantics { toggleableState = ToggleableState(v) } } ?: Modifier),
                    action.enabled, description = action.label, event = UiHaptic.Press) {
                    Box(Modifier.size(36.dp).background(if (on) c.selected else androidx.compose.ui.graphics.Color.Transparent, CircleShape), contentAlignment = Alignment.Center) {
                        NothingSymbol(action.symbol, modifier = Modifier.size(22.dp), tint = if (on) c.onSelected else c.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
internal fun NothingLikeButton(liked: Boolean, label: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean) =
    NothingClickable(onClick, modifier.size(48.dp).semantics { toggleableState = ToggleableState(liked) }, enabled, description = label,
        event = if (liked) UiHaptic.Select else UiHaptic.Like) {
        NothingSymbol(if (liked) UiSymbol.LikeFilled else UiSymbol.Like, modifier = Modifier.size(26.dp))
    }

/** An 11 by 8 field of dots with a pattern of its own, and the title's initials. */
@Composable
internal fun NothingMadeUpCover(title: String, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val hash = remember(title) { titleHash(title).toUInt() }
    val initials = remember(title) { titleInitials(title) }
    val measurer = rememberTextMeasurer(cacheSize = 1)
    val density = LocalDensity.current
    val style = Modemade.tokens.typography.numeric
    Canvas(modifier) {
        val u = minOf(size.width, size.height) / 100f
        drawRect(c.raised)
        for (y in 0..7) for (x in 0..10) {
            val on = madeUpDot(hash, x, y)
            drawCircle(if (on) c.onRaised else c.off, (if (on) 2.8f else 1.2f) * u, Offset((10 + x * 8) * u, (12 + y * 8) * u))
        }
        if (initials.isNotEmpty() && size.width >= 48.dp.toPx()) {
            val text = measurer.measure(initials, style.copy(color = c.onRaised, fontWeight = FontWeight.SemiBold,
                fontSize = with(density) { (12 * u).toSp() }, lineHeight = with(density) { (14 * u).toSp() }), maxLines = 1)
            drawText(text, topLeft = Offset(7.5f * u, 80 * u))
        }
    }
}

internal fun madeUpDot(hash: UInt, x: Int, y: Int): Boolean {
    val f = 1 + (hash % 5u).toInt()
    val q = ((hash shr 4) % 9u).toInt()
    return when (((hash shr 9) % 5u).toInt()) {
        0 -> sin(x * f * .3f + q) * 3.2f + 3.9f > 7 - y
        1 -> ((x + (if (q % 2 == 1) y else 7 - y) * (1 + f % 3)) % (3 + f)) == 0
        2 -> abs(y - 3.5f - sin(x * (.35f + f * .16f) + q) * 3) < .75f
        3 -> (x * 7 + y * 3 + q) % (f + 2) < 1 && (x + y + q) % 2 == 0
        else -> abs(hypot(x - 5f, y - 3.5f) - (1.4f + q * .5f)) < .62f
    }
}

/** Contextual Nothing OS 5 dot-matrix & technical hairline micrographic for an empty screen. */
@Composable
internal fun NothingEmptyPage(
    title: String,
    detail: String,
    action: LabeledAction?,
    modifier: Modifier,
    scene: EmptyScene = EmptyScene.Default,
) {
    val c = Modemade.tokens.colors
    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 20.dp)) {
        Canvas(Modifier.fillMaxWidth().height(196.dp).clearAndSetSemantics {}) {
            val pitch = 18.dp.toPx()
            val columns = floor(size.width / pitch).toInt().coerceAtLeast(9).let { if (it % 2 == 0) it - 1 else it }
            val rows = 9
            val left = (size.width - (columns - 1) * pitch) / 2f
            val top = (size.height - (rows - 1) * pitch) / 2f
            val midX = size.width / 2f
            val midY = size.height / 2f
            for (row in 0 until rows) for (column in 0 until columns) {
                val x = left + column * pitch
                val y = top + row * pitch
                val d = hypot(x - midX, y - midY)
                var color = c.off
                var r = 1.6.dp.toPx()
                when (scene) {
                    EmptyScene.Shows -> {
                        val db = hypot(x - midX, y - (midY + 6.dp.toPx()))
                        if ((abs(db - 50.dp.toPx()) < 7.dp.toPx() || abs(db - 26.dp.toPx()) < 6.dp.toPx()) && y <= midY + 18.dp.toPx()) {
                            color = c.onPage; r = 2.7.dp.toPx()
                        }
                    }
                    EmptyScene.Queue -> {
                        if ((row == 2 || row == 4 || row == 6) && column in 2..(columns - 3)) {
                            color = if (row == 2) c.onPage else c.secondaryText
                            r = if (row == 2) 2.7.dp.toPx() else 2.0.dp.toPx()
                        }
                    }
                    EmptyScene.Search -> {
                        if (abs(d - 42.dp.toPx()) < 6.5.dp.toPx()) {
                            color = c.onPage; r = 2.7.dp.toPx()
                        }
                    }
                    EmptyScene.Library, EmptyScene.Default -> {
                        if (abs(d - 48.dp.toPx()) < 7.dp.toPx() || d < 12.dp.toPx()) {
                            color = c.onPage; r = 2.8.dp.toPx()
                        }
                    }
                }
                drawCircle(color, r, Offset(x, y))
            }
            val dash = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())))
            when (scene) {
                EmptyScene.Shows -> {
                    val baseY = midY + 56.dp.toPx()
                    drawLine(c.onPage, Offset(midX, midY + 6.dp.toPx()), Offset(midX, baseY), 1.8.dp.toPx())
                    drawLine(c.onPage, Offset(midX - 24.dp.toPx(), baseY), Offset(midX + 24.dp.toPx(), baseY), 1.8.dp.toPx())
                    drawCircle(c.now, 5.5.dp.toPx(), Offset(midX, midY + 6.dp.toPx()))
                }
                EmptyScene.Queue -> {
                    val ruleY = top + 1.dp.toPx() + pitch
                    drawLine(c.onPage, Offset(left + pitch, ruleY), Offset(size.width - left - pitch, ruleY), 1.2.dp.toPx())
                    drawCircle(c.now, 5.dp.toPx(), Offset(left + 2 * pitch, top + 2 * pitch))
                }
                EmptyScene.Search -> {
                    drawLine(c.line, Offset(midX - 64.dp.toPx(), midY), Offset(midX + 64.dp.toPx(), midY), 1.dp.toPx(), pathEffect = dash.pathEffect)
                    drawLine(c.line, Offset(midX, midY - 64.dp.toPx()), Offset(midX, midY + 64.dp.toPx()), 1.dp.toPx(), pathEffect = dash.pathEffect)
                    drawCircle(c.now, 5.dp.toPx(), Offset(midX, midY))
                }
                EmptyScene.Library, EmptyScene.Default -> {
                    drawCircle(c.line, 62.dp.toPx(), Offset(midX, midY), style = dash)
                    val cue = Offset(midX + 54.dp.toPx(), midY - 44.dp.toPx())
                    drawLine(c.onPage, cue, Offset(midX + 26.dp.toPx(), midY - 14.dp.toPx()), 1.8.dp.toPx())
                    drawCircle(c.now, 5.2.dp.toPx(), cue)
                }
            }
        }
        AppStyledText(title, Modemade.tokens.typography.body.copy(fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
            Modifier.padding(top = 28.dp).semantics { heading() })
        if (detail.isNotEmpty()) NothingText(detail, Modifier.padding(top = 4.dp), tone = TextTone.Secondary)
        action?.let {
            NothingClickable(it.onClick, Modifier.padding(top = 22.dp).fillMaxWidth().heightIn(min = 56.dp), it.enabled, RoundedCornerShape(28.dp), c.selected, c.onSelected) {
                NothingText(it.label, Modifier.padding(horizontal = 20.dp, vertical = 14.dp), TextRole.Section)
            }
        }
    }
}

/** What was heard, a column of dots at a time, up to the red one: now. In silence only the middle row is lit. */
@Composable
internal fun NothingLevelMeter(level: () -> Float, active: Boolean, modifier: Modifier, height: Dp, color: Color) {
    val c = Modemade.tokens.colors
    val ink = color.takeOrElse { LocalNothingInk.current }
    val latest by rememberUpdatedState(level)
    val heard = remember { FloatArray(96) }
    val beat = remember { mutableIntStateOf(0) }
    LaunchedEffect(active) {
        while (active) {
            heard.copyInto(heard, 0, 1)
            heard[heard.lastIndex] = latest().coerceIn(0f, 1f)
            beat.intValue++
            delay(110)
            withInfiniteAnimationFrameNanos {}
        }
    }
    Canvas(modifier.fillMaxWidth().height(height)) {
        beat.intValue
        val pitch = (if (size.height < 100.dp.toPx()) 9.dp else 12.6.dp).toPx().coerceAtMost(size.height / 3)
        val columns = floor(size.width / pitch + 0.01f).toInt().coerceAtLeast(1)
        val middle = ((floor(size.height / pitch + 0.01f).toInt().coerceAtLeast(1)) - 1) / 2
        val now = if (active) columns - 4 else Int.MAX_VALUE
        val left = (size.width - columns * pitch) / 2
        for (column in 0 until columns) {
            val behind = if (active) now - 1 - column else 0
            val reach = if (active && behind >= 0) (heard.getOrElse(heard.lastIndex - behind) { 0f } * middle).roundToInt() else 0
            for (row in -middle..middle) {
                val dot = when {
                    column == now -> c.now
                    column < now && abs(row) <= reach -> ink
                    else -> c.off
                }
                drawCircle(dot, pitch * .325f, Offset(left + (column + .5f) * pitch, size.height / 2 + row * pitch))
            }
        }
    }
}

/** A ruler of letters on glass, with the letter being held beside it. At rest, only a sliver. */
@Composable
internal fun NothingScrollIndex(section: String, letters: List<String>, fraction: () -> Float, dragging: Boolean, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val type = Modemade.tokens.typography
    BoxWithConstraints(modifier) {
        val track = constraints.maxHeight
        if (!dragging) {
            Box(Modifier.align(Alignment.TopEnd).offset { IntOffset(0, ((track - 40.dp.toPx()) * fraction()).toInt().coerceAtLeast(0)) }
                .size(3.dp, 40.dp).background(c.secondaryText))
            return@BoxWithConstraints
        }
        // Never more than fit; the one being held is always among them.
        val room = (maxHeight / 22.dp).toInt().coerceAtLeast(2)
        val shown = remember(letters, room, section) {
            if (letters.size <= room) letters
            else { val step = letters.size / room + 1; letters.filterIndexed { i, l -> i % step == 0 || l == section } }
        }
        val glass = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)
        Column(Modifier.align(Alignment.TopEnd).width(if (letters.any { it.length > 2 }) 84.dp else 56.dp).fillMaxHeight().nothingGlass(glass)
            .padding(top = 18.dp, bottom = 18.dp, end = 12.dp).clearAndSetSemantics {}, verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.End) {
            shown.forEach { letter ->
                val here = letter == section
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppStyledText(letter, type.numeric.copy(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight(if (here) 600 else 400)),
                        color = if (here) c.onSurface else c.secondaryText, maxLines = 1)
                    Box(Modifier.size(if (here) 18.dp else 8.dp, if (here) 3.dp else 1.dp).background(if (here) c.now else c.outline))
                }
            }
        }
        if (section.isNotBlank()) Box(Modifier.align(Alignment.TopEnd).padding(end = if (letters.any { it.length > 2 }) 100.dp else 72.dp)
            .offset { IntOffset(0, ((track - 104.dp.toPx()) * fraction()).toInt().coerceAtLeast(0)) }
            .size(104.dp).nothingGlass(CircleShape).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
            AppStyledText(section, type.hero.copy(fontSize = if (section.length > 2) 34.sp else 68.sp, lineHeight = if (section.length > 2) 40.sp else 74.sp), color = c.onSurface, maxLines = 1)
        }
    }
}
