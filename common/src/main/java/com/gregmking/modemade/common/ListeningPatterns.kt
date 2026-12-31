package com.gregmking.modemade.common

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

/** When a listen began, and how long it played. */
data class ListenTime(val playedAt: Long, val ms: Long)

/** The spans the stats page offers: calendar ones, so "this month" means what a calendar says. */
enum class StatsPeriod { Week, Month, Year, AllTime }

/** Epoch milliseconds, [from] inclusive and [to] exclusive. */
data class StatsRange(val from: Long, val to: Long) {
    companion object {
        /** The calendar [period] that [now] is in, up to now; weeks start on [firstDay]. */
        fun of(period: StatsPeriod, now: ZonedDateTime, firstDay: DayOfWeek): StatsRange {
            val today = now.toLocalDate()
            val start = when (period) {
                StatsPeriod.Week -> today.with(TemporalAdjusters.previousOrSame(firstDay))
                StatsPeriod.Month -> today.withDayOfMonth(1)
                StatsPeriod.Year -> today.withDayOfYear(1)
                StatsPeriod.AllTime -> return StatsRange(0, Long.MAX_VALUE)
            }
            return StatsRange(start.atStartOfDay(now.zone).toInstant().toEpochMilli(), Long.MAX_VALUE)
        }

        /** The whole of [year], in [zone]. */
        fun year(year: Int, zone: ZoneId) = StatsRange(
            LocalDate.of(year, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli(),
            LocalDate.of(year + 1, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli(),
        )
    }
}

/** When listening happens: time played by hour, weekday and month, and days in a row. */
data class ListenPatterns(
    /** Milliseconds played by the hour of day they started in, 0 to 23. */
    val byHour: List<Long>,
    /** Milliseconds played by weekday, Monday first. */
    val byWeekday: List<Long>,
    /** Milliseconds played by month, January first. */
    val byMonth: List<Long>,
    /** Days with a listen. */
    val activeDays: Int,
    /** The most days in a row with a listen. */
    val longestStreak: Int,
    /** The day with the most time played, if any. */
    val busiestDay: LocalDate?,
    val busiestDayMs: Long,
    /** Milliseconds played on each day with a listen. */
    val byDay: Map<LocalDate, Long> = emptyMap(),
) {
    /** The hour of day with the most listening, or null with none. */
    val peakHour: Int? get() = byHour.indices.maxByOrNull { byHour[it] }?.takeIf { byHour[it] > 0 }

    /** The month with the most listening (1 to 12), or null with none. */
    val peakMonth: Int? get() = byMonth.indices.maxByOrNull { byMonth[it] }?.takeIf { byMonth[it] > 0 }?.plus(1)

    companion object {
        /** Buckets [times] (in time order) by the local time in [zone]. */
        fun of(times: List<ListenTime>, zone: ZoneId): ListenPatterns {
            val byHour = LongArray(24)
            val byWeekday = LongArray(7)
            val byMonth = LongArray(12)
            val byDay = LinkedHashMap<LocalDate, Long>()
            for (t in times) {
                val at = Instant.ofEpochMilli(t.playedAt).atZone(zone)
                byHour[at.hour] += t.ms
                byWeekday[at.dayOfWeek.value - 1] += t.ms
                byMonth[at.monthValue - 1] += t.ms
                val day = at.toLocalDate()
                byDay[day] = (byDay[day] ?: 0) + t.ms
            }
            var longest = 0
            var run = 0
            var last: LocalDate? = null
            for (day in byDay.keys.sorted()) {
                run = if (last != null && day == last.plusDays(1)) run + 1 else 1
                longest = maxOf(longest, run)
                last = day
            }
            val busiest = byDay.maxByOrNull { it.value }
            return ListenPatterns(
                byHour.toList(), byWeekday.toList(), byMonth.toList(),
                activeDays = byDay.size,
                longestStreak = longest,
                busiestDay = busiest?.key,
                busiestDayMs = busiest?.value ?: 0,
                byDay = byDay,
            )
        }
    }
}

/**
 * Whole minutes of listening for [ms], rounded to the nearest minute and never 0 once any time
 * has been recorded (so a 30–59 second listen doesn't show "0 minutes").
 */
fun playedMinutes(ms: Long): Long = if (ms <= 0) 0L else ((ms + 30_000) / 60_000).coerceAtLeast(1L)
