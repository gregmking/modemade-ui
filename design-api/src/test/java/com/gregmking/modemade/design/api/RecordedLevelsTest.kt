package com.gregmking.modemade.design.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordedLevelsTest {
    private fun filled() = RecordedLevels().apply {
        // Ten quiet seconds, then ten loud ones, of a forty second piece.
        for (ms in 0 until 10_000L step 50) add(ms, 0.002f)
        for (ms in 10_000L until 20_000L step 50) add(ms, 0.2f)
    }

    @Test fun louderPartsReadHigherThanQuieterOnes() {
        val levels = filled()
        assertTrue(levels.at(.375f, 40_000)!! > levels.at(.125f, 40_000)!! + .2f)
        assertTrue(levels.near(15_000) > levels.near(5_000))
    }

    @Test fun partsNotPlayedAreUnknown() {
        val levels = filled()
        assertNull(levels.at(.8f, 40_000))
        assertNull(levels.at(.2f, 0))
        assertEquals(0f, levels.near(30_000))
        assertEquals(0f, levels.near(-1))
    }

    @Test fun playingAPartAgainChangesNothing() {
        val levels = filled()
        val before = levels.at(.375f, 40_000)
        for (ms in 10_000L until 20_000L step 50) levels.add(ms, 0.2f)
        assertEquals(before!!, levels.at(.375f, 40_000)!!, .001f)
    }

    @Test fun silenceIsStillAndOddPositionsAreIgnored() {
        val levels = filled()
        levels.add(25_000, 0f)
        assertEquals(0f, levels.near(25_000))
        levels.add(-50, 1f)
        levels.add(Long.MAX_VALUE, 1f)
    }
}
