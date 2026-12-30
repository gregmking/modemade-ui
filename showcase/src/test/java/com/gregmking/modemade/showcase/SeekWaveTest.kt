package com.gregmking.modemade.showcase

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import com.gregmking.modemade.design.api.AppSeekBar
import com.gregmking.modemade.design.api.Modemade
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.RecordedLevels
import com.gregmking.modemade.design.api.SoundLevels
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.material.MaterialSkin
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/** Pixel's progress wave is the same all the way along, whatever the sound was like. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class, qualifiers = "w411dp-h914dp-notnight-420dpi")
class SeekWaveTest {
    @get:Rule val rule = createComposeRule()

    /** A song as the player measures it: a beat, louder and quieter parts, and no two steps alike. */
    private fun song(): SoundLevels {
        val random = Random(7)
        val recorded = RecordedLevels()
        for (step in 0 until (DURATION / RecordedLevels.STEP_MS).toInt()) {
            val part = if (step / 160 % 2 == 0) 0.2f else 0.02f
            recorded.add(step * RecordedLevels.STEP_MS, part * (if (step % 10 < 2) 1f else 0.05f + 0.4f * random.nextFloat()))
        }
        return object : SoundLevels {
            override fun at(fraction: Float) = recorded.at(fraction, DURATION)
            override val now = 0.6f
        }
    }

    @Test
    fun everyWaveIsAsTallAsTheNext() {
        show(0.8f)
        rule.mainClock.advanceTimeBy(1_000L)
        val drawn = picture()
        val tops = tops(drawn)
        // The highest point of each wave, away from both ends, where the line settles.
        val from = drawn.width / 10
        val to = drawn.width * 7 / 10
        val crests = (from..to).filter { x -> (x - 25..x + 25).all { tops[it] >= tops[x] } }.map { tops[it] }
        assertTrue("$crests", crests.size > 2)
        assertTrue("$crests", crests.max() - crests.min() <= 1)
    }

    @Test
    fun theFirstMomentsStayOnTheTrack() {
        show(0.04f)
        // The played piece is still a dot. Over a whole turn of the wave it hardly leaves the middle.
        val tops = List(12) {
            rule.mainClock.advanceTimeBy(100L)
            tops(picture()).take(DOT_ENDS_AT).min()
        }
        assertTrue("$tops", tops.max() < 100)
        assertTrue("$tops", tops.max() - tops.min() <= 4)
    }

    private var accent = Color.Unspecified

    private fun show(position: Float) {
        rule.mainClock.autoAdvance = false
        val levels = song()
        rule.setContent {
            ModemadeTheme(MaterialSkin, ThemeMode.Dark, dynamicColor = false) {
                accent = Modemade.tokens.colors.accent
                Box(Modifier.background(Color.Black)) { AppSeekBar({ position }, "Seek", {}, playing = true, levels = levels) }
            }
        }
    }

    private fun picture() = rule.onNodeWithContentDescription("Seek").captureToImage().asAndroidBitmap()

    private fun tops(image: Bitmap) = List(image.width) { x -> (0 until image.height).firstOrNull { image.getPixel(x, it) == accent.toArgb() } ?: image.height }

    private companion object {
        const val DURATION = 264_000L
        const val DOT_ENDS_AT = 35 // pixels
    }
}
