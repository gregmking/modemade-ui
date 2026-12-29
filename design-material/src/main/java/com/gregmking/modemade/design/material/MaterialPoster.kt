package com.gregmking.modemade.design.material

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.ThemeSystemBarIcons
import com.gregmking.modemade.design.api.UiSymbol
import kotlin.coroutines.coroutineContext
import kotlin.math.abs

/** Three flat colors to a page, and one for its close button. They're the same in light and dark: this is a poster, not a settings page. */
enum class Poster(val page: Color, val ink: Color, val shape: Color, val button: Color) {
    Orange(Color(0xFFFF7A4D), Color(0xFF3B0A00), Color(0xFFFFD9A0), Color(0xFFFF9A74)),
    Purple(Color(0xFF2F1B63), Color(0xFFF3EBFF), Color(0xFF8D6BE8), Color(0xFF4A3390)),
    Green(Color(0xFFBFE9C6), Color(0xFF07270F), Color(0xFF2F7A46), Color(0xFFA3D9AD)),
    Pink(Color(0xFFFFC9DA), Color(0xFF40001F), Color(0xFFE0457B), Color(0xFFFFAEC8)),
    Yellow(Color(0xFFFFD84F), Color(0xFF2B2100), Color(0xFFF2B400), Color(0xFFFFE795)),
    DeepGreen(Color(0xFF0F5132), Color(0xFFDDF8E3), Color(0xFF91DD9B), Color(0xFF1D6B45)),
    Brown(Color(0xFF3B0A00), Color(0xFFFFE9DF), Color(0xFF5E1D0B), Color(0xFF5E1D0B)),
}

@Composable
fun posterText(size: TextUnit, line: TextUnit, weight: Int, spacing: TextUnit = 0.sp): TextStyle =
    Modemade.tokens.typography.hero.copy(fontSize = size, lineHeight = line, fontWeight = FontWeight(weight), letterSpacing = spacing)

/** Type that's part of the picture, so it doesn't follow the text size. */
@Composable
fun posterFigure(size: Dp, line: Float = 0.92f, tight: Float = -0.066f): TextStyle = with(LocalDensity.current) {
    posterText(size.toSp(), size.toSp() * line, 850, size.toSp() * tight).copy(lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None))
}

/** The largest size, up to [most], at which [text] fits [width] on one line. A bold digit is about .6 as wide as it's tall. */
fun fitted(text: String, most: Dp, width: Dp = 350.dp): Dp = minOf(most, width / (text.length * 0.54f).coerceAtLeast(1f))

/** The same for a name that may take several lines. */
fun fittedWords(text: String, most: Dp, width: Dp = 342.dp): Dp {
    val word = text.split(' ', '-').maxOf { it.length }
    val whole = if (text.length > 28) most * 0.62f else if (text.length > 18) most * 0.8f else most
    return minOf(whole, width / (word * 0.54f).coerceAtLeast(1f))
}

/** The screen's own measure, for text on a poster drawn smaller. */
private val LocalScreenDensity = compositionLocalOf<Density?> { null }

@Composable
private fun AtFullSize(content: @Composable () -> Unit) = CompositionLocalProvider(LocalDensity provides (LocalScreenDensity.current ?: LocalDensity.current), content = content)

/** A page of one color to its edges. The status bar's icons follow it. On a small screen the picture shrinks, but the words don't. */
@Composable
fun PosterPage(poster: Poster, content: @Composable BoxScope.() -> Unit) {
    // The pages beside this one are loaded too, but only the one you see sets the icons.
    var seen by remember { mutableStateOf(false) }
    if (seen) ThemeSystemBarIcons(dark = poster.page.luminance() < poster.ink.luminance())
    CompositionLocalProvider(LocalContentColor provides poster.ink) {
        BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { seen = abs(it.positionInWindow().x) < it.size.width / 2 }.background(poster.page).clipToBounds()) {
            val density = LocalDensity.current
            val part = minOf(maxHeight / 780.dp, maxWidth / 390.dp).coerceIn(0.6f, 1f)
            CompositionLocalProvider(LocalScreenDensity provides density, LocalDensity provides Density(density.density * part, density.fontScale / part)) { content() }
        }
    }
}

/** How far along you are, and the way out. */
@Composable
fun BoxScope.PosterHead(poster: Poster, index: Int, count: Int, closeLabel: String, close: () -> Unit, modifier: Modifier = Modifier) =
    Row(modifier.align(Alignment.TopStart).fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        .padding(start = 20.dp, end = 16.dp, top = 4.dp), Arrangement.spacedBy(20.dp), Alignment.CenterVertically) {
        Row(Modifier.weight(1f), Arrangement.spacedBy(5.dp)) {
            repeat(count) { Box(Modifier.weight(1f).height(4.dp).background(poster.ink.copy(alpha = if (it <= index) 1f else 0.3f), CircleShape)) }
        }
        Box(Modifier.size(48.dp).clip(CircleShape).background(poster.button).clickable(role = Role.Button, onClick = close), Alignment.Center) {
            MaterialSymbol(UiSymbol.Close, closeLabel, tint = poster.ink)
        }
    }

@Composable
fun Modifier.posterFoot() = windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 24.dp, end = 24.dp, bottom = 28.dp)

@Composable
fun BoxScope.PosterFoot(text: String) {
    val place = Modifier.align(Alignment.BottomStart)
    AtFullSize { Text(text, place.posterFoot(), style = posterText(19.sp, 26.sp, 600)) }
}

@Composable
fun BoxScope.PosterLead(text: String) {
    val place = Modifier.align(Alignment.TopStart)
    AtFullSize { Text(text, place.windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 24.dp, end = 24.dp, top = 64.dp).widthIn(max = 320.dp).semantics { heading() },
        style = posterText(26.sp, 31.sp, 720)) }
}

@Composable
fun BoxScope.PosterMiddle(y: Dp, content: @Composable () -> Unit) = Box(Modifier.align(Alignment.Center).offset(y = y).padding(horizontal = 24.dp)) { content() }

@Composable
fun BoxScope.PosterFigure(value: String, most: Dp, y: Dp, color: Color, shown: () -> Float) = PosterRising(shown, y) {
    // The last digit's tightened spacing would pull the number off center.
    Text(value, Modifier.padding(end = most * 0.066f), color = color, maxLines = 1, softWrap = false, overflow = TextOverflow.Visible, style = posterFigure(fitted(value, most)))
}

/** Lands a little past its size and settles, the way everything here arrives. */
@Composable
fun BoxScope.PosterRising(shown: () -> Float, y: Dp, content: @Composable () -> Unit) = Box(Modifier.align(Alignment.Center).offset(y = y).graphicsLayer {
    val t = shown() - 1f
    val size = 1f + 2.1f * t * t * t + 1.1f * t * t
    scaleX = 0.7f + 0.3f * size; scaleY = scaleX
    alpha = (shown() * 4f).coerceAtMost(1f)
}) { content() }

/** The shape behind a page's one number. It turns very slowly, or not at all with animations off. */
@Composable
fun BoxScope.PosterBlob(size: Dp, y: Dp, lobes: Int, depth: Float, color: Color, shown: () -> Float, turns: Boolean = false) {
    val turn = remember { mutableFloatStateOf(0f) }
    if (turns) LaunchedEffect(Unit) {
        if ((coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f) <= 0f) return@LaunchedEffect
        var last = -1L
        while (true) withInfiniteAnimationFrameNanos { now ->
            // Forty degrees in twenty-four seconds.
            if (last >= 0) turn.floatValue = (turn.floatValue + (now - last) / 1e9f * (40f / 24f)) % 360f
            last = now
        }
    }
    val path = remember(lobes, depth) { Path() }
    // Behind any words it reaches.
    Canvas(Modifier.align(Alignment.Center).zIndex(-1f).offset(y = y).requiredSize(size).graphicsLayer {
        rotationZ = turn.floatValue - 24f * (1f - shown()); scaleX = 0.82f + 0.18f * shown(); scaleY = scaleX
    }) {
        path.reset(); path.lobed(lobes, depth, this.size.minDimension / 2, center); drawPath(path, color)
    }
}

/** A day as a sun: one ray an hour, midnight at the top. [hours] go up to 1. */
@Composable
fun BoxScope.PosterClock(hours: List<Float>, peak: Int, description: String, poster: Poster, shown: () -> Float) {
    Canvas(Modifier.align(Alignment.Center).offset(y = (-12).dp).requiredSize(372.dp).semantics { contentDescription = description }) {
        val inner = 104.dp.toPx()
        val width = 17.dp.toPx()
        hours.forEachIndexed { hour, amount ->
            val arrived = ((shown() * 1.6f) - hour / 24f * 0.6f).coerceIn(0f, 1f)
            val length = width + (size.minDimension / 2 - inner - width) * amount * arrived
            rotate(hour * 15f) {
                drawRoundRect(if (hour == peak) poster.ink else poster.shape, Offset(center.x - width / 2, center.y - inner - length), Size(width, length), CornerRadius(width / 2))
            }
        }
    }
}
