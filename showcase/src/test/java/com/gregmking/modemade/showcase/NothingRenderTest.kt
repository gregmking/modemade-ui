package com.gregmking.modemade.showcase

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.IntRect
import com.gregmking.modemade.design.api.PaneWindow
import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.gregmking.modemade.design.api.AppSeekBar
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.nothing.NothingSkin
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
class NothingRenderTest {
    @get:Rule val rule = createComposeRule()

    private fun settle() {
        // Playing fixtures have real time-based visual animation; no unbounded auto-advance.
        rule.mainClock.advanceTimeBy(450L)
        rule.waitForIdle()
    }

    @Test
    fun compactLightMusicFromActualHost() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ShowcaseHost(music = { exit, look -> MusicFixture(exit, look) }, podcasts = { exit, look -> PodcastsFixture(exit, look) }, initialDynamicColor = false, initialSkin = ShowcaseSkin.Nothing) }
        settle()
        capture("nothing-fixture-selector-light")
        rule.onNodeWithText("Modemade Music").performClick()
        settle()
        rule.onNodeWithText("Field Notes").assertIsDisplayed()
        capture("nothing-music-albums-light")
        rule.onNodeWithText("Field Notes").performClick()
        settle()
        capture("nothing-music-album-detail-light")
        rule.onNodeWithClickLabel("Open Now Playing for Lanternlight").performClick()
        settle()
        rule.onNodeWithContentDescription("Seek playback").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        rule.onNodeWithContentDescription("Pause").assertIsDisplayed()
        capture("nothing-music-player-light-playing")
        rule.onNodeWithContentDescription("Pause").performClick()
        settle()
        rule.onNodeWithContentDescription("Play").assertIsDisplayed()
        capture("nothing-music-player-light-paused")
    }

    @Test
    fun compactDarkPodcastsFromActualHost() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ShowcaseHost(music = { exit, look -> MusicFixture(exit, look) }, podcasts = { exit, look -> PodcastsFixture(exit, look) }, initialDynamicColor = false, initialSkin = ShowcaseSkin.Nothing) }
        settle()
        rule.onNodeWithText("Dark").performClick()
        settle()
        rule.onNodeWithText("Modemade Podcasts").performClick()
        settle()
        rule.onNodeWithText("Paper Trail").assertIsDisplayed()
        capture("nothing-podcasts-shows-dark")
        rule.onNodeWithText("Paper Trail").performClick()
        settle()
        // The episode row, not the separately mounted mini-player, must be visible at normal phone size.
        rule.onNode(hasText("The keeper’s logbooks") and hasText("Today")).assertIsDisplayed()
        capture("nothing-podcasts-show-detail-dark")
        rule.onNodeWithClickLabel("Open Now Playing for The keeper’s logbooks").performClick()
        settle()
        rule.onNodeWithContentDescription("Seek through episode").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        capture("nothing-podcasts-player-dark")
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp-land-notnight-mdpi")
    fun expandedMusicUsesAdaptiveChromeAndPlayer() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ModemadeTheme(NothingSkin, ThemeMode.Dark, dynamicColor = false) { MusicFixture({}, ShowcaseSkin.Nothing) } }
        settle()
        capture("nothing-music-albums-expanded-dark")
        rule.onNodeWithClickLabel("Open Now Playing for Lanternlight").performClick()
        settle()
        rule.onNodeWithContentDescription("Seek playback").assertIsDisplayed()
        capture("nothing-music-player-expanded-dark")
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp-land-notnight-mdpi")
    fun expandedPodcastsUsesAdaptiveChromeAndPlayer() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ModemadeTheme(NothingSkin, ThemeMode.Light, dynamicColor = false) { PodcastsFixture({}, ShowcaseSkin.Nothing) } }
        settle()
        capture("nothing-podcasts-shows-expanded-light")
        rule.onNodeWithClickLabel("Open Now Playing for The keeper’s logbooks").performClick()
        settle()
        rule.onNodeWithContentDescription("Seek through episode").assertIsDisplayed()
        capture("nothing-podcasts-player-expanded-light")
    }

    @Test
    fun largeTextActualPodcastsPlayer() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.5f)) {
                ModemadeTheme(NothingSkin, ThemeMode.Light, dynamicColor = false) { PodcastsFixture({}, ShowcaseSkin.Nothing) }
            }
        }
        settle()
        capture("nothing-podcasts-shows-large-text")
        rule.onNodeWithClickLabel("Open Now Playing for The keeper’s logbooks").performClick()
        settle()
        capture("nothing-podcasts-player-large-text")
    }

    @Test
    fun largeTextActualMusicPlayer() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.5f)) {
                ModemadeTheme(NothingSkin, ThemeMode.Dark, dynamicColor = false) { MusicFixture({}, ShowcaseSkin.Nothing) }
            }
        }
        settle()
        capture("nothing-music-albums-large-text")
        rule.onNodeWithClickLabel("Open Now Playing for Lanternlight").performClick()
        settle()
        capture("nothing-music-player-large-text")
        rule.onNodeWithContentDescription("Seek playback").performScrollTo()
        settle()
        rule.onNodeWithContentDescription("Seek playback").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        capture("nothing-music-controls-large-text")
    }

    @Test
    fun unavailableSeekStillShowsThePosition() {
        rule.setContent {
            ModemadeTheme(NothingSkin, ThemeMode.Light, dynamicColor = false) {
                AppSeekBar({ 0.5f }, "Waiting for audio", {}, enabled = false)
            }
        }
        val bar = rule.onNodeWithContentDescription("Waiting for audio").captureToImage().asAndroidBitmap()
        // The darkest pixel on each side is the middle of one of its dots.
        fun dot(from: Int, to: Int) = (from until to).flatMap { x -> (0 until bar.height).map { y -> bar.getPixel(x, y) } }.minBy { ColorUtils.calculateLuminance(it) }
        val played = dot(0, bar.width / 3)
        val remaining = dot(bar.width * 2 / 3, bar.width)
        assertTrue("played and remaining track look the same", ColorUtils.calculateContrast(played, remaining) >= 3.0)
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp-land-notnight-mdpi")
    fun separatingFoldKeepsPlayingItemInTheUsablePane() {
        rule.mainClock.autoAdvance = false
        val fold = mutableStateOf<IntRect?>(null)
        rule.setContent {
            ModemadeTheme(NothingSkin, ThemeMode.Light, dynamicColor = false) {
                PaneWindow(fold.value) { MusicFixture({}, ShowcaseSkin.Nothing) }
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
            capture("nothing-music-" + if (bounds == null) "unfolded" else "folded")
        }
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
