package com.gregmking.modemade.design.nothing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class GlyphPictureTest {
    private fun lit(picture: IntArray) = picture.count { it == 255 }
    private fun drawn(size: Int, picture: IntArray) = picture.toList().chunked(size).joinToString("\n") { row -> row.joinToString("") { if (it == 255) "#" else if (it > 0) "+" else "." } }

    @Test fun aMinuteIsFourLights() {
        assertEquals(18 * 4, lit(GlyphPicture.sleep(25, 18)))
        assertEquals(0, lit(GlyphPicture.sleep(25, 0)))
        assertEquals("no more than there is room for", 30 * 4, lit(GlyphPicture.sleep(25, 45)))
    }

    @Test fun nothingIsDrawnWhereThereAreNoLights() {
        for (size in listOf(13, 25)) for (picture in listOf(GlyphPicture.sleep(size, 18), GlyphPicture.timeLeft(size, 125, .5f), GlyphPicture.timeLeft(size, 25, 1f))) {
            assertEquals(size * size, picture.size)
            picture.forEachIndexed { i, light ->
                if (light > 0) assertTrue(hypot(i % size - (size - 1) / 2f, i / size - (size - 1) / 2f) <= size / 2f + .05f)
            }
        }
    }

    @Test fun everyNumberLooksDifferent() {
        for (size in listOf(13, 25)) assertEquals(100, (0..99).map { GlyphPicture.timeLeft(size, it, .5f).toList() }.toSet().size)
    }

    @Test fun theLineAndTheRingFollowThePosition() {
        for (size in listOf(13, 25)) {
            val lights = listOf(0f, .25f, .5f, 1f).map { lit(GlyphPicture.timeLeft(size, 25, it)) }
            assertEquals(lights.sorted(), lights)
            assertNotEquals(lights.first(), lights.last())
        }
    }

    @Test fun aSmallMatrixHasTheNumberInARing() = assertEquals(
        """
        ....++###....
        ..+++...###..
        .++.......##.
        .+.........#.
        ++..#..###.##
        +..##..#.#..#
        +...#..###..#
        +...#..#.#..#
        ++.###.###.##
        .+.........#.
        .++.......##.
        ..+##...###..
        ....#####....
        """.trimIndent(), drawn(13, GlyphPicture.sleep(13, 18)),
    )
}
