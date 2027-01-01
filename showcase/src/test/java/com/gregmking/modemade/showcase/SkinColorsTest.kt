package com.gregmking.modemade.showcase

import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.graphics.toColorInt
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiColors
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Widgets and overlays read colors from XML, which has to say the same as the theme. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SkinColorsTest {
    @get:Rule val compose = createComposeRule()

    @Test @Config(qualifiers = "notnight") fun nothingLight() = same(NothingSkin, "nothing", ThemeMode.Light)
    @Test @Config(qualifiers = "night") fun nothingDark() = same(NothingSkin, "nothing", ThemeMode.Dark)
    @Test @Config(qualifiers = "notnight") fun oneUiLight() = same(OneUiSkin, "oneui", ThemeMode.Light)
    @Test @Config(qualifiers = "night") fun oneUiDark() = same(OneUiSkin, "oneui", ThemeMode.Dark)

    private fun same(skin: UiSkin, module: String, mode: ThemeMode) {
        lateinit var colors: UiColors
        compose.setContent { ModemadeTheme(skin, mode, false) { val now = Modemade.tokens.colors; SideEffect { colors = now } } }
        compose.waitForIdle()
        // Read from the skin's own file: this app holds every skin, and they share the names of their colors.
        val file = File("../design-$module/src/main/res/${if (mode == ThemeMode.Dark) "values-night" else "values"}/modemade_colors.xml").readText()
        for ((name, color) in listOf(
            "modemade_page" to colors.page, "modemade_surface" to colors.surface, "modemade_raised" to colors.raised,
            "modemade_on_surface" to colors.onSurface, "modemade_secondary_text" to colors.secondaryText,
            "modemade_outline" to colors.outline, "modemade_accent" to colors.accent, "modemade_now" to colors.now, "modemade_on_accent" to colors.onAccent,
            "modemade_selected" to colors.selected, "modemade_on_selected" to colors.onSelected,
        )) {
            val written = Regex("name=\"$name\">(#[0-9A-Fa-f]{6})<").find(file)?.groupValues?.get(1)
            assertEquals(name, color, written?.let { Color(it.toColorInt()) })
        }
    }

    /** The apps' widgets name these in XML, so a skin without one doesn't build, and a name nobody else has is no use. */
    @Test fun `every skin has the same widget resources`() {
        fun names(skin: String, folder: String) = File("../design-$skin/src/main/res/$folder").walk().filter { it.isFile }.flatMap { file ->
            Regex("name=\"(modemade_widget_\\w+)\"").findAll(file.readText()).map { it.groupValues[1] }
        }.toSet()
        fun fonts(skin: String) = File("../design-$skin/src/main/res/font").list().orEmpty().filter { it.startsWith("modemade_widget_") }.toSet()
        val skins = File("..").listFiles().orEmpty()
            // Not what a build of another branch left behind.
            .filter { it.name.startsWith("design-") && it.name != "design-api" && File(it, "build.gradle.kts").isFile }
            .map { it.name.removePrefix("design-") }
        assertEquals(skins.toString(), ShowcaseSkin.entries.size, skins.size)
        for (skin in skins) {
            for (folder in listOf("values", "values-night")) assertEquals("$skin $folder", names("material", folder), names(skin, folder))
            assertEquals(skin, fonts("material"), fonts(skin))
        }
    }
}
