package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.*
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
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

/** The page of an article, the same in every skin. The captures are compared with showcase/approved-renders. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
open class ReadingTest {
    @get:Rule val rule = createComposeRule()
    open val skin: UiSkin = MaterialSkin
    open val name = "pixel"

    private fun show(mode: ThemeMode = ThemeMode.Light, fontScale: Float = 1f, content: UiSlot) = rule.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
            ModemadeTheme(skin, mode, dynamicColor = false) { AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page, content = content) }
        }
    }

    @Test fun linksOpenAndTheSpokenPartStaysInsideTheBlock() {
        var opened: String? = null
        val block = ArticleBlock.Paragraph(listOf(ArticleSpan("See "), ArticleSpan("the map", link = "https://example.com/map"), ArticleSpan(".")))
        show { AppArticleBlock(block, ReadingLook(), onLink = { opened = it }, isListening = true, spoken = 0..500) }
        val text = rule.onNodeWithText("See the map.").fetchSemanticsNode().config[SemanticsProperties.Text].single()
        val link = text.getLinkAnnotations(0, text.length).single()
        assertEquals("the map", text.substring(link.start, link.end))
        rule.runOnIdle { (link.item as LinkAnnotation.Clickable).let { it.linkInteractionListener!!.onClick(it) } }
        assertEquals("https://example.com/map", opened)
    }

    @Test fun wordsOfPointsCountTheGapBetweenThem() {
        assertEquals("One\nTwo", ArticleBlock.Points(listOf(listOf(ArticleSpan("One")), listOf(ArticleSpan("T"), ArticleSpan("wo")))).words)
        show { AppArticleBlock(ArticleBlock.Points(listOf(listOf(ArticleSpan("One")), listOf(ArticleSpan("Two")))), ReadingLook(), isListening = true, spoken = 4..6) }
        fun marked(item: String) = rule.onNodeWithText(item).fetchSemanticsNode().config[SemanticsProperties.Text].single { it.text == item }.spanStyles.size
        assertEquals(0 to 1, marked("One") to marked("Two"))
    }

    @Test fun emptyAndOddBlocksDraw() {
        show { Column {
            AppArticleBlock(ArticleBlock.Paragraph(emptyList()), ReadingLook(), spoken = 0..3)
            AppArticleBlock(ArticleBlock.Table(emptyList(), true), ReadingLook())
            AppArticleBlock(ArticleBlock.Table(listOf(listOf("Only"), listOf("a", "b")), false), ReadingLook(size = 99))
            AppArticleBlock(ArticleBlock.Picture(Float.NaN, null, null, {}), ReadingLook(size = -1))
        } }
        rule.onNodeWithText("Only").assertExists()
    }

    @Test fun eachPartOfTheLookIsApplied() {
        var look by mutableStateOf(ReadingLook())
        show { AppReadingLook(look, { look = it }, readingWords()) }
        rule.onNodeWithText("Sans").assertIsSelected()
        rule.onNodeWithText("Serif").performClick()
        rule.onNodeWithText("Wide").performClick()
        rule.onNodeWithText("Sepia").performClick().assertIsSelected()
        rule.onNodeWithContentDescription("Text size").performSemanticsAction(SemanticsActions.SetProgress) { it(1f) }
        rule.runOnIdle { assertEquals(ReadingLook(ReadingFont.Serif, ReadingLook.LARGEST, ReadingSpacing.Wide, ReadingPage.Sepia), look) }
    }

    @Test fun aNewPageColorKeepsThePlace() {
        var page by mutableStateOf(ReadingPage.Automatic)
        var starts = 0
        show { AppReadingPage(page) { val start = remember { ++starts }; AppText("Start $start") } }
        for (next in ReadingPage.entries.drop(1) + ReadingPage.Automatic) {
            rule.runOnIdle { page = next }
            rule.onNodeWithText("Start 1").assertExists()
        }
    }

    @Test fun theTopOfThePageHasItsColorToo() {
        show { AppReadingPage(ReadingPage.Sepia, Modifier.testTag("page")) { AppPageTop(header = { Box(Modifier.fillMaxWidth().height(56.dp)) }) { } } }
        val drawn = rule.onNodeWithTag("page").captureToImage().toPixelMap()
        assertEquals(drawn[drawn.width / 2, drawn.height - 8].toArgb(), drawn[drawn.width / 2, 8].toArgb())
    }

    @Test fun listeningTakesThePlaceOfTheToolbar() {
        show { ReadingExample({}) }
        rule.onNodeWithContentDescription("Save").performClick()
        rule.onNodeWithContentDescription("Listen").performClick()
        rule.onNodeWithContentDescription("Save").assertDoesNotExist()
        assertEquals("1.2×", rule.onNodeWithContentDescription("Speed").fetchSemanticsNode().config[SemanticsProperties.StateDescription])
        rule.onNodeWithContentDescription("Pause").performClick()
        rule.onNodeWithContentDescription("Play").assertExists()
        rule.onNodeWithContentDescription("Stop listening").performClick()
        rule.onNodeWithContentDescription("Listen").assertExists()
    }

    @Test fun light() { show { ReadingExample({}) }; capture("article-light") }
    @Test fun rest() { show(ThemeMode.Dark) { ReadingExample({}) }; rule.onNode(hasScrollToIndexAction()).performScrollToIndex(5); capture("article-rest-dark") }
    @Test fun listening() { show(ThemeMode.Dark) { ReadingExample({}, listening = true) }; capture("article-listening-dark") }
    @Test fun sepia() { show(ThemeMode.Dark) { ReadingExample({}, start = ReadingLook(ReadingFont.Serif, 3, ReadingSpacing.Wide, ReadingPage.Sepia)) }; capture("article-sepia") }
    @Test fun largeText() { show(fontScale = 2f) { ReadingExample({}, listening = true) }; capture("article-large-text") }
    @Test fun settings() { show { AppReadingLook(ReadingLook(), {}, readingWords(), Modifier.padding(16.dp)) }; capture("article-settings-light") }
    @Test fun settingsLargeText() { show(ThemeMode.Dark, 2f) { AppReadingLook(ReadingLook(), {}, readingWords(), Modifier.padding(16.dp)) }; capture("article-settings-large-text") }

    private fun capture(screen: String) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val output = File(requireNotNull(System.getProperty("showcase.renderDir")), "$name-$screen.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class NothingReadingTest : ReadingTest() {
    override val skin: UiSkin = NothingSkin
    override val name = "nothing"
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class OneUiReadingTest : ReadingTest() {
    override val skin: UiSkin = OneUiSkin
    override val name = "oneui"
}
