package com.gregmking.modemade.design.oneui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.ThemeSystemBarIcons
import com.gregmking.modemade.design.api.UiSymbol
import kotlin.math.abs

/** What a page of a Recap is lit by: a deep color, a lighter one, and a third that only shows at the bottom. White can be read on all of it. */
enum class OneUiSky(private val deep: Color, private val middle: Color, private val low: Color) {
    Blue(Color(0xFF1E3A66), Color(0xFF3D5E96), Color(0xFFF4C24E)),
    Violet(Color(0xFF35246B), Color(0xFF6B4BA8), Color(0xFFFF9EC4)),
    Green(Color(0xFF0E4038), Color(0xFF23705F), Color(0xFFE3DC6A)),
    Rose(Color(0xFF5E1738), Color(0xFFA33A5E), Color(0xFFFFB27A)),
    Dusk(Color(0xFF1D2748), Color(0xFF7A4468), Color(0xFFFFA564)),
    Ember(Color(0xFF5B1D18), Color(0xFFA8432F), Color(0xFFFFC56B));

    /** The last one is as light as leaves the large white words there readable. */
    internal fun colors(dark: Boolean): List<Color> {
        val (a, b, c) = listOf(deep, middle, low).map { if (dark) lerp(it, Color.Black, 0.45f) else it }
        return listOf(a, b, (0..21).map { lerp(b, c, 0.63f - it * 0.03f) }.first { contrast(Color.White, it) >= 3f })
    }

    /** From the top down, a little askew. Darker in the dark theme. */
    fun Modifier.sky(dark: Boolean): Modifier = drawBehind {
        val (a, b, c) = colors(dark)
        drawRect(Brush.linearGradient(0f to a, 0.48f to b, 1f to c, start = Offset(size.width * 0.35f, 0f), end = Offset(size.width * 0.65f, size.height)))
    }
}

/** A page of a Recap, in white on its sky, to the edges of the screen. Above it is how far along you are, which [place] says in words, and the way out. */
@Composable
fun OneUiStoryPage(sky: OneUiSky, index: Int, count: Int, closeLabel: String, close: () -> Unit, place: String? = null, content: @Composable BoxScope.() -> Unit) {
    // The pages beside this one are loaded too, but only the one you see sets the icons.
    var seen by remember { mutableStateOf(false) }
    if (seen) ThemeSystemBarIcons(dark = true)
    val dark = Modemade.tokens.colors.page.luminance() < 0.5f
    CompositionLocalProvider(LocalOneUiInk provides Color.White, LocalOneUiFill provides Color(0xFF33405C)) {
        BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { seen = abs(it.positionInWindow().x) < it.size.width / 2 }.then(with(sky) { Modifier.sky(dark) })
            .windowInsetsPadding(WindowInsets.safeDrawing)) {
            val density = LocalDensity.current
            // A page is made for a phone. Where there is less room its pictures and gaps get smaller, but the words don't.
            val part = minOf(maxHeight / 780.dp, maxWidth / 390.dp).coerceIn(0.6f, 1f)
            CompositionLocalProvider(LocalDensity provides Density(density.density * part, density.fontScale / part)) { content() }
            Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 8.dp)) {
                Row(Modifier.fillMaxWidth().padding(end = 8.dp).clearAndSetSemantics { place?.let { contentDescription = it } }, Arrangement.spacedBy(5.dp)) {
                    repeat(count) { Box(Modifier.weight(1f).height(3.dp).background(Color.White.copy(alpha = if (it <= index) 0.95f else 0.35f), CircleShape)) }
                }
                OneUiIconButton(UiSymbol.Close, closeLabel, close, Modifier.align(Alignment.End), true, null, Modifier)
            }
        }
    }
}

/** What a page of a Recap leads to. */
@Composable
fun OneUiStoryButton(action: LabeledAction, modifier: Modifier = Modifier) =
    OneUiClickable(action.onClick, modifier, action.enabled, fill = Color.White, ink = Color(0xFF17171A)) {
        Row(Modifier.padding(horizontal = 26.dp, vertical = 13.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            action.icon?.invoke()
            OneUiText(action.label, role = TextRole.Label)
        }
    }
