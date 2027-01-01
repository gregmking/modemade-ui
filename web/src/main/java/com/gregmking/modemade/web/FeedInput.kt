package com.gregmking.modemade.web

import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.io.InputStream

/**
 * Bounds a feed's decoded bytes before HTML entity normalization or XML parsing, without holding
 * a second copy of the feed. A byte beyond the limit is an error, not a synthetic EOF: the caller
 * must not merge a truncated archive. Keep the failure sticky in case a buffering layer catches
 * an IOException after a partial read.
 */
internal class FeedInput(
    private val input: InputStream,
    maxBytes: Int,
    private val checkActive: () -> Unit,
) : InputStream() {
    private var remaining = maxBytes.also { require(it >= 0) }
    private var failure: IOException? = null
    private var cancelled: CancellationException? = null

    /** A pull parser may wrap exceptions from the input stream (including cancellation). */
    fun ensureActive() {
        cancelled?.let { throw it }
        checkActive()
    }

    override fun read(): Int = checkedRead {
        if (remaining == 0) boundary()
        else input.read().also { if (it >= 0) remaining-- }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (offset < 0 || length < 0 || offset > buffer.size - length) throw IndexOutOfBoundsException()
        if (length == 0) return 0
        return checkedRead {
            if (remaining == 0) boundary()
            else input.read(buffer, offset, minOf(length, remaining)).also {
                if (it > 0) remaining -= it
            }
        }
    }

    private inline fun checkedRead(read: () -> Int): Int {
        return try {
            ensureActive()
            failure?.let { throw it }
            read()
        } catch (e: CancellationException) {
            cancelled = e
            throw e
        } catch (e: IOException) {
            failure = e
            throw e
        }
    }

    private fun boundary(): Int {
        if (input.read() != -1) throw IOException("Decoded feed exceeds limit")
        return -1
    }

    /** Finish counting the response even if the XML parser returned at the channel's end. */
    fun finish() {
        val buffer = ByteArray(8192)
        while (read(buffer) != -1) { /* discard */ }
    }

    override fun close() = input.close()
}
