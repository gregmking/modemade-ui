package com.gregmking.modemade.web

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.DateTimeParseException
import java.util.Locale

/** Reads the dates in feeds. */
object FeedDate {
    // RFC 822 dates as feeds actually write them: with or without the weekday or seconds, with
    // one-digit days, and with named zones (GMT, EST, PDT) or numeric offsets.
    private val rfc822: List<DateTimeFormatter> = listOf(
        "EEE, d MMM yyyy HH:mm:ss Z", "EEE, d MMM yyyy HH:mm:ss z", "EEE, d MMM yyyy HH:mm Z", "EEE, d MMM yyyy HH:mm z",
        "d MMM yyyy HH:mm:ss Z", "d MMM yyyy HH:mm:ss z", "EEE, d MMM yy HH:mm:ss Z", "EEE, d MMM yy HH:mm:ss z",
    ).map {
        DateTimeFormatterBuilder().parseCaseInsensitive().parseLenient().appendPattern(it).toFormatter(Locale.ENGLISH)
    }

    private val usZones = mapOf(
        "EST" to "-0500", "EDT" to "-0400", "CST" to "-0600", "CDT" to "-0500",
        "MST" to "-0700", "MDT" to "-0600", "PST" to "-0800", "PDT" to "-0700",
        "UT" to "+0000", "UTC" to "+0000", "GMT" to "+0000", "Z" to "+0000",
    )

    /** An RSS (or ISO 8601) date in epoch milliseconds, or null when it can't be read. */
    fun parse(raw: String): Long? {
        val s = raw.trim().replace(Regex("\\s+"), " ")
        if (s.isEmpty()) return null
        // Named US zones read the same in every locale; java.time's own names vary by JDK.
        val normalized = Regex("\\s([A-Za-z]{1,3})$").find(s)?.let { m ->
            usZones[m.groupValues[1].uppercase(Locale.ROOT)]?.let { s.substring(0, m.range.first) + " " + it }
        } ?: s
        for (f in rfc822) {
            try {
                return ZonedDateTime.parse(normalized, f).toInstant().toEpochMilli()
            } catch (_: DateTimeParseException) {}
        }
        try { return OffsetDateTime.parse(s).toInstant().toEpochMilli() } catch (_: DateTimeParseException) {}
        try { return LocalDateTime.parse(s).toInstant(ZoneOffset.UTC).toEpochMilli() } catch (_: DateTimeParseException) {}
        try { return LocalDate.parse(s).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() } catch (_: DateTimeParseException) {}
        // Without its weekday, in case the weekday is wrong or misspelled ("Thurs").
        val comma = normalized.indexOf(',')
        if (comma in 1..9) {
            val rest = normalized.substring(comma + 1).trim()
            for (f in rfc822) {
                try { return ZonedDateTime.parse(rest, f).toInstant().toEpochMilli() } catch (_: DateTimeParseException) {}
            }
        }
        return null
    }
}
