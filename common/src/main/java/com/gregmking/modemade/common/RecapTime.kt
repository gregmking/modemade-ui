package com.gregmking.modemade.common

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.LocalDate
import java.time.Month
import java.time.ZonedDateTime

/**
 * Today's date, and again whenever it changes, so what depends on it (the recap row, which years
 * have a recap) moves on at midnight without waiting for a listen. Checks each [every] ms rather
 * than sleeping until midnight: delays don't run while the phone sleeps, and the zone can change.
 */
fun today(
    every: Long = 60_000,
    now: () -> ZonedDateTime = { ZonedDateTime.now() },
): Flow<LocalDate> = flow {
    while (true) {
        emit(now().toLocalDate())
        delay(every)
    }
}.distinctUntilChanged()

private fun lastRecapYear(today: LocalDate): Int = if (today.month == Month.DECEMBER) today.year else today.year - 1

/** The year whose Recap is new, from December 1 through January 7. It still needs listening in that year. */
fun newRecapYear(today: LocalDate): Int? =
    lastRecapYear(today).takeIf { today.month == Month.DECEMBER || today.dayOfYear <= 7 }

/** The current year becomes a Recap in December; gap years never acquire fake recaps. */
fun recapYears(playYears: Collection<Int>, today: LocalDate): List<Int> =
    playYears.asSequence().filter { it <= lastRecapYear(today) }.distinct().sortedDescending().toList()
