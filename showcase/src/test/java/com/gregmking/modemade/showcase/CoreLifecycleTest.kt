package com.gregmking.modemade.showcase

import android.app.Application
import android.content.res.Configuration
import android.view.View
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertCountEquals
import com.gregmking.modemade.design.api.Modemade
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.assertIsDisplayed
import com.gregmking.modemade.design.api.AppArtworkTheme
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppListGroup
import com.gregmking.modemade.design.api.AppListRow
import com.gregmking.modemade.design.api.AppMiniPlayer
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.assertTextContains
import androidx.compose.foundation.lazy.LazyColumn
import com.gregmking.modemade.design.api.GroupPosition
import com.gregmking.modemade.design.api.AppRowNumber
import com.gregmking.modemade.design.api.AppRowStack
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import com.gregmking.modemade.design.api.AppSeekBar
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ProvideUiHaptics
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiHaptic
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiSkin
import com.gregmking.modemade.design.api.UiSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
open class CoreLifecycleTest {
    protected open val skin: UiSkin = MaterialSkin
    /** Swiped rows pull at their neighbours and let go with cues of their own. */
    protected open val magnetic = true
    /** What was searched for has a tint behind it, and not only a color of its own. */
    protected open val tintsMatches = true
    /** How a row that is selected, or current, is filled. */
    @Composable protected open fun selectedFill(): Color = Modemade.tokens.colors.selected
    @Composable protected open fun currentFill(): Color = lerp(Modemade.tokens.colors.surface, MaterialTheme.colorScheme.primaryContainer, 0.28f)
    @get:Rule val rule = createComposeRule()

    @Test
    fun listRowHighlightsInlineWithReadableInkAndSingleSemanticText() {
        var mode by mutableStateOf(ThemeMode.Light)
        var selected by mutableStateOf(false)
        var enabled by mutableStateOf(true)
        var current by mutableStateOf(false)
        var fill = Color.Unspecified
        val title = "Lanternlight 😀"
        val subtitle = "Artist name"
        rule.setContent {
            ModemadeTheme(skin, mode, dynamicColor = false) {
                val c = Modemade.tokens.colors
                fill = when {
                    selected -> selectedFill()
                    current -> currentFill()
                    else -> c.surface
                }
                AppListRow(title, subtitle = subtitle, selected = selected, enabled = enabled, current = current, onClick = {},
                    titleMatchRanges = listOf(7..11, 8..10, 13..13, -1..2),
                    subtitleMatchRanges = listOf(0..5))
            }
        }
        for (dark in listOf(false,true)) for (isSelected in listOf(false,true)) for (isEnabled in listOf(false,true)) for (isCurrent in listOf(false,true)) {
            rule.runOnIdle { mode = if (dark) ThemeMode.Dark else ThemeMode.Light; selected = isSelected; enabled = isEnabled; current = isCurrent }
            for ((label, range) in listOf(title to (7..11), subtitle to (0..5))) {
                rule.onAllNodesWithText(label, useUnmergedTree = true).assertCountEquals(1)
                val layout = mutableListOf<TextLayoutResult>()
                rule.onNodeWithText(label, useUnmergedTree = true)
                    .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layout) }
                val text = layout.single().layoutInput
                assertEquals(label, text.text.text)
                assertEquals(2, text.maxLines)
                assertEquals(TextOverflow.Ellipsis, text.overflow)
                val span = text.text.spanStyles.single()
                assertEquals(range.first, span.start)
                assertEquals(range.last + 1, span.end)
                assertEquals("A heavier match would be wider", null, span.item.fontWeight)
                assertTrue("A match must show", if (tintsMatches) span.item.background.alpha > 0f else span.item.color != text.style.color)
                val a = span.item.background.compositeOver(fill).luminance()
                val b = span.item.color.luminance()
                assertTrue("Matched ink must contrast with the tint behind it", (maxOf(a,b)+.05f)/(minOf(a,b)+.05f) >= 4.5f)
            }
        }
    }

    @Test
    fun rowNumberKeepsItsWidthWhenItsSongPlays() {
        var current by mutableStateOf(false)
        var width = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppRowNumber(100_000_000, current, playing = false, Modifier.onSizeChanged { width = it.width })
            }
        }
        val resting = rule.runOnIdle { width }
        rule.runOnIdle { current = true }
        rule.runOnIdle { assertEquals(resting, width) }
    }

    /** Bold letters are wider: a title that turned bold when its song played could take a second line. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun rowTitleKeepsItsWidthWhenPlayedOrMatched() {
        var current by mutableStateOf(false)
        var matches by mutableStateOf(emptyList<IntRange>())
        val title = "The Long Way Home from Wandering Mountain"
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppListRow(title, current = current, onClick = {}, titleMatchRanges = matches)
            }
        }
        fun width(): Float {
            val layout = mutableListOf<TextLayoutResult>()
            rule.onNodeWithText(title, useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layout) }
            return layout.single().multiParagraph.intrinsics.maxIntrinsicWidth
        }
        val resting = width()
        rule.runOnIdle { current = true }
        assertEquals("Played", resting, width(), 0f)
        rule.runOnIdle { current = false; matches = listOf(4..20) }
        // Two runs of text round separately, which bold would exceed many times over.
        assertEquals("Matched", resting, width(), 2f)
    }

    @Test
    fun nestedArtworkSeedLoadsAndDisablesWithoutResettingRememberedContent() {
        var seed by mutableStateOf<Color?>(null)
        var enabled by mutableStateOf(true)
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppArtworkTheme(seed, enabled = enabled) {
                    var count by remember { mutableIntStateOf(0) }
                    AppButton("Remembered $count", { count++ })
                }
            }
        }
        rule.onNodeWithText("Remembered 0").performClick()
        rule.runOnIdle { seed = Color(0xFFAD6244) }
        rule.onNodeWithText("Remembered 1").assertIsDisplayed()
        rule.runOnIdle { enabled = false }
        rule.onNodeWithText("Remembered 1").assertIsDisplayed()
        rule.runOnIdle { enabled = true; seed = null }
        rule.onNodeWithText("Remembered 1").assertIsDisplayed()
    }

    @Test
    fun seekUsesCurrentHapticPolicyDuringMountedTouchAndReportsOwnership() {
        val old = mutableListOf<UiHaptic>()
        val latest = mutableListOf<UiHaptic>()
        val touches = mutableListOf<Boolean>()
        var changed by mutableStateOf(false)
        rule.setContent {
            val handler: (UiHaptic) -> Unit = if (changed) { { event -> latest.add(event); Unit } } else { { event -> old.add(event); Unit } }
            ProvideUiHaptics(handler) {
                ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                    AppSeekBar({ 0.25f }, "Policy seek", {}, onTouchChange = { touches += it })
                }
            }
        }
        val seek = rule.onNodeWithContentDescription("Policy seek")
        seek.performTouchInput { down(Offset(width * 0.15f, center.y)); moveTo(Offset(width * 0.35f, center.y)) }
        var before = 0
        rule.runOnIdle { assertEquals(listOf(true), touches); assertTrue(old.isNotEmpty()); before = old.size; changed = true }
        seek.performTouchInput { moveTo(Offset(width * 0.75f, center.y)); cancel() }
        rule.runOnIdle { assertEquals(before, old.size); assertTrue(latest.isNotEmpty()); assertEquals(listOf(true, false), touches) }
    }

    @Test
    fun magneticRowRetiresSwipeWhenItemIdentityChanges() {
        var identity by mutableStateOf("one")
        val commits = mutableListOf<String>()
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                val key = identity
                AppListGroup {
                    AppListRow("Swipe row", onClick = {}, swipeStart = LabeledAction("Act", { commits += key }), interactionKey = key)
                }
            }
        }
        val row = rule.onNodeWithText("Swipe row")
        row.performTouchInput { down(Offset(width * 0.15f, center.y)); moveTo(Offset(width * 0.75f, center.y)) }
        rule.runOnIdle { identity = "two" }
        rule.waitForIdle()
        row.performTouchInput { up() }
        rule.runOnIdle { assertTrue(commits.isEmpty()) }
        row.performTouchInput { down(Offset(width * 0.15f, center.y)); moveTo(Offset(width * 0.75f, center.y)); up() }
        rule.runOnIdle { assertEquals(listOf("two"), commits) }
    }

    @Test
    fun rowRegrabRequiresFreshThresholdInBothDirections() {
        val commits = mutableListOf<String>()
        val haptics = mutableListOf<UiHaptic>()
        rule.setContent {
            ProvideUiHaptics({ haptics += it }) {
                ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                    AppListRow("Regrab row", onClick = {},
                        swipeStart = LabeledAction("Start", { commits += "start" }),
                        swipeEnd = LabeledAction("End", { commits += "end" }))
                }
            }
        }
        val row = rule.onNodeWithText("Regrab row")
        for ((direction, name) in listOf(1f to "start", -1f to "end")) {
            rule.mainClock.autoAdvance = false
            row.performTouchInput {
                down(Offset(width * (0.5f - direction * 0.3f), center.y))
                moveTo(Offset(width * (0.5f + direction * 0.15f), center.y))
                advanceEventTime(200)
                up()
            }
            rule.mainClock.advanceTimeByFrame()
            val first = commits.size
            rule.runOnIdle { assertEquals(name, commits.last()); assertTrue(first > 0) }
            // Re-grab from the outward side, past touch slop but short of a fresh 64dp drag.
            row.performTouchInput {
                down(Offset(width * (0.5f + direction * 0.12f), center.y))
                // Held still before letting go: a flick would act on its own.
                moveTo(Offset(width * (0.5f + direction * 0.24f), center.y))
                advanceEventTime(200)
                up()
            }
            rule.mainClock.advanceTimeByFrame()
            rule.runOnIdle { assertEquals(first, commits.size) }
            // A full fresh gesture is permitted even while the previous displacement settles.
            row.performTouchInput {
                down(center)
                moveTo(center + Offset(direction * width * .65f, 0f))
                up()
            }
            rule.mainClock.advanceTimeByFrame()
            rule.runOnIdle { assertEquals(first + 1, commits.size); assertEquals(name, commits.last()) }
            rule.mainClock.autoAdvance = true
            rule.waitForIdle()
        }
        rule.runOnIdle {
            assertTrue(if (magnetic) UiHaptic.Detach in haptics && UiHaptic.Threshold !in haptics
                else UiHaptic.Threshold in haptics && UiHaptic.Detach !in haptics)
        }
    }

    @Test
    fun materialRowRemainsArmedUntilFreshReattachThreshold() {
        if (!magnetic) return
        var commits = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppListRow("Hysteresis row", onClick = {},
                    swipeStart = LabeledAction("Start", { commits++ }),
                    swipeEnd = LabeledAction("End", { commits++ }))
            }
        }
        val row = rule.onNodeWithText("Hysteresis row")
        for ((index, direction) in listOf(1f, -1f).withIndex()) {
            row.performTouchInput {
                down(center)
                moveTo(center + Offset(direction * width * .24f, 0f))
                // 49dp on this fixture before touch slop: below detach, above reattach.
                moveTo(center + Offset(direction * width * .12f, 0f))
                advanceEventTime(200) // At rest: letting go isn't a flick back.
                up()
            }
            rule.runOnIdle { assertEquals(index + 1, commits) }
            row.performTouchInput {
                down(center)
                moveTo(center + Offset(direction * width * .24f, 0f))
                moveTo(center + Offset(direction * width * .04f, 0f))
                up()
            }
            rule.runOnIdle { assertEquals(index + 1, commits) }
        }
    }

    @Test
    fun rowDetachmentAndReattachmentEmitSeparateMaterialCues() {
        val events = mutableListOf<UiHaptic>()
        var commits = 0
        rule.setContent {
            ProvideUiHaptics({ events += it }) {
                ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                    AppListRow("Cue row", onClick = {},
                        swipeStart = LabeledAction("Act", { commits++ }))
                }
            }
        }
        val row = rule.onNodeWithText("Cue row")
        row.performTouchInput {
            val origin = Offset(width * .15f, center.y)
            down(origin)
            moveTo(Offset(width * .65f, center.y))
            moveTo(origin)
            up()
        }
        rule.runOnIdle {
            assertEquals(0, commits)
            assertEquals(if (magnetic) listOf(UiHaptic.Detach, UiHaptic.Reattach) else listOf(UiHaptic.Threshold), events)
        }
    }

    @Test
    fun longOnlyRowHasNoInventedClickAndKeepsTrailingActionIndependent() {
        var count = 0
        var trailing = 0
        var enabled by mutableStateOf(true)
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppListRow("Long only", enabled = enabled, onLongClick = { count++ },
                    trailing = { AppButton("Trailing", { trailing++ }) })
            }
        }
        val row = rule.onNodeWithText("Long only")
        row.assertHasNoClickAction()
        row.performSemanticsAction(SemanticsActions.OnLongClick)
        row.performTouchInput { longClick(Offset(width * .2f, center.y)) }
        rule.onNodeWithText("Trailing").performClick()
        rule.runOnIdle { assertEquals(2, count); assertEquals(1, trailing); enabled = false }
        row.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnLongClick))
        row.performTouchInput { longClick(Offset(width * .2f, center.y)) }
        rule.runOnIdle { assertEquals(2, count) }
    }

    @Test
    fun nestedOpposingThemesRestoreOnlyOwnedSystemBarBits() {
        val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        val unrelated = 1 shl 2 // Android low-profile appearance flag (not public SDK API).
        var parentDark by mutableStateOf(false)
        var child by mutableStateOf(false)
        lateinit var controller: WindowInsetsController
        rule.setContent {
            controller = requireNotNull(LocalView.current.windowInsetsController)
            ModemadeTheme(skin, if (parentDark) ThemeMode.Dark else ThemeMode.Light, dynamicColor = false) {
                if (child) ModemadeTheme(skin, if (parentDark) ThemeMode.Light else ThemeMode.Dark, dynamicColor = false) {
                    AppButton("Nested", {})
                } else AppButton("Parent", {})
            }
        }
        rule.runOnIdle {
            controller.setSystemBarsAppearance(unrelated, unrelated)
            assertEquals(mask, controller.systemBarsAppearance and mask)
            child = true
        }
        rule.runOnIdle {
            assertEquals(0, controller.systemBarsAppearance and mask)
            assertEquals(unrelated, controller.systemBarsAppearance and unrelated)
            child = false
        }
        rule.runOnIdle {
            assertEquals(mask, controller.systemBarsAppearance and mask)
            parentDark = true
        }
        rule.runOnIdle { assertEquals(0, controller.systemBarsAppearance and mask); child = true }
        rule.runOnIdle { assertEquals(mask, controller.systemBarsAppearance and mask); child = false }
        rule.runOnIdle {
            assertEquals(0, controller.systemBarsAppearance and mask)
            assertEquals(unrelated, controller.systemBarsAppearance and unrelated)
        }
    }

    @Test
    fun rotatingKeepsTheAppsSystemBarIcons() {
        val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        lateinit var view: View
        rule.setContent {
            view = LocalView.current
            ModemadeTheme(skin, ThemeMode.Dark, dynamicColor = false) { AppButton("Page", {}) }
        }
        rule.runOnIdle {
            val controller = view.windowInsetsController!!
            assertEquals(0, controller.systemBarsAppearance and mask)
            // What Android's edge-to-edge setup does on a light phone, when the activity handles the rotation itself.
            controller.setSystemBarsAppearance(mask, mask)
            view.rootView.dispatchConfigurationChanged(Configuration(view.resources.configuration).apply {
                orientation = Configuration.ORIENTATION_LANDSCAPE
            })
        }
        rule.runOnIdle { assertEquals(0, view.windowInsetsController!!.systemBarsAppearance and mask) }
    }

    @Test
    fun miniPlayerHorizontalSwipeSkipsButTapStillOpensAndCanceledSwipeDoesNotSkip() {
        var next = 0
        var previous = 0
        var open = 0
        var identity by mutableStateOf("one")
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppMiniPlayer("Sample", null, {}, false, "Play demo", "Open demo", {}, { open++ },
                    next = LabeledAction("Next demo", { next++ }), previous = LabeledAction("Previous demo", { previous++ }, enabled = false), interactionKey = identity)
            }
        }
        val card = rule.onNodeWithClickLabel("Open demo")
        card.performTouchInput { down(Offset(width * 0.85f, center.y)); moveTo(Offset(width * 0.15f, center.y)); cancel() }
        rule.runOnIdle { assertEquals(0, next); assertEquals(0, open) }
        rule.mainClock.autoAdvance = false
        card.performTouchInput { down(Offset(width * 0.85f, center.y)); moveTo(Offset(width * 0.15f, center.y)); up() }
        rule.mainClock.advanceTimeByFrame()
        // The title leaves first, then the skip happens.
        rule.runOnIdle { assertEquals(0, next) }
        rule.mainClock.advanceTimeBy(250)
        rule.runOnIdle { assertEquals(1, next); assertEquals(0, open) }
        // Re-grab the moving text and pull slightly inward before the spring settles.
        card.performTouchInput { down(Offset(width * 0.4f, center.y)); moveTo(Offset(width * 0.55f, center.y)); up() }
        rule.mainClock.advanceTimeByFrame()
        rule.runOnIdle { assertEquals(1, next); assertEquals(0, previous); assertEquals(0, open) }
        rule.mainClock.autoAdvance = true
        card.performTouchInput { down(Offset(width * 0.15f, center.y)); moveTo(Offset(width * 0.85f, center.y)); up() }
        rule.runOnIdle { assertEquals(0, previous); assertEquals(0, open) }
        card.performTouchInput { down(Offset(width * 0.85f, center.y)); moveTo(Offset(width * 0.15f, center.y)) }
        rule.runOnIdle { identity = "two" }
        rule.waitForIdle()
        card.performTouchInput { up() }
        rule.runOnIdle { assertEquals(1, next); assertEquals(0, open) }
        // Real touch tap (not semantic action) and independent upward swipe-open.
        card.performTouchInput { down(center); up() }
        rule.runOnIdle { assertEquals(1, open) }
        card.performTouchInput { down(Offset(center.x, height * 0.9f)); moveTo(Offset(center.x, -height * 0.25f)); up() }
        rule.runOnIdle { assertEquals(2, open); assertEquals(1, next) }
    }

    /** A short push, let go while moving at about 1500dp a second. */
    private fun androidx.compose.ui.test.TouchInjectionScope.flick(from: Offset, dp: Offset, stepMillis: Long = 8) {
        down(from)
        repeat(4) { moveBy(Offset(dp.x * density / 4, dp.y * density / 4), delayMillis = stepMillis) }
        up()
    }

    @Test
    fun aShortFlickActsAndAFlickBackCancels() {
        var commits = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppListRow("Flick row", onClick = {}, swipeStart = LabeledAction("Act", { commits++ }))
            }
        }
        val row = rule.onNodeWithText("Flick row")
        row.performTouchInput { flick(center, Offset(48f, 0f)) }
        rule.runOnIdle { assertEquals(1, commits) }
        row.performTouchInput {
            down(Offset(width * .1f, center.y))
            repeat(5) { moveBy(Offset(40f * density, 0f)) }
            advanceEventTime(200)
            repeat(4) { moveBy(Offset(-12f * density, 0f), delayMillis = 8) }
            up()
        }
        rule.runOnIdle { assertEquals(1, commits) }
    }

    @Test
    fun aRemovedRowLeavesBeforeItIsRemovedAndReturnsIfRefused() {
        var removals = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppListRow("Leaving row", onClick = {}, swipeEnd = LabeledAction("Remove", { removals++ }, removes = true))
            }
        }
        val row = rule.onNodeWithText("Leaving row", useUnmergedTree = true)
        val home = row.fetchSemanticsNode().positionInRoot.x
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText("Leaving row").performTouchInput {
            down(Offset(width * .9f, center.y)); moveTo(Offset(width * .2f, center.y)); up()
        }
        rule.mainClock.advanceTimeByFrame()
        rule.runOnIdle { assertEquals(0, removals) }
        var furthest = 0f
        repeat(60) {
            if (removals == 0) furthest = minOf(furthest, row.fetchSemanticsNode().positionInRoot.x - home)
            rule.mainClock.advanceTimeByFrame()
            rule.waitForIdle()
        }
        assertEquals(1, removals)
        assertTrue("moved $furthest", furthest < -rule.onRoot().fetchSemanticsNode().size.width * .6f)
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertEquals(1, removals)
        assertEquals(home, row.fetchSemanticsNode().positionInRoot.x, 1f)
    }

    @Test
    fun neighboursInALazyListFollowOnlyInTheMagneticSkin() {
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppRowStack {
                    LazyColumn {
                        items(4) { AppListRow("Row $it", onClick = {}, groupPosition = GroupPosition(it, 4),
                            swipeStart = LabeledAction("Act", {})) }
                        item { AppListRow("Other group", onClick = {}, groupPosition = GroupPosition(2, 3)) }
                    }
                }
            }
        }
        fun x(text: String) = rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().positionInRoot.x
        val names = listOf("Row 0", "Row 2", "Row 3", "Other group")
        val before = names.map(::x)
        rule.onNodeWithText("Row 1").performTouchInput { down(center); moveBy(Offset(60f * density, 0f)) }
        rule.waitForIdle()
        val moved = names.map(::x).zip(before) { now, then -> now - then }
        if (magnetic) { assertTrue("$moved", moved[0] > 2f && moved[1] > 2f) }
        else assertEquals(listOf(0f, 0f), moved.take(2))
        assertEquals(listOf(0f, 0f), moved.drop(2))
        rule.onNodeWithText("Row 1").performTouchInput { cancel() }
        rule.waitForIdle()
        assertEquals(before, names.map(::x))
    }

    @Test
    fun aFlickSkipsAndTheNextTitleComesInFromTheOtherSide() {
        var title by mutableStateOf("First")
        var open = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppMiniPlayer(title, null, {}, true, "Pause", "Open demo", {}, { open++ },
                    next = LabeledAction("Next", { title = "Second" }), interactionKey = title)
            }
        }
        fun x(text: String) = rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().positionInRoot.x
        val home = x("First")
        val card = rule.onNodeWithClickLabel("Open demo")
        rule.mainClock.autoAdvance = false
        card.performTouchInput { flick(center, Offset(-48f, 0f)) }
        var entered: Float? = null
        repeat(40) {
            rule.mainClock.advanceTimeByFrame(); rule.waitForIdle()
            if (entered == null) rule.onAllNodesWithText("Second", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
                ?.let { if (it.positionInRoot.x != home) entered = it.positionInRoot.x - home }
        }
        assertEquals("Second", title)
        assertTrue("entered from $entered", entered!! > 0f)
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertEquals(home, x("Second"), 1f)
        assertEquals(0, open)
        card.performTouchInput { flick(center, Offset(0f, -24f), stepMillis = 5) }
        rule.runOnIdle { assertEquals(1, open) }
    }

    @Test
    fun theMiniPlayerIsNamedByWhatIsPlaying() {
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppMiniPlayer("Sample", "Artist", {}, false, "Play demo", "Open demo", {}, {})
            }
        }
        rule.onNodeWithClickLabel("Open demo").assertTextContains("Sample").assertTextContains("Artist")
            .assert(SemanticsMatcher.keyNotDefined(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription))
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
class NothingCoreLifecycleTest: CoreLifecycleTest() {
    override val skin:UiSkin=NothingSkin
    // Nothing deliberately uses a non-magnetic threshold.
    override val magnetic = false
    @Composable override fun selectedFill() = Modemade.tokens.colors.raised
    @Composable override fun currentFill() = Modemade.tokens.colors.surface
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-420dpi")
class OneUiCoreLifecycleTest : CoreLifecycleTest() {
    override val skin: UiSkin = OneUiSkin
    override val magnetic = false
    override val tintsMatches = false
    @Composable override fun currentFill() = Modemade.tokens.colors.surface
}
