package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.gregmking.modemade.design.api.AppActionPair
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppDialog
import com.gregmking.modemade.design.api.AppEmptyPage
import com.gregmking.modemade.design.api.AppFormDialog
import com.gregmking.modemade.design.api.AppIconButton
import com.gregmking.modemade.design.api.AppLikeButton
import com.gregmking.modemade.design.api.AppListRow
import com.gregmking.modemade.design.api.AppLoadingPage
import com.gregmking.modemade.design.api.AppMadeUpCover
import com.gregmking.modemade.design.api.AppMiniPlayer
import com.gregmking.modemade.design.api.AppPage
import com.gregmking.modemade.design.api.AppPageIntro
import com.gregmking.modemade.design.api.AppPageScroll
import com.gregmking.modemade.design.api.AppPageTop
import com.gregmking.modemade.design.api.AppRowGroup
import com.gregmking.modemade.design.api.AppScaffold
import com.gregmking.modemade.design.api.AppSearchField
import com.gregmking.modemade.design.api.AppStatsChart
import com.gregmking.modemade.design.api.AppSurface
import com.gregmking.modemade.design.api.AppSymbol
import com.gregmking.modemade.design.api.AppText
import com.gregmking.modemade.design.api.AppTextField
import com.gregmking.modemade.design.api.AppTransport
import com.gregmking.modemade.design.api.AppValueBar
import com.gregmking.modemade.design.api.ChartLabel
import com.gregmking.modemade.design.api.EmptyScene
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.LocalPageBeside
import com.gregmking.modemade.design.api.LocalPageTop
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.PaneWindow
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSymbol
import com.gregmking.modemade.design.api.decisions
import com.gregmking.modemade.design.api.rememberAppSearchState
import com.gregmking.modemade.design.oneui.OneUiMenu
import com.gregmking.modemade.design.oneui.OneUiMenuItem
import com.gregmking.modemade.design.oneui.OneUiLitPage
import com.gregmking.modemade.design.oneui.OneUiSideMenu
import com.gregmking.modemade.design.oneui.OneUiSideMenuItem
import com.gregmking.modemade.design.oneui.OneUiSkin
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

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
    fun onlyTheLibraryWaitsAsRowsAndTheRestInTheMiddle() {
        var scene by mutableStateOf(EmptyScene.Library)
        rule.setContent { ModemadeTheme(OneUiSkin, ThemeMode.Light) { AppLoadingPage("Opening", scene = scene, wait = false) } }
        val rows = rule.onNodeWithText("Opening").fetchSemanticsNode().boundsInRoot
        scene = EmptyScene.Queue
        rule.waitForIdle()
        val page = rule.onRoot().fetchSemanticsNode().size.height
        assertTrue("$rows", rows.top < page / 4)
        assertTrue(rule.onNodeWithText("Opening").fetchSemanticsNode().boundsInRoot.top > page / 4)
    }

    /** What a header says under its tabs, such as an error, isn't over what scrolls. */
    @Test
    fun aHeaderKeepsItsGroundUnderWhatFloats() {
        val list = LazyListState()
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light) {
                AppScaffold("Music", listOf(NavDestination("Songs", icon = {}), NavDestination("Albums", icon = {})), 0, {}, edgeToEdge = true, showHeader = false) {
                    AppPageTop(header = { Column { AppSearchField(rememberAppSearchState(), "Search"); Box(Modifier.fillMaxWidth().height(60.dp).testTag("under")) } }) {
                        AppPageScroll(list)
                        LazyColumn(state = list, modifier = Modifier.fillMaxSize()) { items(40) { Box(Modifier.fillMaxWidth().height(80.dp).background(Color.Red)) } }
                    }
                }
            }
        }
        rule.onNode(hasScrollToIndexAction()).performTouchInput { swipeUp() }
        rule.waitForIdle()
        val under = rule.onNodeWithTag("under").captureToImage().toPixelMap()
        val page = Color(0xFFF3F3F5)
        for (y in listOf(4, under.height / 2, under.height - 4)) assertEquals("$y", page, under[under.width / 2, y])
    }

    @Test
    fun aMenuOpensOverItsButtonAndTellsWhatIsChosen() {
        var chosen by mutableStateOf("Name")
        var open by mutableStateOf(true)
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light) {
                Box(Modifier.size(300.dp)) {
                    if (open) OneUiMenu(listOf(
                        listOf("Name", "Artist").map { OneUiMenuItem(it, { chosen = it }, selected = chosen == it) },
                        listOf(OneUiMenuItem("Delete", { open = false }, removes = true), OneUiMenuItem("Share", {}, enabled = false)),
                    ), { open = false })
                }
            }
        }
        rule.onNodeWithText("Name").assertIsSelected().assertHeightIsAtLeast(48.dp)
        rule.onNodeWithText("Artist").assertIsNotSelected().performClick()
        rule.onNodeWithText("Artist").assertIsSelected()
        rule.onNodeWithText("Share").assertIsNotEnabled()
        rule.onNodeWithText("Delete").performClick()
        rule.onAllNodesWithText("Name").assertCountEquals(0)
    }

    @Test
    fun aDialogCanHoldAFieldInEverySkin() {
        var skin by mutableStateOf(ShowcaseSkin.entries.first())
        val said = mutableListOf<String>()
        rule.setContent {
            ModemadeTheme(skin.skin, ThemeMode.Light) {
                val name = TextFieldState("Road trip")
                AppFormDialog("Rename playlist", LabeledAction("Rename", { said += "rename" }), LabeledAction("Cancel", { said += "cancel" })) {
                    AppTextField(name, "Name")
                }
            }
        }
        for (each in ShowcaseSkin.entries) {
            skin = each
            said.clear()
            rule.onNodeWithText("Rename playlist").assertIsDisplayed()
            rule.onNodeWithText("Road trip").assertIsDisplayed()
            rule.onNodeWithText("Rename").performClick()
            rule.onNodeWithText("Cancel").performClick()
            assertEquals("$each", listOf("rename", "cancel"), said)
        }
    }

    @Test
    fun aValueBarAppliesOnceItIsLetGoOf() {
        val set = mutableListOf<Float>()
        val seen = mutableListOf<Float?>()
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light) {
                AppValueBar({ 0f }, "Crossfade", { set += it }, Modifier.width(300.dp), onPreviewChange = { seen += it })
            }
        }
        rule.onNodeWithContentDescription("Crossfade").assertHeightIsAtLeast(48.dp).performTouchInput { down(centerLeft); moveTo(center); advanceEventTime(50) }
        rule.waitForIdle()
        assertEquals(emptyList<Float>(), set)
        rule.onNodeWithContentDescription("Crossfade").performTouchInput { up() }
        rule.waitForIdle()
        assertEquals(1, set.size)
        assertEquals(0.5f, set.single(), 0.1f)
        assertTrue("$seen", seen.any { it != null } && seen.last() == null)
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
        // Another tab starts at its top, and this one is found as it was left.
        rule.onNodeWithText("Albums").performClick()
        settle()
        settle()
        assertEquals(tabs, rule.onNodeWithText("Songs").fetchSemanticsNode().boundsInRoot.top, 1f)
        rule.onNodeWithText("Songs").performClick()
        settle()
        settle()
        assertTrue(rule.onNodeWithText("Songs").fetchSemanticsNode().boundsInRoot.top < tabs)
        repeat(2) {
            rule.onNode(hasScrollToIndexAction()).performTouchInput { swipeDown(durationMillis = 400) }
            settle()
            settle()
        }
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

    @Test fun quietPiecesInLight() = quietPieces(ThemeMode.Light, "light")
    @Test fun quietPiecesInDark() = quietPieces(ThemeMode.Dark, "dark")

    /** An empty list, listening as bars, covers that were never there, and the letter beside a long list. */
    private fun quietPieces(mode: ThemeMode, name: String) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            ModemadeTheme(OneUiSkin, mode, dynamicColor = false) {
                AppPage("Rainy day", "Back", {}, aside = { AppIconButton(UiSymbol.More, "More options", {}) }) {
                    AppEmptyPage("No songs yet", "", LabeledAction("Add songs", {}, icon = { AppSymbol(UiSymbol.Add) }), EmptyScene.Library)
                    AppSurface {
                        AppStatsChart(listOf(35, 50, 30, 100, 62, 20, 45), 3, "MTWTFSS".mapIndexed { i, day -> ChartLabel(i, "$day") }, "Most on Thursday",
                            Modifier.padding(20.dp), color = Color(if (mode == ThemeMode.Light) 0xFF0C7A40 else 0xFF6FD99B))
                    }
                    Row(Modifier.padding(horizontal = 12.dp), Arrangement.spacedBy(12.dp)) {
                        for (title in listOf("Field Notes", "Glasshouse", "Tidewater")) AppMadeUpCover(title, Modifier.size(80.dp).clip(RoundedCornerShape(18.dp)))
                        AppLikeButton(true, "Unlike", {})
                    }
                    Box(Modifier.fillMaxWidth().height(160.dp)) { OneUiSkin.ScrollIndex("L", listOf("K", "L"), { 0.5f }, true, Modifier.fillMaxSize()) }
                }
            }
        }
        settle()
        capture("oneui-quiet-pieces-$name")
    }

    @Test fun aFieldOnAPageInLight() = fieldOnAPage(ThemeMode.Light, "light")
    @Test fun aFieldOnAPageInDark() = fieldOnAPage(ThemeMode.Dark, "dark")

    /** A page that asks for something: words under its name, lines to write on, and a setting with its action. */
    private fun fieldOnAPage(mode: ThemeMode, name: String) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            ModemadeTheme(OneUiSkin, mode, dynamicColor = false) {
                AppPage("Connect", "Back", {}, foot = { AppActionPair(LabeledAction("Continue", {})) }) {
                    AppPageIntro("Your questions go straight to the company you choose, with your own key.")
                    AppTextField(TextFieldState(), "API key", secret = true, placeholder = "Paste your key")
                    AppTextField(TextFieldState("wrong"), "API key", secret = true, error = "This key wasn’t accepted. Copy it again.")
                    AppTextField(TextFieldState("Keep it short."), "Instructions", minLines = 3, maxLines = 5, showLabel = false)
                    AppRowGroup({ AppListRow("Home screen widget", subtitle = "Ask without opening the app", groupPosition = it, trailing = { AppButton("Add", {}, kind = Modemade.decisions.rowAction) }) })
                }
            }
        }
        settle()
        capture("oneui-field-$name")
    }

    @Test fun aPageLitFromBelowInLight() = litPage(ThemeMode.Light, "light", Color(0xFFAFC6FF))
    @Test fun aPageLitFromBelowInDark() = litPage(ThemeMode.Dark, "dark", Color(0xFF1D3A9A))

    private fun litPage(mode: ThemeMode, name: String, light: Color) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            ModemadeTheme(OneUiSkin, mode, dynamicColor = false) {
                OneUiLitPage(light) { AppPage("Test your microphone", "Back", {}, foot = { AppActionPair(LabeledAction("Next", {})) }) { AppPageIntro("Say something") } }
            }
        }
        settle()
        capture("oneui-lit-$name")
    }

    /** The large name goes with the page, and is then beside the button that stays. It is read out once. */
    @Test
    fun theNameOfAPageMovesIntoItsBar() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                AppPage("Settings", "Back", {}) { repeat(40) { AppText("Line $it") } }
            }
        }
        settle()
        val bar = { rule.onRoot().captureToImage().asAndroidBitmap().let { b -> Bitmap.createBitmap(b, b.width / 6, 0, b.width / 3, with(rule.density) { 56.dp.roundToPx() }) } }
        val open = bar()
        rule.mainClock.autoAdvance = true
        rule.onNodeWithText("Line 39").performScrollTo()
        rule.waitForIdle()
        assertTrue(!bar().sameAs(open))
        rule.onNodeWithContentDescription("Back").assertIsDisplayed()
        rule.onAllNodesWithText("Settings").assertCountEquals(1)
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
    fun theChosenTabIsInSight() = theChosenTabIsInSight(LayoutDirection.Ltr)

    @Test
    @Config(qualifiers = "w320dp-h700dp-notnight-mdpi")
    fun theChosenTabIsInSightFromTheRight() = theChosenTabIsInSight(LayoutDirection.Rtl)

    private fun theChosenTabIsInSight(direction: LayoutDirection) {
        val names = listOf("Artists", "Albums", "Songs", "Playlists", "Library")
        var at by mutableIntStateOf(4)
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) { ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                AppScaffold("Music", names.map { NavDestination(it, icon = {}) }, at, { at = it }, edgeToEdge = true, showHeader = false) {
                    AppPageTop(header = { AppSearchField(rememberAppSearchState(false), "Search") }) {}
                }
            } }
        }
        for (i in listOf(4, 0, 2, 4)) {
            rule.runOnIdle { at = i }
            rule.waitForIdle()
            val tab = rule.onNodeWithText(names[i]).fetchSemanticsNode()
            assertTrue("${names[i]} is small", tab.size.height >= 48)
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

    /** A swipe is for another song. Skips by seconds have signs of their own, and stay within this one. */
    @Test
    fun onlyAnotherSongIsASwipeAway() {
        var skipped = 0
        var signed by mutableStateOf(true)
        rule.setContent {
            val next = LabeledAction("Next", { skipped++ }, icon = if (signed) ({ AppText("30") }) else null)
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                AppMiniPlayer("Song", null, {}, false, "Play", "Open", {}, {}, next = next)
            }
        }
        for ((sign, skips) in listOf(true to 0, false to 1)) {
            rule.runOnIdle { signed = sign }
            rule.onNodeWithText("Song").performTouchInput { swipeLeft() }
            rule.runOnIdle { assertEquals(skips, skipped) }
        }
    }

    /** What is on or off by itself is a checkbox, and what is one of a few is not. */
    @Test
    fun aMenuSaysWhatIsOnByItself() {
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                OneUiMenu(listOf(listOf(OneUiMenuItem("Oldest first", {}, selected = true, toggles = true)), listOf(OneUiMenuItem("All", {}, selected = true), OneUiMenuItem("Started", {}, selected = false))), {})
            }
        }
        rule.onNodeWithText("Oldest first").assertIsOn()
        rule.onNodeWithText("All").assertIsSelected()
        rule.onNodeWithText("Started").assertIsNotSelected()
    }

    private fun sideMenu(mode: ThemeMode, name: String) {
        rule.setContent {
            ModemadeTheme(OneUiSkin, mode, dynamicColor = false) {
                Row(Modifier.fillMaxSize().background(Modemade.tokens.colors.page)) {
                    OneUiSideMenu("Voice", listOf("Dictate" to UiSymbol.Mic, "Recent dictations" to UiSymbol.History, "Ways to start" to UiSymbol.Keyboard).map { (label, icon) ->
                        OneUiSideMenuItem(label, { AppSymbol(icon) }, icon == UiSymbol.Keyboard, "1 waits to be sent".takeIf { icon == UiSymbol.History }) {}
                    }, Modifier.width(340.dp))
                    CompositionLocalProvider(LocalPageBeside provides true) {
                        AppPage("Ways to start", "Back", null) { AppPageIntro("Any of these can start or finish dictation"); AppListRow("Keyboard button") }
                    }
                }
            }
        }
        capture("oneui-side-menu-$name")
    }

    /** The list at the side stays where it is when something is typed on the page beside it. */
    @Test
    @Config(qualifiers = "w900dp-h720dp-notnight-mdpi")
    fun theKeyboardMovesNothingAtTheSide() {
        lateinit var view: View
        var keyboard = 0
        rule.setContent {
            view = LocalView.current
            keyboard = WindowInsets.ime.getBottom(LocalDensity.current)
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                OneUiSideMenu("Voice", listOf(OneUiSideMenuItem("Dictate", {}, true) {}), Modifier.width(340.dp))
            }
        }
        fun top() = rule.onNodeWithText("Dictate").fetchSemanticsNode().boundsInRoot.top
        val before = top()
        rule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, WindowInsetsCompat.Builder().setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 300)).setVisible(WindowInsetsCompat.Type.ime(), true).build()) }
        rule.waitForIdle()
        assertEquals(300, keyboard)
        assertEquals(before, top(), 1f)
    }

    @Test @Config(qualifiers = "w900dp-h720dp-notnight-mdpi") fun aListOfPagesAtTheSideInLight() = sideMenu(ThemeMode.Light, "light")
    @Test @Config(qualifiers = "w900dp-h720dp-night-mdpi") fun aListOfPagesAtTheSideInDark() = sideMenu(ThemeMode.Dark, "dark")

    /** Each page keeps a picture of itself for its own header, and is not drawn in place of the other. */
    @Test
    @Config(qualifiers = "w600dp-h700dp-notnight-mdpi")
    fun pagesSideBySideAreEachTheirOwn() {
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                AppScaffold("Music", emptyList(), 0, {}, edgeToEdge = true, showHeader = false) {
                    Row(Modifier.fillMaxSize()) {
                        for (color in listOf(Color.Red, Color.Blue)) AppPageTop(Modifier.weight(1f)) { Box(Modifier.fillMaxSize().background(color)) }
                    }
                }
            }
        }
        val drawn = rule.onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, drawn[150, 400])
        assertEquals(Color.Blue, drawn[450, 400])
    }

    /** The header goes by where the list is, however it got there, and the page doesn't move with it. */
    @Test
    fun theHeaderFollowsTheListAndNotTheFinger() {
        val list = LazyListState()
        var tabs by mutableStateOf(listOf("Albums", "Songs").map { NavDestination(it, icon = {}) })
        var top = 0.dp
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                AppScaffold("Music", tabs, 0, {}, edgeToEdge = true, showHeader = false) {
                    AppPageTop(header = { AppSearchField(rememberAppSearchState(false), "Search") }) {
                        top = LocalPageTop.current
                        AppPageScroll(list)
                        LazyColumn(state = list, contentPadding = PaddingValues(top = top)) { items(200) { Box(Modifier.size(48.dp)) } }
                    }
                }
            }
        }
        fun tab() = rule.onNodeWithText("Songs").fetchSemanticsNode().boundsInRoot.top
        rule.waitForIdle()
        val open = tab()
        val start = top
        rule.runOnIdle { list.requestScrollToItem(100) }
        rule.waitForIdle()
        assertTrue(tab() < open)
        assertEquals(start, top)
        rule.runOnIdle { list.requestScrollToItem(0) }
        rule.waitForIdle()
        assertEquals(open, tab(), 1f)
        // A page opened over this one takes the app's tabs away, while this one is still seen.
        rule.runOnIdle { tabs = emptyList() }
        rule.waitForIdle()
        assertEquals(open, tab(), 1f)
        assertEquals(start, top)
    }

    /** Large numbers for speed are read whole beside the other buttons. */
    @Test
    fun theSpeedIsReadWholeInLargeText() {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                ModemadeTheme(OneUiSkin, ThemeMode.Dark, dynamicColor = false) {
                    Box(Modifier.width(308.dp)) {
                        AppTransport(false, "Play", {}, before = LabeledAction("Back", {}), after = LabeledAction("Forward", {}),
                            leading = LabeledAction("Speed", {}, icon = { AppText("3.0×", role = TextRole.Numeric, maxLines = 1) }), trailing = LabeledAction("Queue", {}))
                    }
                }
            }
        }
        for (label in listOf("Speed", "Back", "Play", "Forward", "Queue")) rule.onNodeWithContentDescription(label).assertIsDisplayed().assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
        val drawn = mutableListOf<TextLayoutResult>()
        rule.onNodeWithText("3.0×", useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(drawn) }
        assertTrue(drawn.single().run { !isLineEllipsized(0) && size.width + 1 >= multiParagraph.maxIntrinsicWidth })
    }

    /** Only an answer that takes something away is red. */
    @Test
    fun aDialogWarnsOnlyWhereSomethingIsLost() {
        var destructive by mutableStateOf(false)
        var error = Color.Unspecified
        rule.setContent {
            ModemadeTheme(OneUiSkin, ThemeMode.Light, dynamicColor = false) {
                error = Modemade.tokens.colors.error
                AppDialog("Playlist", "What to do with it?", "Go on", "Cancel", {}, {}, destructive)
            }
        }
        for (lost in listOf(false, true)) {
            rule.runOnIdle { destructive = lost }
            val drawn = mutableListOf<TextLayoutResult>()
            rule.onNodeWithText("Go on", useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(drawn) }
            assertEquals(lost, drawn.single().layoutInput.style.color == error)
        }
        // What is behind it is no button of its own.
        rule.onAllNodes(hasClickAction()).assertCountEquals(2)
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
