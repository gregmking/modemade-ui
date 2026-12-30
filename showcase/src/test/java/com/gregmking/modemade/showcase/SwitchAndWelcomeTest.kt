package com.gregmking.modemade.showcase

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.gregmking.modemade.design.api.AppWelcomePage
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.material.MaterialCheckSwitch
import com.gregmking.modemade.design.material.MaterialSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h914dp-420dpi")
class SwitchAndWelcomeTest {
    @get:Rule val compose = createComposeRule()

    /** Some wallpapers make onPrimaryContainer, Material's color for the tick, nearly the thumb's own at night. */
    @Test @Config(qualifiers = "+night") fun theTickShowsOnTheThumb() {
        val thumb = Color(0xFF6C301E)
        compose.setContent {
            ModemadeTheme(MaterialSkin, ThemeMode.Dark, false) {
                MaterialTheme(MaterialTheme.colorScheme.copy(primary = Color(0xFFFFB9A4), onPrimary = thumb, onPrimaryContainer = Color(0xFF602716))) {
                    MaterialCheckSwitch(true, {}, Modifier.testTag("switch"))
                }
            }
        }
        val picture = compose.onNodeWithTag("switch").captureToImage().asAndroidBitmap()
        // The switch is 52 dp wide with a 24 dp thumb 4 dp from its end, so the middle 12 dp of the thumb hold the tick alone.
        val dp = picture.width / 52f
        val middle = (30..42).flatMap { x -> (-6..6).map { y -> Color(picture.getPixel((x * dp).toInt(), (picture.height / 2 + y * dp).toInt())) } }
        val best = middle.maxOf { (it.luminance() + 0.05f) / (thumb.luminance() + 0.05f) }
        assertTrue("tick $best", best >= 3f)
    }

    @Test fun theFirstPagesTitleAndTextStartTogether() {
        compose.setContent {
            ModemadeTheme(MaterialSkin, ThemeMode.Light, false) {
                AppWelcomePage(UiSymbol.Songs, "Title", "What the app does", listOf(LabeledAction("Start", {}))) {}
            }
        }
        assertEquals(compose.onNodeWithText("Title").getUnclippedBoundsInRoot().left, compose.onNodeWithText("What the app does").getUnclippedBoundsInRoot().left)
    }
}
