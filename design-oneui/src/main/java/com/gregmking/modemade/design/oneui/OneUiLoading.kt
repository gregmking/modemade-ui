package com.gregmking.modemade.design.oneui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
import kotlin.math.abs

/** How wide the two lines of each waiting row are. */
private val Lines = listOf(0.58f to 0.40f, 0.44f to 0.52f, 0.66f to 0.36f, 0.50f to 0.46f, 0.61f to 0.30f, 0.40f to 0.48f)

/** The library waits as the rows it will have. Anything else, or what can be measured, is a ring and its words. */
@Composable
internal fun OneUiLoading(title: String, modifier: Modifier, detail: String?, progress: (() -> Float)?, scene: EmptyScene) {
    if (scene == EmptyScene.Library && progress == null) return Skeleton(title, modifier, detail)
    Column(modifier.padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(if (progress != null) Modifier.semantics { progressBarRangeInfo = range(progress) } else Modifier) { OneUiBusyMark(Modifier, null, progress, 44.dp, Modemade.tokens.colors.accent) }
        Words(title, detail, Modifier.padding(top = 20.dp), TextAlign.Center, progress == null)
    }
}

private fun range(progress: (() -> Float)?) = progress?.let { ProgressBarRangeInfo(it().coerceIn(0f, 1f), 0f..1f) } ?: ProgressBarRangeInfo.Indeterminate

@Composable
private fun Words(title: String, detail: String?, modifier: Modifier, align: TextAlign, busy: Boolean = true) {
    OneUiText(title, modifier.widthIn(max = 480.dp).semantics {
        liveRegion = LiveRegionMode.Polite
        if (busy) progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
    }, if (align == TextAlign.Center) TextRole.Title else TextRole.Supporting, if (align == TextAlign.Center) TextTone.Content else TextTone.Secondary, align = align)
    detail?.let { OneUiText(it, Modifier.widthIn(max = 480.dp).padding(top = 6.dp), TextRole.Numeric, TextTone.Secondary, align = align) }
}

@Composable
private fun Skeleton(title: String, modifier: Modifier, detail: String?) {
    val fill = Modemade.tokens.colors.selected
    val phase = rememberWavePhase(true)
    Column(modifier.clipToBounds()) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) { Words(title, detail, Modifier, TextAlign.Start) }
        // The rows breathe together, and as many as there is room for.
        Column(Modifier.fillMaxWidth().clearAndSetSemantics {}.graphicsLayer { alpha = 0.45f + 0.35f * abs(2 * phase.floatValue - 1) }) {
            for ((first, second) in Lines) Row(Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 24.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).background(fill, RoundedCornerShape(12.dp)))
                Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth(first).height(14.dp).background(fill, RoundedCornerShape(7.dp)))
                    Box(Modifier.fillMaxWidth(second).height(11.dp).background(fill, RoundedCornerShape(6.dp)))
                }
            }
        }
    }
}

/** A ring: a quarter of it going round, or as much as is done. */
@Composable
internal fun OneUiBusyMark(modifier: Modifier, label: String?, progress: (() -> Float)?, size: Dp, color: Color) {
    val ink = color.takeOrElse { LocalOneUiInk.current }
    val phase = rememberWavePhase(progress == null)
    Canvas(modifier.size(size).clearAndSetSemantics {
        if (label != null) {
            contentDescription = label
            progressBarRangeInfo = range(progress)
        }
    }) {
        val line = this.size.minDimension * 0.13f
        val across = Size(this.size.width - line, this.size.height - line)
        val corner = Offset(line / 2, line / 2)
        drawArc(ink.copy(alpha = 0.25f), 0f, 360f, false, corner, across, style = Stroke(line))
        val turn = if (progress != null) 360f * progress().coerceIn(0f, 1f) else 90f
        val start = if (progress != null) 0f else phase.floatValue * 360f
        if (turn > 0f) drawArc(ink, start - 90f, turn, false, corner, across, style = Stroke(line, cap = StrokeCap.Round))
    }
}

@Composable
internal fun OneUiProgressLine(progress: (() -> Float)?, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val phase = rememberWavePhase(progress == null)
    val at by animateFloatAsState(progress?.invoke()?.coerceIn(0f, 1f) ?: 0f, eased(), label = "progress")
    Canvas(modifier.fillMaxWidth().height(4.dp).clearAndSetSemantics {
        progressBarRangeInfo = range(progress)
    }) {
        val round = CornerRadius(size.height / 2)
        drawRoundRect(c.track, cornerRadius = round)
        val from = if (progress != null) 0f else (phase.floatValue * 1.3f - 0.3f).coerceAtLeast(0f)
        val to = if (progress != null) at else (phase.floatValue * 1.3f).coerceAtMost(1f)
        if (to > from) drawRoundRect(c.accent, Offset(size.width * if (rtl) 1f - to else from, 0f), Size(size.width * (to - from), size.height), round)
    }
}
