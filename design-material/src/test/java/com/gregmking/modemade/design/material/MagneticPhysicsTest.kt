package com.gregmking.modemade.design.material

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MagneticPhysicsTest {
    @Test fun regrabOfDetachedSettlingRowDoesNotDoubleItsOffset() {
        for (offset in listOf(-80f, -40f, -20f, 0f, 20f, 40f, 80f)) {
            val (raw, detached) = MagneticPhysics.resumeSwipe(offset, 64f)
            assertEquals(offset, MagneticPhysics.translation(raw, detached), 0.001f)
        }
    }

    @Test fun detachReattachHysteresisAndNeighborCoupling() {
        assertFalse(MagneticPhysics.detached(false, 60f, 64f, 32f))
        assertTrue(MagneticPhysics.detached(false, 64f, 64f, 32f))
        assertTrue(MagneticPhysics.detached(true, 40f, 64f, 32f))
        assertFalse(MagneticPhysics.detached(true, 31f, 64f, 32f))
        assertEquals(16f, MagneticPhysics.neighbor(1, 100f, false, 2), 0.001f)
        assertEquals(0f, MagneticPhysics.neighbor(1, 100f, true, 2), 0.001f)
        assertEquals(0f, MagneticPhysics.neighbor(1, 100f, false, 3), 0.001f)
    }
}
