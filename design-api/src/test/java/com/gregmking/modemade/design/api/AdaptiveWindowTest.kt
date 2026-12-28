package com.gregmking.modemade.design.api

import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdaptiveWindowTest {
    @Test fun separatingCreasesHingesAndRotation() {
        assertEquals(IntRect(0, 0, 450, 700), usablePane(900, 700, IntRect(450, 0, 450, 700)))
        assertEquals(IntRect(410, 0, 900, 700), usablePane(900, 700, IntRect(390, 0, 410, 700)))
        assertEquals(IntRect(0, 0, 900, 350), usablePane(900, 700, IntRect(0, 350, 900, 365)))
        assertEquals(IntRect(0, 310, 900, 700), usablePane(900, 700, IntRect(0, 290, 900, 310)))
        assertEquals(IntRect(0, 0, 700, 900), usablePane(700, 900, IntRect(390, 0, 410, 700)))
    }

    @Test fun splitRequiresSpaceAfterChromeAndTextScaling() {
        assertNull(libraryPaneWidth(735.dp, 700.dp, 1f))
        assertNull(libraryPaneWidth(900.dp, 479.dp, 1f))
        assertNull(libraryPaneWidth(800.dp, 700.dp, 2f))
        assertEquals(352.dp, libraryPaneWidth(800.dp, 700.dp, 1f))
        assertEquals(420.dp, libraryPaneWidth(1300.dp, 700.dp, 2f))
    }
}
