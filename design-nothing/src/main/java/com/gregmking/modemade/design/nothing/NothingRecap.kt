package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.Modemade
import kotlin.math.sqrt

/**
 * A year, a dot a day. [days] holds each day from 0 to 1, or null for one still to come. The
 * [busiest] is as large as a dot gets, and the only red one. The year fills in as [shown] goes to 1.
 */
@Composable
fun NothingYearDots(days: List<Float?>, busiest: Int?, description: String, modifier: Modifier = Modifier,
    columns: Int = 17, across: Dp = 20.dp, down: Dp = 20.4.dp, largest: Dp = 20.dp, shown: () -> Float = { 1f }) {
    val c = Modemade.tokens.colors
    val rows = (days.size + columns - 1) / columns
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.fillMaxWidth().height(down * (rows - 1) + largest).semantics { contentDescription = description }) {
        val x = minOf(across.toPx(), (size.width - largest.toPx()) / (columns - 1))
        val most = largest.toPx() / 2
        val upTo = shown() * days.size
        days.forEachIndexed { day, amount ->
            if (day > upTo) return@forEachIndexed
            val along = day % columns * x + most
            // By area, so twice the listening looks like twice the dot.
            val radius = if (day == busiest) most else most * (0.12f + 0.66f * sqrt(amount ?: 0f))
            drawCircle(if (day == busiest) c.now else if (amount == null) c.line else c.onPage, radius,
                Offset(if (rtl) size.width - along else along, day / columns * down.toPx() + most))
        }
    }
}

/** A day, a column of dots an hour. [hours] holds each from 0 to 1. */
@Composable
fun NothingHourDots(hours: List<Float>, peak: Int, description: String, modifier: Modifier = Modifier, shown: () -> Float = { 1f }) {
    val c = Modemade.tokens.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.fillMaxWidth().semantics { contentDescription = description }) {
        val rows = 20
        val x = size.width / hours.size
        val y = size.height / rows
        hours.forEachIndexed { hour, amount ->
            val lit = if (hour / hours.size.toFloat() > shown()) 0 else (amount * rows).toInt().coerceAtLeast(if (amount > 0f) 1 else 0)
            val column = if (rtl) hours.lastIndex - hour else hour
            repeat(rows) { row ->
                val on = rows - row <= lit
                drawCircle(if (on) c.onPage else c.line, if (on) x * (if (hour == peak) 0.44f else 0.32f) else x * 0.12f, Offset((column + 0.5f) * x, (row + 0.5f) * y))
            }
        }
    }
}

/** The number a page is about, in dots up to [most] high. An hour such as "9 PM" has letters too, and stays in type. */
@Composable
fun NothingFigure(value: String, most: Dp, modifier: Modifier = Modifier) {
    if (value.all { it.isDigit() || it in ":,." }) NothingDotReadout(value, modifier, most / 10)
    else BoxWithConstraints(modifier) {
        val size = minOf(most, maxWidth / (value.length * 0.53f).coerceAtLeast(1f))
        val style: TextStyle = with(LocalDensity.current) {
            Modemade.tokens.typography.readout.copy(fontSize = size.toSp(), lineHeight = size.toSp() * 0.87f, letterSpacing = size.toSp() * -0.08f)
        }
        AppStyledText(value, style, maxLines = 1, spill = true)
    }
}
