package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppMiniPlayer
import com.gregmking.modemade.design.api.AppPageTop
import com.gregmking.modemade.design.api.AppScaffold
import com.gregmking.modemade.design.api.AppSearchField
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.PaneWindow
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.rememberAppSearchState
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

/** Actual application-like fixture screens on a controlled host frame clock. CI compares them with showcase/approved-renders. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class OneUiRenderTest {
    @get:Rule val rule = createComposeRule()

    private fun settle() {
        // Playing fixtures have real time-based visual animation; no unbounded auto-advance.
        rule.mainClock.advanceTimeBy(450L)
        rule.waitForIdle()
    }

    @Test
    fun compactLightMusicFromActualHost() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ShowcaseHost(music = { exit, look -> MusicFixture(exit, look) }, podcasts = { exit, look -> PodcastsFixture(exit, look) }, initialDynamicColor = false, initialSkin = ShowcaseSkin.OneUi) }
        settle()
        capture("oneui-fixture-selector-light")
        rule.onNodeWithText("Modemade Music").performClick()
        settle()
        rule.onNodeWithText("Field Notes").assertIsDisplayed()
        capture("oneui-music-albums-light")
        rule.onNodeWithText("Field Notes").performClick()
        settle()
        capture("oneui-music-album-detail-light")
        rule.onNodeWithClickLabel("Open Now Playing for Lanternlight").performClick()
        settle()
        rule.onNodeWithContentDescription("Seek playback").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        rule.onNodeWithContentDescription("Pause").assertIsDisplayed()
        capture("oneui-music-player-light-playing")
        rule.onNodeWithContentDescription("Pause").performClick()
        settle()
        rule.onNodeWithContentDescription("Play").assertIsDisplayed()
        capture("oneui-music-player-light-paused")
    }

    @Test
    fun compactDarkPodcastsFromActualHost() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ShowcaseHost(music = { exit, look -> MusicFixture(exit, look) }, podcasts = { exit, look -> PodcastsFixture(exit, look) }, initialDynamicColor = false, initialSkin = ShowcaseSkin.OneUi) }
        settle()
        rule.onNodeWithText("Dark").performClick()
        settle()
        rule.onNodeWithText("Modemade Podcasts").performClick()
        settle()
        rule.onNode(hasText("Paper Trail") and hasText(" new", substring = true)).assertIsDisplayed()
        capture("oneui-podcasts-shows-dark")
        rule.onNode(hasText("Paper Trail") and hasText(" new", substring = true)).performClick()
        settle()
        // The episode row, not the separately mounted mini-player, must be visible at normal phone size.
        rule.onNode(hasText("The keeper’s logbooks") and hasText("Today", substring = true)).assertIsDisplayed()
        capture("oneui-podcasts-show-detail-dark")
        rule.onNodeWithClickLabel("Open Now Playing for The keeper’s logbooks").performClick()
        settle()
        rule.onNodeWithContentDescription("Seek through episode").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        capture("oneui-podcasts-player-dark")
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp-land-notnight-mdpi")
    fun expandedMusicUsesAdaptiveChromeAndPlayer() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ModemadeTheme(OneUiSkin, ThemeMode.Dark, dynamicColor = false) { MusicFixture({}, ShowcaseSkin.OneUi) } }
        settle()
        capture("oneui-music-albums-expanded-dark")
        rule.onNodeWithClickLabel("Open Now Playing for Lanternlight").performClick()
        settle()
        rule.onNodeWithContentDescription("Seek playback").assertIsDisplayed()
        capture("oneui-music-player-expanded-dark")
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp-land-notnight-mdpi")
    fun expandedPodcastsUsesAdaptiveChromeAndPlayer() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) { PodcastsFixture({}, ShowcaseSkin.OneUi) } }
        settle()
        capture("oneui-podcasts-shows-expanded-light")
        rule.onNodeWithClickLabel("Open Now Playing for The keeper’s logbooks").performClick()
        settle()
        rule.onNodeWithContentDescription("Seek through episode").assertIsDisplayed()
        capture("oneui-podcasts-player-expanded-light")
    }

    @Test
    fun largeTextActualPodcastsPlayer() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.5f)) {
                ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) { PodcastsFixture({}, ShowcaseSkin.OneUi) }
            }
        }
        settle()
        capture("oneui-podcasts-shows-large-text")
        rule.onNodeWithClickLabel("Open Now Playing for The keeper’s logbooks").performClick()
        settle()
        capture("oneui-podcasts-player-large-text")
    }

    @Test
    fun largeTextActualMusicPlayer() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.5f)) {
                ModemadeTheme(OneUiSkin, ThemeMode.Dark, dynamicColor = false) { MusicFixture({}, ShowcaseSkin.OneUi) }
            }
        }
        settle()
        capture("oneui-music-albums-large-text")
        rule.onNodeWithClickLabel("Open Now Playing for Lanternlight").performClick()
        settle()
        capture("oneui-music-player-large-text")
        rule.onNodeWithContentDescription("Seek playback").performScrollTo()
        settle()
        rule.onNodeWithContentDescription("Seek playback").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        capture("oneui-music-controls-large-text")
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp-land-notnight-mdpi")
    fun separatingFoldKeepsPlayingItemInTheUsablePane() {
        rule.mainClock.autoAdvance = false
        val fold = mutableStateOf<IntRect?>(null)
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                PaneWindow(fold.value) { MusicFixture({}, ShowcaseSkin.OneUi) }
            }
        }
        settle()
        rule.onNodeWithClickLabel("Open Now Playing for Lanternlight").performClick()
        settle()
        val crease = IntRect(440, 0, 460, 700)
        for (bounds in listOf(crease, null)) {
            rule.runOnIdle { fold.value = bounds }
            settle()
            settle()
            val seek = rule.onNodeWithContentDescription("Seek playback")
            val rect = seek.assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue(if (bounds == null) rect.right > 460 else rect.right <= 440)
            rule.onNodeWithContentDescription("Pause").assertIsDisplayed()
            capture("oneui-music-" + if (bounds == null) "unfolded" else "folded")
        }
    }

    /** The name goes once the page has moved, and the tabs take its place. */
    @Test
    fun tabsFloatOverAScrolledPage() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ModemadeTheme(OneUiSkin, ThemeMode.Dark, dynamicColor = false) { MusicFixture({}, ShowcaseSkin.OneUi) } }
        settle()
        rule.onNodeWithText("Songs").performClick()
        settle()
        val tabs = rule.onNodeWithText("Songs").fetchSemanticsNode().boundsInRoot.top
        rule.onNode(hasScrollToIndexAction()).performTouchInput { swipeUp(durationMillis = 400) }
        settle()
        settle()
        assertTrue(rule.onNodeWithText("Songs").fetchSemanticsNode().boundsInRoot.top < tabs)
        capture("oneui-music-songs-scrolled-dark")
        rule.onNodeWithText("Songs").performClick()
        rule.onNode(hasScrollToIndexAction()).performTouchInput { swipeDown(durationMillis = 400) }
        settle()
        settle()
        assertTrue(rule.onNodeWithText("Songs").fetchSemanticsNode().boundsInRoot.top >= tabs - 1)
    }

    @Test
    fun settingsAndTheirRows() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) { MusicFixture({}, ShowcaseSkin.OneUi) } }
        settle()
        rule.onNodeWithContentDescription("Settings").performClick()
        settle()
        capture("oneui-music-settings-light")
    }

    /** What an album is scrolled by says nothing about the page it was opened from. */
    @Test
    fun theNameIsStillThereAfterAScrolledAlbum() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ModemadeTheme(OneUiSkin, ThemeMode.Dark, dynamicColor = false) { MusicFixture({}, ShowcaseSkin.OneUi) } }
        settle()
        val tabs = rule.onNodeWithText("Songs").fetchSemanticsNode().boundsInRoot.top
        rule.onNodeWithText("Field Notes").performClick()
        settle()
        settle()
        rule.onRoot().performTouchInput { swipeUp(centerY, centerY / 2, 400) }
        settle()
        rule.onNodeWithContentDescription("Back").performClick()
        settle()
        settle()
        assertEquals(tabs, rule.onNodeWithText("Songs").fetchSemanticsNode().boundsInRoot.top, 1f)
    }

    /** More tabs than there is room for, and the last one chosen. */
    @Test
    @Config(qualifiers = "w320dp-h700dp-notnight-mdpi")
    fun theChosenTabIsInSight() {
        val names = listOf("Artists", "Albums", "Songs", "Playlists", "Library")
        var at by mutableIntStateOf(4)
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                AppScaffold("Music", names.map { NavDestination(it, icon = {}) }, at, { at = it }, edgeToEdge = true, showHeader = false) {
                    AppPageTop(header = { AppSearchField(rememberAppSearchState(false), "Search") }) {}
                }
            }
        }
        for (i in listOf(4, 0, 4)) {
            rule.runOnIdle { at = i }
            rule.waitForIdle()
            val tab = rule.onNodeWithText(names[i]).fetchSemanticsNode()
            assertEquals("${names[i]} is cut off", tab.size.width.toFloat(), tab.boundsInRoot.width, 1f)
        }
    }

    /** Between the buttons of the mini player is still the mini player. */
    @Test
    fun tapsStayOnTheMiniPlayer() {
        var behind = 0
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                Box(Modifier.fillMaxSize().clickable { behind++ }) {
                    AppMiniPlayer("Song", null, {}, false, "Play", "Open", {}, {}, Modifier.testTag("mini"))
                }
            }
        }
        rule.onNodeWithTag("mini", useUnmergedTree = true).performTouchInput { click(Offset(width - 3f, centerY)) }
        rule.runOnIdle { assertEquals(0, behind) }
        rule.onRoot().performTouchInput { click(bottomCenter - Offset(0f, 5f)) }
        rule.runOnIdle { assertEquals(1, behind) }
    }

    private fun capture(name: String) {
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
        val output = File(requireNotNull(System.getProperty("showcase.renderDir")), "$name.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
