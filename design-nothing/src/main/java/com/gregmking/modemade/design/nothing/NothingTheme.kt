package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.*
import kotlin.time.Duration.Companion.milliseconds

internal val LocalNothingInk = staticCompositionLocalOf { Color.Black }
internal val LocalNothingFill = staticCompositionLocalOf { Color.White }

internal fun contrastingInk(preferred: Color, background: Color, fallback: Color): Color =
    when {
        contrast(preferred, background) >= 4.5f -> preferred
        contrast(fallback, background) >= 4.5f -> fallback
        else -> highContrastInk(background)
    }
private val LocalNothingBase = staticCompositionLocalOf<UiTokens> { error("NothingSkin requires a theme") }
private val LocalNothingDynamic = staticCompositionLocalOf { false }
private fun sans(weight: Int) = Font(R.font.geist_sans, FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
private val geist = FontFamily(sans(400), sans(500), sans(600), sans(700))
internal val serif = FontFamily(Font(R.font.geist_serif))
private fun mono(weight: Int) = Font(R.font.geist_mono, FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
internal val mono = FontFamily(mono(340), mono(400), mono(600))
private fun type(size: Int, line: Int, weight: FontWeight = FontWeight.Normal, family: FontFamily = geist) =
    TextStyle(fontFamily = family, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)
internal val typography = UiTypography(
    display = type(40, 46, family = serif),
    headline = type(30, 36, FontWeight.SemiBold),
    title = type(20, 26, FontWeight.SemiBold),
    body = type(16, 23),
    supporting = type(14, 20),
    label = type(14, 20, FontWeight.Medium),
    caption = type(12, 18),
    section = type(16, 22, FontWeight.SemiBold),
    numeric = type(14, 20, family = mono).copy(fontFeatureSettings = "tnum"),
    hero = type(40, 46, family = serif).copy(letterSpacing = (-0.6).sp),
    readout = type(112, 104, FontWeight(340), mono).copy(letterSpacing = (-7).sp, fontFeatureSettings = "tnum"),
)
internal fun contrast(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x,y)+.05f)/(minOf(x,y)+.05f)
}
internal fun highContrastInk(background: Color): Color =
    if (contrast(background, Color.Black) >= contrast(background, Color.White)) Color.Black else Color.White
internal fun nothingTokens(dark: Boolean, wallpaperAccent: Color? = null): UiTokens {
    val page = if (dark) Color(0xFF111111) else Color(0xFFF2F2F0)
    val surface = if (dark) Color(0xFF1D1D1D) else Color.White
    val raised = if (dark) Color(0xFF2C2C2C) else Color(0xFFE4E4E2)
    val ink = if (dark) Color(0xFFF8F8F8) else Color(0xFF171717)
    val secondary = if (dark) Color(0xFFC5C5C5) else Color(0xFF565656)
    val red = if (dark) Color(0xFFFF777A) else Color(0xFFBC1029)
    // Quiet unless someone asks for their wallpaper's color. Red is kept for one thing: now.
    val accent = wallpaperAccent?.takeIf {
        contrast(it,page)>=4.5f && contrast(it,surface)>=4.5f && contrast(it,raised)>=4.5f
    } ?: ink
    return UiTokens(
        UiColors(page,ink,surface,ink,raised,ink,secondary,accent,highContrastInk(accent),
            ink,highContrastInk(ink),if(dark) Color(0xFF898989) else Color(0xFF737373),red,
            now=if(dark) Color(0xFFFF5257) else red,row=Color.Unspecified),
        typography, UiShapes(RoundedCornerShape(16.dp),CircleShape,RoundedCornerShape(2.dp),0.dp,0.dp),
        UiSpacing(8.dp,12.dp,20.dp,24.dp,48.dp,0.dp,textInset=0.dp,rowInset=0.dp,textButtonInset=20.dp),
        UiMotion(100.milliseconds,180.milliseconds,240.milliseconds,straight(),straight(),straight(),straight(),straight()),
    )
}

/** Everything here moves the same way: 180 ms in a straight line, then a dead stop. */
internal fun <T> straight(millis: Int = 180): FiniteAnimationSpec<T> = tween(millis, easing = LinearEasing)

/** A hairline between rows. Only a divider: nothing depends on seeing it. */
internal val UiColors.line: Color get() = if (page.luminance() < .5f) Color(0xFF3A3A3A) else Color(0xFFCFCFCC)
/** A dot that is off. */
internal val UiColors.off: Color get() = if (page.luminance() < .5f) Color(0xFF4C4C4C) else Color(0xFFBDBDB9)

@Composable
private fun wallpaperAccent(dark: Boolean): Color {
    return colorResource(if(dark) android.R.color.system_accent1_200 else android.R.color.system_accent1_800)
}

@Composable
internal fun NothingTheme(mode: ThemeMode, dynamicColor: Boolean, content: @Composable (UiTokens)->Unit) {
    val dark = when(mode) { ThemeMode.System -> isSystemInDarkTheme(); ThemeMode.Dark -> true; ThemeMode.Light -> false }
    val seed = if(dynamicColor) wallpaperAccent(dark) else null
    val tokens = remember(dark,seed){ nothingTokens(dark,seed) }
    ThemeSystemBarIcons(dark)
    CompositionLocalProvider(LocalNothingBase provides tokens,LocalNothingDynamic provides dynamicColor,
        LocalNothingInk provides tokens.colors.onPage, LocalNothingFill provides tokens.colors.page,
        LocalIndication provides remember(tokens){NothingIndication(tokens.colors.onPage)}){ content(tokens) }
}

/** Ignore artwork seed by design: art remains full color, surrounding chrome remains quiet. */
@Composable
internal fun NothingArtworkTheme(dark: Boolean?, content: @Composable (UiTokens)->Unit) {
    val base = LocalNothingBase.current
    val useDark = dark ?: (base.colors.page.luminance() < .5f)
    val accent = if(LocalNothingDynamic.current) wallpaperAccent(useDark) else null
    val tokens = remember(useDark,accent){ nothingTokens(useDark,accent) }
    // No global system bar writes from nested player or art scopes.
    CompositionLocalProvider(LocalNothingInk provides tokens.colors.onPage, LocalNothingFill provides tokens.colors.page,
        LocalIndication provides remember(tokens){NothingIndication(tokens.colors.onPage)}){ content(tokens) }
}
