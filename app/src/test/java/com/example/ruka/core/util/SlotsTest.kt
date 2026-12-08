package com.example.ruka.core.util

import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class SlotsTest {
    @Test
    fun `slots run hourly from 07 to 21`() {
        assertEquals(7, Slots.hours.first)
        assertEquals(20, Slots.hours.last)
        assertEquals(14, Slots.hours.count())
    }

    @Test
    fun `a booking occupies every hour it overlaps`() {
        val taken = Slots.occupied(listOf(LocalTime(9, 0) to LocalTime(11, 0), LocalTime(13, 30) to LocalTime(14, 15)))

        assertEquals(setOf(9, 10, 13, 14), taken)
    }
}
