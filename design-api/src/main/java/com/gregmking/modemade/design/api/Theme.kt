package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode { System, Light, Dark }

/** A skin may ignore wallpaper colors if they are not part of its design language. */
private val LocalSkin = staticCompositionLocalOf<UiSkin?> { null }
private val LocalTokens = staticCompositionLocalOf<UiTokens> { error("ModemadeTheme requires skin tokens") }

/** What the theme was asked for, so that a page of it can be always light or dark and otherwise the same. */
internal val LocalThemeMode = staticCompositionLocalOf { ThemeMode.System }
internal val LocalDynamicColor = staticCompositionLocalOf { false }

object Modemade {
    val tokens: UiTokens
        @Composable @ReadOnlyComposable get() = LocalTokens.current

    internal val skin: UiSkin
        @Composable @ReadOnlyComposable get() = checkNotNull(LocalSkin.current) { "ModemadeTheme requires an explicit UiSkin" }
    internal val skinOrNull: UiSkin?
        @Composable @ReadOnlyComposable get() = LocalSkin.current
}

/** Scope all facade components to the chosen skin. No Material fallback is provided. */
@Composable
fun ModemadeTheme(
    skin: UiSkin,
    mode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = skin.defaultDynamicColor,
    content: @Composable () -> Unit,
) {
    skin.Theme(mode, dynamicColor) { tokens ->
        CompositionLocalProvider(LocalSkin provides skin, LocalTokens provides tokens, LocalThemeMode provides mode, LocalDynamicColor provides dynamicColor, content = content)
    }
}

/** A nested artwork color scope is independent of the wallpaper preference and uses caller-supplied color, not app data or image loading. */
@Composable
fun AppArtworkTheme(seed: Color?, dark: Boolean? = null, enabled: Boolean = true, content: UiSlot) {
    // Keep the provider/composition subtree stable when artwork loads, disappears, or is disabled.
    Modemade.skin.ArtworkTheme(seed.takeIf { enabled }, dark.takeIf { enabled }) { tokens ->
        CompositionLocalProvider(LocalTokens provides tokens, content = content)
    }
}
