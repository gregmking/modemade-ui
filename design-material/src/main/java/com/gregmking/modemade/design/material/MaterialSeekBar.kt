package com.gregmking.modemade.design.material

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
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
    interactionKey: Any?, onPreviewChange: ((Float?) -> Unit)?,
) {
    val inset = 12.dp
    val interaction = rememberSeekInteraction(position, label, onCommit, enabled, positionLabel, inset, interactionKey, onPreviewChange)
    val colors = Modemade.tokens.colors
    // Canvas is a Spacer; min-only constraints do not guarantee real draw/semantics bounds.
    // Measure a hit-area Box first and draw in its match-parent-size child.
    Box(modifier.fillMaxWidth().widthIn(min = 48.dp).heightIn(min = 48.dp).then(interaction.modifier)) {
        Canvas(Modifier.matchParentSize()) {
            val start = inset.toPx().coerceAtMost(size.width / 2)
            val end = size.width - start
            val y = size.height / 2f
            fun at(fraction: Float) = start + (end - start) * fraction
            val stroke = 8.dp.toPx()
            val active = colors.accent.copy(alpha = if (interaction.enabled) 1f else 0.38f)
            drawLine(colors.outline, Offset(start, y), Offset(end, y), stroke, cap = StrokeCap.Round)
            if (interaction.enabled) {
                highlights.mapNotNull(::normalizedSeekRange).forEach { range ->
                    drawLine(colors.selected, Offset(at(range.start), y), Offset(at(range.end), y), stroke, cap = StrokeCap.Round)
                }
            }
            val thumb = at(interaction.fraction)
            if (interaction.fraction > 0f) drawLine(active, Offset(start, y), Offset(thumb, y), stroke, cap = StrokeCap.Round)
            if (interaction.enabled) {
                marks.mapNotNull(::normalizedProgress).forEach { mark -> drawCircle(colors.onSurface, 2.dp.toPx(), Offset(at(mark), y)) }
                drawCircle(active, 9.dp.toPx(), Offset(thumb, y))
                if (interaction.focused) {
                    drawCircle(colors.onSurface, 11.dp.toPx(), Offset(thumb, y), style = Stroke(2.dp.toPx()))
                }
            }
        }
    }
}
