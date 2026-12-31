package com.gregmking.modemade.design.api

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle

/**
 * Inclusive UTF-16 ranges into the exact displayed text. Discard malformed ranges and
 * boundaries splitting a surrogate pair; merge overlapping and adjacent valid ranges.
 */
fun normalizeMatchRanges(text: String, ranges: List<IntRange>): List<IntRange> {
    fun boundary(index: Int): Boolean =
        index == 0 || index == text.length ||
            !(text[index - 1].isHighSurrogate() && text[index].isLowSurrogate())

    val valid = ranges.filter {
        !it.isEmpty() && it.first >= 0 && it.last < text.length &&
            boundary(it.first) && boundary(it.last + 1)
    }.sortedBy { it.first }
    if (valid.isEmpty()) return emptyList()
    val merged = mutableListOf<IntRange>()
    var current = valid.first()
    for (next in valid.drop(1)) {
        if (next.first <= current.last + 1) current = current.first..maxOf(current.last, next.last)
        else { merged += current; current = next }
    }
    merged += current
    return merged
}

/**
 * A single semantic text node, with skin-supplied readable emphasis on normalized matches.
 * Only the ink changes: bold letters are wider, so a title could wrap as its match grows.
 */
fun highlightedMatches(text: String, ranges: List<IntRange>, ink: Color): AnnotatedString =
    AnnotatedString.Builder(text).apply {
        for (range in normalizeMatchRanges(text, ranges)) {
            addStyle(SpanStyle(color = ink), range.first, range.last + 1)
        }
    }.toAnnotatedString()
