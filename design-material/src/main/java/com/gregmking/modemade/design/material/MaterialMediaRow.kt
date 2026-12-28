package com.gregmking.modemade.design.material

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.ArtworkShape
import com.gregmking.modemade.design.api.GroupPosition
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.rememberUiHaptics
import com.gregmking.modemade.design.api.longOnlyClick
import com.gregmking.modemade.design.api.highlightedMatches
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

/** Source-inspired magnetic detach: attached resistance, 64/32dp hysteresis and neighbor coupling. */
internal object MagneticPhysics {
    fun detached(was: Boolean, magnitude: Float, detach: Float, reattach: Float) =
        magnitude >= if (was) reattach else detach
    fun freshArmed(wasArmed: Boolean, previousFresh: Float, fresh: Float, raw: Float,
        visuallyDetached: Boolean, detach: Float, reattach: Float): Boolean =
        visuallyDetached && sign(fresh) == sign(raw) &&
            detached(wasArmed && sign(previousFresh) == sign(fresh), abs(fresh), detach, reattach)

    fun translation(raw: Float, detached: Boolean) = raw * if (detached) 1f else 0.5f
    fun resumeSwipe(offset: Float, detach: Float): Pair<Float, Boolean> {
        val wasDetached = abs(offset) >= detach * 0.5f
        return (if (wasDetached) offset else offset / 0.5f) to wasDetached
    }
    fun neighbor(active: Int, translation: Float, detached: Boolean, index: Int) =
        if (!detached && active >= 0 && abs(active - index) == 1) translation * 0.16f else 0f
}

@Stable
private class MaterialStack {
    var index by mutableIntStateOf(-1)
    var offset by mutableFloatStateOf(0f)
    var detached by mutableStateOf(false)
    fun clear(row: Int) { if (index == row) { index = -1; offset = 0f; detached = false } }
}

private val LocalStack = staticCompositionLocalOf<MaterialStack?> { null }

@Composable
internal fun MaterialListGroup(modifier: Modifier, content: UiSlot) {
    val stack = remember { MaterialStack() }
    CompositionLocalProvider(LocalStack provides stack) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Modemade.tokens.spacing.groupGap)) { content() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MaterialMediaRow(
    title: String, modifier: Modifier, subtitle: String?, leading: UiSlot?, trailing: UiSlot?,
    selected: Boolean?, stateDescription: String?, enabled: Boolean, onClick: (() -> Unit)?, onLongClick: (() -> Unit)?,
    position: GroupPosition, artwork: UiSlot?, artworkSize: Dp, artworkShape: ArtworkShape, overline: String?, trailingText: String?,
    current: Boolean, playing: Boolean, liked: Boolean, swipeStart: LabeledAction?, swipeEnd: LabeledAction?, supportingContent: UiSlot?, interactionKey: Any?,
    titleMatchRanges: List<IntRange>, subtitleMatchRanges: List<IntRange>,
) {
    val colors = Modemade.tokens.colors
    val stack = LocalStack.current ?: remember { MaterialStack() }
    val row = position.index
    val detached = stack.index == row && stack.detached
    val topExposed = position.index == 0 || detached || (stack.detached && stack.index == row - 1)
    val bottomExposed = position.index == position.count - 1 || detached || (stack.detached && stack.index == row + 1)
    val top by animateDpAsState(if (topExposed) Modemade.tokens.shapes.groupOuter else Modemade.tokens.shapes.groupInner, MaterialMotion.component(), label = "row-top")
    val bottom by animateDpAsState(if (bottomExposed) Modemade.tokens.shapes.groupOuter else Modemade.tokens.shapes.groupInner, MaterialMotion.component(), label = "row-bottom")
    val shape = RoundedCornerShape(top.coerceAtLeast(0.dp), top.coerceAtLeast(0.dp), bottom.coerceAtLeast(0.dp), bottom.coerceAtLeast(0.dp))
    val fill by animateColorAsState(when {
        selected == true -> colors.selected
        current -> lerp(colors.surface, MaterialTheme.colorScheme.primaryContainer, 0.28f)
        else -> colors.surface
    }, MaterialMotion.fade(), label = "row-fill")
    val titleColor = when {
        selected == true -> colors.onSelected
        current -> visibleOn(fill, listOf(colors.accent, colors.onSurface))
        else -> colors.onSurface
    }
    val actionList = listOfNotNull(swipeStart, swipeEnd).filter { it.enabled }
    val rowDescription = stateDescription
    val rowContent: UiSlot = {
        Surface(shape = shape, color = fill, contentColor = if (selected == true) colors.onSelected else colors.onSurface) {
            Row(
                Modifier.fillMaxWidth().then(
                    if (onClick != null) Modifier.combinedClickable(enabled = enabled, role = Role.Button, onClick = onClick, onLongClick = onLongClick)
                    else Modifier.longOnlyClick(enabled, onLongClick),
                ).semantics {
                    selected?.let { this.selected = it }
                    rowDescription?.let { this.stateDescription = it }
                    if (enabled && actionList.isNotEmpty()) customActions = actionList.map { action ->
                        CustomAccessibilityAction(action.label) { action.onClick(); true }
                    }
                }.heightIn(min = if (artwork != null) maxOf(56.dp, artworkSize + 16.dp) else 56.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = if (supportingContent != null) Alignment.Top else Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                leading?.invoke()
                artwork?.let {
                    val imageShape = if (artworkShape == ArtworkShape.Circle) CircleShape else RoundedCornerShape(if (artworkSize < 52.dp) 10.dp else 12.dp)
                    Box(Modifier.size(artworkSize).clip(imageShape), contentAlignment = Alignment.Center) {
                        it()
                        if (current) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.52f)), contentAlignment = Alignment.Center) {
                            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides Color.White) {
                                MaterialSymbol(if (playing) UiSymbol.Equalizer else UiSymbol.Pause, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    overline?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText) }
                    val subtitleColor = if (selected == true) colors.onSelected else colors.secondaryText
                    val matchInk = visibleOn(fill, listOf(if (enabled) colors.accent else colors.secondaryText, titleColor, subtitleColor))
                    if (titleMatchRanges.isEmpty()) Text(title, style = MaterialTheme.typography.titleMedium, color = titleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    else Text(highlightedMatches(title, titleMatchRanges, matchInk), style = MaterialTheme.typography.titleMedium, color = titleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    subtitle?.let {
                        if (subtitleMatchRanges.isEmpty()) Text(it, style = MaterialTheme.typography.bodyMedium, color = subtitleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        else Text(highlightedMatches(it, subtitleMatchRanges, matchInk), style = MaterialTheme.typography.bodyMedium, color = subtitleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    supportingContent?.invoke()
                }
                if (liked) CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides visibleOn(fill, listOf(colors.accent, colors.onSurface))) {
                    MaterialSymbol(UiSymbol.LikeFilled, modifier = Modifier.size(18.dp))
                }
                trailingText?.let { Text(it, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"), color = colors.secondaryText) }
                trailing?.invoke()
            }
        }
    }
    MaterialMagneticRow(stack, row, shape, modifier, enabled, swipeStart, swipeEnd, interactionKey, rowContent)
}

@Composable
private fun MaterialMagneticRow(stack: MaterialStack, row: Int, shape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier, enabled: Boolean, start: LabeledAction?, end: LabeledAction?, interactionKey: Any?, content: UiSlot) {
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val detachPx = with(density) { 64.dp.toPx() }
    val reattachPx = with(density) { 32.dp.toPx() }
    val scope = rememberCoroutineScope()
    val haptic by rememberUpdatedState(rememberUiHaptics())
    val spec = MaterialMotion.component<Float>()
    val latestStart by rememberUpdatedState(start)
    val latestEnd by rememberUpdatedState(end)
    val latestEnabled by rememberUpdatedState(enabled)
    val latestKey by rememberUpdatedState(interactionKey)
    var sessionStart by remember { mutableStateOf<LabeledAction?>(null) }
    var sessionEnd by remember { mutableStateOf<LabeledAction?>(null) }
    var raw by remember { mutableFloatStateOf(0f) }
    var active by remember { mutableStateOf(false) }
    var detached by remember { mutableStateOf(false) }
    var armed by remember { mutableStateOf(false) }
    var fresh by remember { mutableFloatStateOf(0f) }
    val settle = remember { Animatable(0f) }
    val snap = remember { Animatable(0f) }
    fun actionFor(offset: Float) = if ((offset > 0f) != rtl) {
        if (active) sessionStart else latestStart
    } else if (active) sessionEnd else latestEnd
    fun live(): Float = if (active) MagneticPhysics.translation(raw, detached) + snap.value else settle.value
    val neighbor by animateFloatAsState(MagneticPhysics.neighbor(stack.index, stack.offset, stack.detached, row),
        spec, label = "row-neighbor")
    fun finish(commit: Boolean) {
        val shown = live()
        val action = actionFor(raw)
        val act = commit && detached && armed && sign(fresh) == sign(raw) && latestEnabled && latestKey == interactionKey && action?.enabled == true
        active = false
        detached = false
        armed = false
        raw = 0f
        fresh = 0f
        stack.clear(row)
        if (act) action?.onClick()
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            snap.stop(); snap.snapTo(0f)
            settle.snapTo(shown)
            settle.animateTo(0f, spec)
        }
    }
    DisposableEffect(stack, row) { onDispose { stack.clear(row) } }
    val swipeEnabled = enabled && (start?.enabled == true || end?.enabled == true)
    var box = modifier.fillMaxWidth()
    if (swipeEnabled) box = box.pointerInput(stack, row, rtl, start?.enabled, end?.enabled, interactionKey) {
        try {
            detectHorizontalDragGestures(
                onDragStart = {
                    sessionStart = latestStart; sessionEnd = latestEnd
                    val (initialRaw, initiallyDetached) = MagneticPhysics.resumeSwipe(settle.value, detachPx)
                    raw = initialRaw
                    detached = initiallyDetached
                    armed = false
                    fresh = 0f
                    active = true
                    scope.launch(start = CoroutineStart.UNDISPATCHED) { settle.stop(); snap.snapTo(0f) }
                    stack.index = row; stack.offset = settle.value; stack.detached = initiallyDetached
                },
                onHorizontalDrag = { change, delta ->
                    change.consume()
                    val old = MagneticPhysics.translation(raw, detached)
                    raw += delta
                    val previousFresh = fresh
                    fresh += delta
                    if (actionFor(raw)?.enabled != true) raw = 0f
                    val nextDetached = MagneticPhysics.detached(detached, abs(raw), detachPx, reattachPx)
                    armed = actionFor(fresh)?.enabled == true &&
                        MagneticPhysics.freshArmed(armed, previousFresh, fresh, raw, nextDetached, detachPx, reattachPx)
                    val target = MagneticPhysics.translation(raw, nextDetached)
                    if (nextDetached != detached) {
                        haptic(if (nextDetached) UiHaptic.Detach else UiHaptic.Reattach)
                        val jump = old + snap.value - target
                        scope.launch(start = CoroutineStart.UNDISPATCHED) { snap.snapTo(jump); snap.animateTo(0f, spec) }
                    }
                    detached = nextDetached
                    stack.index = row; stack.offset = target; stack.detached = detached
                },
                onDragEnd = { finish(true) },
                onDragCancel = { finish(false) },
            )
        } finally {
            if (active) finish(false)
        }
    }
    Box(box.clip(shape)) {
        val offset = live()
        val action = actionFor(offset)
        if (abs(offset) > 1f && action != null) Box(
            Modifier.matchParentSize().background(MaterialTheme.colorScheme.secondaryContainer).padding(horizontal = 24.dp),
            contentAlignment = if (offset > 0) AbsoluteAlignment.CenterLeft else AbsoluteAlignment.CenterRight,
        ) {
            CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSecondaryContainer) {
                action.icon?.invoke() ?: Text(action.label)
            }
        }
        Box(Modifier.fillMaxWidth().graphicsLayer { translationX = live() + neighbor }) { content() }
    }
}
