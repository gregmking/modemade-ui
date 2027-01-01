package com.gregmking.modemade.showcase

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppPage
import com.gregmking.modemade.design.api.AppText
import com.gregmking.modemade.design.api.AppTextField
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h914dp-420dpi")
class FieldAndKeyboardTest {
    @get:Rule val compose = createComposeRule()

    private fun theFieldAndItsNoteShow(skin: UiSkin) {
        var room by mutableStateOf(900.dp)
        compose.setContent {
            ModemadeTheme(skin, ThemeMode.Light, false) {
                Box(Modifier.height(room)) {
                    AppPage("A page", "Back", {}, foot = { AppButton("Continue", {}, Modifier.testTag("foot")) }) {
                        Box(Modifier.size(200.dp))
                        AppTextField(TextFieldState(), "Key", secret = true)
                        AppText("Kept on this phone", Modifier.testTag("note"))
                    }
                }
            }
        }
        compose.onNode(hasSetTextAction()).performClick()
        val off = (300..640 step 20).mapNotNull {
            room = 900.dp
            compose.waitForIdle()
            room = it.dp
            compose.waitForIdle()
            val foot = compose.onNodeWithTag("foot").getUnclippedBoundsInRoot().top
            val field = compose.onNode(hasSetTextAction()).getUnclippedBoundsInRoot()
            val note = compose.onNodeWithTag("note").getUnclippedBoundsInRoot()
            "$it: field ${field.top} to ${field.bottom}, note to ${note.bottom}, foot from $foot".takeIf { note.bottom > foot }
        }
        assertTrue(off.joinToString("\n"), off.isEmpty())
    }

    @Test fun onPixel() = theFieldAndItsNoteShow(MaterialSkin)
    @Test fun onNothing() = theFieldAndItsNoteShow(NothingSkin)
    @Test fun onOneUi() = theFieldAndItsNoteShow(OneUiSkin)
}
