package com.example.ruka.core.util

import kotlinx.datetime.LocalTime

/** GKM opens 07.00–21.00; bookings are made in whole-hour slots. A slot is named by its start hour. */
object Slots {
    val hours: IntRange = 7..20

    /** Start hours of every slot that overlaps one of [ranges]. */
    fun occupied(ranges: List<Pair<LocalTime, LocalTime>>): Set<Int> =
        hours.filterTo(mutableSetOf()) { h ->
            val start = LocalTime(h, 0)
            val end = LocalTime(h + 1, 0)
            ranges.any { (from, to) -> from < end && to > start }
        }
}
