package com.gregmking.modemade.design.api

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SiteMarkTest {
    @Test fun `white letters can be read on every color`() {
        for (color in SiteColors) assertTrue("$color", 1.05f / (color.luminance() + 0.05f) >= 4.5f)
    }

    @Test fun `a site keeps its color however its name is written`() = assertEquals(siteColor("Night Sky"), siteColor("NIGHT SKY"))

    @Test fun `the letter is the first one in the name`() {
        assertEquals("N", siteLetter("“night sky”"))
        assertEquals("9", siteLetter("9 lives"))
        assertEquals("東", siteLetter("東京"))
        assertEquals("", siteLetter("…"))
    }
}
