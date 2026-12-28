package com.gregmking.modemade.showcase

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The production session host with the controlled frame clock/window used by the render suites. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class FixtureHostSessionTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun settle() { rule.mainClock.advanceTimeBy(450L); rule.waitForIdle() }
    private fun back() { rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }; settle() }
    private fun select(label: String) {
        rule.onNodeWithText(label).assertIsDisplayed().performClick()
        settle()
    }

    @Test fun leavingMusicFixtureResetsItsExistingSessionAndReentryCreatesDefaults() {
        val models = ShowcaseFixtureModels()
        rule.mainClock.autoAdvance = false
        rule.setContent { ShowcaseSessionContent(models, initialDynamicColor = false) }
        settle()
        select("Modemade Music")
        rule.onNodeWithText("Field Notes").assertIsDisplayed()
        lateinit var original: MusicState
        rule.runOnIdle {
            original = requireNotNull(models.musicState)
            original.current = 5
            original.queue.clear()
            original.queue.addAll(listOf(4, 3))
            original.open(MusicRoute.Album(0))
        }
        settle()
        back()
        rule.runOnIdle {
            assertSame(original, models.musicState)
            assertEquals(null, original.route)
            assertEquals(5, original.current)
            assertEquals(listOf(4, 3), original.queue.toList())
        }
        // Exercise the explicit deliberate-exit action. Root Back can interact with
        // the independently mounted Material search overlay; route Back is tested above.
        rule.runOnIdle { original.playing = false; original.open(MusicRoute.Settings) }
        settle()
        rule.mainClock.autoAdvance = true
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Back to Modemade showcase"))
        rule.onNodeWithText("Back to Modemade showcase").assertIsDisplayed().performClick()
        rule.mainClock.autoAdvance = false
        settle()
        rule.runOnIdle { assertNull(models.musicState) }
        rule.onNodeWithText("Modemade Music").assertIsDisplayed()
        select("Modemade Music")
        rule.onNodeWithText("Field Notes").assertIsDisplayed()
        rule.runOnIdle {
            val reset = requireNotNull(models.musicState)
            assertNotSame(original, reset)
            assertEquals(1, reset.current)
            assertEquals(null, reset.route)
        }
    }

    @Test fun leavingPodcastFixtureResetsItsExistingSessionAndReentryCreatesDefaults() {
        val models = ShowcaseFixtureModels()
        rule.mainClock.autoAdvance = false
        rule.setContent { ShowcaseSessionContent(models, initialDynamicColor = false) }
        settle()
        select("Modemade Podcasts")
        rule.onNodeWithText("Paper Trail").assertIsDisplayed()
        lateinit var original: PodcastFixtureState
        rule.runOnIdle {
            original = requireNotNull(models.podcastState)
            original.play(3)
            original.queue.clear()
            original.queue.addAll(listOf(2, 4))
            original.show(0)
        }
        settle()
        back()
        rule.runOnIdle {
            assertSame(original, models.podcastState)
            assertEquals(null, original.page)
            assertEquals(3, original.current)
            assertEquals(listOf(2, 4), original.queue.toList())
        }
        back(); back()
        rule.onNodeWithText("Modemade Podcasts").assertIsDisplayed()
        rule.runOnIdle { assertNull(models.podcastState) }
        select("Modemade Podcasts")
        rule.onNodeWithText("Paper Trail").assertIsDisplayed()
        rule.runOnIdle {
            val reset = requireNotNull(models.podcastState)
            assertNotSame(original, reset)
            assertEquals(0, reset.current)
            assertEquals(null, reset.page)
        }
    }
}
