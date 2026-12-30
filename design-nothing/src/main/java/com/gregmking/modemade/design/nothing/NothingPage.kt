package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.AppSymbol
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.UiSlot
import com.gregmking.modemade.design.api.UiSymbol

// The parts every page of a Nothing app is made of, so that the apps look like one family.

/** The name of a page. */
@Composable
fun NothingTitle(title: String, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) = AppStyledText(
    title, Modemade.tokens.typography.hero,
    modifier.padding(horizontal = Modemade.tokens.spacing.textInset).semantics { heading() }, maxLines = maxLines,
)

/** The small gray label over a group of rows, with a figure or the like at its end. */
@Composable
fun NothingSection(title: String, modifier: Modifier = Modifier, end: String? = null) = Row(
    modifier.fillMaxWidth().padding(horizontal = Modemade.tokens.spacing.textInset).padding(top = 24.dp, bottom = 8.dp)
        .semantics(mergeDescendants = true) { heading() },
    Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
) {
    val quiet = Modemade.tokens.colors.secondaryText
    AppStyledText(title, Modemade.tokens.typography.section, Modifier.weight(1f), quiet)
    if (end != null) AppStyledText(end, Modemade.tokens.typography.section, color = quiet, maxLines = 1)
}

/** How much a list holds, and at the other end how it is sorted or filtered. [onMenu] changes that. [mark] stands before the count while something is going on. */
@Composable
fun NothingListHead(count: String?, line: String?, menuLabel: String? = null, mark: UiSlot? = null, onMenu: (() -> Unit)? = null) {
    val quiet = Modemade.tokens.colors.secondaryText
    val style = Modemade.tokens.typography.section
    Row(Modifier.fillMaxWidth().padding(horizontal = Modemade.tokens.spacing.textInset).heightIn(min = 48.dp),
        Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        mark?.invoke()
        AppStyledText(count.orEmpty(), style, Modifier.weight(1f), quiet)
        if (line != null) Row(
            if (onMenu == null) Modifier else Modifier.clickable(onClickLabel = menuLabel, role = Role.Button, onClick = onMenu).heightIn(min = 48.dp),
            Arrangement.spacedBy(4.dp), Alignment.CenterVertically,
        ) {
            AppStyledText(line, style, color = quiet, maxLines = 1)
            if (onMenu != null) AppSymbol(UiSymbol.Down, modifier = Modifier.size(18.dp), tint = quiet)
        }
    }
}

/** Something to do with the whole page, as a card of its own. */
@Composable
fun NothingActionCard(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: UiSlot) =
    NothingLinkRow(label, onClick, modifier, enabled, RoundedCornerShape(Modemade.tokens.shapes.groupOuter), end = icon)

/** One line that leads somewhere, in a group or as a card. */
@Composable
fun NothingLinkRow(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, shape: Shape,
    leading: UiSlot? = null, end: UiSlot = { AppSymbol(UiSymbol.ChevronRight, modifier = Modifier.size(20.dp), tint = Modemade.tokens.colors.secondaryText) }) {
    val tokens = Modemade.tokens
    val ink = if (enabled) tokens.colors.onSurface else tokens.colors.secondaryText
    CompositionLocalProvider(LocalNothingInk provides ink, LocalNothingFill provides tokens.colors.row) {
        Row(
            modifier.fillMaxWidth().clip(shape).background(tokens.colors.row)
                .clickable(enabled, role = Role.Button, onClick = onClick).heightIn(min = 52.dp).padding(horizontal = tokens.spacing.rowInset, vertical = 12.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
        ) {
            leading?.invoke()
            NothingText(label, Modifier.weight(1f), TextRole.RowTitle)
            end()
        }
    }
}

/** A row in here that doesn't know its place is one of several. */
internal val LocalNothingGroup = staticCompositionLocalOf { false }

/** Rows as one card, cut by a thin gap. */
@Composable
internal fun NothingGroup(modifier: Modifier, content: UiSlot) = Column(
    modifier.fillMaxWidth().clip(RoundedCornerShape(Modemade.tokens.shapes.groupOuter)), Arrangement.spacedBy(Modemade.tokens.spacing.groupGap),
) { CompositionLocalProvider(LocalNothingGroup provides true, content = content) }

/** Figures on a grid of dots, five by seven. ':' is one dot wide. */
private val Figures = listOf(
    "01110 10001 10001 10001 10001 10001 01110",
    "00100 01100 00100 00100 00100 00100 01110",
    "01110 10001 00001 00010 00100 01000 11111",
    "01110 10001 00001 00110 00001 10001 01110",
    "00010 00110 01010 10010 11111 00010 00010",
    "11111 10000 11110 00001 00001 10001 01110",
    "00110 01000 10000 11110 10001 10001 01110",
    "11111 00001 00010 00100 00100 01000 01000",
    "01110 10001 10001 01110 10001 10001 01110",
    "01110 10001 10001 01111 00001 00010 01100",
).map { it.split(' ') }
private val Colon = listOf("0", "0", "1", "0", "1", "0", "0")
private val Comma = listOf("00", "00", "00", "00", "00", "01", "10")
private val Point = listOf("0", "0", "0", "0", "0", "0", "1")

/** The rows of dots of each figure in [text]. Anything but figures, colons and points is left out. */
internal fun dotFigures(text: String): List<List<String>> = text.mapNotNull { char ->
    when (char) {
        ':' -> Colon
        ',' -> Comma
        '.' -> Point
        else -> Figures.getOrNull(Character.digit(char, 10))
    }
}

/**
 * A time or a number in dots, the way Nothing's own displays write one. The dots are [pitch] apart,
 * or closer when it would be wider than its place.
 */
@Composable
fun NothingDotReadout(text: String, modifier: Modifier = Modifier, pitch: Dp = 11.dp, color: Color = Color.Unspecified) {
    val figures = dotFigures(text)
    val columns = (figures.sumOf { it[0].length + 1 } - 1).coerceAtLeast(1)
    val ink = color.takeOrElse { LocalNothingInk.current }
    BoxWithConstraints(modifier.semantics { this.text = AnnotatedString(text) }) {
        val step = minOf(pitch, maxWidth / columns)
        Canvas(Modifier.size(step * columns, step * 7)) {
            val dot = size.height / 7
            var left = 0
            // Time runs left to right in every language.
            for (figure in figures) {
                figure.forEachIndexed { row, line ->
                    line.forEachIndexed { column, lit ->
                        if (lit == '1') drawCircle(ink, dot * .43f, Offset((left + column + .5f) * dot, (row + .5f) * dot))
                    }
                }
                left += figure[0].length + 1
            }
        }
    }
}
