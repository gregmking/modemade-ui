package com.gregmking.modemade.showcase

import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h914dp-notnight-420dpi")
class FixtureRecreationTest {
    // This test exercises the real Activity lifecycle. Its Robolectric window can report
    // fixture semantics outside the displayed bounds; visibility/pixel assertions belong
    // to the separately sized host-render suites.
    @get:Rule val rule = createAndroidComposeRule<ShowcaseActivity>()

    private fun settle() { rule.mainClock.advanceTimeBy(450L); rule.waitForIdle() }
    private fun models() = ViewModelProvider(rule.activity)[ShowcaseFixtureModels::class.java]
    private fun back() { rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }; settle() }
    private fun select(label: String) {
        rule.onNodeWithText(label).assertExists().performSemanticsAction(SemanticsActions.OnClick)
        settle()
    }

    @Test fun musicSessionRetainsAcrossRecreationAndResetsOnExit() {
        rule.mainClock.autoAdvance = false
        settle()
        select("Modemade Music")
        rule.onNodeWithText("Field Notes").assertExists()
        lateinit var music: MusicState
        rule.runOnIdle {
            music = requireNotNull(models().musicState)
            music.current = 5
            music.queue.clear()
            music.queue.addAll(listOf(4, 3))
            music.open(MusicRoute.Album(0))
        }
        settle()
        rule.activityRule.scenario.recreate()
        settle()
        rule.runOnIdle {
            val retained = requireNotNull(models().musicState)
            assertSame(music, retained)
            assertEquals(MusicRoute.Album(0), retained.route)
            assertEquals(5, retained.current)
            assertEquals(listOf(4, 3), retained.queue.toList())
        }
        // The real fixture is still mounted after Activity recreation.
        assertTrue(rule.onAllNodesWithText("Field Notes").fetchSemanticsNodes().isNotEmpty())
        back(); back()
        rule.onNodeWithText("Modemade Music").assertExists()
        rule.runOnIdle { assertNull(models().musicState) }
        select("Modemade Music")
        rule.onNodeWithText("Field Notes").assertExists()
        rule.runOnIdle {
            val reset = requireNotNull(models().musicState)
            assertNotSame(music, reset)
            assertEquals(1, reset.current)
            assertEquals(null, reset.route)
        }
    }

    @Test fun podcastSessionRetainsAcrossRecreationAndResetsOnExit() {
        rule.mainClock.autoAdvance = false
        settle()
        select("Modemade Podcasts")
        rule.onNodeWithText("Paper Trail").assertExists()
        lateinit var podcasts: PodcastFixtureState
        rule.runOnIdle {
            podcasts = requireNotNull(models().podcastState)
            podcasts.play(3)
            podcasts.queue.clear()
            podcasts.queue.addAll(listOf(2, 4))
            podcasts.show(0)
        }
        settle()
        rule.activityRule.scenario.recreate()
        settle()
        rule.runOnIdle {
            val retained = requireNotNull(models().podcastState)
            assertSame(podcasts, retained)
            assertEquals(PodcastFixturePage(PodcastFixturePageKind.Show, 0), retained.page)
            assertEquals(3, retained.current)
            assertEquals(listOf(2, 4), retained.queue.toList())
        }
        assertTrue(rule.onAllNodesWithText("Paper Trail").fetchSemanticsNodes().isNotEmpty())
        back(); back(); back()
        rule.onNodeWithText("Modemade Podcasts").assertExists()
        rule.runOnIdle { assertNull(models().podcastState) }
        select("Modemade Podcasts")
        rule.onNodeWithText("Paper Trail").assertExists()
        rule.runOnIdle {
            val reset = requireNotNull(models().podcastState)
            assertNotSame(podcasts, reset)
            assertEquals(0, reset.current)
            assertEquals(null, reset.page)
        }
    }
}
