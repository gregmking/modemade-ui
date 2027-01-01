package com.gregmking.modemade.showcase

import android.app.Application
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppSymbol
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppIconButton
import com.gregmking.modemade.design.api.AppMessageBar
import com.gregmking.modemade.design.api.AppOptionRow
import com.gregmking.modemade.design.api.AppPage
import com.gregmking.modemade.design.api.AppRowGroup
import com.gregmking.modemade.design.api.AppSteps
import com.gregmking.modemade.design.api.AppText
import com.gregmking.modemade.design.api.AppTextField
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.LocalUiMessages
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiMessage
import com.gregmking.modemade.design.api.UiMessageTimeout
import com.gregmking.modemade.design.api.UiMessages
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The pieces that pages other than lists are made of, in every skin. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
open class PagePiecesTest {
    protected open val skin: UiSkin = MaterialSkin
    @get:Rule val rule = createComposeRule()

    @Test
    fun aPageGoesBackAndItsFootStaysInReach() = page(low = false)

    @Test
    @Config(qualifiers = "w640dp-h320dp-420dpi")
    fun aPageGoesBackAndItsFootStaysInReachWhenItIsLow() = page(low = true)

    /** On a low screen the foot is the end of the page, so that it leaves room to read. */
    private fun page(low: Boolean) {
        var back = 0
        var foot = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppPage("Title", "Back", { back++ }, above = { AppSteps(2, 4, "Step 2 of 4") }, foot = { AppButton("Go on", { foot++ }) }) {
                    repeat(30) { AppText("Line $it") }
                }
            }
        }
        rule.onNodeWithContentDescription("Step 2 of 4").assertExists()
        rule.onNodeWithContentDescription("Back").performClick()
        rule.onNodeWithText("Line 29").performScrollTo().assertIsDisplayed()
        if (low) rule.onNodeWithText("Go on").performScrollTo()
        rule.onNodeWithText("Go on").assertIsDisplayed().performClick()
        rule.runOnIdle { assertEquals(1, back); assertEquals(1, foot) }
    }

    @Test
    fun oneOptionIsChosen() {
        var chosen by mutableIntStateOf(0)
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppRowGroup(
                    { AppOptionRow("Smart", "Tidies up", chosen == 0, { chosen = 0 }, it) },
                    null,
                    { AppOptionRow("Exact", "Word for word", chosen == 1, { chosen = 1 }, it) },
                )
            }
        }
        rule.onNode(hasText("Smart") and hasClickAction()).assertIsSelected()
        rule.onNode(hasText("Exact") and hasClickAction()).assertHeightIsAtLeast(48.dp).performClick()
        rule.onNode(hasText("Exact") and hasClickAction()).assertIsSelected()
    }

    @Test
    fun aButtonWithAnIconSaysOnlyItsLabel() {
        var taps = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) { AppButton("Following", { taps++ }, kind = ButtonKind.Secondary, icon = { AppSymbol(UiSymbol.Check) }) }
        }
        rule.onNode(hasText("Following") and hasClickAction()).assertHeightIsAtLeast(36.dp).performClick()
        rule.runOnIdle { assertTrue(taps == 1) }
    }

    @Test
    fun anIconButtonIsAToggleOnlyWhenItHasAState() {
        var on by mutableStateOf<Boolean?>(null)
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) { AppIconButton(UiSymbol.Copy, "Copy", { on = true }, selected = on) }
        }
        val button = rule.onNodeWithContentDescription("Copy")
        val touch = button.fetchSemanticsNode().touchBoundsInRoot
        with(rule.density) { assertTrue("$touch", touch.width >= 48.dp.toPx() - 1 && touch.height >= 48.dp.toPx() - 1) }
        button.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ToggleableState)).performClick()
        button.assertIsOn()
    }

    @Test
    fun aFieldSpeaksItsHiddenLabelAndShowsItsPlaceholder() {
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppTextField(rememberTextFieldState(), "Vocabulary", placeholder = "One per line", minLines = 3, maxLines = 5, showLabel = false)
            }
        }
        rule.onNodeWithText("One per line", useUnmergedTree = true).assertExists()
        rule.onNode(hasSetTextAction()).assertHeightIsAtLeast(72.dp)
        rule.onNodeWithContentDescription("Vocabulary").assertExists()
    }

    @Test
    fun aMessageGivesWayToTheNextAndGoesAfterItsAction() {
        val messages = UiMessages()
        var undone = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                CompositionLocalProvider(LocalUiMessages provides messages) {
                    UiMessageTimeout(messages)
                    AppMessageBar("Close")
                }
            }
        }
        rule.runOnIdle { messages.show("Copied") }
        rule.onNodeWithText("Copied").assertIsDisplayed()
        rule.runOnIdle { messages.show(UiMessage("Removed", LabeledAction("Undo", { undone++ }))) }
        rule.onNodeWithText("Copied").assertDoesNotExist()
        rule.onNodeWithText("Undo").performClick()
        rule.runOnIdle { assertEquals(1, undone); assertNull(messages.current) }
    }

    @Test
    fun aMessageGoesByItselfAndOneWithAnActionStaysLonger() {
        val messages = UiMessages()
        rule.mainClock.autoAdvance = false
        rule.setContent { UiMessageTimeout(messages) }
        fun left(message: UiMessage): Boolean {
            rule.runOnUiThread { messages.show(message); Snapshot.sendApplyNotifications() }
            rule.mainClock.advanceTimeBy(6_000)
            return messages.current === message
        }
        assertFalse(left(UiMessage("Copied")))
        assertTrue(left(UiMessage("Removed", LabeledAction("Undo", {}))))
        rule.mainClock.advanceTimeBy(6_000)
        assertNull(messages.current)
    }

    @Test
    fun aMessageIsSwipedAwayToEitherSideButNotByANudge() {
        val messages = UiMessages()
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                CompositionLocalProvider(LocalUiMessages provides messages) { AppMessageBar("Close") }
            }
        }
        rule.runOnIdle { messages.show("Copied") }
        rule.onNodeWithText("Copied").performTouchInput { swipe(center, center + Offset(40.dp.toPx(), 0f), 1_000) }
        rule.waitForIdle()
        rule.onNodeWithText("Copied").assertIsDisplayed()
        // Pulled aside, then flicked back.
        rule.onNodeWithText("Copied").performTouchInput {
            down(center); repeat(10) { moveBy(Offset(20.dp.toPx(), 0f), 30) }; repeat(4) { moveBy(Offset(-25.dp.toPx(), 0f), 16) }; up()
        }
        rule.waitForIdle()
        rule.onNodeWithText("Copied").assertIsDisplayed()
        rule.onNodeWithText("Copied").performTouchInput { swipeRight() }
        rule.runOnIdle { assertNull(messages.current); messages.show("Removed") }
        rule.onNodeWithText("Removed").assertIsDisplayed().performTouchInput { swipeLeft() }
        rule.runOnIdle { assertNull(messages.current) }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
class NothingPagePiecesTest : PagePiecesTest() {
    override val skin: UiSkin = NothingSkin
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
class OneUiPagePiecesTest : PagePiecesTest() {
    override val skin: UiSkin = OneUiSkin
}
