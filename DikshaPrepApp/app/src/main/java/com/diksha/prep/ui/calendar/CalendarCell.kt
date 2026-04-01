package com.diksha.prep.ui.calendar

import java.time.LocalDate

/** Represents a single cell in the monthly calendar grid. */
sealed class CalendarCell {

    /** An empty padding cell (before the 1st of the month). */
    object Empty : CalendarCell()

    /** A real calendar day cell. */
    data class Day(
        val date: LocalDate,
        /** -1 if no record exists (future date); 0-100 otherwise. */
        val completionPercent: Int,
        val hasRecord: Boolean,
        val isToday: Boolean
    ) : CalendarCell()
}
