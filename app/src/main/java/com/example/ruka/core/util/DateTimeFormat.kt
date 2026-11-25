package com.example.ruka.core.util

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

private val DAYS = mapOf(
    DayOfWeek.MONDAY to "Senin", DayOfWeek.TUESDAY to "Selasa", DayOfWeek.WEDNESDAY to "Rabu",
    DayOfWeek.THURSDAY to "Kamis", DayOfWeek.FRIDAY to "Jumat", DayOfWeek.SATURDAY to "Sabtu", DayOfWeek.SUNDAY to "Minggu",
)
private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

/** "Senin, 14 Des 2026" */
fun LocalDate.toIndonesian(): String = "${DAYS.getValue(dayOfWeek)}, $day ${MONTHS[month.ordinal]} $year"

/** "09.00", the usual Indonesian clock style. */
fun LocalTime.toHourMinute(): String = "%02d.%02d".format(hour, minute)

/** "09.00–11.00" */
fun timeRange(start: LocalTime, end: LocalTime): String = "${start.toHourMinute()}–${end.toHourMinute()}"
