package com.gregmking.modemade.design.material

import androidx.compose.ui.res.colorResource
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.ColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gregmking.modemade.design.api.ThemeSystemBarIcons
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiColors
import com.gregmking.modemade.design.api.UiMotion
import com.gregmking.modemade.design.api.UiShapes
import com.gregmking.modemade.design.api.UiSpacing
import com.gregmking.modemade.design.api.UiTokens
import com.gregmking.modemade.design.api.UiTypography
import kotlin.time.Duration.Companion.milliseconds

// Adapted from Refrain 1.9.3 Type.kt, MIT; font license and source pin in NOTICES.md.
private fun flex(weight: Int) = Font(
    resId = R.font.google_sans_flex,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

internal val googleSansFlex = FontFamily((350..900 step 50).map(::flex))
private val base = Typography()
private fun TextStyle.flex() = copy(fontFamily = googleSansFlex)

private val expressiveTypography = Typography(
    displayLarge = base.displayLarge.flex(),
    displayMedium = base.displayMedium.flex(),
    displaySmall = base.displaySmall.flex(),
    headlineLarge = base.headlineLarge.flex().copy(
        fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp,
    ),
    headlineMedium = base.headlineMedium.flex().copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.flex().copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.flex().copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.flex(),
    titleSmall = base.titleSmall.flex(),
    bodyLarge = base.bodyLarge.flex(),
    bodyMedium = base.bodyMedium.flex(),
    bodySmall = base.bodySmall.flex(),
    labelLarge = base.labelLarge.flex(),
    labelMedium = base.labelMedium.flex(),
    labelSmall = base.labelSmall.flex(),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ExpressiveTheme(mode: ThemeMode, dynamicColor: Boolean, content: @Composable (UiTokens) -> Unit) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    // A new scheme redraws everything under the theme, so make one only when its colors change.
    // A wallpaper change alters these system colors, whether or not the activity is recreated.
    val wallpaper = if (dynamicColor) listOf(android.R.color.system_accent1_500, android.R.color.system_accent2_500,
        android.R.color.system_accent3_500, android.R.color.system_neutral1_500).map { colorResource(it) } else emptyList()
    val scheme = remember(dark, dynamicColor, context, wallpaper) {
        when {
            dynamicColor && dark -> dynamicDarkColorScheme(context)
            dynamicColor -> dynamicLightColorScheme(context)
            dark -> darkColorScheme()
            else -> lightColorScheme()
        }
    }
    // Match theme preference independently of the device setting. Only update when the theme
    // actually changes; screens with their own chrome can manage it while they are visible.
    ThemeSystemBarIcons(dark)
    MaterialExpressiveTheme(
        colorScheme = scheme,
        motionScheme = MotionScheme.expressive(),
        typography = expressiveTypography,
    ) {
        // Text outside a surface would otherwise be black, in the dark theme too.
        CompositionLocalProvider(LocalContentColor provides scheme.onSurface) { content(materialTokens(scheme, dark)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun materialTokens(scheme: ColorScheme, dark: Boolean): UiTokens {
    val type = MaterialTheme.typography
    val shape = MaterialTheme.shapes
    return UiTokens(
                colors = UiColors(
                    page = if (dark) scheme.surface else scheme.surfaceContainerLow,
                    onPage = scheme.onSurface,
                    surface = if (dark) scheme.surfaceContainer else scheme.surfaceContainerLowest,
                    onSurface = scheme.onSurface,
                    raised = scheme.surfaceContainerHigh,
                    onRaised = scheme.onSurface,
                    secondaryText = scheme.onSurfaceVariant,
                    accent = scheme.primary,
                    onAccent = scheme.onPrimary,
                    selected = scheme.secondaryContainer,
                    onSelected = scheme.onSecondaryContainer,
                    outline = scheme.outlineVariant,
                    error = scheme.error,
                    leading = scheme.primary,
                ),
                typography = UiTypography(type.displaySmall, type.headlineLarge, type.titleLarge, type.bodyLarge, type.bodyMedium, type.labelLarge, type.bodySmall, type.titleMedium, type.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    rowTitle = type.titleMedium.copy(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight(560)),
                    hero = type.headlineLarge.copy(fontSize = 38.sp, lineHeight = 44.sp, fontWeight = FontWeight(750), letterSpacing = (-0.8).sp),
                    readout = type.displayLarge.copy(fontSize = 96.sp, lineHeight = 96.sp, fontWeight = FontWeight(800), letterSpacing = (-3).sp, fontFeatureSettings = "tnum")),
                shapes = UiShapes(shape.large, shape.extraLarge, RoundedCornerShape(26.dp), groupOuter = 24.dp, groupInner = 8.dp),
                spacing = UiSpacing(8.dp, 12.dp, 16.dp, 12.dp, 48.dp, groupGap = 3.dp, textInset = 12.dp),
                motion = UiMotion(120.milliseconds, 220.milliseconds, 320.milliseconds, MaterialMotion.surface(), MaterialMotion.component(), MaterialMotion.fade(), MaterialMotion.surface()),
    )
}
