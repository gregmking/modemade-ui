package com.gregmking.modemade.common

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchTextTest {
    private fun marked(text: String, vararg words: String) = matchRanges(text, words.map(::searchKey)).map { text.substring(it) }

    @Test fun ignoresCaseAndAccents() {
        assertEquals("olafur arnalds", searchKey("Ólafur Arnalds"))
        assertEquals("ca plane", searchKey("Ça plane"))
    }

    @Test fun matchesInsideWords() {
        assertEquals(listOf("light"), marked("Lanternlight", "light"))
        assertEquals(listOf("Light"), marked("Porch Light Summer", "LIGHT"))
    }

    @Test fun marksTheTextAsItIsWritten() {
        assertEquals(listOf("Ólaf"), marked("Ólafur Arnalds", "olaf"))
        assertEquals(listOf("O\u0301laf"), marked("O\u0301lafur", "olaf"))
        assertEquals(listOf("Café", "cafe"), marked("Café to cafe", "CAFE"))
        assertEquals(listOf("Echo"), marked("😀Echo", "echo"))
    }

    @Test fun findsGreekWordsByTheirLastLetter() {
        assertEquals(listOf("ΟΣ"), marked("ΟΣ", "ΟΣ"))
        assertEquals(listOf("ΟΣ"), marked("😀ΟΣ", "ΟΣ"))
        assertEquals(listOf("ΌΣ"), marked("ΌΣ", "ος"))
    }

    @Test fun keepsVowelSignsAndJoinsMatches() {
        assertEquals(listOf("किताब"), marked("मेरी किताब", "किताब"))
        assertEquals(listOf("Vale", "Lantern"), marked("Vale · Lanternlight", "lantern", "vale"))
        assertEquals(listOf("aaaa"), marked("aaaa", "aa", "aaa"))
    }

    @Test fun nothingToFindMarksNothing() {
        assertEquals(emptyList<String>(), marked("History on Foot"))
        assertEquals(emptyList<String>(), marked("", "history"))
        assertEquals(emptyList<String>(), marked("History on Foot", ""))
    }
}
