package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import android.view.View
import android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.gregmking.modemade.design.api.*
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Where search opens, how each step back leaves it, and what it keeps, the same in every skin. The captures are compared with showcase/approved-renders. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
open class SearchTest {
    @get:Rule val rule = createComposeRule()
    open val skin: UiSkin = MaterialSkin
    open val name = "pixel"
    private lateinit var search: AppSearchState
    private var mounted by mutableStateOf(true)
    /** Of the window the search is in. */
    private lateinit var backs: OnBackPressedDispatcher
    private lateinit var searchWindow: View

    private fun show(hasLanding: Boolean, mode: ThemeMode = ThemeMode.Light, results: UiSlot = { AppText("Matches (${search.field.text})") }) = rule.setContent {
        val holder = rememberSaveableStateHolder()
        ModemadeTheme(skin, mode, dynamicColor = false) {
            if (mounted) holder.SaveableStateProvider("search") {
                search = rememberAppSearchState(hasLanding)
                AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
                    Column {
                        AppSearchField(search, "Find media")
                        AppText("The page under it")
                    }
                }
                AppSearchPage(search, "Find media", "Close search", "Clear query", {}, resultCount = 0, landing = {
                    backs = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
                    searchWindow = LocalView.current
                    AppText("Discover")
                }) {
                    backs = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
                    results()
                }
            }
        }
    }

    private fun act(what: () -> Unit) { rule.runOnIdle(what); rule.waitForIdle() }

    @Test fun aLandingPageOpensWithoutTheKeyboard() {
        show(hasLanding = true)
        rule.onNodeWithText("Discover").assertDoesNotExist()
        act { search.open() }
        rule.onNodeWithText("Discover").assertIsDisplayed()
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        // The field over the page is still under the window.
        rule.onNode(hasContentDescription("Find media") and hasAnyAncestor(isDialog())).performClick()
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("north")
        rule.onNodeWithText("Matches (north)").assertIsDisplayed()
        rule.onNodeWithText("Discover").assertDoesNotExist()
    }

    @Test fun backGoesFromResultsToTheLandingPageAndThenOut() {
        show(hasLanding = true)
        act { search.type() }
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("north")
        act { backs.onBackPressed() }
        rule.onNodeWithText("Discover").assertIsDisplayed()
        rule.runOnIdle { assertEquals("", search.field.text.toString()); assertTrue(search.isOpen) }
        act { backs.onBackPressed() }
        rule.onNodeWithText("Discover").assertDoesNotExist()
        rule.runOnIdle { assertFalse(search.isOpen) }
    }

    @Test fun withoutALandingPageBackLeavesAndKeepsWhatWasTyped() {
        show(hasLanding = false)
        act { search.open() }
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("north")
        act { backs.onBackPressed() }
        rule.onNodeWithText("Matches (north)").assertDoesNotExist()
        act { search.open() }
        rule.onNodeWithText("Matches (north)").assertIsDisplayed()
        rule.onNodeWithContentDescription("Clear query").performClick()
        rule.onNodeWithText("Matches ()").assertIsDisplayed()
        rule.onNodeWithContentDescription("Close search").performClick()
        rule.onNodeWithText("Matches ()").assertDoesNotExist()
    }

    @Test fun aPageOpenedFromTheResultsComesBackToThemWithoutTheKeyboard() {
        show(hasLanding = true)
        act { search.type() }
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("north")
        act { search.stepAside() }
        rule.onNodeWithText("Matches (north)").assertDoesNotExist()
        act { search.resume() }
        rule.onNodeWithText("Matches (north)").assertIsDisplayed()
        rule.onNode(hasSetTextAction() and isFocused()).assertDoesNotExist()
        act { search.stepAside() }
        act { search.forget() }
        act { search.open() }
        rule.onNodeWithText("Discover").assertIsDisplayed()
    }

    @Test fun anOpenSearchIsStillThereAfterTheScreenIsMadeAgain() {
        show(hasLanding = true)
        act { search.type() }
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("north")
        act { mounted = false }
        act { mounted = true }
        rule.onNodeWithText("Matches (north)").assertIsDisplayed()
        act { search.close() }
        act { mounted = false }
        act { mounted = true }
        rule.onNodeWithText("Matches (north)").assertDoesNotExist()
        rule.runOnIdle { assertFalse(search.isOpen) }
    }

    @Test fun aSearchLeftWhileAsideStartsAfresh() {
        show(hasLanding = true)
        act { search.type() }
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("north")
        act { search.stepAside() }
        act { search.close() }
        act { search.open() }
        rule.onNodeWithText("Discover").assertIsDisplayed()
        act { search.type() }
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("south")
        act { search.stepAside() }
        act { search.open() }
        rule.onNodeWithText("Discover").assertIsDisplayed()
        rule.runOnIdle { assertEquals("", search.field.text.toString()) }
    }

    @Test fun theFieldKeepsTheKeyboardWhenTheScreenIsMadeAgain() {
        show(hasLanding = true)
        act { search.type() }
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("no")
        act { mounted = false }
        act { mounted = true }
        rule.onNode(hasSetTextAction() and isFocused()).performTextInput("rth")
        // Not after coming back from a page, where nobody was typing.
        act { search.stepAside() }
        act { search.resume() }
        act { mounted = false }
        act { mounted = true }
        rule.onNode(hasSetTextAction()).assertExists()
        rule.onNode(hasSetTextAction() and isFocused()).assertDoesNotExist()
    }

    @Test fun comingBackFindsTheListWhereItWasLeft() {
        lateinit var list: LazyListState
        show(hasLanding = true) {
            list = rememberLazyListState()
            LazyColumn(state = list) { items(100) { AppText("Result $it") } }
        }
        act { search.type() }
        act { runBlocking { list.scrollToItem(40) } }
        act { search.stepAside() }
        act { search.resume() }
        rule.runOnIdle { assertEquals(40, list.firstVisibleItemIndex) }
        // Another search has results of its own.
        act { search.back() }
        act { search.type() }
        rule.runOnIdle { assertEquals(0, list.firstVisibleItemIndex) }
    }

    @Test fun lightSearchHasDarkStatusBarIcons() = statusBarIcons(ThemeMode.Light, dark = true)
    @Test fun darkSearchOnALightPhoneHasLightStatusBarIcons() = statusBarIcons(ThemeMode.Dark, dark = false)
    @Test @Config(qualifiers = "+night") fun lightSearchOnADarkPhoneHasDarkStatusBarIcons() = statusBarIcons(ThemeMode.Light, dark = true)

    private fun statusBarIcons(mode: ThemeMode, dark: Boolean) {
        show(hasLanding = true, mode)
        act { search.open() }
        rule.runOnIdle { assertEquals(dark, searchWindow.windowInsetsController!!.systemBarsAppearance and APPEARANCE_LIGHT_STATUS_BARS != 0) }
    }

    @Test fun nothingFoundLight() = nothingFound(ThemeMode.Light)
    @Test fun nothingFoundDark() = nothingFound(ThemeMode.Dark)

    private fun nothingFound(mode: ThemeMode) {
        var pressed = 0
        show(hasLanding = true, mode) {
            AppNoResults("No shows found", "Check the spelling, or try the name of someone who makes the show.",
                LabeledAction("Browse categories", { pressed++ }), LabeledAction("Add a show by address", { pressed += 10 }))
        }
        act { search.field.edit { append("harbr lites") }; search.show() }
        rule.onNodeWithText("Browse categories").performClick()
        rule.onNodeWithText("Add a show by address").performClick()
        rule.runOnIdle { assertEquals(11, pressed) }
        val bitmap = rule.onNode(isDialog()).captureToImage().asAndroidBitmap()
        val output = File(requireNotNull(System.getProperty("showcase.renderDir")), "$name-search-nothing-found-${mode.name.lowercase()}.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class NothingSearchTest : SearchTest() {
    override val skin: UiSkin = NothingSkin
    override val name = "nothing"
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class OneUiSearchTest : SearchTest() {
    override val skin: UiSkin = OneUiSkin
    override val name = "oneui"
}
