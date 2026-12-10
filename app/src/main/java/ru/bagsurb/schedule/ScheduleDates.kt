package ru.bagsurb.schedule

import java.time.DayOfWeek
import java.time.LocalDate

internal object ScheduleDates {
    @JvmStatic fun studyDay(day: LocalDate): LocalDate =
        if (day.dayOfWeek == DayOfWeek.SUNDAY) day.plusDays(1) else day

    @JvmStatic fun shiftDay(current: LocalDate, weekly: Boolean, direction: Int): LocalDate {
        var next = if (weekly) current.plusWeeks(direction.toLong()) else current.plusDays(direction.toLong())
        if (next.dayOfWeek == DayOfWeek.SUNDAY) {
            next = next.plusDays(if (direction >= 0) 1 else -1)
        }
        return studyDay(next)
    }
}
