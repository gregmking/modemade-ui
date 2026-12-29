package com.gregmking.modemade.design.api

import org.junit.Assert.assertEquals
import org.junit.Test

class TitleInitialsTest {
    @Test fun `skips small words, quotes and emoji`() {
        assertEquals("NL", titleInitials("The North of Lights"))
        assertEquals("HD", titleInitials("\"Heroes\" (Deluxe)"))
        assertEquals("SM", titleInitials("🎧 Slow Mornings"))
        assertEquals("1", titleInitials("1"))
    }

    @Test fun `a title of small words keeps them`() = assertEquals("TA", titleInitials("The A"))

    @Test fun `nothing to spell`() = assertEquals("", titleInitials("🎧 …"))
}
