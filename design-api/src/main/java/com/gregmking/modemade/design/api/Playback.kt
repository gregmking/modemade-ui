package com.gregmking.modemade.design.api

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.flow.collectLatest

/** Times and the sign of the remaining duration follow the physical LTR seek bar only. */
@Composable
fun PlaybackTimeRow(elapsed: UiSlot, remaining: UiSlot) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            elapsed()
            remaining()
        }
    }
}

/** One wavelength per 1.2 seconds at normal speed. Read phase in draw, never in composition. */
@Composable
fun rememberWavePhase(active: Boolean): FloatState {
    val phase = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        val scale = coroutineContext[MotionDurationScale]
        // Cancel the frame loop even when the setting changes mid-track. Reset the time base on resume.
        snapshotFlow { scale?.scaleFactor ?: 1f }.collectLatest { speed ->
            if (speed <= 0f) return@collectLatest
            var last = -1L
            while (true) {
                withInfiniteAnimationFrameNanos { now ->
                    if (last >= 0L) phase.floatValue = (phase.floatValue + (now - last) / (1.2e9f * speed)) % 1f
                    last = now
                }
            }
        }
    }
    return phase
}
