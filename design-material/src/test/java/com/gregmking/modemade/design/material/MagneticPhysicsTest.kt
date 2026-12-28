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

    @Test fun freshGestureHasIndependentArmingHysteresisInBothDirections() {
        for (direction in listOf(-1f, 1f)) {
            fun armed(was: Boolean, previous: Float, fresh: Float, raw: Float, detached: Boolean = true) =
                MagneticPhysics.freshArmed(was, previous * direction, fresh * direction, raw * direction, detached, 64f, 32f)
            // A regrab inherits its visual displacement, not its action arming.
            assertFalse(armed(false, 0f, 20f, 100f))
            assertTrue(armed(false, 20f, 80f, 160f))
            assertTrue(armed(true, 80f, 45f, 125f))
            assertFalse(armed(true, 45f, 31f, 111f))
            assertFalse(armed(true, 45f, -45f, -45f))
            assertFalse(armed(true, 80f, 70f, -70f))
            assertFalse(armed(true, 80f, 45f, 45f, detached = false))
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
