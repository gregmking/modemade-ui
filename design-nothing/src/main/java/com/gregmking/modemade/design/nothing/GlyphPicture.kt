package com.gregmking.modemade.design.nothing

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * What a player shows on the round matrix of lights on the back of some Nothing phones: 25 by 25 on Phone (3),
 * 13 by 13 on Phone (4a) Pro. A picture is a brightness from 0 to 255 for each light, row by row. Original drawings,
 * with no part of Nothing's software in them.
 */
object GlyphPicture {
    /** One group of lights for each of the last 30 minutes. A minute that is over leaves one dim light. */
    fun sleep(size: Int, minutesLeft: Int): IntArray =
        if (size < LARGE) ring(size, minutesLeft, minutesLeft / SLEEP_MINUTES.toFloat())
        else picture(size) { x, y ->
            val inset = (size - (6 * 3 - 1)) / 2
            val left = x - inset
            val top = y - (size - (5 * 3 - 1)) / 2
            if (left < 0 || top < 0 || left % 3 == 2 || top % 3 == 2 || left / 3 > 5 || top / 3 > 4) return@picture 0
            val minute = top / 3 * 6 + left / 3
            if (minute >= SLEEP_MINUTES - minutesLeft) ON else if (left % 3 == 0 && top % 3 == 0) DIM else 0
        }

    /** How many minutes are left, and [played], from 0 to 1. */
    fun timeLeft(size: Int, minutes: Int, played: Float): IntArray {
        if (size < LARGE) return ring(size, minutes, played)
        val text = minutes.coerceIn(0, 999).toString()
        val scale = if (text.length < 3) 3 else 2
        val from = size / 5
        val until = size - from - 1
        val now = from + ((until - from) * played.coerceIn(0f, 1f)).toInt()
        return picture(size) { x, y ->
            if (y == size - 4) { if (x !in from..until) 0 else if (x <= now) ON else DIM }
            else digit(text, x - (size - text.length * 4 * scale + scale) / 2, y - (size - 4 - 5 * scale) * 5 / 6, scale)
        }
    }

    private fun ring(size: Int, number: Int, part: Float): IntArray {
        val text = number.coerceIn(0, 999).toString()
        val middle = (size - 1) / 2f
        return picture(size) { x, y ->
            val away = hypot(x - middle, y - middle)
            if (away > middle - .8f && away < middle + .6f) {
                val turn = (atan2(x - middle, middle - y) / (2 * PI.toFloat()) + 1) % 1
                if (turn < part) ON else DIM
            } else digit(text, x - (size - text.length * 4 + 1) / 2, y - (size - 5) / 2, 1)
        }
    }

    private inline fun picture(size: Int, light: (Int, Int) -> Int): IntArray {
        val middle = (size - 1) / 2f
        return IntArray(size * size) { i ->
            val x = i % size
            val y = i / size
            if (hypot(x - middle, y - middle) > size / 2f + .05f) 0 else light(x, y)
        }
    }

    private fun digit(text: String, x: Int, y: Int, scale: Int): Int {
        if (x < 0 || y < 0 || y >= 5 * scale) return 0
        val index = x / (4 * scale)
        val column = x % (4 * scale) / scale
        if (index >= text.length || column > 2) return 0
        return if (DIGITS[text[index] - '0'][y / scale * 3 + column] == '#') ON else 0
    }

    private const val LARGE = 20
    private const val SLEEP_MINUTES = 30
    private const val ON = 255
    private const val DIM = 90
    private val DIGITS = listOf(
        "####.##.##.####", ".#.##..#..#.###", "###..#####..###", "###..####..####", "#.##.####..#..#",
        "####..###..####", "####..####.####", "###..#..#.#..#.", "####.#####.####", "####.####..####",
    )
}
