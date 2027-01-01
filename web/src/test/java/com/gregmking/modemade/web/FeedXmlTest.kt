package com.gregmking.modemade.web

import java.io.IOException
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test
import org.kxml2.io.KXmlParser
import org.xmlpull.v1.XmlPullParser

class FeedXmlTest {
    /** The text of the first title. */
    private fun title(xml: String, maxBytes: Int = FeedXml.MAX_BYTES, checkActive: () -> Unit = {}): String? =
        FeedXml.read(xml.byteInputStream(), KXmlParser(), "UTF-8", maxBytes, checkActive) { p ->
            while (p.next() != XmlPullParser.END_DOCUMENT) {
                if (p.eventType != XmlPullParser.START_TAG) continue
                if (p.name == "title") return@read p.elementText()
                if (p.name == "ignored") p.skipElement()
            }
            null
        }

    @Test fun `text is read with its CDATA and HTML's named codes`() {
        assertEquals("Caf\u00e9 & <b>bar</b>", title("<rss><title> Caf&eacute; &amp; <![CDATA[<b>bar</b>]]> </title></rss>"))
        assertEquals("&nbsp;", title("<rss><title><![CDATA[&nbsp;]]></title></rss>"))
    }

    @Test fun `skipping leaves out everything inside`() {
        assertEquals("B", title("<rss><ignored><title>A</title></ignored><title>B</title></rss>"))
    }

    @Test fun `a blank attribute counts as missing`() {
        val read = FeedXml.read("<a b=' ' c=' d '/>".byteInputStream(), KXmlParser()) { p -> p.next(); listOf(p.attribute("b"), p.attribute("c"), p.attribute("e")) }
        assertEquals(listOf(null, "d", null), read)
    }

    @Test fun `a document without what is looked for gives null, and one that isn't XML fails`() {
        assertNull(title("<html><body/></html>"))
        assertThrows(FeedException::class.java) { title("<rss><title>A</rss>") }
    }

    @Test fun `what comes after the part that was read still counts toward the limit`() {
        val xml = "<rss><title>A</title></rss>"
        assertEquals("A", title(xml, xml.length))
        assertThrows(FeedException::class.java) { title(xml + " ".repeat(20_000), xml.length + 10_000) }
    }

    @Test fun `long fields and deep elements fail, skipped ones too`() {
        assertThrows(FeedException::class.java) { title("<rss><title>" + "x".repeat(FeedXml.MAX_FIELD_CHARS + 1) + "</title></rss>") }
        assertThrows(FeedException::class.java) { title("<rss><title a='" + "x".repeat(FeedXml.MAX_FIELD_CHARS + 1) + "'/></rss>") }
        assertThrows(FeedException::class.java) { title("<rss>" + "<ignored>".repeat(100) + "</ignored>".repeat(100) + "</rss>") }
    }

    @Test fun `cancelling stays cancelling, at the first read and at a later one`() {
        for (at in 1..2) {
            val cancelled = CancellationException("cancelled")
            var checks = 0
            val error = assertThrows(CancellationException::class.java) {
                title("<rss><title>" + "x".repeat(40_000) + "</title></rss>") { if (++checks == at) throw cancelled }
            }
            assertSame(cancelled, error)
        }
    }

    @Test fun `too long stays too long once the extra byte was read`() {
        val stream = FeedInput("ab".byteInputStream(), 1) {}
        assertEquals('a'.code, stream.read())
        assertThrows(IOException::class.java) { stream.read() }
        assertThrows(IOException::class.java) { stream.finish() }
    }
}
