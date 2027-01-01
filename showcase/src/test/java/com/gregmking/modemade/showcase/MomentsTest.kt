package com.gregmking.modemade.showcase

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/** What every skin owes the apps beyond painting: decisions, patterns, covers and pages. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
open class MomentsTest {
    @get:Rule val rule = createComposeRule()
    open val skin: UiSkin = MaterialSkin

    private fun show(content: UiSlot) = rule.setContent { ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false, content = content) }

    @Test fun everyEventCanBeFelt() = UiHaptic.entries.forEach { event ->
        val beats = skin.haptics(event)
        assertTrue("$event is silent", beats.isNotEmpty())
        assertEquals("$event starts late", 0L, beats.first().after)
        assertEquals("$event is out of order", beats.sortedBy { it.after }, beats)
    }

    @Test fun playAndPauseFeelDifferent() = assertNotEquals(skin.haptics(UiHaptic.Play), skin.haptics(UiHaptic.Pause))

    @Test fun aTitleAlwaysGetsTheSameCoverAndTitlesDiffer() {
        val titles = listOf("The Quarry", "Low Orbit", "Odd Jobs", "The Quarry")
        show { androidx.compose.foundation.layout.Row { titles.forEachIndexed { i, t -> AppMadeUpCover(t, Modifier.size(64.dp).testTag("c$i")) } } }
        val pixels = titles.indices.map { i ->
            rule.onNodeWithTag("c$i").captureToImage().asAndroidBitmap().let { b -> IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }.toList() }
        }
        // A fade from one color to another is dithered by where it is on the screen, which moves a pixel by a shade.
        fun same(a: List<Int>, b: List<Int>) = a.size == b.size && a.indices.all { i -> listOf(0, 8, 16).all { abs((a[i] shr it and 255) - (b[i] shr it and 255)) <= 2 } }
        assertTrue(same(pixels[0], pixels[3]))
        for ((a, b) in listOf(0 to 1, 0 to 2, 1 to 2)) assertFalse(same(pixels[a], pixels[b]))
    }

    @Test fun likingSaysWhatItDoesAndWhetherItIsOn() {
        var liked by mutableStateOf(false)
        show { AppLikeButton(liked, if (liked) "Unlike" else "Like", { liked = !liked }) }
        rule.onNodeWithContentDescription("Like").performClick()
        rule.onNodeWithContentDescription("Unlike").assertExists()
        assertTrue(liked)
    }

    @Test fun playerActionsKeepTheirNameStateAndClick() {
        var clicks = 0
        show { AppPlayerActions(listOf(PlayerAction("Shuffle is on", UiSymbol.Shuffle, { clicks++ }, checked = true, value = "On", name = "Shuffle"),
            PlayerAction("Lyrics", UiSymbol.Lyrics, {})), Modifier.width(342.dp)) }
        rule.onNodeWithContentDescription("Shuffle is on").assertIsOn().performClick()
        rule.onNodeWithContentDescription("Lyrics").assertIsDisplayed()
        assertEquals(1, clicks)
    }

    @Test fun passingAChapterFeelsStrongerThanAStep() {
        val felt = mutableListOf<UiHaptic>()
        rule.setContent {
            ProvideUiHaptics({ felt += it }) {
                ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                    AppSeekBar({ 0.3f }, "Position", {}, chapters = listOf(SeekChapter(0f, "One"), SeekChapter(0.5f, "Two")))
                }
            }
        }
        rule.onNodeWithContentDescription("Position").performTouchInput {
            down(Offset(width * 0.3f, center.y)); moveTo(Offset(width * 0.45f, center.y)); moveTo(Offset(width * 0.7f, center.y)); up()
        }
        assertTrue("$felt", UiHaptic.Chapter in felt)
        assertTrue("$felt", UiHaptic.ScrubTick in felt)
    }

    @Test fun pagesArriveAndTheOldOneLeaves() {
        var page by mutableStateOf("list")
        show { AppPages(page, { from, _ -> if (from == "list") PageMove.Open else PageMove.Close }, Modifier.fillMaxSize()) { AppText(it) } }
        rule.onNodeWithText("list").assertIsDisplayed()
        rule.runOnIdle { page = "album" }
        rule.waitForIdle()
        rule.onNodeWithText("album").assertIsDisplayed()
        rule.onNodeWithText("list").assertDoesNotExist()
        rule.runOnIdle { page = "list" }
        rule.waitForIdle()
        rule.onNodeWithText("list").assertIsDisplayed()
    }

    @Test fun aLongListHasAnIndexThatJumps() {
        var at = 0
        show { AppFastScroll("Artists by letter", List(52) { ('A' + it / 2).toString() }, { at }, { at = it }) { Box(Modifier.fillMaxSize()) } }
        rule.onNodeWithContentDescription("Artists by letter").performTouchInput { down(Offset(center.x, 4f)); moveTo(Offset(center.x, height * 0.5f)); up() }
        rule.runOnIdle { assertTrue("at $at", at in 24..28) }
    }

    @Test fun playPlaysTheSkinsPattern() {
        val felt = mutableListOf<HapticFeedbackType>()
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides object : HapticFeedback {
                override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) { felt += hapticFeedbackType }
            }) { ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) { AppTransport(false, "Play", {}) } }
        }
        rule.onNodeWithContentDescription("Play").performClick()
        rule.mainClock.advanceTimeBy(300)
        rule.runOnIdle { assertEquals(skin.haptics(UiHaptic.Play).map { it.type }, felt) }
    }

    @Test fun aThemeIsChosenFromItsPicture() {
        var mode by mutableStateOf(ThemeMode.System)
        show { AppThemePreview(mode, { mode = it }, listOf("System", "Light", "Dark")) }
        rule.onNodeWithText("System").assertIsSelected()
        rule.onNodeWithText("Dark").performClick().assertIsSelected()
        rule.runOnIdle { assertEquals(ThemeMode.Dark, mode) }
    }

    @Test fun theAppsCardIsReadAsOne() {
        show { AppAboutCard("Modemade Music", "1.0", {}, summary = "128 songs") }
        rule.onNode(hasText("Modemade Music") and hasText("1.0") and hasText("128 songs")).assertIsDisplayed()
    }

    @Test fun theVersionStaysInSightWithLargeText() {
        show {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                Box(Modifier.width(320.dp)) { AppAboutCard("Modemade Podcasts", "1.0.12", {}, summary = "12 shows") }
            }
        }
        rule.onNodeWithText("1.0.12", useUnmergedTree = true).assertIsDisplayed().assertWidthIsAtLeast(40.dp)
    }

    @Test fun aChartIsOnePictureWithWordsUnderTheirColumns() {
        val days = listOf("Mon", "Tue", "Wed")
        show { AppStatsChart(listOf(2, 0, 8), 2, days.mapIndexed(::ChartLabel), "Most on Wednesday", Modifier.width(300.dp)) }
        rule.onNodeWithContentDescription("Most on Wednesday").assertIsDisplayed()
        rule.onNodeWithText("Mon").assertDoesNotExist()
    }

    @Test fun chartWordsStandUnderTheirColumnsAndInsideTheChart() {
        show {
            Box(Modifier.width(300.dp)) {
                ChartLabels(listOf(ChartLabel(0, "first"), ChartLabel(1, "middle"), ChartLabel(2, "last")), 3) { Box(Modifier.size(20.dp).testTag(it.text)) }
            }
        }
        rule.onNodeWithTag("first").assertLeftPositionInRootIsEqualTo(40.dp)
        rule.onNodeWithTag("middle").assertLeftPositionInRootIsEqualTo(140.dp)
        rule.onNodeWithTag("last").assertLeftPositionInRootIsEqualTo(240.dp)
    }

    @Test fun everyEmptyPageHasItsWordsAndItsButton() {
        var tapped = 0
        var scene by mutableStateOf(EmptyScene.entries.first())
        show { AppEmptyPage("Nothing yet", "Add something to begin.", LabeledAction("Add", { tapped++ }), scene) }
        EmptyScene.entries.forEach {
            scene = it
            rule.onNodeWithText("Nothing yet").assertIsDisplayed()
            rule.onNodeWithText("Add").performClick()
        }
        rule.runOnIdle { assertEquals(EmptyScene.entries.size, tapped) }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class NothingMomentsTest : MomentsTest() {
    override val skin: UiSkin = NothingSkin

    @Test fun onlyTheTickForNowIsRed() {
        lateinit var colors: UiColors
        rule.setContent { ModemadeTheme(NothingSkin, ThemeMode.Light, dynamicColor = false) { colors = Modemade.tokens.colors } }
        rule.runOnIdle { assertNotEquals(colors.now, colors.accent); assertEquals(colors.onPage, colors.accent) }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class OneUiMomentsTest : MomentsTest() {
    override val skin: UiSkin = OneUiSkin
}
