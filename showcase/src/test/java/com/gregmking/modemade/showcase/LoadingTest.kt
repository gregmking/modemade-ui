package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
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
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** When a wait shows, how long it stays, where it stands and what it says, the same in every skin. The captures are compared with showcase/approved-renders. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
open class LoadingTest {
    @get:Rule val rule = createComposeRule()
    open val skin: UiSkin = MaterialSkin
    open val name = "pixel"

    private fun show(mode: ThemeMode = ThemeMode.Light, fontScale: Float = 1f, content: UiSlot) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                ModemadeTheme(skin, mode, dynamicColor = false) { AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page, content = content) }
            }
        }
    }

    private fun after(ms: Long) { rule.mainClock.advanceTimeBy(ms); rule.waitForIdle() }

    /** With the clock standing still, a change is only heard of once the main thread has had its turn. */
    private fun change(what: () -> Unit) { rule.runOnIdle(what); rule.waitForIdle() }

    @Composable private fun Page(value: String?) = AppLoadable(value, loading = { AppLoadingPage("Loading") }) { AppText(it) }

    @Test fun aShortWaitShowsNothing() {
        var value by mutableStateOf<String?>(null)
        show { Page(value) }
        after(200)
        rule.onNodeWithText("Loading").assertDoesNotExist()
        change { value = "Songs" }
        after(600)
        rule.onNodeWithText("Songs").assertExists()
        rule.onNodeWithText("Loading").assertDoesNotExist()
    }

    @Test fun aWaitThatWasShownStaysLongEnoughToRead() {
        var value by mutableStateOf<String?>(null)
        show { Page(value) }
        after(400)
        rule.onNodeWithText("Loading").assertExists()
        change { value = "Songs" }
        after(200)
        rule.onNodeWithText("Loading").assertExists()
        rule.onNodeWithText("Songs").assertDoesNotExist()
        after(1000)
        rule.onNodeWithText("Songs").assertExists()
        rule.onNodeWithText("Loading").assertDoesNotExist()
    }

    @Test fun whatIsThereAlreadyShowsAtOnce() {
        show { Page("Songs") }
        rule.onNodeWithText("Songs").assertExists()
    }

    @Test fun whatWasThereStaysThroughAShortWait() {
        var value by mutableStateOf<String?>("Songs")
        show { Page(value) }
        change { value = null }
        after(200)
        rule.onNodeWithText("Songs").assertExists()
        change { value = "Albums" }
        after(600)
        rule.onNodeWithText("Albums").assertExists()
        rule.onNodeWithText("Loading").assertDoesNotExist()
    }

    @Test fun aPageStandsInTheMiddleOfWhatCanBeSeen() {
        show {
            CompositionLocalProvider(LocalPageTop provides 100.dp, LocalDockPadding provides 200.dp) {
                AppLoadingPage("Loading", detail = "3 of 4", progress = { 0.75f }, wait = false)
            }
        }
        after(100)
        val density = rule.density.density
        val root = rule.onRoot().fetchSemanticsNode().boundsInRoot
        val picture = rule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.75f, 0f..1f))).fetchSemanticsNode().boundsInRoot
        val count = rule.onNodeWithText("3 of 4").fetchSemanticsNode().boundsInRoot
        val middle = (100 * density + root.height - 200 * density) / 2
        assertEquals(middle, (picture.top + count.bottom) / 2, 2 * density)
        assertEquals(root.width / 2, picture.center.x, 2f)
    }

    @Test fun aScreenReaderHearsTheStageAndNotEveryCount() {
        show { AppLoadingPage("Finding your music", detail = "3 of 4", progress = { 0.75f }, wait = false) }
        after(100)
        val live = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)
        assertTrue(live.matches(rule.onNodeWithText("Finding your music").fetchSemanticsNode()))
        assertTrue(!live.matches(rule.onNodeWithText("3 of 4").fetchSemanticsNode()))
    }

    @Test fun aMarkAloneSaysWhatItIsFor() {
        show { AppBusyMark(label = "Downloading", progress = { 0.5f }) }
        val node = rule.onNodeWithContentDescription("Downloading").fetchSemanticsNode()
        assertEquals(ProgressBarRangeInfo(0.5f, 0f..1f), node.config[SemanticsProperties.ProgressBarRangeInfo])
    }

    @Test fun shortPage() {
        show { AppLoadingPage("Opening your library", wait = false) }
        after(450)
        capture("loading-page-light")
    }

    @Test fun measuredPageInTheDark() {
        show(ThemeMode.Dark) { AppLoadingPage("Finding your music…", detail = "1,240 of 2,000 songs", progress = { 0.62f }, wait = false) }
        after(450)
        capture("loading-measured-dark")
    }

    @Test fun measuredPageWithLargeText() {
        show(fontScale = 2f) { AppLoadingPage("Finding your shows…", detail = "22 of 38 shows", progress = { 0.58f }, scene = EmptyScene.Shows, wait = false) }
        after(450)
        capture("loading-measured-large-text")
    }

    @Test fun smallPieces() {
        show { Box { LoadingExamples() } }
        after(450)
        capture("loading-pieces-light")
    }

    private fun capture(screen: String) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val output = File(requireNotNull(System.getProperty("showcase.renderDir")), "$name-$screen.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class NothingLoadingTest : LoadingTest() {
    override val skin: UiSkin = NothingSkin
    override val name = "nothing"
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class OneUiLoadingTest : LoadingTest() {
    override val skin: UiSkin = OneUiSkin
    override val name = "oneui"
}
