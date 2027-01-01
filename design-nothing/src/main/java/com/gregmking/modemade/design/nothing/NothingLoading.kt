package com.gregmking.modemade.design.nothing

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * A dot of a loading picture. [part] is one that lights: the rest only fill the ground.
 * [turn] is where it comes in the filling, from 0 to 1.
 */
internal class LoadingDot(val column: Int, val row: Int, val part: Boolean, val turn: Float)

internal class LoadingPicture(val columns: Int, val rows: Int, val dots: List<LoadingDot>)

/** A record: a round field of dots with a hole and one groove. It lights clockwise from the top. */
internal fun recordPicture(across: Int): LoadingPicture {
    val middle = (across - 1) / 2f
    val groove = middle * 0.42f
    val dots = buildList {
        for (row in 0 until across) for (column in 0 until across) {
            val x = column - middle
            val y = row - middle
            val out = hypot(x, y)
            if (out > middle + 0.35f) continue
            val part = out >= 1.2f && !(out > groove && out < groove + 1.05f)
            add(LoadingDot(column, row, part, ((atan2(x, -y) / (2 * PI.toFloat())) + 1f) % 1f))
        }
    }
    return LoadingPicture(across, across, dots)
}

/** A picture from an empty page. It lights from the bottom up. */
internal fun loadingPicture(drawn: List<String>): LoadingPicture = LoadingPicture(drawn[0].length, drawn.size, buildList {
    drawn.forEachIndexed { row, line -> line.forEachIndexed { column, dot ->
        add(LoadingDot(column, row, dot != '.', (drawn.size - 1 - row) / drawn.size.toFloat()))
    } }
})

private val SmallRecord = recordPicture(11)
private val LargeRecord = recordPicture(19)
private val Microphone = loadingPicture(MicrophoneDots)
private val Order = loadingPicture(ListDots)

/**
 * One picture in dots. A band of light crosses it while there is no telling how long; what can be measured
 * lights it dot by dot. Never red, which here means the sound.
 */
@Composable
internal fun NothingLoading(title: String, modifier: Modifier, detail: String?, progress: (() -> Float)?, scene: EmptyScene) {
    val c = Modemade.tokens.colors
    val picture = when (scene) {
        EmptyScene.Library -> if (progress == null) SmallRecord else LargeRecord
        EmptyScene.Shows -> Microphone
        EmptyScene.Queue -> Order
    }
    val pitch = if (progress == null) 9.5.dp else 11.5.dp
    // Parts of a record are plain from its outline; a drawing needs to be seen before it is lit.
    val waiting = if (scene == EmptyScene.Library) c.off else c.outline
    val band = rememberWavePhase(progress == null)
    val at by animateFloatAsState(progress?.invoke()?.coerceIn(0f, 1f) ?: 0f, straight(), label = "progress")
    Column(modifier.padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(pitch * picture.columns, pitch * picture.rows).clearAndSetSemantics {
            progress?.let { progressBarRangeInfo = ProgressBarRangeInfo(it().coerceIn(0f, 1f), 0f..1f) }
        }) {
            val step = pitch.toPx()
            val from = band.floatValue * (picture.columns + 2 * BAND) - BAND // from wholly off one side to wholly off the other
            for (dot in picture.dots) {
                val lit = dot.part && if (progress != null) dot.turn < at
                    else abs(dot.column - (dot.row - picture.rows / 2f) * 0.45f - from) < 1.7f
                drawCircle(if (lit) c.onPage else if (dot.part) waiting else c.off, step * if (lit) 0.37f else if (dot.part) 0.18f else 0.13f,
                    Offset((dot.column + 0.5f) * step, (dot.row + 0.5f) * step))
            }
        }
        NothingText(title, Modifier.widthIn(max = 480.dp).padding(top = 24.dp).semantics {
            liveRegion = LiveRegionMode.Polite
            if (progress == null) progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        }, TextRole.Title, align = TextAlign.Center)
        detail?.let {
            AppStyledText(it, Modemade.tokens.typography.supporting.copy(fontFeatureSettings = "tnum"), Modifier.widthIn(max = 480.dp).padding(top = 6.dp),
                c.secondaryText, align = TextAlign.Center)
        }
    }
}

private const val BAND = 5

/** The eight dots around the middle of a square of nine, in the order the light goes round. */
private val Round = listOf(0 to 0, 1 to 0, 2 to 0, 2 to 1, 2 to 2, 1 to 2, 0 to 2, 0 to 1)

/** Three lit dots going round in a square of nine, or as many as is done. */
@Composable
internal fun NothingBusyMark(modifier: Modifier, label: String?, progress: (() -> Float)?, size: Dp, color: Color) {
    val c = Modemade.tokens.colors
    val ink = color.takeOrElse { LocalNothingInk.current }
    val phase = rememberWavePhase(progress == null)
    Canvas(modifier.size(size).clearAndSetSemantics {
        if (label != null) {
            contentDescription = label
            progressBarRangeInfo = progress?.let { ProgressBarRangeInfo(it().coerceIn(0f, 1f), 0f..1f) } ?: ProgressBarRangeInfo.Indeterminate
        }
    }) {
        val step = this.size.minDimension / 3
        val done = progress?.let { (it().coerceIn(0f, 1f) * Round.size).roundToInt() }
        val head = floor(phase.floatValue * Round.size).toInt()
        val off = if (color == Color.Unspecified) c.off else ink.copy(alpha = 0.4f)
        drawCircle(off, step * 0.17f, center)
        Round.forEachIndexed { i, (column, row) ->
            val lit = if (done != null) i < done else (head - i).mod(Round.size) < 3
            drawCircle(if (lit) ink else off, step * if (lit) 0.35f else 0.17f, Offset((column + 0.5f) * step, (row + 0.5f) * step))
        }
    }
}

/** A line of dots, lit as far as it is. */
@Composable
internal fun NothingProgressLine(progress: (() -> Float)?, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val ink = LocalNothingInk.current
    val phase = rememberWavePhase(progress == null)
    val at by animateFloatAsState(progress?.invoke()?.coerceIn(0f, 1f) ?: 0f, straight(), label = "progress")
    Canvas(modifier.fillMaxWidth().height(8.dp).clearAndSetSemantics {
        progressBarRangeInfo = progress?.let { ProgressBarRangeInfo(it().coerceIn(0f, 1f), 0f..1f) } ?: ProgressBarRangeInfo.Indeterminate
    }) {
        val count = floor(size.width / 7.dp.toPx()).toInt().coerceAtLeast(2)
        val step = size.width / count
        val lit = (at * count).roundToInt()
        val from = phase.floatValue * (count + BAND) - BAND
        for (i in 0 until count) {
            val on = if (progress != null) i < lit else i >= from && i < from + BAND
            val x = (i + 0.5f) * step
            drawCircle(if (on) ink else c.off, (if (on) 2.4.dp else 1.2.dp).toPx(),
                Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - x else x, size.height / 2))
        }
    }
}

/** Dots up to where you are. That place has the color of now, and is larger, so it isn't told by color alone. */
@Composable
internal fun NothingReadingProgress(progress: () -> Float, modifier: Modifier) {
    val c = Modemade.tokens.colors
    val ink = LocalNothingInk.current
    Canvas(modifier.fillMaxWidth().height(10.dp)) {
        val count = floor(size.width / 10.dp.toPx()).toInt().coerceAtLeast(2)
        val step = size.width / count
        val now = (progress() * (count - 1)).roundToInt()
        for (i in 0 until count) {
            val x = (i + 0.5f) * step
            drawCircle(if (i == now) c.now else if (i < now) ink else c.off, (if (i == now) 4.dp else 2.4.dp).toPx(),
                Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - x else x, size.height / 2))
        }
    }
}
