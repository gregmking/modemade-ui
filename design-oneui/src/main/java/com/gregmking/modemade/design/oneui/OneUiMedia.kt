package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*

/** Rows in a card are cut by a line. On the page they stand on their own. */
internal val LocalOneUiGroup = compositionLocalOf { false }

@Composable
internal fun OneUiGroup(modifier: Modifier, content: UiSlot) {
    val c = Modemade.tokens.colors
    CompositionLocalProvider(LocalOneUiGroup provides true, LocalOneUiInk provides c.onSurface, LocalOneUiFill provides c.surface) {
        Column(modifier.fillMaxWidth().clip(Modemade.tokens.shapes.surface).background(c.surface)) { content() }
    }
}

@Composable
internal fun OneUiMediaRow(title: String, modifier: Modifier, subtitle: String?, leading: UiSlot?, trailing: UiSlot?, selected: Boolean?, description: String?,
    enabled: Boolean, onClick: (() -> Unit)?, onLongClick: (() -> Unit)?, position: GroupPosition, artwork: UiSlot?, artworkSize: Dp, artworkShape: ArtworkShape,
    overline: String?, trailingText: String?, current: Boolean, liked: Boolean, swipeStart: LabeledAction?, swipeEnd: LabeledAction?,
    supportingContent: UiSlot?, interactionKey: Any?, titleMatchRanges: List<IntRange>, subtitleMatchRanges: List<IntRange>, onLongClickLabel: String?, words: RowWords?) {
    val tokens = Modemade.tokens
    val c = tokens.colors
    // What is played stands on the page itself, also in its album, where it has no cover; the rest is in cards.
    // On a page lit by a cover the accent could be any color's neighbor, so there what plays is told by the page.
    // Articles are read, not played, so they stay in cards though they can be swiped.
    val seed = LocalOneUiSeed.current
    val card = artwork == null && swipeStart == null && swipeEnd == null || words != null || LocalOneUiGroup.current
    val top = if (position.index == 0) tokens.shapes.groupOuter else tokens.shapes.groupInner
    val bottom = if (position.index == position.count - 1) tokens.shapes.groupOuter else tokens.shapes.groupInner
    val shape = if (card) RoundedCornerShape(top, top, bottom, bottom) else RoundedCornerShape(0.dp)
    val swipe = rememberRowSwipe(swipeStart, swipeEnd, enabled, interactionKey, tokens.motion.componentSpec)
    val fill = if (selected == true) c.selected else if (card) c.surface else if (seed != null) Color.Transparent else c.page
    val ink = if (selected == true) c.onSelected else if (card) c.onSurface else c.onPage
    Box(modifier.fillMaxWidth().clip(shape).then(swipe.modifier)) {
        swipe.action?.let { action ->
            val under = if (action.removes) c.error else c.accent
            // Only where the row has moved away: on a lit page it has no ground of its own to cover the rest with.
            Box(Modifier.matchParentSize().drawWithContent {
                val moved = swipe.offset(size.width)
                clipRect(left = if (moved < 0) size.width + moved else 0f, right = if (moved < 0) size.width else moved) { this@drawWithContent.drawContent() }
            }.background(under).padding(horizontal = 24.dp),
                if (swipe.side > 0) AbsoluteAlignment.CenterLeft else AbsoluteAlignment.CenterRight) {
                CompositionLocalProvider(LocalOneUiInk provides readable(c.onAccent, under), LocalOneUiFill provides under) {
                    action.icon?.invoke() ?: OneUiText(action.label, role = TextRole.Label)
                }
            }
        }
        val metadata = Modifier.semantics {
            selected?.let { this.selected = it }
            description?.let { stateDescription = it }
            if (enabled && swipe.actions.isNotEmpty()) customActions = swipe.actions.map { a -> CustomAccessibilityAction(a.label) { a.onClick(); true } }
        }
        val side = if (card) tokens.spacing.rowInset else tokens.spacing.textInset
        val row: UiSlot = {
            Row(Modifier.fillMaxWidth().heightIn(min = if (artwork != null) 68.dp else if (card) 54.dp else 58.dp).padding(horizontal = side, vertical = if (artwork != null) 8.dp else 15.dp),
                Arrangement.spacedBy(tokens.spacing.iconGap), if (supportingContent == null || words != null) Alignment.CenterVertically else Alignment.Top) {
                leading?.invoke()
                artwork?.let { Box(Modifier.size(artworkSize).clip(if (artworkShape == ArtworkShape.Circle) CircleShape else RoundedCornerShape(12.dp))) { it() } }
                Column(Modifier.weight(1f), Arrangement.spacedBy(if (words != null) 5.dp else 3.dp)) {
                    val lines = if (words != null) sentenceLines() else rowLines(artwork != null)
                    words?.above?.invoke()
                    overline?.let { OneUiText(it, role = TextRole.Caption, tone = TextTone.Secondary) }
                    OneUiText(title, role = TextRole.RowTitle, tone = if (!enabled || words?.quiet == true) TextTone.Secondary else if (current && seed == null) TextTone.Accent else TextTone.Content, maxLines = lines, matchRanges = titleMatchRanges)
                    subtitle?.let { OneUiText(it, role = TextRole.Supporting, tone = TextTone.Secondary, maxLines = lines, matchRanges = subtitleMatchRanges) }
                    supportingContent?.invoke()
                }
                if (liked) OneUiSymbol(UiSymbol.LikeFilled, modifier = Modifier.size(18.dp), tint = if (seed == null) c.accent else ink)
                trailingText?.let { OneUiText(it, role = TextRole.Numeric, tone = if (current && seed == null) TextTone.Accent else TextTone.Secondary) }
                trailing?.invoke()
            }
        }
        Box(Modifier.fillMaxWidth().graphicsLayer { translationX = swipe.offset(size.width) }.background(fill)
            .then(if (card) Modifier.groupLine(position, c.line, tokens.spacing.rowInset) else Modifier)) {
            CompositionLocalProvider(LocalOneUiInk provides ink, LocalOneUiFill provides if (fill == Color.Transparent) LocalOneUiFill.current else fill) {
                if (onClick != null) OneUiClickable(onClick, metadata, enabled, shape, ink = ink, onLongClick = onLongClick, longClickLabel = onLongClickLabel, content = row)
                else Box(metadata.fillMaxWidth().longOnlyClick(enabled, onLongClick, onLongClickLabel)) { row() }
            }
        }
    }
}

/** The words start close to the edge of the cover, where a round corner would cut them. */
private val TileShape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 4.dp)

@Composable
internal fun OneUiMediaTile(title: String, artwork: UiSlot, onClick: () -> Unit, modifier: Modifier, subtitle: String?, enabled: Boolean, onLongClick: (() -> Unit)?, titles: Boolean) {
    val c = Modemade.tokens.colors
    OneUiClickable(onClick, modifier, enabled, TileShape, ink = c.onPage, onLongClick = onLongClick,
        description = if (titles) null else listOfNotNull(title, subtitle).joinToString()) {
        Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(9.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(Modemade.tokens.shapes.artwork)) { artwork() }
            if (titles) Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp), Arrangement.spacedBy(2.dp)) {
                OneUiText(title, role = TextRole.Label, maxLines = 1)
                subtitle?.let { OneUiText(it, role = TextRole.Caption, tone = TextTone.Secondary, maxLines = 1) }
            }
        }
    }
}

/** Plain signs in a row; the one in the middle is only larger. */
@Composable
internal fun OneUiTransport(playing: Boolean, label: String, onToggle: () -> Unit, modifier: Modifier, before: LabeledAction?, after: LabeledAction?,
    enabled: Boolean, leading: LabeledAction?, trailing: LabeledAction?) = CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    BoxWithConstraints(modifier.fillMaxWidth(), Alignment.Center) {
        val narrow = maxWidth < 288.dp
        @Composable fun Skip(action: LabeledAction, symbol: UiSymbol) = OneUiClickable(action.onClick, Modifier.size(if (narrow) 48.dp else 56.dp), enabled && action.enabled,
            description = action.label, event = UiHaptic.Press) { action.icon?.invoke() ?: OneUiSymbol(symbol, modifier = Modifier.size(32.dp)) }
        @Composable fun Edge(action: LabeledAction?, symbol: UiSymbol) = if (action == null) Spacer(Modifier.size(if (narrow) 0.dp else 52.dp))
            else OneUiAction(action, symbol, Modifier.sizeIn(if (narrow) 48.dp else 52.dp, if (narrow) 48.dp else 52.dp), enabled)
        Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), if (leading == null && trailing == null) Arrangement.SpaceEvenly else Arrangement.SpaceBetween, Alignment.CenterVertically) {
            if (leading != null || trailing != null) Edge(leading, UiSymbol.Shuffle)
            before?.let { Skip(it, UiSymbol.Previous) }
            OneUiPlay(playing, label, onToggle, Modifier.size(if (narrow) 56.dp else 72.dp), enabled, if (narrow) 38.dp else 46.dp)
            after?.let { Skip(it, UiSymbol.Next) }
            if (leading != null || trailing != null) Edge(trailing, UiSymbol.Queue)
        }
    }
}

@Composable
internal fun OneUiPlay(playing: Boolean, label: String, onToggle: () -> Unit, modifier: Modifier, enabled: Boolean, icon: Dp) =
    OneUiClickable(onToggle, modifier, enabled, description = label, event = if (playing) UiHaptic.Pause else UiHaptic.Play) {
        OneUiSymbol(if (playing) UiSymbol.Pause else UiSymbol.Play, modifier = Modifier.size(icon))
    }

/** A capsule in the color of the cover, where the app says what that is. */
@Composable
internal fun OneUiMiniPlayer(title: String, subtitle: String?, artwork: UiSlot, playing: Boolean, toggleLabel: String, openLabel: String,
    onToggle: () -> Unit, onOpen: () -> Unit, modifier: Modifier, extra: LabeledAction?, previous: LabeledAction?, next: LabeledAction?,
    interactionKey: Any?, toggleEnabled: Boolean) {
    val c = Modemade.tokens.colors
    val seed = LocalOneUiSeed.current
    val fill = if (seed == null) c.surface else readable(seed, Color.White, 6f)
    val ink = if (seed == null) c.onSurface else Color.White
    val quiet = if (seed == null) c.secondaryText else lerp(Color.White, seed, 0.15f)
    // A swipe brings in what plays next. An action with a sign of its own, such as a skip by seconds, stays within what's on.
    val gestures = rememberMiniGestures(previous?.takeIf { it.icon == null }, next?.takeIf { it.icon == null }, onOpen, interactionKey, Modemade.tokens.motion.componentSpec, shown = title)
    val swipes = listOfNotNull(previous, next).filter { it.enabled }
    CompositionLocalProvider(LocalOneUiInk provides ink, LocalOneUiFill provides fill) {
        BoxWithConstraints(modifier.fillMaxWidth().shadow(8.dp, CircleShape, ambientColor = Color(0x59141428), spotColor = Color(0x59141428)).clip(CircleShape).background(fill).holdsTouches()) {
            // The cover and the name come first; what doesn't fit beside them is a swipe or a screen reader's action away.
            val room = maxWidth >= 320.dp
            val ample = maxWidth >= 350.dp && LocalDensity.current.fontScale < 1.3f
            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 9.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OneUiClickable(onOpen, Modifier.weight(1f).then(gestures.modifier).semantics {
                    if (swipes.isNotEmpty()) customActions = swipes.map { CustomAccessibilityAction(it.label) { it.onClick(); true } }
                }, clickLabel = openLabel) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).graphicsLayer { translationX = gestures.offset(); translationY = gestures.lift(); alpha = gestures.alpha() },
                        Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                        Box(Modifier.size(46.dp).clip(CircleShape)) { artwork() }
                        Column(Modifier.weight(1f)) {
                            AppStyledText(title, Modemade.tokens.typography.label.copy(fontWeight = FontWeight.SemiBold), color = ink, maxLines = 1)
                            subtitle?.let { AppStyledText(it, Modemade.tokens.typography.caption, color = quiet, maxLines = 1) }
                        }
                    }
                }
                if (previous != null && (if (extra == null) room else ample)) Small(previous, UiSymbol.Previous)
                OneUiPlay(playing, toggleLabel, onToggle, Modifier.size(48.dp), toggleEnabled, 26.dp)
                if (next != null && room) Small(next, UiSymbol.Next)
                extra?.let { Small(it, UiSymbol.Queue) }
            }
        }
    }
}

@Composable
private fun Small(action: LabeledAction, symbol: UiSymbol) = OneUiClickable(action.onClick, Modifier.size(48.dp), action.enabled, description = action.label, event = UiHaptic.Press) {
    action.icon?.invoke() ?: OneUiSymbol(symbol, modifier = Modifier.size(22.dp))
}
