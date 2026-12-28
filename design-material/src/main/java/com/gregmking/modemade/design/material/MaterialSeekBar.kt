package com.gregmking.modemade.design.material

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.normalizedProgress
import com.gregmking.modemade.design.api.normalizedSeekRange
import com.gregmking.modemade.design.api.rememberSeekInteraction
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.flow.collectLatest

/** Refrain/Earnest-inspired wave while playing; straight idle/scrubbing, tall gapped handle. */
@Composable
internal fun MaterialSeekBar(
    position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier,
    enabled: Boolean, positionLabel: ((Float) -> String?)?, marks: List<Float>, highlights: List<SeekRange>,
    interactionKey: Any?, onPreviewChange: ((Float?) -> Unit)?, playing: Boolean, onTouchChange: ((Boolean) -> Unit)?,
) {
    val inset = 12.dp
    val interaction = rememberSeekInteraction(position, label, onCommit, enabled, positionLabel, inset, interactionKey, onPreviewChange, onTouchChange)
    val colors = Modemade.tokens.colors
    val inactive = MaterialTheme.colorScheme.outline
    val active = colors.accent
    val activeHighlight = visibleOn(active, listOf(colors.onAccent, colors.onSurface))
    val inactiveHighlight = visibleOn(inactive, listOf(colors.onSurface, colors.onAccent))
    val validHighlights = remember(highlights) { highlights.mapNotNull(::normalizedSeekRange) }
    val validMarks = remember(marks) { marks.mapNotNull(::normalizedProgress) }
    var motionEnabled by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val scale = coroutineContext[MotionDurationScale]
        snapshotFlow { scale?.scaleFactor ?: 1f }.collectLatest { motionEnabled = it > 0f }
    }
    val waving = playing && interaction.enabled && !interaction.scrubbing && motionEnabled
    val amplitude = animateFloatAsState(if (waving) 1f else 0f, MaterialMotion.color(), label = "seek-wave")
    val handleWidth by animateDpAsState(if (interaction.scrubbing) 8.dp else 4.dp, MaterialMotion.component(), label = "seek-handle")
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(waving) {
        val durationScale = coroutineContext[MotionDurationScale]
        // Animator duration scale 0 means a stationary waveform, not a tight busy loop.
        if ((durationScale?.scaleFactor ?: 1f) == 0f) return@LaunchedEffect
        var last = -1L
        while (waving || amplitude.value > 0.01f) {
            if ((durationScale?.scaleFactor ?: 1f) == 0f) { motionEnabled = false; break }
            withFrameNanos { now ->
                val scale = (durationScale?.scaleFactor ?: 1f).coerceAtLeast(0.1f)
                if (last >= 0L) phase.floatValue = (phase.floatValue + (now - last) / (1.2e9f * scale)) % 1f
                last = now
            }
        }
    }
    val path = remember { Path() }
    Box(modifier.fillMaxWidth().widthIn(min = 48.dp).heightIn(min = 48.dp).then(interaction.modifier)) {
        Canvas(Modifier.matchParentSize()) {
            val start = inset.toPx().coerceAtMost(size.width / 2)
            val end = size.width - start
            val y = size.height / 2f
            fun at(fraction: Float) = start + (end - start) * fraction
            val stroke = 4.dp.toPx()
            val alpha = if (interaction.enabled) 1f else 0.38f
            val fraction = interaction.fraction()
            val thumb = at(fraction)
            val handleW = handleWidth.toPx()
            val handleH = 28.dp.toPx()
            val gap = 6.dp.toPx()
            val playedEnd = (thumb - gap - handleW / 2f).coerceAtLeast(start)
            val upcomingStart = (thumb + gap + handleW / 2f).coerceAtMost(end)
            val amp = 3.dp.toPx() * amplitude.value
            val wavelength = 24.dp.toPx()
            fun waveY(x: Float) = y + amp * sin(2 * PI * ((x - start) / wavelength - phase.floatValue)).toFloat()
            fun wave(from: Float, to: Float, color: Color, thickness: Float) {
                if (to <= from) return
                if (amp < 0.01f) {
                    drawLine(color, Offset(from, y), Offset(to, y), thickness, cap = StrokeCap.Round)
                } else {
                    path.reset()
                    var x = from
                    path.moveTo(x, waveY(x))
                    while (x < to) {
                        x = (x + 2f).coerceAtMost(to)
                        path.lineTo(x, waveY(x))
                    }
                    drawPath(path, color, style = Stroke(thickness, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            if (!interaction.enabled) {
                drawLine(inactive.copy(alpha = alpha), Offset(start, y), Offset(end, y), stroke, cap = StrokeCap.Round)
                if (fraction > 0f) drawLine(active.copy(alpha = alpha), Offset(start, y), Offset(thumb, y), stroke, cap = StrokeCap.Round)
            } else {
                wave(start, playedEnd, active, stroke)
                if (upcomingStart < end) drawLine(inactive, Offset(upcomingStart, y), Offset(end, y), stroke, cap = StrokeCap.Round)
                // A shape-distinct stripe and foreground that contrasts with whichever track it overlays.
                validHighlights.forEach { range ->
                    val from = at(range.start)
                    val to = at(range.end)
                    val activeEnd = minOf(to, playedEnd)
                    if (from < activeEnd) wave(from, activeEnd, activeHighlight, 2.dp.toPx())
                    val inactiveStart = maxOf(from, upcomingStart)
                    if (inactiveStart < to) drawLine(inactiveHighlight, Offset(inactiveStart, y), Offset(to, y), 2.dp.toPx())
                }
                validMarks.forEach { mark ->
                    val mx = at(mark)
                    val played = mx <= playedEnd
                    val upcoming = mx >= upcomingStart
                    val highlighted = validHighlights.any { mark in it.start..it.end }
                    val underneath = if (played) {
                        if (highlighted) activeHighlight else active
                    } else if (upcoming) {
                        if (highlighted) inactiveHighlight else inactive
                    } else colors.page
                    val dot = visibleOn(underneath, listOf(colors.onSurface, colors.onAccent, colors.accent))
                    drawCircle(dot, 2.5.dp.toPx(), Offset(mx, if (played) waveY(mx) else y))
                    drawLine(colors.onSurface, Offset(mx, y - 16.dp.toPx()), Offset(mx, y - 7.dp.toPx()),
                        2.dp.toPx(), cap = StrokeCap.Round)
                }
                drawRoundRect(active, topLeft = Offset(thumb - handleW / 2, y - handleH / 2),
                    size = Size(handleW, handleH), cornerRadius = CornerRadius(handleW / 2))
                if (interaction.focused) {
                    drawRoundRect(colors.onSurface, Offset(thumb - handleW / 2 - 3.dp.toPx(), y - handleH / 2 - 3.dp.toPx()),
                        Size(handleW + 6.dp.toPx(), handleH + 6.dp.toPx()), CornerRadius(handleW / 2 + 3.dp.toPx()), style = Stroke(2.dp.toPx()))
                }
            }
        }
    }
}
