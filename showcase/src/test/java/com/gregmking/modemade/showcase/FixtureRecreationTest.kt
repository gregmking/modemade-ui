package com.gregmking.modemade.showcase

import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Verify the real Activity's non-configuration ViewModel ownership, without depending on
 * the external Activity's Compose frame clock or its Robolectric window visibility.
 * FixtureHostSessionTest covers the production session wiring and actual host navigation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h914dp-notnight-420dpi")
class FixtureRecreationTest {
    @Test fun musicSessionRetainsRouteCurrentAndQueueAcrossActivityRecreation() {
        ActivityScenario.launch(ShowcaseActivity::class.java).use { scenario ->
            lateinit var original: MusicState
            scenario.onActivity { activity ->
                original = ViewModelProvider(activity)[ShowcaseFixtureModels::class.java].music()
                original.current = 5
                original.queue.clear()
                original.queue.addAll(listOf(4, 3))
                original.open(MusicRoute.Album(0))
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                val retained = requireNotNull(ViewModelProvider(activity)[ShowcaseFixtureModels::class.java].musicState)
                assertSame(original, retained)
                assertEquals(MusicRoute.Album(0), retained.route)
                assertEquals(5, retained.current)
                assertEquals(listOf(4, 3), retained.queue.toList())
            }
        }
    }

    @Test fun podcastSessionRetainsRouteCurrentAndQueueAcrossActivityRecreation() {
        ActivityScenario.launch(ShowcaseActivity::class.java).use { scenario ->
            lateinit var original: PodcastFixtureState
            scenario.onActivity { activity ->
                original = ViewModelProvider(activity)[ShowcaseFixtureModels::class.java].podcasts()
                original.play(3)
                original.queue.clear()
                original.queue.addAll(listOf(2, 4))
                original.show(0)
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                val retained = requireNotNull(ViewModelProvider(activity)[ShowcaseFixtureModels::class.java].podcastState)
                assertSame(original, retained)
                assertEquals(PodcastFixturePage(PodcastFixturePageKind.Show, 0), retained.page)
                assertEquals(3, retained.current)
                assertEquals(listOf(2, 4), retained.queue.toList())
            }
        }
    }
}
