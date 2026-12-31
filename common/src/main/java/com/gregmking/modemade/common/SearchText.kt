// matchRanges is adapted from Refrain (MIT), v1.9.3 711d7d3b56832b8f6f97a116242ef65b163a1960, feature/search/Highlight.kt.
package com.gregmking.modemade.common

import java.text.Normalizer
import java.util.Locale

private val Marks = Regex("\\p{Mn}+")

/**
 * [text] as search compares it: lowercase, without accents ("Ólafur" -> "olafur", "Ça" -> "ca"). Music keeps names in
 * its search index this way, so if this ever changes, that has to be written again.
 */
fun searchKey(text: String): String = Marks.replace(Normalizer.normalize(text, Normalizer.Form.NFD), "").lowercase(Locale.ROOT)

/**
 * Where [words], each already a [searchKey], are in [text], ignoring case and accents, anywhere in the text ("light"
 * in "Lanternlight"). The ranges are in order, don't touch, and never split a character from its marks.
 */
fun matchRanges(text: String, words: List<String>): List<IntRange> {
    if (text.isEmpty() || words.isEmpty()) return emptyList()
    // Fold the whole text, as search does, since a letter can depend on its place: Greek writes the last s of a word
    // differently. Fold each character by itself too, to know where each folded one came from: folding can drop
    // characters (accents typed separately) or turn one into several.
    val folded = searchKey(text)
    val single = StringBuilder()
    val origin = ArrayList<Int>(text.length)
    var at = 0
    while (at < text.length) {
        val from = at
        at += Character.charCount(text.codePointAt(at))
        searchKey(text.substring(from, at)).forEach { single.append(it); origin += from }
    }
    // Greek's s is the only one that may differ. If another ever does, mark nothing rather than the wrong letters.
    if (folded.length != origin.size || folded.indices.any { folded[it] != single[it] && !(folded[it] == 'ς' && single[it] == 'σ') }) return emptyList()

    val marked = BooleanArray(text.length)
    for (word in words) {
        if (word.isEmpty()) continue
        var i = folded.indexOf(word)
        while (i >= 0) {
            // Through the end of the last matched character, including marks that follow it.
            val last = origin[i + word.length - 1]
            var end = last + Character.charCount(text.codePointAt(last))
            while (end < text.length && Character.getType(text[end]) == Character.NON_SPACING_MARK.toInt()) end++
            marked.fill(true, origin[i], end)
            i = folded.indexOf(word, i + 1)
        }
    }
    return buildList {
        var i = 0
        while (i < marked.size) {
            val start = i
            while (i < marked.size && marked[i] == marked[start]) i++
            if (marked[start]) add(start until i)
        }
    }
}
