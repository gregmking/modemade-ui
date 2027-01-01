package com.gregmking.modemade.showcase

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppListRow
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w360dp-h800dp-420dpi", fontScale = 2f)
class LargeRowTest {
    @get:Rule val compose = createComposeRule()

    private fun aSettingIsReadWhole(skin: UiSkin) {
        val words = listOf("Hold the power button", "Make this the assistant of the phone")
        compose.setContent {
            ModemadeTheme(skin, ThemeMode.Light, false) { AppListRow(words[0], subtitle = words[1], trailing = { AppButton("Set up", {}, kind = ButtonKind.Secondary) }) }
        }
        for (text in words) {
            val drawn = mutableListOf<TextLayoutResult>()
            compose.onNodeWithText(text, useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(drawn) }
            drawn.single().run { assertFalse("$text: $lineCount lines, $size, tall $didOverflowHeight, wide $didOverflowWidth", hasVisualOverflow) }
        }
    }

    @Test fun onPixel() = aSettingIsReadWhole(MaterialSkin)
    @Test fun onNothing() = aSettingIsReadWhole(NothingSkin)
    @Test fun onOneUi() = aSettingIsReadWhole(OneUiSkin)
}
