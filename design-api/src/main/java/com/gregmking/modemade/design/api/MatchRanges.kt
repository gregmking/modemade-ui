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
 * How words that match a search look: a tint of the [accent] behind them, as a marker would leave, and full [ink].
 * Bold letters are wider, so a title could wrap as its match grows; a tint takes no room, and shows without telling colors apart.
 */
fun matchStyle(accent: Color, ink: Color = Color.Unspecified): SpanStyle = SpanStyle(color = ink, background = accent.copy(alpha = 0.2f))

/** A single semantic text node, with the skin's [style] on normalized matches. */
fun highlightedMatches(text: String, ranges: List<IntRange>, style: SpanStyle): AnnotatedString =
    AnnotatedString.Builder(text).apply {
        for (range in normalizeMatchRanges(text, ranges)) addStyle(style, range.first, range.last + 1)
    }.toAnnotatedString()
