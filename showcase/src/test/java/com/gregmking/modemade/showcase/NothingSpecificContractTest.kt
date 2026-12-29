package com.gregmking.modemade.showcase

import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.gregmking.modemade.design.api.PlaybackTimeRow
import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppSlider
import com.gregmking.modemade.design.api.AppScaffold
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.NavigationLayout
import com.gregmking.modemade.design.api.AppText
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppSearchBar
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.AppSurface
import com.gregmking.modemade.design.api.SurfaceTone
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.AppTransport
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.nothing.NothingSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[36],application=Application::class,qualifiers="w411dp-h914dp-420dpi")
class NothingSpecificContractTest {
    @get:Rule val rule=createComposeRule()

    @Test fun narrowScaledTabsKeepTheirFullSemanticLabelWithoutSplittingWords() {
        val labels = listOf("Artists", "Albums", "Songs", "Library")
        var selected = -1
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                ModemadeTheme(NothingSkin, ThemeMode.Light, dynamicColor = false) {
                    AppScaffold("", labels.map { NavDestination(it, {}) }, 0, { selected = it },
                        modifier = Modifier.width(320.dp), showHeader = false) {}
                }
            }
        }
        labels.forEachIndexed { index, label ->
            // Only the current tab shows its name; every tab still says it.
            rule.onNodeWithText(label).assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
            rule.runOnIdle { assertEquals(index, selected) }
        }
    }

    @Test fun timeRowKeepsElapsedLeftAndMinusLeadingInRtl() {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ModemadeTheme(NothingSkin, ThemeMode.Dark, dynamicColor = false) {
                    PlaybackTimeRow({ AppText("1:18") }, { AppText("\u22122:54") })
                }
            }
        }
        val elapsed = rule.onNodeWithText("1:18").fetchSemanticsNode()
        val remaining = rule.onNodeWithText("\u22122:54")
        assertTrue(elapsed.boundsInRoot.right < remaining.fetchSemanticsNode().boundsInRoot.left)
        val layouts = mutableListOf<TextLayoutResult>()
        remaining.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertTrue(layouts.single().getBoundingBox(0).left < layouts.single().getBoundingBox(1).left)
    }

    @Test fun textButtonAndAllTextTonesContrastOnSelectedSurface() {
        var mode by mutableStateOf(ThemeMode.Light)
        var wallpaper by mutableStateOf(false)
        var background = Color.Unspecified
        rule.setContent {
            ModemadeTheme(NothingSkin, mode, dynamicColor = wallpaper) {
                background = Modemade.tokens.colors.selected
                AppSurface(tone = SurfaceTone.Selected) {
                    Column {
                        AppButton("Text control", {}, kind = ButtonKind.Text)
                        AppText("Secondary ink", tone = TextTone.Secondary)
                        AppText("Accent ink", tone = TextTone.Accent)
                        AppText("Error ink", tone = TextTone.Error)
                    }
                }
            }
        }
        for ((nextMode, dynamic) in listOf(ThemeMode.Light to false, ThemeMode.Dark to false, ThemeMode.Light to true, ThemeMode.Dark to true)) {
            rule.runOnIdle { mode = nextMode; wallpaper = dynamic }
            for (label in listOf("Text control", "Secondary ink", "Accent ink", "Error ink")) {
                val results = mutableListOf<TextLayoutResult>()
                rule.onNodeWithText(label, useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
                val foreground = results.single().layoutInput.style.color
                val a = foreground.luminance()
                val b = background.luminance()
                assertTrue("$nextMode/$dynamic $label: $foreground on $background", (maxOf(a,b)+.05f)/(minOf(a,b)+.05f) >= 4.5f)
            }
        }
    }

    @Test fun sliderDoesNotCommitSpeculativeDownOrVerticalCancelAndDoesNotRepeatFinalDragValue() {
        var value by mutableStateOf(0.3f)
        val changes=mutableListOf<Float>()
        rule.setContent {
            ModemadeTheme(NothingSkin,ThemeMode.Light) {
                AppSlider(value,"Volume",{changes.add(it);value=it})
            }
        }
        val slider=rule.onNodeWithContentDescription("Volume")
        slider.performTouchInput { down(Offset(width*0.8f,center.y));cancel() }
        rule.runOnIdle { assertTrue(changes.isEmpty()) }
        slider.performTouchInput { down(Offset(width*0.7f,center.y));moveTo(Offset(width*0.7f,center.y+height));up() }
        rule.runOnIdle { assertTrue(changes.isEmpty()) }
        slider.performTouchInput { down(Offset(width*0.2f,center.y));moveTo(Offset(width*0.75f,center.y)) }
        var accepted=0
        rule.runOnIdle { assertTrue(changes.isNotEmpty());accepted=changes.size }
        slider.performTouchInput { up() }
        rule.runOnIdle { assertEquals(accepted,changes.size) }
        slider.performSemanticsAction(SemanticsActions.SetProgress){it(.4f)}
        rule.runOnIdle { assertEquals(accepted+1,changes.size);assertEquals(.4f,value,.001f) }
    }

    @Test fun allFiveTransportActionsFitAt280Dp() {
        rule.setContent {
            ModemadeTheme(NothingSkin,ThemeMode.Dark) {
                Column(Modifier.width(280.dp)) {
                    AppTransport(false,"Play",{},before=LabeledAction("Previous",{}),after=LabeledAction("Next",{}),
                        leading=LabeledAction("Shuffle",{}),trailing=LabeledAction("Queue",{}))
                }
            }
        }
        listOf("Previous","Play","Next","Shuffle","Queue").forEach{
            rule.onNodeWithContentDescription(it).assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }
    }
    @Test fun railDestinationsRemainReachableAboveAccessoryInShortWindow() {
        var selected by mutableStateOf(0)
        var reselects=0
        rule.setContent {
            ModemadeTheme(NothingSkin,ThemeMode.Dark) {
                AppScaffold("Demo",listOf("One","Two","Three","Four").map{NavDestination(it,icon={})},
                    selected,{if(selected==it)reselects++;selected=it},modifier=Modifier.height(180.dp),navigationLayout=NavigationLayout.Rail,
                    showHeader=false,accessory={Box(Modifier.height(48.dp)){AppText("Accessory")}}){}
            }
        }
        val fourth=rule.onNodeWithText("Four")
        fourth.performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
        rule.runOnIdle{assertEquals(3,selected)}
        fourth.performClick()
        rule.runOnIdle{assertEquals(1,reselects)}
        rule.onNodeWithText("Accessory").assertIsDisplayed()
    }
    @Test fun allActionsFitWithLargeNumericSpeedAt308Dp() {
        rule.setContent {
            val density=LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density,2f)) {
                ModemadeTheme(NothingSkin,ThemeMode.Dark) {
                    Column(Modifier.width(308.dp)) {
                        AppTransport(false,"Play",{},before=LabeledAction("Back",{}),after=LabeledAction("Forward",{}),
                            leading=LabeledAction("Speed",{},icon={AppText("3.0×",role=TextRole.Numeric)}),
                            trailing=LabeledAction("Queue",{}))
                    }
                }
            }
        }
        listOf("Back","Play","Forward","Speed","Queue").forEach {
            rule.onNodeWithContentDescription(it).assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }
        rule.onNodeWithText("3.0×").assertIsDisplayed()
    }
    @Test fun searchOpensFromTheDockThenOneButtonClearsAndCloses() {
        rule.setContent {
            ModemadeTheme(NothingSkin,ThemeMode.Light) {
                val field=rememberTextFieldState()
                var open by remember { mutableLongStateOf(0L) }
                AppScaffold("",listOf(NavDestination("Albums",{})),0,{},search=LabeledAction("Find media",{open++}),header={
                    AppSearchBar(field,"Find media","Close search","Clear query",{},openRequest=open) { close ->
                        AppButton("Matches (${field.text})",close)
                    }
                }) {}
            }
        }
        rule.onNodeWithContentDescription("Find media").performClick()
        rule.onNode(hasSetTextAction()).performTextInput("north")
        rule.onNodeWithText("Matches (north)").assertIsDisplayed()
        rule.onNodeWithContentDescription("Clear query").performClick()
        rule.onNodeWithText("Matches ()").assertIsDisplayed()
        rule.onNodeWithContentDescription("Close search").performClick()
        rule.onNodeWithText("Matches ()").assertDoesNotExist()
    }
}
