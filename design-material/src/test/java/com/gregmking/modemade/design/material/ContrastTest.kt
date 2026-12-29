package com.gregmking.modemade.design.material

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {
    @Test
    fun informativeSeekMarkAndHighlightColorsContrastWithLightAndDarkTracks() {
        val tracks = listOf(
            Color(0xFF6750A4), Color(0xFFCAC4D0), Color(0xFFE8DEF8),
            Color(0xFFD0BCFF), Color(0xFF49454F), Color(0xFF4A4458),
            Color(0xFF79747E), Color(0xFF938F99),
        )
        for (track in tracks) {
            val highlight = visibleOn(track, listOf(Color(0xFF1C1B1F), Color(0xFFE6E1E5)))
            assertTrue(contrastRatio(highlight, track) >= 4.5f)
            val dot = visibleOn(highlight, listOf(Color(0xFF1C1B1F), Color(0xFFE6E1E5)))
            assertTrue(contrastRatio(dot, highlight) >= 4.5f)
        }
    }

    @Test
    fun fallbackPreservesContrastAcrossOpaqueDynamicBackgrounds() {
        for (red in 0..255 step 17) for (green in 0..255 step 17) for (blue in 0..255 step 17) {
            val background = Color(red, green, blue)
            assertTrue(contrastRatio(visibleOn(background, listOf(background)), background) >= 4.5f)
        }
    }

    @Test
    fun widgetColorsStayReadableOnAnyCover() {
        for (seed in listOf(0xFFD96B38, 0xFF2A5A6C, 0xFFFFE600, 0xFF102040, 0xFF777777)) for (dark in listOf(false, true)) {
            val colors = materialWidgetPalette(seed.toInt(), dark)
            assertTrue(contrastRatio(colors.title, colors.container) >= 4.5f)
            assertTrue(contrastRatio(colors.text, colors.container) >= 4.5f)
            assertTrue(contrastRatio(colors.onAccent, colors.accent) >= 4.5f)
            assertTrue(contrastRatio(colors.onQuiet, colors.quiet) >= 4.5f)
        }
    }
}
