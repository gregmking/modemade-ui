package com.gregmking.modemade.showcase

import android.content.Context
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiColors
import com.gregmking.modemade.design.nothing.NothingSkin
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.gregmking.modemade.design.nothing.R

/** Widgets and overlays read colors from XML, which has to say the same as the theme. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SkinColorsTest {
    @get:Rule val compose = createComposeRule()

    @Test @Config(qualifiers = "notnight") fun nothingLight() = same(ThemeMode.Light)
    @Test @Config(qualifiers = "night") fun nothingDark() = same(ThemeMode.Dark)

    private fun same(mode: ThemeMode) {
        lateinit var colors: UiColors
        compose.setContent { ModemadeTheme(NothingSkin, mode, false) { val now = Modemade.tokens.colors; SideEffect { colors = now } } }
        compose.waitForIdle()
        val context = ApplicationProvider.getApplicationContext<Context>()
        for ((id, color) in listOf(
            R.color.modemade_page to colors.page, R.color.modemade_surface to colors.surface, R.color.modemade_raised to colors.raised,
            R.color.modemade_on_surface to colors.onSurface, R.color.modemade_secondary_text to colors.secondaryText,
            R.color.modemade_outline to colors.outline, R.color.modemade_accent to colors.accent, R.color.modemade_now to colors.now, R.color.modemade_on_accent to colors.onAccent,
            R.color.modemade_selected to colors.selected, R.color.modemade_on_selected to colors.onSelected,
        )) assertEquals(context.resources.getResourceEntryName(id), color, Color(context.getColor(id)))
    }
}
