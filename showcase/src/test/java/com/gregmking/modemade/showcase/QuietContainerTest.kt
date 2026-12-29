package com.gregmking.modemade.showcase

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.material.onQuietContainer
import com.gregmking.modemade.design.material.quietContainer
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.max
import kotlin.math.min

/** Words and the main color both have to show on the container, also with a wallpaper that makes the two colors nearly alike at night. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuietContainerTest {
    @get:Rule val compose = createComposeRule()

    @Test @Config(qualifiers = "notnight") fun light() = shows(ThemeMode.Light, alike = false)
    @Test @Config(qualifiers = "night") fun dark() = shows(ThemeMode.Dark, alike = false)
    @Test @Config(qualifiers = "night") fun alikeAtNight() = shows(ThemeMode.Dark, alike = true)

    private fun shows(mode: ThemeMode, alike: Boolean) {
        var ground = Color.Unspecified; var words = Color.Unspecified; var main = Color.Unspecified
        compose.setContent {
            ModemadeTheme(MaterialSkin, mode, false) {
                val scheme = MaterialTheme.colorScheme
                MaterialTheme(if (alike) scheme.copy(primary = Color(0xFFFFB9A4), primaryContainer = Color(0xFFFFA68C), onPrimaryContainer = Color(0xFF5B1A05)) else scheme) {
                    val a = quietContainer; val b = onQuietContainer; val c = MaterialTheme.colorScheme.primary
                    SideEffect { ground = a; words = b; main = c }
                }
            }
        }
        compose.waitForIdle()
        assertTrue("words ${contrast(ground, words)}", contrast(ground, words) >= 4.5f)
        assertTrue("main ${contrast(ground, main)}", contrast(ground, main) >= 3f)
    }

    private fun contrast(a: Color, b: Color) = (max(a.luminance(), b.luminance()) + 0.05f) / (min(a.luminance(), b.luminance()) + 0.05f)
}
