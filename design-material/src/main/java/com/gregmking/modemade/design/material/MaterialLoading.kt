package com.gregmking.modemade.design.material

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.EmptyScene
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.rememberWavePhase
import kotlin.math.PI

/** Google's changing shape for a wait of unknown length. One that can be measured closes a wavy ring around a sign of what is on its way. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialLoading(title: String, modifier: Modifier, detail: String?, progress: (() -> Float)?, scene: EmptyScene) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (progress == null) Box(Modifier.clearAndSetSemantics {}) {
            ContainedLoadingIndicator(Modifier.size(96.dp), containerColor = scheme.primaryContainer, indicatorColor = scheme.primary)
        } else Box(Modifier.busy(null, progress, page = true), contentAlignment = Alignment.Center) {
            Ring(progress, 176.dp, 10.dp, 55.dp, scheme.primary, scheme.primaryContainer)
            val phase = rememberWavePhase(true)
            val path = remember { Path() }
            Canvas(Modifier.size(92.dp)) {
                path.reset()
                // One lobe further each time round, which looks the same as where it began.
                path.lobed(LOBES, 0.07f, size.minDimension / 2, center, phase.floatValue * 2 * PI.toFloat() / LOBES)
                drawPath(path, scheme.primaryContainer)
            }
            MaterialSymbol(when (scene) {
                EmptyScene.Library -> UiSymbol.Songs
                EmptyScene.Shows -> UiSymbol.Podcast
                EmptyScene.Queue -> UiSymbol.Playlists
            }, null, Modifier.size(44.dp), scheme.primary)
        }
        Text(title, Modifier.widthIn(max = 480.dp).padding(top = 24.dp).semantics {
            liveRegion = LiveRegionMode.Polite
            if (progress == null) progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        }, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge)
        detail?.let {
            Text(it, Modifier.widthIn(max = 480.dp).padding(top = 6.dp), textAlign = TextAlign.Center, color = Modemade.tokens.colors.secondaryText,
                style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"))
        }
    }
}

private const val LOBES = 9

/** [progress] in steps becomes a movement. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Ring(progress: () -> Float, size: Dp, thickness: Dp, wavelength: Dp, color: Color, track: Color) {
    val at by animateFloatAsState(progress().coerceIn(0f, 1f), MaterialTheme.motionScheme.defaultEffectsSpec(), label = "progress")
    val stroke = with(LocalDensity.current) { remember(thickness, density) { Stroke(thickness.toPx(), cap = StrokeCap.Round) } }
    CircularWavyProgressIndicator(progress = { at }, modifier = Modifier.size(size), color = color, trackColor = track,
        stroke = stroke, trackStroke = stroke, gapSize = thickness * 0.8f, wavelength = wavelength, waveSpeed = wavelength / 2)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialBusyMark(modifier: Modifier, label: String?, progress: (() -> Float)?, size: Dp, color: Color) {
    val ink = color.takeOrElse { MaterialTheme.colorScheme.primary }
    val track = ink.copy(alpha = 0.24f)
    val thickness = size / 8
    Box(modifier.busy(label, progress), contentAlignment = Alignment.Center) {
        if (progress != null) Ring(progress, size, thickness, size * 0.4f, ink, track)
        else {
            val stroke = with(LocalDensity.current) { remember(thickness, density) { Stroke(thickness.toPx(), cap = StrokeCap.Round) } }
            CircularWavyProgressIndicator(Modifier.size(size), color = ink, trackColor = track, stroke = stroke, trackStroke = stroke,
                gapSize = thickness * 0.8f, wavelength = size * 0.4f, waveSpeed = size * 0.4f)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialProgressLine(progress: (() -> Float)?, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    if (progress == null) return LinearWavyProgressIndicator(modifier.fillMaxWidth(), color = scheme.primary, trackColor = scheme.primaryContainer)
    val at by animateFloatAsState(progress().coerceIn(0f, 1f), MaterialTheme.motionScheme.defaultEffectsSpec(), label = "progress")
    LinearWavyProgressIndicator(progress = { at }, modifier = modifier.fillMaxWidth(), color = scheme.primary, trackColor = scheme.primaryContainer)
}

/** Two pieces with a gap, and no wave: reading isn't work that is going on. */
@Composable
internal fun MaterialReadingProgress(progress: () -> Float, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Canvas(modifier.fillMaxWidth().height(4.dp)) {
        val at = progress()
        val round = CornerRadius(size.height / 2)
        val gap = if (at <= 0f || at >= 1f) 0f else 3.dp.toPx()
        val read = (size.width - gap) * at
        fun piece(color: Color, from: Float, width: Float) {
            if (width > 0f) drawRoundRect(color, Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - from - width else from, 0f), Size(width, size.height), round)
        }
        piece(scheme.primary, 0f, read)
        piece(scheme.outlineVariant, read + gap, size.width - read - gap)
    }
}

/** Without words of its own the mark is part of the row or button it stands in, which has them. On a [page] only how far it is counts. */
private fun Modifier.busy(label: String?, progress: (() -> Float)?, page: Boolean = false) = clearAndSetSemantics {
    label?.let { contentDescription = it }
    if (label != null || page) progressBarRangeInfo =
        progress?.let { ProgressBarRangeInfo(it().coerceIn(0f, 1f), 0f..1f) } ?: ProgressBarRangeInfo.Indeterminate
}
