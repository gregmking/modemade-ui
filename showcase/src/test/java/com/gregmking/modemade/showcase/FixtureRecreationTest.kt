package com.gregmking.modemade.showcase

import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h914dp-notnight-420dpi")
class FixtureRecreationTest {
    @get:Rule val rule = createAndroidComposeRule<ShowcaseActivity>()

    @Test fun musicAndPodcastSessionsRetainAcrossRecreationAndResetOnExit() {
        rule.mainClock.autoAdvance = false
        fun settle() { rule.mainClock.advanceTimeBy(450L); rule.waitForIdle() }
        fun models() = ViewModelProvider(rule.activity)[ShowcaseFixtureModels::class.java]
        fun back() { rule.runOnIdle { rule.activity.onBackPressedDispatcher.onBackPressed() }; settle() }
        settle()
        rule.onNodeWithText("Modemade Music").performClick()
        settle()
        lateinit var music: MusicState
        rule.runOnIdle {
            music = models().music()
            music.current = 5
            music.queue.clear()
            music.queue.addAll(listOf(4, 3))
            music.open(MusicRoute.Album(0))
        }
        settle()
        rule.activityRule.scenario.recreate()
        settle()
        rule.runOnIdle {
            assertSame(music, models().music())
            assertEquals(MusicRoute.Album(0), music.route)
            assertEquals(5, music.current)
            assertEquals(listOf(4, 3), music.queue.toList())
        }
        back(); back()
        rule.onNodeWithText("Modemade Music").assertIsDisplayed().performClick()
        settle()
        rule.runOnIdle { assertNotSame(music, models().music()) }
        back()

        rule.onNodeWithText("Modemade Podcasts").performClick()
        settle()
        lateinit var podcasts: PodcastFixtureState
        rule.runOnIdle {
            podcasts = models().podcasts()
            podcasts.play(3)
            podcasts.queue.clear()
            podcasts.queue.addAll(listOf(2, 4))
            podcasts.show(0)
        }
        settle()
        rule.activityRule.scenario.recreate()
        settle()
        rule.runOnIdle {
            assertSame(podcasts, models().podcasts())
            assertEquals(PodcastFixturePage(PodcastFixturePageKind.Show, 0), podcasts.page)
            assertEquals(3, podcasts.current)
            assertEquals(listOf(2, 4), podcasts.queue.toList())
        }
        back(); back(); back()
        rule.onNodeWithText("Modemade Podcasts").assertIsDisplayed().performClick()
        settle()
        rule.runOnIdle { assertNotSame(podcasts, models().podcasts()) }
    }
}
