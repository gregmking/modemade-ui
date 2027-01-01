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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.ArtworkShape
import com.gregmking.modemade.design.api.GroupPosition
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.Release
import com.gregmking.modemade.design.api.RowWords
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.releaseOf
import com.gregmking.modemade.design.api.rememberDragVelocity
import com.gregmking.modemade.design.api.rememberUiHaptics
import com.gregmking.modemade.design.api.longOnlyClick
import com.gregmking.modemade.design.api.matchStyle
import com.gregmking.modemade.design.api.highlightedMatches
import com.gregmking.modemade.design.api.rowLines
import com.gregmking.modemade.design.api.sentenceLines
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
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
    /** Groups of another size in the same list aren't neighbours, whatever their index. */
    var count by mutableIntStateOf(0)
    var offset by mutableFloatStateOf(0f)
    var detached by mutableStateOf(false)
    fun holds(row: GroupPosition, away: Int = 0) = index == row.index + away && count == row.count
    fun set(row: GroupPosition, offset: Float, detached: Boolean) {
        index = row.index; count = row.count; this.offset = offset; this.detached = detached
    }
    fun clear(row: GroupPosition) { if (holds(row)) { index = -1; offset = 0f; detached = false } }
    /** Checks who is near before reading the offset, so rows further away don't follow the drag. */
    fun pullOn(row: GroupPosition): Float =
        if (detached || count != row.count || abs(index - row.index) != 1) 0f
        else MagneticPhysics.neighbor(index, offset, false, row.index)
}

private val LocalStack = staticCompositionLocalOf<MaterialStack?> { null }

/** In a group that rounds its own outer corners, a row that wasn't told its place is taken to be in the middle. */
private val LocalInGroup = staticCompositionLocalOf { false }

@Composable
internal fun MaterialRowStack(content: UiSlot) {
    CompositionLocalProvider(LocalStack provides remember { MaterialStack() }, content = content)
}

@Composable
internal fun MaterialListGroup(modifier: Modifier, content: UiSlot) {
    val stack = remember { MaterialStack() }
    CompositionLocalProvider(LocalStack provides stack, LocalInGroup provides true) {
        Column(modifier.fillMaxWidth().clip(RoundedCornerShape(Modemade.tokens.shapes.groupOuter)), verticalArrangement = Arrangement.spacedBy(Modemade.tokens.spacing.groupGap)) { content() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MaterialMediaRow(
    title: String, modifier: Modifier, subtitle: String?, leading: UiSlot?, trailing: UiSlot?,
    selected: Boolean?, stateDescription: String?, enabled: Boolean, onClick: (() -> Unit)?, onLongClick: (() -> Unit)?,
    position: GroupPosition, artwork: UiSlot?, artworkSize: Dp, artworkShape: ArtworkShape, overline: String?, trailingText: String?,
    current: Boolean, playing: Boolean, liked: Boolean, swipeStart: LabeledAction?, swipeEnd: LabeledAction?, supportingContent: UiSlot?, interactionKey: Any?,
    titleMatchRanges: List<IntRange>, subtitleMatchRanges: List<IntRange>, onLongClickLabel: String?, words: RowWords?,
) {
    val colors = Modemade.tokens.colors
    val lines = if (words != null) sentenceLines() else rowLines(artwork != null)
    val stack = LocalStack.current ?: remember { MaterialStack() }
    val placed = !LocalInGroup.current || position.count > 1
    // The row being played is a piece of its own, round at every corner.
    val topExposed by remember(stack, position, current, placed) { derivedStateOf {
        current || placed && position.index == 0 || stack.detached && (stack.holds(position) || stack.holds(position, -1)) } }
    val bottomExposed by remember(stack, position, current, placed) { derivedStateOf {
        current || placed && position.index == position.count - 1 || stack.detached && (stack.holds(position) || stack.holds(position, 1)) } }
    val top by animateDpAsState(if (topExposed) Modemade.tokens.shapes.groupOuter else Modemade.tokens.shapes.groupInner, MaterialMotion.component(), label = "row-top")
    val bottom by animateDpAsState(if (bottomExposed) Modemade.tokens.shapes.groupOuter else Modemade.tokens.shapes.groupInner, MaterialMotion.component(), label = "row-bottom")
    val shape = RoundedCornerShape(top.coerceAtLeast(0.dp), top.coerceAtLeast(0.dp), bottom.coerceAtLeast(0.dp), bottom.coerceAtLeast(0.dp))
    val fill by animateColorAsState(when {
        selected == true -> colors.selected
        current -> MaterialTheme.colorScheme.secondaryContainer
        else -> colors.surface
    }, MaterialMotion.fade(), label = "row-fill")
    val titleColor = when {
        selected == true -> colors.onSelected
        current -> MaterialTheme.colorScheme.onSecondaryContainer
        words?.quiet == true -> colors.secondaryText
        else -> colors.onSurface
    }
    // The fill, the ink and the moving mark say which row is playing. A heavier title would be wider, and could wrap.
    val titleStyle = Modemade.tokens.typography.rowTitle
    val actionList = listOfNotNull(swipeStart, swipeEnd).filter { it.enabled }
    val rowDescription = stateDescription
    val rowContent: UiSlot = {
        Surface(shape = shape, color = fill, contentColor = if (selected == true) colors.onSelected else colors.onSurface) {
            Row(
                Modifier.fillMaxWidth().then(
                    if (onClick != null) Modifier.combinedClickable(enabled = enabled, role = Role.Button, onClick = onClick, onLongClickLabel = onLongClickLabel, onLongClick = onLongClick)
                    else Modifier.longOnlyClick(enabled, onLongClick, onLongClickLabel),
                ).semantics {
                    selected?.let { this.selected = it }
                    rowDescription?.let { this.stateDescription = it }
                    if (enabled && actionList.isNotEmpty()) customActions = actionList.map { action ->
                        CustomAccessibilityAction(action.label) { action.onClick(); true }
                    }
                }.heightIn(min = if (artwork != null) maxOf(56.dp, artworkSize + 16.dp) else 56.dp)
                    .graphicsLayer { alpha = if (enabled) 1f else 0.38f }
                    .padding(horizontal = 16.dp, vertical = if (words != null) 14.dp else if (artwork != null) 8.dp else 10.dp),
                verticalAlignment = if (supportingContent != null && words == null) Alignment.Top else Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                leading?.invoke()
                artwork?.let {
                    val imageShape = if (artworkShape == ArtworkShape.Circle) CircleShape else RoundedCornerShape(artworkSize * 0.22f)
                    Box(Modifier.size(artworkSize).clip(imageShape), contentAlignment = Alignment.Center) {
                        it()
                        if (current) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.52f)), contentAlignment = Alignment.Center) {
                            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides Color.White) {
                                MaterialWaveMark(playing, Modifier.size(24.dp, 20.dp))
                            }
                        }
                    }
                }
                Column(Modifier.weight(1f), Arrangement.spacedBy(if (words != null) 5.dp else 0.dp)) {
                    words?.above?.invoke()
                    overline?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText) }
                    val subtitleColor = if (selected == true) colors.onSelected else if (current) titleColor.copy(alpha = 0.8f) else colors.secondaryText
                    val match = matchStyle(colors.accent, titleColor)
                    if (titleMatchRanges.isEmpty()) Text(title, style = titleStyle, color = titleColor, maxLines = lines, overflow = TextOverflow.Ellipsis)
                    else Text(highlightedMatches(title, titleMatchRanges, match), style = titleStyle, color = titleColor, maxLines = lines, overflow = TextOverflow.Ellipsis)
                    subtitle?.let {
                        if (subtitleMatchRanges.isEmpty()) Text(it, style = MaterialTheme.typography.bodyMedium, color = subtitleColor, maxLines = lines, overflow = TextOverflow.Ellipsis)
                        else Text(highlightedMatches(it, subtitleMatchRanges, match), style = MaterialTheme.typography.bodyMedium, color = subtitleColor, maxLines = lines, overflow = TextOverflow.Ellipsis)
                    }
                    supportingContent?.invoke()
                }
                if (liked) CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides visibleOn(fill, listOf(colors.accent, colors.onSurface))) {
                    MaterialSymbol(UiSymbol.LikeFilled, modifier = Modifier.size(18.dp))
                }
                trailingText?.let { Text(it, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = if (current) titleColor.copy(alpha = 0.8f) else colors.secondaryText,
                    // One width for every time, so the hearts beside them line up.
                    textAlign = TextAlign.End, modifier = Modifier.widthIn(min = 40.dp)) }
                trailing?.invoke()
            }
        }
    }
    MaterialMagneticRow(stack, position, shape, modifier, enabled, swipeStart, swipeEnd, interactionKey, rowContent)
}

@Composable
private fun MaterialMagneticRow(stack: MaterialStack, row: GroupPosition, shape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier, enabled: Boolean, start: LabeledAction?, end: LabeledAction?, interactionKey: Any?, content: UiSlot) {
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val detachPx = with(density) { 64.dp.toPx() }
    val reattachPx = with(density) { 32.dp.toPx() }
    val flingPx = with(density) { 800.dp.toPx() }
    val velocity = rememberDragVelocity()
    var widthPx by remember { mutableFloatStateOf(1f) }
    val scope = rememberCoroutineScope()
    val haptic by rememberUpdatedState(rememberUiHaptics())
    val spec = MaterialMotion.component<Float>()
    val leave = MaterialMotion.fade<Float>()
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
    var leaving by remember { mutableStateOf(false) }
    val settle = remember { Animatable(0f) }
    val snap = remember { Animatable(0f) }
    fun actionFor(offset: Float) = if ((offset > 0f) != rtl) {
        if (active) sessionStart else latestStart
    } else if (active) sessionEnd else latestEnd
    fun live(): Float = if (active) MagneticPhysics.translation(raw, detached) + snap.value else settle.value
    val pull by remember(stack, row) { derivedStateOf { stack.pullOn(row) } }
    val neighbor = animateFloatAsState(pull, spec, label = "row-neighbor")
    fun finish(commit: Boolean) {
        val shown = live()
        val action = actionFor(raw)
        val toward = sign(raw)
        val speed = if (commit) velocity.x else 0f
        val release = if (sign(fresh) == toward) releaseOf(fresh, speed, flingPx) else Release.Settled
        val pulled = detached && armed && sign(fresh) == toward && release != Release.FlungBack
        val act = commit && (pulled || release == Release.FlungOut) && latestEnabled && latestKey == interactionKey && action?.enabled == true
        if (act && !detached) haptic(UiHaptic.Detach)
        active = false
        armed = false
        raw = 0f
        fresh = 0f
        if (act && action.removes) {
            leaving = true
            detached = true
            stack.set(row, shown, true)
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                try {
                    snap.stop(); snap.snapTo(0f)
                    settle.snapTo(shown)
                    settle.animateTo(toward * widthPx, leave, initialVelocity = speed)
                    // The list may have moved on during the flight; only this item may be removed.
                    if (latestKey == interactionKey) {
                        (if ((toward > 0f) != rtl) latestStart else latestEnd)?.takeIf { it.enabled && it.removes }?.onClick()
                        // Normally the row is gone by now. If it was refused, bring it back.
                        delay(500)
                    }
                    detached = false
                    stack.clear(row)
                    settle.animateTo(0f, spec)
                } finally { leaving = false }
            }
            return
        }
        detached = false
        stack.clear(row)
        if (act) action.onClick()
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            snap.stop(); snap.snapTo(0f)
            settle.snapTo(shown)
            settle.animateTo(0f, spec, initialVelocity = speed)
        }
    }
    // A row reused for another item starts in place.
    LaunchedEffect(interactionKey) {
        if (leaving) { settle.snapTo(0f); detached = false; stack.clear(row) }
    }
    DisposableEffect(stack, row) { onDispose { stack.clear(row) } }
    val swipeEnabled = enabled && (start?.enabled == true || end?.enabled == true)
    var ignored by remember { mutableStateOf(false) }
    var box = modifier.fillMaxWidth().onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
    if (swipeEnabled) box = box.then(velocity.modifier)
    if (swipeEnabled) box = box.pointerInput(stack, row, rtl, start?.enabled, end?.enabled, interactionKey) {
        try {
            detectHorizontalDragGestures(
                onDragStart = start@{
                    ignored = leaving
                    if (ignored) return@start
                    sessionStart = latestStart; sessionEnd = latestEnd
                    val (initialRaw, initiallyDetached) = MagneticPhysics.resumeSwipe(settle.value, detachPx)
                    raw = initialRaw
                    detached = initiallyDetached
                    armed = false
                    fresh = 0f
                    active = true
                    scope.launch(start = CoroutineStart.UNDISPATCHED) { settle.stop(); snap.snapTo(0f) }
                    stack.set(row, settle.value, initiallyDetached)
                },
                onHorizontalDrag = drag@{ change, delta ->
                    change.consume()
                    if (ignored) return@drag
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
                    stack.set(row, target, detached)
                },
                onDragEnd = { if (active) finish(true) },
                onDragCancel = { if (active) finish(false) },
            )
        } finally {
            if (active) finish(false)
        }
    }
    // Which side shows, not how far: only a change of side recomposes the row during a drag.
    val side by remember { derivedStateOf { live().let { if (abs(it) > 1f) sign(it) else 0f } } }
    Box(box.clip(shape)) {
        val action = if (side == 0f) null else actionFor(side)
        if (action != null) {
            val scheme = MaterialTheme.colorScheme
            Box(
                Modifier.matchParentSize().graphicsLayer { alpha = (abs(live()) / (detachPx * 0.45f)).coerceIn(0f, 1f) }
                    .background(if (action.removes) scheme.errorContainer else scheme.secondaryContainer).padding(horizontal = 24.dp),
                contentAlignment = if (side > 0) AbsoluteAlignment.CenterLeft else AbsoluteAlignment.CenterRight,
            ) {
                CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides
                    if (action.removes) scheme.onErrorContainer else scheme.onSecondaryContainer) {
                    action.icon?.invoke() ?: Text(action.label)
                }
            }
        }
        Box(Modifier.fillMaxWidth().graphicsLayer { translationX = live() + neighbor.value }) { content() }
    }
}
