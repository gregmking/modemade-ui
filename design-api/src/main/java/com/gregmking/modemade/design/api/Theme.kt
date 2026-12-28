package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

enum class ThemeMode { System, Light, Dark }

/** A skin may ignore wallpaper colors if they are not part of its design language. */
private val LocalSkin = staticCompositionLocalOf<UiSkin> { error("ModemadeTheme requires an explicit UiSkin") }
private val LocalTokens = staticCompositionLocalOf<UiTokens> { error("ModemadeTheme requires skin tokens") }

object Modemade {
    val tokens: UiTokens
        @Composable @ReadOnlyComposable get() = LocalTokens.current

    internal val skin: UiSkin
        @Composable @ReadOnlyComposable get() = LocalSkin.current
}

/** Scope all facade components to the chosen skin. No Material fallback is provided. */
@Composable
fun ModemadeTheme(
    skin: UiSkin,
    mode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    skin.Theme(mode, dynamicColor) { tokens ->
        CompositionLocalProvider(LocalSkin provides skin, LocalTokens provides tokens, content = content)
    }
}
