package com.gregmking.modemade.design.api

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Built from tokens alone, so every skin gets these without drawing them itself.

/** The background of one row in a group, like that of [AppListRow]. */
@Composable
fun Modifier.groupRow(position: GroupPosition): Modifier {
    val tokens = Modemade.tokens
    val top = if (position.index == 0) tokens.shapes.groupOuter else tokens.shapes.groupInner
    val bottom = if (position.index == position.count - 1) tokens.shapes.groupOuter else tokens.shapes.groupInner
    return fillMaxWidth().clip(RoundedCornerShape(top, top, bottom, bottom)).background(tokens.colors.row)
        .then(if (tokens.shapes.groupLine) Modifier.groupLine(position, tokens.colors.line, tokens.spacing.rowInset) else Modifier)
}

/** The line above a row that isn't the first of its group, [inset] from both sides. */
fun Modifier.groupLine(position: GroupPosition, color: Color, inset: Dp): Modifier = if (position.index == 0) this else drawBehind {
    drawRect(color, Offset(inset.toPx(), 0f), Size(size.width - 2 * inset.toPx(), 1.dp.toPx()))
}

typealias GroupRow = @Composable (GroupPosition) -> Unit

/** Rows that belong together, each told its place. Those that are null are left out. */
@Composable
fun AppRowGroup(vararg rows: GroupRow?, modifier: Modifier = Modifier) {
    val shown = rows.filterNotNull()
    AppListGroup(modifier) { shown.forEachIndexed { index, row -> row(GroupPosition(index, shown.size)) } }
}

/** A row in a group for what [AppListRow] doesn't hold: longer text, buttons and fields. */
@Composable
fun AppContentRow(
    groupPosition: GroupPosition,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) = Row(
    modifier.groupRow(groupPosition).then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick))
        .heightIn(min = 56.dp).padding(horizontal = Modemade.tokens.spacing.rowInset, vertical = 12.dp),
    Arrangement.spacedBy(Modemade.tokens.spacing.iconGap), Alignment.CenterVertically, content,
)

/** The usual text of a row, with room for [more] under it. */
@Composable
fun RowScope.RowText(title: String, detail: String? = null, tone: TextTone = TextTone.Content, more: (@Composable ColumnScope.() -> Unit)? = null) =
    Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
        AppText(title, role = TextRole.RowTitle, tone = tone)
        if (detail != null) AppText(detail, role = TextRole.Supporting, tone = TextTone.Secondary)
        more?.invoke(this)
    }

/** One of several choices that need explaining. For short labels use [AppChoice]. */
@Composable
fun AppOptionRow(title: String, detail: String?, selected: Boolean, onSelect: () -> Unit, groupPosition: GroupPosition, modifier: Modifier = Modifier) = Row(
    modifier.groupRow(groupPosition).selectable(selected, role = Role.RadioButton, onClick = onSelect)
        .heightIn(min = 56.dp).padding(horizontal = Modemade.tokens.spacing.rowInset, vertical = 12.dp),
    Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
) {
    val colors = Modemade.tokens.colors
    val color = if (selected) colors.accent else colors.secondaryText
    Canvas(Modifier.size(20.dp)) {
        drawCircle(color, size.minDimension / 2 - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
        if (selected) drawCircle(color, 5.dp.toPx())
    }
    RowText(title, detail)
}

/** The heading above a group of rows. */
@Composable
fun AppSection(title: String, modifier: Modifier = Modifier) = AppText(
    title, modifier.padding(horizontal = Modemade.tokens.spacing.textInset).padding(top = 4.dp).semantics { heading() },
    TextRole.Section, Modemade.skin.sectionTone,
)
