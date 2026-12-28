package com.gregmking.modemade.design.nothing

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class NothingContrastTest {
    @Test fun textAndAccentRemainAccessibleOnQuietSurfaces() {
        for(dark in listOf(false,true)) {
            val c=nothingTokens(dark).colors
            for(bg in listOf(c.page,c.surface,c.raised)) {
                assertTrue("ink on $bg",contrast(c.onPage,bg)>=4.5f)
                assertTrue("secondary on $bg",contrast(c.secondaryText,bg)>=4.5f)
                assertTrue("accent on $bg",contrast(c.accent,bg)>=4.5f)
                assertTrue("outline on $bg",contrast(c.outline,bg)>=3f)
            }
            assertTrue(contrast(c.onAccent,c.accent)>=4.5f)
            assertTrue(contrast(c.onSelected,c.selected)>=4.5f)
        }
    }
    @Test fun unusableWallpaperContrastFallsBackButValidAccentIsHonored() {
        assertEquals(nothingTokens(false).colors.accent,nothingTokens(false,Color.White).colors.accent)
        assertEquals(nothingTokens(true).colors.accent,nothingTokens(true,Color.Black).colors.accent)
        val valid=Color(0xFF005A30)
        assertEquals(valid,nothingTokens(false,valid).colors.accent)
    }
}
