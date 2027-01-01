package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*

/** A thin line with a round handle, cut where a chapter starts. */
@Composable
internal fun OneUiSeekBar(position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier, enabled: Boolean,
    positionLabel: ((Float) -> String?)?, marks: List<Float>, highlights: List<SeekRange>, interactionKey: Any?,
    onPreviewChange: ((Float?) -> Unit)?, onTouchChange: ((Boolean) -> Unit)?, chapters: List<SeekChapter>) {
    val ink = LocalOneUiInk.current
    val c = Modemade.tokens.colors
    val starts = remember(chapters) { chapters.mapNotNull { normalizedProgress(it.start) }.filter { it > 0f }.sorted() }
    val interaction = rememberSeekInteraction(position, label, onCommit, enabled, positionLabel, 8.dp, interactionKey, onPreviewChange, onTouchChange, stops = starts)
    val places = remember(marks) { marks.mapNotNull(::normalizedProgress) }
    val parts = remember(highlights) { highlights.mapNotNull(::normalizedSeekRange) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier.fillMaxWidth().widthIn(min = 48.dp).height(48.dp).then(interaction.modifier)) {
            val inset = 8.dp.toPx().coerceAtMost(size.width / 2)
            val y = size.height / 2
            fun x(at: Float) = inset + (size.width - 2 * inset) * at
            val thick = 3.dp.toPx()
            val at = interaction.fraction()
            val played = if (interaction.enabled) ink else c.outline
            val gap = 2.dp.toPx() + thick / 2
            val edges = listOf(0f) + starts + 1f
            edges.zipWithNext { from, to ->
                // A chapter too short to draw leaves its place to the cut.
                val left = x(from) + if (from > 0f) gap else 0f
                val right = x(to) - if (to < 1f) gap else 0f
                if (right > left) {
                    drawLine(ink.copy(alpha = 0.24f), Offset(left, y), Offset(right, y), thick, StrokeCap.Round)
                    if (x(at) > left) drawLine(played, Offset(left, y), Offset(x(at).coerceAtMost(right), y), thick, StrokeCap.Round)
                }
            }
            if (interaction.enabled) {
                parts.forEach { drawLine(ink, Offset(x(it.start), y + 9.dp.toPx()), Offset(x(it.end), y + 9.dp.toPx()), 2.dp.toPx(), StrokeCap.Round) }
                places.forEach { drawLine(ink, Offset(x(it), y - 14.dp.toPx()), Offset(x(it), y - 8.dp.toPx()), 2.dp.toPx(), StrokeCap.Round) }
            }
            val radius = if (interaction.scrubbing) 10.dp.toPx() else 7.5.dp.toPx()
            drawCircle(played, radius, Offset(x(at), y))
            if (interaction.focused) drawCircle(ink, radius + 4.dp.toPx(), Offset(x(at), y), style = Stroke(2.dp.toPx()))
        }
    }
}

/** A thick track, with a white handle ringed in the accent. */
@Composable
internal fun OneUiSlider(value: Float, label: String, onValueChange: (Float) -> Unit, modifier: Modifier, enabled: Boolean) {
    OneUiThickTrack(rememberSeekInteraction({ value }, label, onValueChange, enabled, trackInset = ThickInset, onContinuousChange = onValueChange), modifier)
}

/** The same for a value that is only kept once it is let go of. */
@Composable
internal fun OneUiValueBar(position: () -> Float?, label: String, onCommit: (Float) -> Unit, modifier: Modifier, enabled: Boolean,
    positionLabel: ((Float) -> String?)?, onPreviewChange: ((Float?) -> Unit)?) =
    OneUiThickTrack(rememberSeekInteraction(position, label, onCommit, enabled, positionLabel, ThickInset, onPreviewChange = onPreviewChange), modifier)

private val ThickInset = 13.dp

@Composable
private fun OneUiThickTrack(interaction: SeekInteraction, modifier: Modifier) {
    val c = Modemade.tokens.colors
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(modifier.fillMaxWidth().widthIn(min = 48.dp).height(48.dp).then(interaction.modifier)) {
            val thick = 14.dp.toPx()
            val inset = ThickInset.toPx().coerceAtMost(size.width / 2)
            val y = size.height / 2
            val at = inset + (size.width - 2 * inset) * interaction.fraction()
            val ink = if (interaction.enabled) c.accent else c.outline
            drawLine(c.track, Offset(thick / 2, y), Offset(size.width - thick / 2, y), thick, StrokeCap.Round)
            drawLine(ink, Offset(thick / 2, y), Offset(at, y), thick, StrokeCap.Round)
            drawCircle(ink, 13.dp.toPx(), Offset(at, y))
            drawCircle(Color.White, 9.dp.toPx(), Offset(at, y))
            if (interaction.focused) drawCircle(c.onSurface, 17.dp.toPx(), Offset(at, y), style = Stroke(2.dp.toPx()))
        }
    }
}
