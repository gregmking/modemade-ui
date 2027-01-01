package com.gregmking.modemade.design.oneui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.QuietIndication
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.ThemeSystemBarIcons
import com.gregmking.modemade.design.api.UiColors
import com.gregmking.modemade.design.api.UiMotion
import com.gregmking.modemade.design.api.UiShapes
import com.gregmking.modemade.design.api.UiSpacing
import com.gregmking.modemade.design.api.UiTokens
import com.gregmking.modemade.design.api.UiTypography
import kotlin.time.Duration.Companion.milliseconds

internal val LocalOneUiInk = staticCompositionLocalOf { Color.Black }
/** What the words are on, to keep them readable. */
internal val LocalOneUiFill = staticCompositionLocalOf { Color.White }
/** The color of the cover the page is about. */
internal val LocalOneUiSeed = staticCompositionLocalOf<Color?> { null }

private fun figtree(weight: Int) = Font(R.font.figtree, FontWeight(weight), variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
private val Figtree = FontFamily(figtree(400), figtree(500), figtree(600), figtree(700))
private fun type(size: Int, line: Int, weight: Int = 400) =
    TextStyle(fontFamily = Figtree, fontSize = size.sp, lineHeight = line.sp, fontWeight = FontWeight(weight))

internal val typography = UiTypography(
    display = type(25, 32, 700).copy(letterSpacing = (-0.3).sp),
    headline = type(20, 26, 700),
    title = type(17, 23, 600),
    body = type(16, 23),
    supporting = type(14, 19),
    label = type(16, 21, 600),
    caption = type(13, 17),
    section = type(14, 19, 600),
    numeric = type(14, 19).copy(fontFeatureSettings = "tnum"),
    rowTitle = type(17, 22, 500),
    hero = type(32, 39, 700).copy(letterSpacing = (-0.3).sp),
    readout = type(64, 72, 700).copy(letterSpacing = (-1.5).sp, fontFeatureSettings = "tnum"),
)

internal fun contrast(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
}

/** [preferred], or as close to it on the way to black or white as can be read on [background]. */
internal fun readable(preferred: Color, background: Color, least: Float = 4.5f): Color {
    val end = if (contrast(Color.Black, background) >= contrast(Color.White, background)) Color.Black else Color.White
    for (step in 0..19) lerp(preferred, end, step / 20f).let { if (contrast(it, background) >= least) return it }
    return end
}

/** The accent for words, as far from it as it takes to be read on what is behind them. */
val oneUiAccentInk: Color @Composable @ReadOnlyComposable get() = readable(Modemade.tokens.colors.accent, LocalOneUiFill.current)

/** Starts fast and settles slowly, as Samsung's guidelines ask for. */
private val Ease = CubicBezierEasing(0.22f, 0.25f, 0f, 1f)
internal fun <T> eased(millis: Int = 300): FiniteAnimationSpec<T> = tween(millis, easing = Ease)

/** Where the cover's light on a player's page is strongest: as much of its color as leaves room for quieter words. */
internal fun glowNear(page: Color, ink: Color, seed: Color): Color {
    for (step in 0..20) lerp(page, seed, 0.42f - step * 0.02f).let { if (contrast(ink, it) >= 6.5f) return it }
    return page
}

/** [preferred], as far toward [ink] as it takes to be read both on the page and where the light is strongest. */
private fun quieterOnGlow(preferred: Color, ink: Color, page: Color, near: Color): Color {
    for (step in 0..19) lerp(preferred, ink, step / 20f).let { if (contrast(it, page) >= 5.5f && contrast(it, near) >= 4.5f) return it }
    return ink
}

internal fun oneUiTokens(dark: Boolean, seed: Color? = null): UiTokens {
    val ink = if (dark) Color(0xFFF6F6F8) else Color(0xFF17171A)
    val plain = if (dark) Color.Black else Color(0xFFF3F3F5)
    // Around a cover the page and its quieter words lean toward it.
    val page = if (seed == null) plain else lerp(if (dark) plain else Color(0xFFFDFDFF), seed, if (dark) 0.10f else 0.05f)
    val quiet = if (dark) Color(0xFFA2A2A9) else Color(0xFF65656B)
    val secondary = if (seed == null) quiet else quieterOnGlow(lerp(quiet, seed, 0.25f), ink, page, glowNear(page, ink, seed))
    val card = if (dark) Color(0xFF1B1B1E) else Color(0xFFFDFDFF)
    val selected = if (dark) Color(0xFF3A3A40) else Color(0xFFE0E0E4)
    val accent = if (dark) Color(0xFF8AB0FF) else Color(0xFF2A6AEE)
    return UiTokens(
        UiColors(
            page = page, onPage = ink, surface = card, onSurface = ink, raised = selected, onRaised = ink, secondaryText = secondary,
            accent = accent, onAccent = if (dark) Color(0xFF0A1A3C) else Color.White, selected = selected, onSelected = ink,
            outline = if (dark) Color(0xFF8A8A92) else Color(0xFF7C7C84), error = if (dark) Color(0xFFFF8A80) else Color(0xFFC62F2F),
            line = if (dark) Color(0xFF2E2E33) else Color(0xFFE3E3E7),
        ),
        typography,
        // Rows in a group are only cut by a line, so they have no corners of their own.
        UiShapes(RoundedCornerShape(26.dp), CircleShape, RoundedCornerShape(18.dp), groupOuter = 26.dp, groupInner = 0.dp, groupLine = true),
        UiSpacing(8.dp, 12.dp, 20.dp, 12.dp, 48.dp, 0.dp, textInset = 12.dp, rowInset = 20.dp, textButtonInset = 20.dp, iconGap = 16.dp),
        UiMotion(150.milliseconds, 300.milliseconds, 400.milliseconds, eased(400), eased(), eased(150), eased()),
    )
}

/** The part of a switch or a slider that is off. */
internal val UiColors.track: Color get() = if (page.luminance() < 0.5f) Color(0xFF45454C) else Color(0xFFD2D2D8)
/** Over the blur of what floats: enough for the quieter words on it to be read, whatever is behind. */
internal val UiColors.glass: Color get() = surface.copy(alpha = 0.9f)
/** The edge of a button that isn't the main one. */
internal val UiColors.buttonEdge: Color get() = if (page.luminance() < 0.5f) Color(0xFF4A4A51) else Color(0xFFD4D4D9)
/** What one of a few is chosen in. */
internal val UiColors.trough: Color get() = if (page.luminance() < 0.5f) Color(0xFF0E0E10) else Color(0xFFF3F3F5)

@Composable
private fun Inks(tokens: UiTokens, seed: Color?, content: @Composable (UiTokens) -> Unit) = CompositionLocalProvider(
    LocalOneUiInk provides tokens.colors.onPage, LocalOneUiFill provides tokens.colors.page, LocalOneUiSeed provides seed,
    LocalIndication provides remember(tokens) { QuietIndication(tokens.colors.onPage) },
) { content(tokens) }

@Composable
internal fun OneUiTheme(mode: ThemeMode, content: @Composable (UiTokens) -> Unit) {
    val dark = when (mode) { ThemeMode.System -> isSystemInDarkTheme(); ThemeMode.Dark -> true; ThemeMode.Light -> false }
    ThemeSystemBarIcons(dark)
    Inks(remember(dark) { oneUiTokens(dark) }, null, content)
}

@Composable
internal fun OneUiArtworkTheme(seed: Color?, dark: Boolean?, content: @Composable (UiTokens) -> Unit) {
    // Inside the theme, whose page says which of the two it is.
    val useDark = dark ?: (LocalOneUiFill.current.luminance() < 0.5f)
    Inks(remember(useDark, seed) { oneUiTokens(useDark, seed) }, seed, content)
}
