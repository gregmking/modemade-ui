package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import com.gregmking.modemade.design.api.*
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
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

/** What asking over another app does, the same in every skin. The captures are compared with showcase/approved-renders. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
open class AskTest {
    @get:Rule val rule = createComposeRule()
    open val skin: UiSkin = MaterialSkin
    open val name = "pixel"

    private val words = AskWords("Title", "Ask anything", "Ask a follow-up", "Send", "Stop", "Settings", "Close", "New", "Back")
    private var state by mutableStateOf(AppAskState(TextFieldState()))
    private var answer by mutableStateOf<String?>(null)
    private var alert by mutableStateOf<AskAlert?>(null)
    private var stop by mutableStateOf<(() -> Unit)?>(null)
    private var back by mutableStateOf<(() -> Unit)?>(null)
    private var attachments by mutableStateOf(emptyList<AskAttachment>())
    private var offer by mutableStateOf<AskAddition?>(null)
    private val screen = AskAddition("Add screen", UiSymbol.Screen) { attachments += AskAttachment("Your screen") }
    private var adding by mutableStateOf<AskAdding?>(null)
    private var talk by mutableStateOf<LabeledAction?>(null)
    private var listening by mutableStateOf<AskListening?>(null)
    private var reading by mutableStateOf<AskReading?>(null)
    private var sent = 0
    private var closed = 0

    private fun ask() {
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                val text = answer
                AppAskOverlay(state, words, { sent++ }, {}, { answer = null }, { closed++ }, onStop = stop, onBack = back, alert = alert,
                    attachments = attachments, offer = offer, adding = adding, talk = talk, listening = listening, reading = reading,
                    sheet = if (text == null) null else ({ AppText(text) }))
            }
        }
        rule.waitForIdle()
    }

    private fun type(text: String) { rule.onNode(hasSetTextAction()).performTextReplacement(text); rule.waitForIdle() }

    @Test fun nothingTypedSendsNothing() {
        ask()
        rule.onNode(hasSetTextAction()).performImeAction()
        type("   ")
        rule.onNode(hasSetTextAction()).performImeAction()
        assertEquals(0, sent)
        type("Why?")
        rule.onNodeWithContentDescription("Send").performClick()
        assertEquals(1, sent)
    }

    @Test fun aTapOutsideKeepsAHalfWrittenQuestion() {
        ask()
        type("Half a que")
        rule.onRoot().performTouchInput { click(topCenter) }
        rule.waitForIdle()
        assertEquals(0, closed)
        type("")
        rule.onRoot().performTouchInput { click(topCenter) }
        rule.waitForIdle()
        assertEquals(1, closed)
    }

    @Test fun anAnswerTakesTheNextQuestionInTheSameField() {
        ask()
        answer = "Because."
        rule.waitForIdle()
        rule.onNodeWithText("Because.").assertIsDisplayed()
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(1)
        type("And then?")
        rule.onNodeWithContentDescription("Send").performClick()
        assertEquals(1, sent)
    }

    @Test fun whileItWorksTheButtonStopsIt() {
        var stopped = 0
        answer = "So far"
        stop = { stopped++ }
        ask()
        type("Next")
        rule.onNode(hasSetTextAction()).performImeAction()
        assertEquals(0, sent)
        rule.onNodeWithContentDescription("Send").assertDoesNotExist()
        rule.onNodeWithContentDescription("Stop", useUnmergedTree = true).performClick()
        assertEquals(1, stopped)
    }

    @Test fun aPageBehindTheAnswerHasNoFieldAndLeadsBack() {
        answer = "Sources"
        back = { back = null }
        ask()
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        rule.onNode(hasClickAction() and (hasText("Back") or hasContentDescription("Back"))).performClick()
        rule.waitForIdle()
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(1)
        assertEquals(0, closed)
    }

    @Test fun closingFinishesOnceItIsOffTheScreen() {
        answer = "Because."
        rule.mainClock.autoAdvance = false
        ask()
        rule.mainClock.advanceTimeBy(1500)
        rule.runOnIdle { state.close() }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(60)
        assertEquals(0, closed)
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        assertEquals(1, closed)
    }

    @Test fun aScreenReaderHearsWhyNothingWasSent() {
        ask()
        alert = AskAlert("Offline", "Still here", LabeledAction("Try again", {}))
        rule.waitForIdle()
        rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion) and hasAnyDescendant(hasText("Offline"))).assertExists()
        rule.onNodeWithText("Try again").assertIsDisplayed()
    }

    @Test fun aReasonIsAlsoGivenOverAnAnswer() {
        answer = "Because."
        alert = AskAlert("Offline", "Still here", LabeledAction("Try again", {}))
        ask()
        rule.onNodeWithText("Because.").assertIsDisplayed()
        rule.onNodeWithText("Try again").assertIsDisplayed()
    }

    @Config(qualifiers = "w700dp-h230dp-land-notnight-420dpi")
    @Test fun aReasonKeepsItsButtonWhereThereIsLittleRoom() {
        alert = AskAlert("Offline", "Still here. ".repeat(30), LabeledAction("Try again", {}))
        ask()
        val button = rule.onNodeWithText("Try again").assertIsDisplayed().fetchSemanticsNode()
        assertEquals("cut off", button.size.height.toFloat(), button.boundsInRoot.height, 1f)
    }

    @Test fun aTapOnTheEdgeOfTheFieldClosesNothing() {
        answer = "Because."
        ask()
        type("And th")
        val field = rule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        rule.onRoot().performTouchInput { click(androidx.compose.ui.geometry.Offset(field.left - 8, field.center.y)) }
        rule.waitForIdle()
        assertEquals(0, closed)
    }

    @Test fun workBeforeThereIsAnythingToReadCanBeStoppedToo() {
        var stopped = 0
        stop = { stopped++ }
        ask()
        type("Next")
        rule.onNodeWithContentDescription("Send").assertDoesNotExist()
        rule.onNodeWithContentDescription("Stop", useUnmergedTree = true).performClick()
        assertEquals(1, stopped)
    }

    @Test fun aPanelThatIsBuiltAgainIsAtTheSameEnd() {
        val scroll = androidx.compose.foundation.ScrollState(0)
        var built by mutableStateOf(1)
        rule.setContent {
            androidx.compose.runtime.key(built) {
                ModemadeTheme(skin, ThemeMode.Light, false) {
                    AppAskOverlay(state, words, {}, {}, {}, {}, scroll = scroll, sheet = { AppText("Because. ".repeat(600)) })
                }
            }
        }
        rule.runOnIdle { scroll.dispatchRawDelta(Float.MAX_VALUE) }
        rule.waitForIdle()
        val end = scroll.value
        assertEquals(scroll.maxValue, end)
        built++
        rule.waitForIdle()
        assertEquals(end, scroll.value)
    }

    @Test fun theNextOverlayOwesNothingToTheLast() {
        ask()
        rule.runOnIdle { state.close() }
        rule.waitForIdle()
        assertEquals(1, closed)
        state = AppAskState(TextFieldState())
        rule.waitForIdle()
        type("Why?")
        rule.onNodeWithContentDescription("Send").performClick()
        assertEquals(1, sent)
    }

    @Test fun aCitationIsForItsOwnPageAndTheLineForAllOfThem() {
        val sources = List(2) { AnswerSource(it + 1, "Page ${it + 1}", "site.example", "https://site.example/${it + 1}") }
        val opened = mutableListOf<AnswerSource>()
        var listed = 0
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppSurface { AppAnswer(listOf(AnswerBlock.Paragraph(listOf(AnswerSpan.Words("So it is.")) + sources.map { AnswerSpan.Cite(it) })), sources, "Two sites", { listed++ }, "Open", { opened += it }) }
            }
        }
        val citations = rule.onAllNodes(SemanticsMatcher("opens a page") { it.config.getOrNull(SemanticsActions.OnClick)?.label == "Open" })
        citations.assertCountEquals(2)
        citations[0].assertContentDescriptionEquals("Page 1, site.example")
        citations[1].assertContentDescriptionEquals("Page 2, site.example")
        val (left, right) = List(2) { citations[it].fetchSemanticsNode().boundsInRoot }
        assertTrue("$left touches $right", left.right + 2 < right.left)
        citations[1].performClick()
        citations[0].performClick()
        assertEquals(sources.reversed(), opened)
        assertEquals(0, listed)
        rule.onNodeWithText("Two sites").performClick()
        assertEquals(1, listed)
        assertEquals(2, opened.size)
    }

    @Test fun wordsThatCameQuicklyAreAllThereInTheEnd() {
        rule.mainClock.autoAdvance = false
        var words by mutableStateOf("One ")
        var arriving by mutableStateOf(true)
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                AppSurface { AppAnswer(listOf(AnswerBlock.Paragraph(listOf(AnswerSpan.Words(words)))), emptyList(), "", {}, "", {}, arriving = arriving) }
            }
        }
        repeat(6) {
            rule.mainClock.advanceTimeBy(50)
            rule.runOnIdle { words += "more " }
            rule.waitForIdle()
        }
        rule.mainClock.advanceTimeBy(1000)
        rule.waitForIdle()
        val came = rule.onRoot().captureToImage().asAndroidBitmap()
        rule.runOnIdle { arriving = false }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(100)
        rule.waitForIdle()
        assertTrue(came.sameAs(rule.onRoot().captureToImage().asAndroidBitmap()))
        // Against the same words that never had to arrive.
        rule.runOnIdle { words = "" }
        rule.waitForIdle()
        rule.runOnIdle { words = "One " + "more ".repeat(6) }
        rule.mainClock.advanceTimeBy(100)
        rule.waitForIdle()
        assertTrue(came.sameAs(rule.onRoot().captureToImage().asAndroidBitmap()))
    }

    @Test fun theOneToTakeIsReadableInLargeText() {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) {
                    AppAnswerActions(LabeledAction("Copy", {}), "Copied", LabeledAction("Share", {}), deeper = LabeledAction("Look deeper", {}))
                }
            }
        }
        val found = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        rule.onNodeWithText("Look deeper", useUnmergedTree = true).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) { it(found) }
        val text = found.single()
        assertTrue("${text.size} of ${text.multiParagraph.width} x ${text.multiParagraph.height}, ${text.lineCount} lines, ${text.isLineEllipsized(0)}", !text.isLineEllipsized(0) && !text.didOverflowHeight)
    }

    @Test fun copyingSaysSoForAMoment() {
        var copies = 0
        rule.mainClock.autoAdvance = false
        rule.setContent {
            ModemadeTheme(skin, ThemeMode.Light, dynamicColor = false) { AppAnswerActions(LabeledAction("Copy", { copies++ }), "Copied", LabeledAction("Share", {})) }
        }
        val copy = hasText("Copy") or hasContentDescription("Copy")
        val copied = hasText("Copied") or hasContentDescription("Copied")
        rule.onNode(copy).performClick()
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(500)
        rule.onNode(copied).assertExists()
        assertEquals(1, copies)
        rule.mainClock.advanceTimeBy(1000)
        rule.onNode(copied).performClick()
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(1000)
        rule.onNode(copied).assertExists()
        rule.mainClock.advanceTimeBy(1500)
        rule.onNode(copy).assertExists()
    }

    /** Something that follows a voice never rests, so the clock is moved by hand. */
    private fun askAloud() { rule.mainClock.autoAdvance = false; ask(); pass() }
    private fun pass() { rule.waitForIdle(); rule.mainClock.advanceTimeBy(1500); rule.waitForIdle() }

    private fun listen(isEnding: Boolean = false) = AskListening("Listening", "Start talking", LabeledAction("Stop", { listening = null }), { 0.5f }, isEnding = isEnding)
    /** A word in some skins, a sign in others. */
    private val sendButton = (hasText("Send") or hasContentDescription("Send")) and hasClickAction()
    private fun hear(words: String) { rule.runOnIdle { state.field.setTextAndPlaceCursorAtEnd(words) }; pass() }

    @Test fun talkingTakesThePlaceOfTheField() {
        talk = LabeledAction("Talk", { listening = listen() })
        askAloud()
        rule.onNodeWithContentDescription("Talk").performClick()
        pass()
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        rule.onNodeWithText("Start talking").assertIsDisplayed()
        // Nothing was said yet.
        rule.onNode(sendButton).assertIsNotEnabled()
        hear("Which night")
        rule.onNodeWithText("Which night").assertIsDisplayed()
        rule.onNode(sendButton).performClick()
        assertEquals(1, sent)
    }

    @Test fun whoStopsTalkingGoesOnByTyping() {
        listening = listen()
        askAloud()
        hear("Which night")
        rule.onNode(hasText("Stop") and hasClickAction()).performClick()
        pass()
        rule.onNode(hasSetTextAction() and hasText("Which night")).assertIsFocused()
        assertEquals(0, sent)
    }

    @Test fun whoStopsTalkingUnderAnAnswerGoesOnByTypingToo() {
        answer = "Because."
        askAloud()
        rule.onNode(hasSetTextAction()).assertIsNotFocused()
        rule.runOnIdle { listening = listen() }
        pass()
        hear("And then")
        rule.onNodeWithText("Because.").assertIsDisplayed()
        rule.onNode(hasText("Stop") and hasClickAction()).performClick()
        pass()
        rule.onNode(hasSetTextAction() and hasText("And then")).assertIsFocused()
    }

    @Test fun theLastWordsAreWaitedForOnce() {
        listening = listen(isEnding = true)
        askAloud()
        hear("Which night")
        rule.onNode(sendButton).assertIsNotEnabled()
        rule.onNode(hasText("Stop") and hasClickAction()).assertIsEnabled()
    }

    @Test fun manyWordsLeaveRoomForTheButtons() {
        listening = listen()
        askAloud()
        hear("many words ".repeat(120) + "the last")
        rule.onNode(sendButton).assertIsDisplayed()
        rule.onNode(hasText("Stop") and hasClickAction()).assertIsDisplayed()
    }

    @Test fun whatIsOfferedCanBeAddedAndTakenOff() {
        offer = screen
        listening = listen()
        askAloud()
        rule.onNodeWithText("Add screen").performClick()
        pass()
        rule.onNodeWithText("Your screen").assertIsDisplayed()
        rule.runOnIdle { attachments = listOf(AskAttachment("Your screen", remove = LabeledAction("Remove", { attachments = emptyList() }))) }
        pass()
        rule.onNodeWithContentDescription("Remove", useUnmergedTree = true).performClick()
        pass()
        rule.onNodeWithText("Your screen").assertDoesNotExist()
    }

    @Test fun whatIsOfferedIsThereWithTheKeyboardToo() {
        offer = screen
        ask()
        rule.onNodeWithText("Add screen").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Your screen").assertIsDisplayed()
        rule.onNode(hasSetTextAction()).assertIsFocused()
    }

    @Test fun theMenuAddsSomethingAndGoes() {
        var added = 0
        adding = AskAdding("Add", listOf(AskAddition("Photos", UiSymbol.Photo) { added++ }, AskAddition("Files", UiSymbol.File) {}))
        ask()
        rule.onNodeWithContentDescription("Add").performClick()
        rule.waitForIdle()
        val button = rule.onNodeWithContentDescription("Add").fetchSemanticsNode().boundsInRoot
        val item = rule.onNodeWithText("Files").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("$item over $button", item.bottom <= button.top)
        rule.onNodeWithText("Photos").performClick()
        rule.waitForIdle()
        assertEquals(1, added)
        rule.onNodeWithText("Photos").assertDoesNotExist()
        // A tap beside it only puts it away.
        rule.onNodeWithContentDescription("Add").performClick()
        rule.waitForIdle()
        rule.onRoot().performTouchInput { click(topCenter) }
        rule.waitForIdle()
        rule.onNodeWithText("Photos").assertDoesNotExist()
        assertEquals(0, closed)
    }

    @Test fun aTapOutsideKeepsWhatWasAdded() {
        attachments = listOf(AskAttachment("Photo"))
        ask()
        rule.onRoot().performTouchInput { click(topCenter) }
        rule.waitForIdle()
        assertEquals(0, closed)
    }

    @Test fun readingAloudCanBeStopped() {
        answer = "Because."
        reading = AskReading("Reading aloud", LabeledAction("Stop", { reading = null }), { 0.5f })
        askAloud()
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        rule.onNode((hasText("Stop") or hasContentDescription("Stop") or hasAnyDescendant(hasContentDescription("Stop"))) and hasClickAction()).performClick()
        pass()
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(1)
    }

    private fun draw(file: String, stage: AskStage, mode: ThemeMode = ThemeMode.Light, sources: Boolean = false, fontScale: Float = 1f, toEnd: Boolean = false, added: List<Int> = emptyList(), menu: Boolean = false) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                ModemadeTheme(skin, mode, dynamicColor = false) { AskExample({}, showcaseSkin(skin), stage, sources, added, moves = false) }
            }
        }
        rule.mainClock.advanceTimeBy(1200)
        rule.waitForIdle()
        if (toEnd) {
            rule.onNode(hasScrollAction() and !hasSetTextAction()).performTouchInput { swipeUp(durationMillis = 100) }
            rule.mainClock.advanceTimeBy(3000)
            rule.waitForIdle()
        }
        if (menu) {
            rule.onNodeWithContentDescription("Add").performClick()
            rule.waitForIdle()
            rule.mainClock.advanceTimeBy(500)
            rule.waitForIdle()
            rule.onNodeWithText("Your screen").assertIsDisplayed()
        }
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val target = File(requireNotNull(System.getProperty("showcase.renderDir")), "$name-$file.png").apply { parentFile!!.mkdirs() }
        assertTrue(target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) })
    }

    @Test fun drawnAsking() = draw("ask-light", AskStage.Asking)
    @Test fun drawnListening() = draw("ask-listening-light", AskStage.Listening)
    @Test fun drawnListeningWithTheScreen() = draw("ask-listening-dark", AskStage.Listening, ThemeMode.Dark, added = listOf(R.string.ask_screen))
    @Test fun drawnListeningWithLargeText() = draw("ask-listening-large-text", AskStage.Listening, fontScale = 2f)
    @Test fun drawnAdding() = draw("ask-adding-light", AskStage.Asking, menu = true)
    @Test fun drawnAdded() = draw("ask-added-dark", AskStage.Asking, ThemeMode.Dark, added = listOf(R.string.ask_photo, R.string.ask_file))
    @Test fun drawnReading() = draw("ask-reading-light", AskStage.Reading, added = listOf(R.string.ask_photo))
    @Test fun drawnReadingInTheDark() = draw("ask-reading-dark", AskStage.Reading, ThemeMode.Dark)
    @Test fun drawnOffline() = draw("ask-offline-dark", AskStage.Offline, ThemeMode.Dark)
    @Test fun drawnSearching() = draw("ask-searching-light", AskStage.Searching)
    @Test fun drawnAnswer() = draw("ask-answer-light", AskStage.Answered)
    @Test fun drawnAnswerInTheDark() = draw("ask-answer-dark", AskStage.Answered, ThemeMode.Dark)
    @Test fun drawnAnswerWithLargeText() = draw("ask-answer-large-text", AskStage.Answered, fontScale = 2f)
    @Test fun drawnLookingDeeper() = draw("ask-deeper-dark", AskStage.Deeper, ThemeMode.Dark, toEnd = true)
    @Test fun drawnCloserLook() = draw("ask-closer-light", AskStage.Closer, toEnd = true)
    @Test fun drawnSources() = draw("ask-sources-light", AskStage.Closer, sources = true)

    @Config(qualifiers = "w840dp-h900dp-notnight-420dpi")
    @Test fun drawnOnAWideScreen() = draw("ask-answer-expanded-light", AskStage.Answered)
}

class NothingAskTest : AskTest() {
    override val skin: UiSkin = NothingSkin
    override val name = "nothing"
}

class OneUiAskTest : AskTest() {
    override val skin: UiSkin = OneUiSkin
    override val name = "oneui"
}
