package com.gregmking.modemade.design.oneui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OneUiContrastTest {
    private val seeds = listOf(null, Color(0xFF005A30), Color(0xFFFFE39B), Color.White, Color.Black)

    @Test fun wordsCanBeReadOnEverySurface() {
        for (dark in listOf(false, true)) for (seed in seeds) {
            val c = oneUiTokens(dark, seed).colors
            // As they are, without the help of readable.
            for (ink in listOf(c.onPage, c.secondaryText)) assertTrue("$ink on the page, $seed", contrast(ink, c.page) >= 4.5f)
            for (ink in listOf(c.onSurface, c.secondaryText, c.accent, c.error)) assertTrue("$ink on a card, $seed", contrast(ink, c.surface) >= 4.5f)
            assertTrue("button, $seed", contrast(c.onAccent, c.accent) >= 4.5f)
            assertTrue("chosen, $seed", contrast(c.onSelected, c.selected) >= 4.5f)
        }
    }

    /** A black or a white cover behind the tabs, as light or dark as the blur can get. */
    @Test fun wordsCanBeReadOnGlass() {
        for (dark in listOf(false, true)) for (behind in listOf(Color.Black, Color.White)) {
            val c = oneUiTokens(dark).colors
            for (ink in listOf(c.onPage, c.secondaryText)) assertTrue("$ink over $behind", contrast(ink, c.glass.compositeOver(behind)) >= 4.5f)
        }
    }

    @Test fun whatCanBeReadKeepsItsColor() {
        for (dark in listOf(false, true)) {
            val c = oneUiTokens(dark).colors
            for (ground in listOf(c.page, c.surface)) assertEquals(c.onPage, readable(c.onPage, ground))
        }
    }
}
