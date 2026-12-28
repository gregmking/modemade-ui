package com.gregmking.modemade.showcase

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppSlider
import com.gregmking.modemade.design.api.AppScaffold
import com.gregmking.modemade.design.api.NavDestination
import com.gregmking.modemade.design.api.NavigationLayout
import com.gregmking.modemade.design.api.AppText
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
        rule.setContent {
            ModemadeTheme(NothingSkin,ThemeMode.Dark) {
                AppScaffold("Demo",listOf("One","Two","Three","Four").map{NavDestination(it,icon={})},
                    selected,{selected=it},modifier=Modifier.height(180.dp),navigationLayout=NavigationLayout.Rail,
                    showHeader=false,accessory={Box(Modifier.height(48.dp)){AppText("Accessory")}}){}
            }
        }
        val fourth=rule.onNodeWithText("Four")
        fourth.performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
        rule.runOnIdle{assertEquals(3,selected)}
        rule.onNodeWithText("Accessory").assertIsDisplayed()
    }
}
