package com.gregmking.modemade.design.oneui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OneUiContrastTest {
    private val seeds = listOf(null, Color(0xFF005A30), Color(0xFFFFE39B), Color.White, Color.Black)

    @Test fun wordsCanBeReadOnEverySurface() {
        for (dark in listOf(false, true)) for (seed in seeds) {
            val c = oneUiTokens(dark, seed).colors
            for (ground in listOf(c.page, c.surface, c.raised, c.selected))
                for (ink in listOf(c.onPage, c.secondaryText, c.accent, c.error)) assertTrue("$ink on $ground", contrast(readable(ink, ground), ground) >= 4.5f)
            assertTrue("button, $seed", contrast(c.onAccent, c.accent) >= 4.5f)
            assertTrue("chosen, $seed", contrast(c.onSelected, c.selected) >= 4.5f)
        }
    }

    @Test fun whatCanBeReadKeepsItsColor() {
        for (dark in listOf(false, true)) {
            val c = oneUiTokens(dark).colors
            for (ground in listOf(c.page, c.surface)) assertEquals(c.onPage, readable(c.onPage, ground))
        }
    }
}
