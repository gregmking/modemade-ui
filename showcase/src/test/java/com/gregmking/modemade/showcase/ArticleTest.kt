package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import com.gregmking.modemade.design.api.*
import com.gregmking.modemade.design.api.LabeledAction
import com.gregmking.modemade.design.api.Modemade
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

/** What an article in a list says and does, the same in every skin. The captures are compared with showcase/approved-renders. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
open class ArticleTest {
    @get:Rule val rule = createComposeRule()
    open val skin: UiSkin = MaterialSkin
    open val name = "pixel"

    private fun show(mode: ThemeMode = ThemeMode.Light, fontScale: Float = 1f, content: UiSlot) = rule.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
            ModemadeTheme(skin, mode, dynamicColor = false) { AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page, content = content) }
        }
    }

    private fun article(state: String? = null) = ArticleSummary("Dark places", "Night Sky Almanac", "4 min left", {}, progress = 0.4f, isRead = state != null, state = state)

    @Test fun everyKindIsReadAsOneItem() {
        var opened = 0
        show {
            Column {
                AppArticleRow(article("Read"), { opened++ })
                AppArticleTile(ArticleSummary("Clear skies", "Cloud Break", "7 min", state = "Archived"), { opened++ })
            }
        }
        for ((title, site, state) in listOf(Triple("Dark places", "Night Sky Almanac", "Read"), Triple("Clear skies", "Cloud Break", "Archived"))) {
            val node = rule.onNodeWithText(title).assertHasClickAction()
            node.performClick()
            val config = node.fetchSemanticsNode().config
            assertTrue(config[SemanticsProperties.Text].any { it.text == site })
            // The letter of the mark is part of a picture.
            assertEquals(3, config[SemanticsProperties.Text].size)
            assertEquals(state, config[SemanticsProperties.StateDescription])
        }
        assertEquals(2, opened)
    }

    @Test fun savingDoesNotOpen() {
        var opened = 0
        var saved = 0
        show { AppArticleLead(article(), { opened++ }, onLongClick = {}, onLongClickLabel = "More", action = PlayerAction("Save", UiSymbol.Bookmark, { saved++ }, checked = false)) }
        rule.onNodeWithContentDescription("Save").performClick()
        assertEquals(0 to 1, opened to saved)
        assertEquals("More", rule.onNodeWithText("Dark places").fetchSemanticsNode().config[SemanticsActions.OnLongClick].label)
    }

    /** In a list that loads as it scrolls there is no group around the rows. */
    @Test fun aRowThatCanBeSwipedStaysInItsCard() {
        var card = Color.Unspecified
        show {
            card = Modemade.tokens.colors.row
            AppArticleRow(article(), {}, swipeStart = LabeledAction("Save", {}), swipeEnd = LabeledAction("Mark as read", {}))
        }
        val drawn = rule.onNodeWithText("Dark places").captureToImage().toPixelMap()
        assertEquals(card.toArgb(), drawn[drawn.width / 2, 8].toArgb())
    }

    @Test fun aLengthThatIsNotKnownLeavesNoGap() {
        show { AppArticleHeader(ArticleTop("Dark places", "Night Sky Almanac", "", author = "Ada Vale", date = "January 1"), ReadingLook()) }
        val texts = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)).fetchSemanticsNodes().flatMap { it.config[SemanticsProperties.Text] }.map { it.text }
        assertTrue("$texts", texts.any { "Ada Vale" in it } && texts.none { it.isBlank() || it.trimEnd().endsWith("·") })
    }

    @Test fun progressIsSaidOnlyWithALabel() {
        show { Column { AppReadingProgress({ 0.4f }, label = "Read so far") } }
        assertEquals(ProgressBarRangeInfo(0.4f, 0f..1f), rule.onNodeWithContentDescription("Read so far").fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo])
    }

    @Test fun light() { show { ArticleExample({}) }; capture("articles-light") }
    @Test fun dark() { show(ThemeMode.Dark) { ArticleExample({}) }; rule.onNodeWithText("Chasing clear skies").performScrollTo(); capture("articles-saved-dark") }
    @Test fun largeText() { show(fontScale = 2f) { ArticleExample({}) }; capture("articles-large-text") }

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
class NothingArticleTest : ArticleTest() {
    override val skin: UiSkin = NothingSkin
    override val name = "nothing"
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class OneUiArticleTest : ArticleTest() {
    override val skin: UiSkin = OneUiSkin
    override val name = "oneui"
}
