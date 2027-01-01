package com.gregmking.modemade.web

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kxml2.io.KXmlParser

class OpmlTest {
    private fun parse(xml: String) = Opml.parse(xml.byteInputStream(), KXmlParser())

    @Test fun readsFeedsInFolders() {
        val feeds = parse(
            """
            <?xml version="1.0"?>
            <opml version="1.0"><head><title>Pocket</title></head><body>
              <outline text="feeds">
                <outline type="rss" text="Paper Trail" xmlUrl="https://example.com/pt"/>
                <outline text="Small Engines" xmlUrl="https://example.com/se"/>
              </outline>
              <outline type="rss" title="Paper Trail again" xmlUrl="https://example.com/pt"/>
              <outline text="A folder with nothing"/>
            </body></opml>
            """.trimIndent(),
        )
        assertEquals(listOf(OpmlFeed("https://example.com/pt", "Paper Trail"), OpmlFeed("https://example.com/se", "Small Engines")), feeds)
    }

    @Test fun roundTrips() {
        val feeds = listOf(OpmlFeed("https://example.com/a?x=1&y=2", "Tom & Jerry's \"Show\""), OpmlFeed("https://example.com/b", null))
        val written = Opml.write(feeds, TITLE, "Fri, 18 Dec 2026 12:00:00 GMT")
        assertEquals(listOf(feeds[0], OpmlFeed("https://example.com/b", "https://example.com/b")), parse(written))
    }

    @Test fun theFileIsNamedByTheApp() {
        assertTrue("<title>Sites &amp; shows</title>" in Opml.write(emptyList(), "Sites & shows", "date"))
    }

    @Test fun rejectsOtherFiles() {
        assertThrows(OpmlException::class.java) { parse("<rss><channel/></rss>") }
        assertThrows(OpmlException::class.java) { parse("hello") }
    }

    @Test fun rejectsOversizedTrailingBytesBeforeReturningAnyFeeds() {
        val valid = "<opml><body><outline xmlUrl=\"https://example.com/first\"/></body></opml>"
        assertThrows(OpmlException::class.java) { parse(valid + " ".repeat(Opml.MAX_BYTES)) }
    }

    @Test fun rejectsExcessDepthDuplicateAndFolderOutlinesAndLongFields() {
        assertThrows(OpmlException::class.java) { parse("<opml>" + "<outline>".repeat(Opml.MAX_DEPTH) + "</outline>".repeat(Opml.MAX_DEPTH) + "</opml>") }
        assertThrows(OpmlException::class.java) { parse("<opml>" + "<outline text=\"folder\"/>".repeat(Opml.MAX_OUTLINES + 1) + "</opml>") }
        assertThrows(OpmlException::class.java) { parse("<opml><outline xmlUrl=\"https://example.com/a\" title=\"" + "x".repeat(Opml.MAX_FIELD_CHARS + 1) + "\"/></opml>") }
    }

    @Test fun rejectsMalformedOrNonOpmlRootAndDoctype() {
        assertThrows(OpmlException::class.java) { parse("<opml><outline xmlUrl=\"https://example.com/a\"/>") }
        assertThrows(OpmlException::class.java) { parse("<other><opml/></other>") }
        assertThrows(OpmlException::class.java) { parse("<!DOCTYPE opml [<!ENTITY x 'abc'>]><opml/>") }
    }

    @Test fun exactByteBudgetAndDuplicateEntriesRemainCompatible() {
        val valid = "<opml><outline xmlUrl=\"https://example.com/a\"/><outline xmlUrl=\"https://example.com/a\"/></opml>"
        assertEquals(listOf(OpmlFeed("https://example.com/a", null)), parse(valid + " ".repeat(Opml.MAX_BYTES - valid.length)))
    }

    @Test fun encodedByteBoundaryCountsUnicodeAndEscaping() {
        val feeds = listOf(OpmlFeed("https://example.com/é?a=1&b=2", "東京 & \"Écoute\" 🎧"))
        val expected = Opml.write(feeds, TITLE, "synthetic date").toByteArray(Charsets.UTF_8)
        org.junit.Assert.assertArrayEquals(expected, Opml.encode(feeds, TITLE, "synthetic date", expected.size))
        assertThrows(OpmlException::class.java) { Opml.encode(feeds, TITLE, "synthetic date", expected.size - 1) }
        assertEquals(feeds, parse(expected.toString(Charsets.UTF_8)))
    }

    @Test fun exportRejectsLimitsRatherThanDroppingOrTruncatingFollows() {
        assertThrows(OpmlException::class.java) {
            Opml.write(listOf(OpmlFeed("https://example.com/a", "x".repeat(Opml.MAX_FIELD_CHARS + 1))), TITLE, "date")
        }
        assertThrows(OpmlException::class.java) {
            Opml.write(List(Opml.MAX_OUTLINES + 1) { OpmlFeed("https://example.com/$it", null) }, TITLE, "date")
        }
        val costlyTitle = "界&".repeat(4_096)
        assertThrows(OpmlException::class.java) {
            Opml.write(List(300) { OpmlFeed("https://example.com/$it", costlyTitle) }, TITLE, "date")
        }
        assertThrows(OpmlException::class.java) { Opml.write(listOf(OpmlFeed("https://example.com/a\u0000", null)), TITLE, "date") }
    }

    private companion object {
        const val TITLE = "Subscriptions"
    }
}
