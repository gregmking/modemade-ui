package com.gregmking.modemade.design.api

import org.junit.Assert.assertEquals
import org.junit.Test

class MatchRangesTest {
    @Test fun mergesOverlappingAndAdjacentRangesInSourceOrder() {
        assertEquals(listOf(0..5, 7..8), normalizeMatchRanges("abcdefghi", listOf(7..8, 3..5, 0..2, 1..3, 7..7)))
    }

    @Test fun ignoresMalformedAndSurrogateSplittingRanges() {
        // A, U+1F600 (two UTF-16 units), B
        val text = "A😀B"
        assertEquals(listOf(1..2), normalizeMatchRanges(text, listOf(-1..0, 1..1, 2..2, 0..1, 2..3, 3..2, 0..Int.MAX_VALUE, Int.MIN_VALUE..0, 1..2)))
        assertEquals(listOf(0..3), normalizeMatchRanges(text, listOf(3..3, 0..0, 1..2)))
        assertEquals(emptyList<IntRange>(), normalizeMatchRanges("", listOf(0..0)))
    }
}
