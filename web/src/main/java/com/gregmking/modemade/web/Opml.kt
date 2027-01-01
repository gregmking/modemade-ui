package com.gregmking.modemade.web

import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.CancellationException

/** One feed in an OPML file. */
data class OpmlFeed(val url: String, val title: String?)

/** The file isn't OPML an app can read. */
class OpmlException(cause: Throwable? = null) : Exception("Not an OPML file", cause)

/**
 * OPML, the file podcast and reading apps use to move subscriptions between them. Reading takes every
 * outline with a feed address, however the other app nested them in folders.
 */
object Opml {
    // Count folder and duplicate outlines too; a complete bounded document is required.
    const val MAX_BYTES = 8 * 1024 * 1024
    const val MAX_OUTLINES = 10_000
    const val MAX_FIELD_CHARS = 16 * 1024
    const val MAX_DEPTH = 64
    private const val MAX_EVENTS = 100_000
    private const val MAX_ATTRIBUTES = 64

    fun parse(input: InputStream, parser: XmlPullParser): List<OpmlFeed> {
        val feeds = mutableListOf<OpmlFeed>()
        var sawOpml = false
        var closedOpml = false
        var outlines = 0
        var events = 0
        try {
            val bytes = input.readNBytes(MAX_BYTES + 1)
            if (bytes.size > MAX_BYTES) throw OpmlException()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(ByteArrayInputStream(bytes), null)
            while (true) {
                val event = parser.nextToken()
                if (++events > MAX_EVENTS || parser.depth > MAX_DEPTH) throw OpmlException()
                if (event == XmlPullParser.END_DOCUMENT) break
                if (event == XmlPullParser.DOCDECL) throw OpmlException()
                if (parser.depth == 0 && event == XmlPullParser.TEXT && !parser.text.isNullOrBlank()) throw OpmlException()
                if (event == XmlPullParser.END_TAG && parser.depth == 1) closedOpml = true
                if (event != XmlPullParser.START_TAG) continue
                if (parser.attributeCount > MAX_ATTRIBUTES ||
                    (0 until parser.attributeCount).any { parser.getAttributeValue(it).length > MAX_FIELD_CHARS }) {
                    throw OpmlException()
                }
                if (parser.depth == 1) {
                    if (sawOpml || !parser.name.equals("opml", ignoreCase = true)) throw OpmlException()
                    sawOpml = true
                }
                if (parser.name.equals("outline", ignoreCase = true)) {
                    if (++outlines > MAX_OUTLINES) throw OpmlException()
                    val url = attr(parser, "xmlUrl") ?: attr(parser, "xmlurl") ?: attr(parser, "url")?.takeIf { attr(parser, "type") == "rss" }
                    if (url != null) feeds += OpmlFeed(url, attr(parser, "title") ?: attr(parser, "text"))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: OpmlException) {
            throw e
        } catch (e: Exception) {
            throw OpmlException(e)
        }
        if (!sawOpml || !closedOpml) throw OpmlException()
        return feeds.distinctBy { it.url }
    }

    /** Validate directly constructed feed lists before any follow begins. */
    fun validateFeeds(feeds: List<OpmlFeed>) {
        if (feeds.size > MAX_OUTLINES || feeds.any {
                it.url.length > MAX_FIELD_CHARS || (it.title?.length ?: 0) > MAX_FIELD_CHARS
            } || feeds.sumOf { it.url.length.toLong() + (it.title?.length ?: 0) } > MAX_BYTES) throw OpmlException()
    }

    /** Produce a completely encoded, importer-compatible document, headed [title], before opening a destination. */
    fun write(feeds: List<OpmlFeed>, title: String, created: String): String =
        encode(feeds, title, created).toString(Charsets.UTF_8)

    fun encode(feeds: List<OpmlFeed>, title: String, created: String, maxBytes: Int = MAX_BYTES): ByteArray {
        validateFeeds(feeds)
        if (maxBytes !in 0..MAX_BYTES) throw OpmlException()
        if (title.length > MAX_FIELD_CHARS || created.length > MAX_FIELD_CHARS) throw OpmlException()
        val out = ByteArrayOutputStream()
        fun append(text: String) {
            val bytes = text.toByteArray(Charsets.UTF_8)
            if (bytes.size > maxBytes - out.size()) throw OpmlException()
            out.write(bytes)
        }
        append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        append("<opml version=\"2.0\">\n")
        append("  <head>\n    <title>" + escape(title) + "</title>\n    <dateCreated>" + escape(created) + "</dateCreated>\n  </head>\n")
        append("  <body>\n")
        for (feed in feeds) {
            // URLs are identities, not presentation: never silently trim, drop or change them.
            if (feed.url.isBlank() || feed.url != feed.url.trim() || feed.url.any { it.isWhitespace() }) throw OpmlException()
            val name = escape(feed.title ?: feed.url)
            append("    <outline type=\"rss\" text=\"" + name + "\" title=\"" + name +
                "\" xmlUrl=\"" + escape(feed.url) + "\"/>\n")
        }
        append("  </body>\n</opml>\n")
        return out.toByteArray()
    }

    private fun attr(p: XmlPullParser, name: String): String? =
        p.getAttributeValue(null, name)?.trim()?.takeIf { it.isNotEmpty() }

    /** XML 1.0 valid Unicode only; numeric whitespace references preserve attribute values. */
    private fun escape(s: String): String = buildString {
        var index = 0
        while (index < s.length) {
            val cp = s.codePointAt(index)
            when (cp) {
                0x26 -> append("&amp;")
                0x3c -> append("&lt;")
                0x3e -> append("&gt;")
                0x22 -> append("&quot;")
                0x27 -> append("&apos;")
                0x9 -> append("&#x9;")
                0xa -> append("&#xA;")
                0xd -> append("&#xD;")
                in 0x20..0xd7ff, in 0xe000..0xfffd, in 0x10000..0x10ffff -> appendCodePoint(cp)
                else -> throw OpmlException()
            }
            index += Character.charCount(cp)
        }
    }
}
