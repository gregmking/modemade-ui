package com.gregmking.modemade.design.material

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.SeekRange
import com.gregmking.modemade.design.api.normalizedProgress
import com.gregmking.modemade.design.api.normalizedSeekRange
import com.gregmking.modemade.design.api.rememberSeekInteraction

/** Expressive thick track, no decorative animation. Elapsed time remains LTR in any locale. */
@Composable
internal fun MaterialSeekBar(
    position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier,
    enabled: Boolean, positionLabel: ((Float) -> String?)?, marks: List<Float>, highlights: List<SeekRange>,
    interactionKey: Any?, onPreviewChange: ((Float?) -> Unit)?, playing: Boolean, onTouchChange: ((Boolean) -> Unit)?,
) {
    val inset = 12.dp
    val interaction = rememberSeekInteraction(position, label, onCommit, enabled, positionLabel, inset, interactionKey, onPreviewChange)
    val colors = Modemade.tokens.colors
    val inactive = MaterialTheme.colorScheme.outline
    val active = colors.accent
    val activeHighlight = visibleOn(active, listOf(colors.onAccent, colors.onSurface))
    val inactiveHighlight = visibleOn(inactive, listOf(colors.onSurface, colors.onAccent))
    val validHighlights = highlights.mapNotNull(::normalizedSeekRange)
    val validMarks = marks.mapNotNull(::normalizedProgress)
    // Canvas is a Spacer; min-only constraints do not guarantee real draw/semantics bounds.
    // Measure a hit-area Box first and draw in its match-parent-size child.
    Box(modifier.fillMaxWidth().widthIn(min = 48.dp).heightIn(min = 48.dp).then(interaction.modifier)) {
        Canvas(Modifier.matchParentSize()) {
            val start = inset.toPx().coerceAtMost(size.width / 2)
            val end = size.width - start
            val y = size.height / 2f
            fun at(fraction: Float) = start + (end - start) * fraction
            val stroke = 8.dp.toPx()
            val alpha = if (interaction.enabled) 1f else 0.38f
            val fraction = interaction.fraction
            val thumb = at(fraction)
            drawLine(inactive.copy(alpha = alpha), Offset(start, y), Offset(end, y), stroke, cap = StrokeCap.Round)
            if (fraction > 0f) drawLine(active.copy(alpha = alpha), Offset(start, y), Offset(thumb, y), stroke, cap = StrokeCap.Round)
            if (interaction.enabled) {
                // Narrow contrasting stripes distinguish highlights by shape as well as color.
                // Split at elapsed position so either underlying track has a visible stripe.
                validHighlights.forEach { range ->
                    val playedEnd = minOf(range.end, fraction)
                    if (range.start < playedEnd) {
                        drawLine(activeHighlight, Offset(at(range.start), y), Offset(at(playedEnd), y), 3.dp.toPx())
                    }
                    val unplayedStart = maxOf(range.start, fraction)
                    if (unplayedStart < range.end) {
                        drawLine(inactiveHighlight, Offset(at(unplayedStart), y), Offset(at(range.end), y), 3.dp.toPx())
                    }
                }
                validMarks.forEach { mark ->
                    val played = mark <= fraction
                    val highlighted = validHighlights.any { mark in it.start..it.end }
                    val underneath = if (highlighted) {
                        if (played) activeHighlight else inactiveHighlight
                    } else if (played) active else inactive
                    val dot = visibleOn(underneath, listOf(colors.onSurface, colors.onAccent, colors.accent))
                    drawCircle(dot, 2.5.dp.toPx(), Offset(at(mark), y))
                    // A separate high-contrast tick outside the track stays readable even when
                    // a dot overlaps an accent stripe or the current thumb.
                    drawLine(colors.onSurface, Offset(at(mark), y - 16.dp.toPx()), Offset(at(mark), y - 7.dp.toPx()),
                        2.dp.toPx(), cap = StrokeCap.Round)
                }
                drawCircle(active, 9.dp.toPx(), Offset(thumb, y))
                if (interaction.focused) {
                    drawCircle(colors.onSurface, 11.dp.toPx(), Offset(thumb, y), style = Stroke(2.dp.toPx()))
                }
            }
        }
    }
}
