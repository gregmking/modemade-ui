package com.gregmking.modemade.showcase

import android.app.Application
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppListRow
import com.gregmking.modemade.design.api.AppSeekBar
import com.gregmking.modemade.design.api.AppSegmented
import com.gregmking.modemade.design.api.AppSlider
import com.gregmking.modemade.design.api.AppToggle
import com.gregmking.modemade.design.api.AppTransport
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import com.gregmking.modemade.design.api.UiSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
open class ComponentContractTest {
    protected open val skin: UiSkin = MaterialSkin
    @get:Rule val rule = createComposeRule()

    @Test
    fun seekCommitsOnlyOnReleaseAndAccessibilityActionAndNotOnCancel() {
        var progress by mutableStateOf<Float?>(0.25f)
        val commits = mutableListOf<Float>()
        val previews = mutableListOf<Float?>()
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppSeekBar(position = { progress }, label = "Seek demo", onCommit = {
                    commits += it
                    progress = it
                }, positionLabel = { "Preview ${(it * 100).roundToInt()}" }, onPreviewChange = { previews += it })
            }
        }
        val seek = rule.onNodeWithContentDescription("Seek demo")
        seek.assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        seek.performTouchInput {
            down(Offset(width * 0.2f, center.y))
            moveTo(Offset(width * 0.75f, center.y))
        }
        var preview = 0f
        rule.runOnIdle { assertTrue(commits.isEmpty()); preview = previews.last()!! }
        seek.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Preview ${(preview * 100).roundToInt()}"))
        seek.performTouchInput { cancel() }
        rule.runOnIdle { assertTrue(commits.isEmpty()); assertNull(previews.last()) }
        seek.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Preview 25"))

        seek.performTouchInput {
            down(Offset(width * 0.2f, center.y))
            moveTo(Offset(width * 0.55f, center.y))
            moveTo(Offset(width * 0.8f, center.y))
            up()
        }
        rule.runOnIdle {
            assertEquals(1, commits.size)
            assertTrue(commits.single() > 0.7f)
            assertNull(previews.last())
        }
        seek.performSemanticsAction(SemanticsActions.SetProgress) { it(0.4f) }
        rule.runOnIdle {
            assertEquals(2, commits.size)
            assertEquals(0.4f, commits.last(), 0.001f)
        }
        seek.performSemanticsAction(SemanticsActions.RequestFocus)
        seek.assertIsFocused()
        seek.performKeyInput { keyDown(Key.DirectionRight); keyUp(Key.DirectionRight) }
        rule.runOnIdle {
            assertEquals(3, commits.size)
            assertEquals(0.45f, commits.last(), 0.001f)
            progress = null
        }
        seek.assertIsNotEnabled()
    }

    @Test
    fun sliderIgnoresAScrollThatStartsOnIt() {
        val changes = mutableListOf<Float>()
        lateinit var scroll: ScrollState
        rule.setContent {
            scroll = rememberScrollState()
            var value by remember { mutableStateOf(0.2f) }
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                Column(Modifier.height(300.dp).verticalScroll(scroll)) {
                    Spacer(Modifier.height(200.dp))
                    AppSlider(value, "Live volume", { changes += it; value = it })
                    Spacer(Modifier.height(800.dp))
                }
            }
        }
        val slider = rule.onNodeWithContentDescription("Live volume")
        slider.performTouchInput {
            down(Offset(width * 0.95f, center.y))
            repeat(6) { moveBy(Offset(0f, -30f)) }
            up()
        }
        rule.runOnIdle {
            assertTrue("the page should have scrolled", scroll.value > 0)
            assertTrue("a scroll changed the slider: $changes", changes.isEmpty())
        }
        slider.performTouchInput {
            down(Offset(width * 0.2f, center.y))
            repeat(6) { moveBy(Offset(width * 0.1f, 0f)) }
            up()
        }
        rule.runOnIdle { assertTrue(changes.last() > 0.6f) }
    }

    @Test
    fun changingMediaIdentityDuringDragCancelsOldSession() {
        var identity by mutableStateOf("first")
        val commits = mutableListOf<String>()
        val previews = mutableListOf<Float?>()
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                val current = identity
                AppSeekBar({ 0.3f }, "Identity seek", { commits += current },
                    interactionKey = current, onPreviewChange = { previews += it })
            }
        }
        val seek = rule.onNodeWithContentDescription("Identity seek")
        seek.performTouchInput {
            down(Offset(width * 0.2f, center.y))
            moveTo(Offset(width * 0.7f, center.y))
        }
        rule.runOnIdle {
            assertTrue(previews.last() != null)
            identity = "second"
        }
        rule.waitForIdle()
        seek.performTouchInput { up() }
        rule.runOnIdle {
            assertTrue(commits.isEmpty())
            assertNull(previews.last())
        }
        seek.performTouchInput {
            down(Offset(width * 0.6f, center.y))
            up()
        }
        rule.runOnIdle { assertEquals(listOf("second"), commits) }
    }

    @Test
    fun rtlTimelineStillAdvancesLeftToRight() {
        var committed = -1f
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                    AppSeekBar({ 0.1f }, "RTL seek", { committed = it })
                }
            }
        }
        rule.onNodeWithContentDescription("RTL seek").performTouchInput {
            down(Offset(width * 0.78f, center.y))
            up()
        }
        rule.runOnIdle { assertTrue(committed > 0.7f) }
    }

    @Test
    fun rowAndTrailingActionHaveIndependentSemanticsAndCallbacks() {
        var rows = 0
        var trailing = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                Column {
                    AppListRow("Not clickable")
                    AppListRow("Open item", stateDescription = "Playing", onClick = { rows++ },
                        trailing = { AppButton("Like", { trailing++ }) })
                }
            }
        }
        rule.onNodeWithText("Not clickable").assertHasNoClickAction()
        rule.onNodeWithText("Open item").assertHasClickAction().performClick()
        rule.onNodeWithText("Like").assertHasClickAction().performClick()
        rule.runOnIdle {
            assertEquals(1, rows)
            assertEquals(1, trailing)
        }
    }

    @Test
    fun controlsExposeSelectedAndDisabledStateAndMinimumSize() {
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Dark, dynamicColor = false) {
                Column {
                    AppToggle("On option", true, {})
                    AppButton("Unavailable", {}, enabled = false)
                    AppSegmented(listOf("One", "Two"), 1, {})
                    AppTransport(false, "Play item", {}, before = LabeledAction("Previous item", {}, false),
                        after = LabeledAction("Next item", {}))
                }
            }
        }
        rule.onNodeWithText("On option").assertIsOn()
        rule.onNodeWithText("Unavailable").assertIsNotEnabled()
        rule.onNodeWithText("Two").assertIsSelected()
        rule.onNodeWithContentDescription("Previous item").assertIsNotEnabled()
        for (label in listOf("Play item", "Previous item", "Next item")) {
            rule.onNodeWithContentDescription(label).assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        }
    }

    @Test
    fun showcaseNavigationSelectionAndSimulatedPlayback() {
        rule.setContent { ShowcaseContent(look = showcaseSkin(skin)) }
        rule.onNodeWithText("Library").assertIsSelected()
        rule.onNodeWithText("Northbound").performClick()
        rule.onNodeWithClickLabel("Open player for Northbound").performClick()
        rule.onNodeWithText("Player").assertIsSelected()
        rule.onNodeWithText("Northbound").assertIsDisplayed()
        rule.onNodeWithContentDescription("Pause").performClick()
        rule.onNodeWithContentDescription("Play").assertIsDisplayed()
        rule.onNodeWithText("Components").performClick()
        rule.onNodeWithText("Component catalog").assertIsDisplayed()
        rule.onNodeWithText("Dark").performClick()
        rule.onNodeWithText("Dark").assertIsSelected()
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
class NothingComponentContractTest: ComponentContractTest() {
    override val skin:UiSkin=NothingSkin
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
class OneUiComponentContractTest : ComponentContractTest() {
    override val skin: UiSkin = OneUiSkin
}
