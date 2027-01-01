package com.gregmking.modemade.showcase

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppMiniPlayer
import com.gregmking.modemade.design.api.AppPanel
import com.gregmking.modemade.design.api.AppScaffold
import com.gregmking.modemade.design.api.AppSwitch
import com.gregmking.modemade.design.api.AppSymbol
import com.gregmking.modemade.design.api.AppText
import com.gregmking.modemade.design.api.AppTextField
import com.gregmking.modemade.design.api.LocalDockPadding
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.NavigationLayout
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
open class PanelAndDockTest {
    protected open val skin: UiSkin = MaterialSkin
    /** Pages run behind the dock, rather than ending above it. */
    protected open val behindDock = false
    /** At least this much of the page is under the dock: the tabs too, where they are at the bottom. */
    protected open val dockCovers = 100.dp
    /** The mini player floats over the page beside a rail too. */
    protected open val behindRailDock = false
    /** The panel's handle is a button named by the caller. Pixel's sheet names its own. */
    protected open val namedHandle = false
    @get:Rule val rule = createComposeRule()

    private val tabs = listOf("Library", "Songs").map { NavDestination(it, icon = { AppSymbol(UiSymbol.Grid) }) }

    private fun hasClickLabel(label: String) = SemanticsMatcher("click label $label") { it.config.getOrNull(SemanticsActions.OnClick)?.label == label }

    @Test
    fun theLastRowScrollsClearOfTheDock() {
        var layout by mutableStateOf(NavigationLayout.Bottom)
        var padding = 0.dp
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Dark, dynamicColor = false) {
                AppScaffold("Demo", tabs, 0, {}, navigationLayout = layout, showHeader = false, contentBehindDock = true,
                    accessory = { AppMiniPlayer("Song", null, {}, false, "Play", "Open", {}, {}) }) {
                    padding = LocalDockPadding.current
                    val list = rememberLazyListState()
                    LaunchedEffect(padding) { list.scrollToItem(59) }
                    LazyColumn(Modifier.fillMaxSize(), list, contentPadding = PaddingValues(bottom = padding)) {
                        items(60) { Box(Modifier.fillMaxWidth().height(48.dp).testTag("row$it")) }
                    }
                }
            }
        }
        rule.waitForIdle()
        // Pages that end above the dock need no padding.
        assertEquals(behindDock, padding > dockCovers)
        val row = rule.onNodeWithTag("row59").getUnclippedBoundsInRoot()
        assertTrue(row.bottom <= rule.onNodeWithContentDescription("Play").getUnclippedBoundsInRoot().top)
        // With a rail there may be no dock to scroll clear of.
        rule.runOnIdle { layout = NavigationLayout.Rail }
        rule.waitForIdle()
        assertEquals(behindRailDock, padding > 0.dp)
    }

    @Test
    fun aPanelShowsItsContentAndClosesFromItsHandle() {
        var open by mutableStateOf(true)
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                if (open) AppPanel({ open = false }, "Close panel") { AppText("Choices") }
            }
        }
        rule.onNodeWithText("Choices").assertIsDisplayed()
        if (namedHandle) rule.onAllNodes(hasClickLabel("Close panel"))[0].performSemanticsAction(SemanticsActions.OnClick)
        else rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss))[0].performSemanticsAction(SemanticsActions.Dismiss)
        rule.waitUntil(5_000) { !open }
    }

    @Test
    fun aSecretFieldIsLabelledAndNeverReadBack() {
        val field = TextFieldState()
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) { AppTextField(field, "Password", secret = true, error = "Wrong password") }
        }
        rule.onNodeWithText("Password", substring = true).assertExists()
        rule.onNodeWithText("Wrong password", useUnmergedTree = true).assertExists()
        rule.onNode(hasSetTextAction()).performTextInput("tulip")
        rule.runOnIdle { assertEquals("tulip", field.text.toString()) }
        // Marks it for the screen reader, which then doesn't speak it, and for screen sharing.
        assertTrue(rule.onNode(hasSetTextAction()).fetchSemanticsNode().config.any { (key, value) -> key.name == "IsPasswordObfuscated" && value == true })
    }

    @Test
    fun aSwitchTogglesUnlessItsRowDoes() {
        var on by mutableStateOf(false)
        var mine by mutableStateOf(true)
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppSwitch(on, if (mine) ({ on = it }) else null)
            }
        }
        rule.onNode(isToggleable()).performClick().assertIsOn()
        rule.runOnIdle { mine = false }
        rule.onNode(isToggleable()).assertDoesNotExist()
    }

    @Test
    fun theMiniPlayerStaysWhilePlayCannotBeUsed() {
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppMiniPlayer("Song", null, {}, false, "Play", "Open", {}, {}, toggleEnabled = false)
            }
        }
        rule.onNodeWithText("Song").assertIsDisplayed()
        rule.onNodeWithContentDescription("Play").assertIsNotEnabled()
    }
}

class NothingPanelAndDockTest : PanelAndDockTest() {
    override val skin: UiSkin = NothingSkin
    override val behindDock = true
    override val namedHandle = true
}

class OneUiPanelAndDockTest : PanelAndDockTest() {
    override val skin: UiSkin = OneUiSkin
    override val behindDock = true
    override val dockCovers = 64.dp
    override val behindRailDock = true
    override val namedHandle = true
}
