package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.AppStyledText
import com.gregmking.modemade.design.api.ChartLabel
import com.gregmking.modemade.design.api.ChartLabels
import com.gregmking.modemade.design.api.Modemade
import kotlin.math.roundToInt

private const val CHART_ROWS = 6

/** Columns of dots, each as many as its share of the most. The one to point out is red, like the busiest day in a recap. */
@Composable
internal fun NothingStatsChart(values: List<Long>, highlight: Int?, labels: List<ChartLabel>, description: String, modifier: Modifier, height: Dp) {
    val c = Modemade.tokens.colors
    val most = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val across = size.width / values.size.coerceAtLeast(1)
            val up = size.height / CHART_ROWS
            val radius = minOf(across, up) * 0.32f
            values.forEachIndexed { i, value ->
                val x = ((if (rtl) values.lastIndex - i else i) + 0.5f) * across
                val lit = if (value <= 0L) 0 else (value.toFloat() / most * CHART_ROWS).roundToInt().coerceAtLeast(1)
                for (row in 0 until CHART_ROWS) drawCircle(
                    if (row >= lit) c.off else if (i == highlight) c.now else c.onPage,
                    if (row < lit) radius else radius * 0.44f,
                    Offset(x, size.height - (row + 0.5f) * up),
                )
            }
        }
        ChartLabels(labels, values.size) {
            AppStyledText(it.text, Modemade.tokens.typography.numeric.copy(fontSize = 11.sp), color = c.secondaryText, maxLines = 1)
        }
    }
}
