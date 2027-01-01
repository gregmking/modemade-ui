package com.gregmking.modemade.web

import java.io.InputStream
import kotlinx.coroutines.CancellationException
import org.xmlpull.v1.XmlPullParser

/** The address didn't answer with a feed that can be read. */
class FeedException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Reads the XML of a feed within limits, so that a broken or hostile one can't use up the phone's
 * memory. What its elements mean is up to the app.
 */
object FeedXml {
    // Generous, for large archives. Object and field counts are bounded too, because tiny tags can
    // expand into many objects in memory.
    const val MAX_BYTES = 32 * 1024 * 1024
    const val MAX_FIELD_CHARS = 256 * 1024
    private const val MAX_EVENTS = 500_000
    private const val MAX_DEPTH = 64
    private const val MAX_ATTRIBUTES = 128

    /**
     * What [read] makes of the document, or null if it makes nothing of it. [read] gets the parser
     * before the first element and may stop early: the rest still counts toward [maxBytes], which
     * are decoded bytes. [parser] is Android's own (Xml.newPullParser()) in an app, and kXML in tests.
     */
    fun <T : Any> read(
        input: InputStream,
        parser: XmlPullParser,
        encoding: String? = null,
        maxBytes: Int = MAX_BYTES,
        checkActive: () -> Unit = {},
        read: (XmlPullParser) -> T?,
    ): T? {
        val bounded = FeedInput(input, maxBytes, checkActive)
        val p = LimitedParser(parser)
        try {
            p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            p.setInput(HtmlCodes(bounded), encoding)
            return read(p)?.also { bounded.finish() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // kXML can wrap cancellation during input detection in XmlPullParserException.
            // Check both the recorded input cancellation and the current coroutine context.
            bounded.ensureActive()
            if (e is FeedException) throw e
            throw FeedException("Not a readable feed", e)
        }
    }

    /** All reads, skipped elements included, share the structural budget. */
    private class LimitedParser(private val parser: XmlPullParser) : XmlPullParser by parser {
        private var events = 0

        override fun next(): Int {
            val event = parser.next()
            if (++events > MAX_EVENTS || parser.depth > MAX_DEPTH) throw FeedException("Feed structure exceeds limit")
            if (event == XmlPullParser.START_TAG) {
                val count = parser.attributeCount
                if (count > MAX_ATTRIBUTES || (0 until count).any { parser.getAttributeValue(it).length > MAX_FIELD_CHARS }) {
                    throw FeedException("Feed attributes exceed limit")
                }
            }
            return event
        }
    }
}

/** The text inside the current element, CDATA included, leaving the parser on its end tag. */
fun XmlPullParser.elementText(): String {
    val out = StringBuilder()
    val start = depth
    while (next() != XmlPullParser.END_DOCUMENT) {
        when (eventType) {
            XmlPullParser.TEXT, XmlPullParser.CDSECT, XmlPullParser.ENTITY_REF -> text?.let {
                if (it.length > FeedXml.MAX_FIELD_CHARS - out.length) throw FeedException("Feed text exceeds limit")
                out.append(it)
            }
            XmlPullParser.END_TAG -> if (depth == start) break
        }
    }
    return out.toString().trim()
}

/** Skips the current element and everything inside it. */
fun XmlPullParser.skipElement() {
    if (eventType != XmlPullParser.START_TAG) return
    var level = 1
    while (level > 0) {
        when (next()) {
            XmlPullParser.START_TAG -> level++
            XmlPullParser.END_TAG -> level--
            XmlPullParser.END_DOCUMENT -> return
        }
    }
}

/** An attribute without a namespace, or null when it's missing or blank. */
fun XmlPullParser.attribute(name: String): String? = getAttributeValue(null, name)?.trim()?.takeIf { it.isNotEmpty() }
