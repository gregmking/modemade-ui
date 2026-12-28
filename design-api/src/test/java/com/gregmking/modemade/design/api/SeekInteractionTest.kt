package com.gregmking.modemade.design.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SeekInteractionTest {
    @Test
    fun normalizationClampsFiniteButRejectsUnavailableValues() {
        assertEquals(0f, normalizedProgress(-1f))
        assertEquals(1f, normalizedProgress(2f))
        assertEquals(0.35f, normalizedProgress(0.35f))
        assertNull(normalizedProgress(null))
        assertNull(normalizedProgress(Float.NaN))
        assertNull(normalizedProgress(Float.POSITIVE_INFINITY))
        assertNull(normalizedProgress(Float.NEGATIVE_INFINITY))
    }

    @Test
    fun rangesAreClippedWithoutRelyingOnInvalidOrInvertedEndpoints() {
        assertEquals(SeekRange(0f, 0.5f), normalizedSeekRange(SeekRange(-5f, 0.5f)))
        assertNull(normalizedSeekRange(SeekRange(0.8f, 0.3f)))
        assertNull(normalizedSeekRange(SeekRange(Float.NaN, 0.8f)))
        assertNull(normalizedSeekRange(SeekRange(1f, 5f)))
    }

    @Test
    fun successfulDraftFinishesExactlyOnceEvenAfterMultipleUpdates() {
        val draft = SeekDraft()
        draft.update(0.2f)
        draft.update(0.6f)
        assertEquals(0.6f, draft.finish())
        assertNull(draft.finish())
        assertNull(draft.fraction)
    }

    @Test
    fun canceledDraftNeverCommitsAndNewDraftIsIndependent() {
        val draft = SeekDraft()
        draft.update(0.3f)
        draft.cancel()
        assertNull(draft.finish())
        draft.update(0.7f)
        assertEquals(0.7f, draft.finish())
    }
}
