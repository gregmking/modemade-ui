package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Actual host-rendered fixture screens, not mockups or screenshot goldens. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class ShowcaseRenderTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun captureRepresentativeScreens() {
        rule.setContent { ShowcaseContent() }
        capture("material-library-light")
        rule.onNodeWithText("Player").performClick()
        capture("material-player-light")
        rule.onNodeWithText("Components").performClick()
        capture("material-components-light")
        rule.onNodeWithText("Dark").performClick()
        rule.onNodeWithText("Player").performClick()
        capture("material-player-dark")
    }

    private fun capture(name: String) {
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
        val output = File("build/showcase-renders/$name.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
