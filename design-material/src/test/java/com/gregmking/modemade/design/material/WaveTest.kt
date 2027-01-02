package com.gregmking.modemade.design.material

import org.junit.Assert.assertTrue
import org.junit.Test

class WaveTest {
    @Test
    fun crestsAreRounderThanTheLineThatDrawsThem() {
        // The line's thickness on the player's progress bar, and in the mark of a row.
        assertTrue(WaveHeight.value <= smoothWave(WaveLength.value, 8f))
        assertTrue(WaveHeight.value <= smoothWave(ShortWaveLength.value, 4f))
    }
}
