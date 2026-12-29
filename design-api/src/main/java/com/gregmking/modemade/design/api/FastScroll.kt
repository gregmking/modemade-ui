package com.gregmking.modemade.design.api

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Lists shorter than this scroll quickly enough by hand. */
private const val LONG_LIST = 40

/**
 * A long list with an index down its trailing edge. [labels] names each item's section (a letter, a year,
 * or blank). [current] is the first item on screen. Dragging jumps and ticks once per section;
 * the skin draws what the finger holds. With TalkBack it is a slider, named [label].
 */
@Composable
fun AppFastScroll(label: String, labels: List<String>, current: () -> Int, scroll: suspend (Int) -> Unit, content: UiSlot) {
    if (labels.size < LONG_LIST) { content(); return }
    val scope = rememberCoroutineScope()
    val latestScroll by rememberUpdatedState(scroll)
    val latestLabels by rememberUpdatedState(labels)
    val haptic by rememberUpdatedState(rememberUiHaptics())
    var held by remember { mutableStateOf<Int?>(null) }
    val index = (held ?: current()).coerceIn(0, labels.lastIndex)
    val sections = remember(labels) { labels.filter(String::isNotBlank).distinct() }
    val top = 12.dp + LocalPageTop.current
    val bottom = 12.dp + LocalDockPadding.current
    Box(Modifier.fillMaxSize()) {
        content()
        Modemade.skin.ScrollIndex(labels[index], sections, { (held ?: current()).toFloat() / labels.lastIndex }, held != null,
            Modifier.fillMaxSize().padding(top = top, bottom = bottom))
        Box(Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(top = top, bottom = bottom).width(28.dp).semantics {
            contentDescription = label
            stateDescription = labels[index].ifBlank { "${index + 1} / ${labels.size}" }
            progressBarRangeInfo = ProgressBarRangeInfo(index.toFloat(), 0f..labels.lastIndex.toFloat(), labels.size - 2)
            setProgress { value -> scope.launch { latestScroll(value.roundToInt().coerceIn(0, latestLabels.lastIndex)) }; true }
        }.pointerInput(labels.size) {
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                var job: Job? = null
                fun jump(y: Float) {
                    val next = (y / size.height.coerceAtLeast(1) * latestLabels.lastIndex).roundToInt().coerceIn(0, latestLabels.lastIndex)
                    if (held == next) return
                    val was = held?.let { latestLabels.getOrNull(it) }
                    if (was != null && was != latestLabels[next]) haptic(UiHaptic.ScrubTick)
                    held = next
                    job?.cancel()
                    job = scope.launch { latestScroll(next) }
                }
                jump(down.position.y)
                try {
                    var pressed = true
                    while (pressed) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        jump(change.position.y)
                        change.consume()
                        pressed = change.pressed
                    }
                } finally { held = null }
            }
        })
    }
}
