package com.gregmking.modemade.design.material

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.SeekChapter
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.SoundLevels
import com.gregmking.modemade.design.api.normalizedProgress
import com.gregmking.modemade.design.api.normalizedSeekRange
import com.gregmking.modemade.design.api.rememberSeekInteraction
import com.gregmking.modemade.design.api.rememberWavePhase
import com.gregmking.modemade.design.api.shown
import kotlin.math.roundToInt

/**
 * The wave: as tall as the sound was where it has played, flat when it stops. The rest is a
 * straight track with a tall handle between them. With [chapters] each has its own piece, and the
 * name of the one playing sits right above it. Dragging shows the time over the finger.
 */
@Composable
internal fun MaterialSeekBar(
    position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier,
    enabled: Boolean, positionLabel: ((Float) -> String?)?, marks: List<Float>, highlights: List<SeekRange>,
    interactionKey: Any?, onPreviewChange: ((Float?) -> Unit)?, playing: Boolean, onTouchChange: ((Boolean) -> Unit)?,
    levels: SoundLevels?, chapters: List<SeekChapter>,
) {
    val inset = 8.dp
    val pieces = remember(chapters) { chapters.mapNotNull { c -> normalizedProgress(c.start)?.let { SeekChapter(it, c.title) } }.sortedBy { it.start }.takeIf { it.size > 1 }.orEmpty() }
    val stops = remember(pieces) { pieces.map { it.start }.filter { it > 0f } }
    val interaction = rememberSeekInteraction(position, label, onCommit, enabled, positionLabel, inset, interactionKey, onPreviewChange, onTouchChange,
        steps = 40, stops = stops)
    val colors = Modemade.tokens.colors
    val inactive = MaterialTheme.colorScheme.primaryContainer
    val active = colors.accent
    val activeHighlight = visibleOn(active, listOf(colors.onAccent, colors.onSurface))
    val inactiveHighlight = visibleOn(inactive, listOf(colors.onSurface, colors.onAccent))
    val validHighlights = remember(highlights) { highlights.mapNotNull(::normalizedSeekRange) }
    val validMarks = remember(marks, pieces) { if (pieces.isEmpty()) marks.mapNotNull(::normalizedProgress) else emptyList() }
    val waving = interaction.enabled && (playing || interaction.scrubbing)
    val amplitude = animateFloatAsState(if (waving) 1f else 0f, MaterialMotion.color(), label = "seek-wave")
    val handleWidth by animateDpAsState(if (interaction.scrubbing) 4.dp else 7.dp, MaterialMotion.component(), label = "seek-handle")
    val phase = rememberWavePhase(interaction.enabled && playing)
    val path = remember { Path() }
    val fractionNow by rememberUpdatedState(interaction.fraction)
    // Chronology runs left to right whatever the language does.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier.fillMaxWidth()) {
            if (pieces.isNotEmpty()) {
                val current by remember(pieces) { derivedStateOf { pieces.indexOfLast { it.start <= fractionNow() }.coerceAtLeast(0) } }
                Text(pieces[current].title, color = active, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold),
                    modifier = Modifier.clearAndSetSemantics {}.above(pieces[current].start, inset))
            }
            BoxWithConstraints(Modifier.fillMaxWidth().widthIn(min = 48.dp).heightIn(min = 56.dp).height(56.dp).then(interaction.modifier)) {
                Canvas(Modifier.matchParentSize()) {
                    val start = inset.toPx().coerceAtMost(size.width / 2)
                    val end = size.width - start
                    val y = size.height / 2f
                    fun at(fraction: Float) = start + (end - start) * fraction
                    fun fractionAt(x: Float) = ((x - start) / (end - start).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    val fraction = interaction.fraction()
                    val thumb = at(fraction)
                    val stroke = 8.dp.toPx()
                    if (!interaction.enabled) {
                        drawTrack(start - 3.dp.toPx(), end + 3.dp.toPx(), y, inactive, 10.dp)
                        if (fraction > 0f) drawTrack(start - 3.dp.toPx(), thumb, y, active.copy(alpha = 0.38f), 10.dp)
                        return@Canvas
                    }
                    // The outer ends reach as far as the round ends of the track do.
                    val gap = if (pieces.size > 12) 3.dp.toPx() else 7.dp.toPx()
                    val index = pieces.indexOfLast { it.start <= fraction }.coerceAtLeast(0)
                    val left = if (pieces.isEmpty() || index == 0) start - 4.dp.toPx() else at(pieces[index].start) + gap / 2
                    val right = if (pieces.isEmpty() || index == pieces.lastIndex) end + 4.dp.toPx() else at(pieces[index + 1].start) - gap / 2
                    pieces.forEachIndexed { i, piece ->
                        if (i == index) return@forEachIndexed
                        val from = if (i == 0) start - 4.dp.toPx() else at(piece.start) + gap / 2
                        val to = if (i == pieces.lastIndex) end + 4.dp.toPx() else at(pieces[i + 1].start) - gap / 2
                        drawTrack(from, to, y, if (i < index) active else inactive, 10.dp)
                    }
                    val tall = pieces.isNotEmpty()
                    val upcoming = thumb + handleWidth.toPx() / 2 + 4.dp.toPx()
                    drawTrack(upcoming, right, y, inactive, if (tall) 16.dp else 10.dp)
                    if (!tall && right - upcoming > 16.dp.toPx()) drawCircle(active, 2.5.dp.toPx(), Offset(right - 5.dp.toPx(), y))
                    val playedEnd = thumb - 10.dp.toPx()
                    val reach = (if (tall) 8.dp else 12.dp).toPx()
                    val amount = amplitude.value
                    val length = (if (tall) 30.dp else 38.dp).toPx()
                    val bend = { x: Float -> amount * (3.dp.toPx() + reach * levels.shown(fractionAt(x))) }
                    drawWave(path, left + stroke / 2, playedEnd, y, active, stroke, length, phase.floatValue, bend)
                    // A shape-distinct stripe and foreground that contrasts with whichever track it overlays.
                    validHighlights.forEach { range ->
                        val from = at(range.start)
                        val to = at(range.end)
                        if (from < minOf(to, playedEnd)) drawLine(activeHighlight, Offset(from, y), Offset(minOf(to, playedEnd), y), 2.dp.toPx())
                        if (maxOf(from, upcoming) < to) drawLine(inactiveHighlight, Offset(maxOf(from, upcoming), y), Offset(to, y), 2.dp.toPx())
                    }
                    validMarks.forEach { mark ->
                        val mx = at(mark)
                        drawCircle(visibleOn(if (mx < playedEnd) active else inactive, listOf(colors.onSurface, colors.onAccent)), 2.5.dp.toPx(), Offset(mx, y))
                        drawLine(colors.onSurface, Offset(mx, y - 20.dp.toPx()), Offset(mx, y - 12.dp.toPx()), 2.dp.toPx(), cap = StrokeCap.Round)
                    }
                    val handleW = handleWidth.toPx()
                    val handleH = 50.dp.toPx().coerceAtMost(size.height)
                    drawRoundRect(active, Offset(thumb - handleW / 2, y - handleH / 2), Size(handleW, handleH), CornerRadius(handleW / 2))
                    if (interaction.focused) drawRoundRect(colors.onSurface, Offset(thumb - handleW / 2 - 3.dp.toPx(), y - handleH / 2),
                        Size(handleW + 6.dp.toPx(), handleH), CornerRadius(handleW / 2 + 3.dp.toPx()), style = Stroke(2.dp.toPx()))
                }
                if (interaction.scrubbing) positionLabel?.invoke(interaction.fraction())?.let { text ->
                    // Over the finger, and never past either edge. It takes no room of its own.
                    Box(Modifier.clearAndSetSemantics {}.layout { measurable, _ ->
                        val bubble = measurable.measure(Constraints())
                        layout(0, 0) {
                            val width = constraints.maxWidth
                            val x = inset.toPx() + (width - 2 * inset.toPx()) * interaction.fraction() - bubble.width / 2f
                            bubble.place(x.roundToInt().coerceIn(0, (width - bubble.width).coerceAtLeast(0)), -40.dp.roundToPx())
                        }
                    }.background(active, CircleShape).height(36.dp).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(text, color = colors.onAccent, maxLines = 1,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"))
                    }
                }
            }
        }
    }
}

/** Starts where its chapter does, moved in only as far as it needs to fit. */
private fun Modifier.above(start: Float, inset: androidx.compose.ui.unit.Dp) = layout { measurable, constraints ->
    val text = measurable.measure(constraints.copy(minWidth = 0))
    layout(constraints.maxWidth, text.height) {
        val x = if (start <= 0f) 0f else inset.toPx() + (constraints.maxWidth - 2 * inset.toPx()) * start
        text.place(x.roundToInt().coerceIn(0, constraints.maxWidth - text.width), 0)
    }
}
