package com.gregmking.modemade.design.oneui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class OneUiCoversTest {
    private val grid = OneUiSkin.decisions.coverGrid

    @Test fun twoCoversOnAPhoneAndFourBesideAPlayer() {
        for (phone in listOf(360.dp, 390.dp, 430.dp)) assertEquals(2, grid.columnsIn(phone, 1f))
        assertEquals(4, grid.columnsIn(864.dp, 1f))
        assertEquals(1, grid.columnsIn(390.dp, 1.5f))
    }
}
