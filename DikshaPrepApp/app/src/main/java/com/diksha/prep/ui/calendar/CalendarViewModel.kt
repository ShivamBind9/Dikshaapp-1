package com.diksha.prep.ui.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import com.diksha.prep.DikshaApplication
import com.diksha.prep.data.db.DailyRecord
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as DikshaApplication).repository

    // ── Displayed month ────────────────────────────────────────────────────────

    private val _displayedMonth = MutableLiveData(YearMonth.now())
    val displayedMonth: LiveData<YearMonth> = _displayedMonth

    fun nextMonth() { _displayedMonth.value = _displayedMonth.value?.plusMonths(1) }
    fun prevMonth() { _displayedMonth.value = _displayedMonth.value?.minusMonths(1) }

    // ── Calendar grid ──────────────────────────────────────────────────────────

    /**
     * Emits a Pair<YearMonth, List<CalendarCell>> whenever the displayed month changes
     * OR the underlying DB records for that month change.
     */
    val calendarData: LiveData<Pair<YearMonth, List<CalendarCell>>> =
        _displayedMonth.switchMap { ym ->
            repository.getRecordsForMonth(ym.year, ym.monthValue)
                .map { records -> Pair(ym, buildCalendarCells(ym, records)) }
                .asLiveData()
        }

    // ── Month summary ──────────────────────────────────────────────────────────

    data class MonthSummary(val full: Int, val partial: Int, val low: Int)

 val monthSummary: LiveData<MonthSummary> =
    _displayedMonth.switchMap { ym ->
        repository.getRecordsForMonth(ym.year, ym.monthValue)
            .map { records ->

                val totalDays = ym.lengthOfMonth()
                val recordMap = records.associateBy { it.date }

                var full = 0
                var partial = 0
                var low = 0

                for (day in 1..totalDays) {
                    val date = ym.atDay(day).toString()
                    val record = recordMap[date]

                    val percent = record?.completionPercentage ?: 0

                    when {
                        percent >= 100 -> full++
                        percent >= 50 -> partial++
                        else -> low++
                    }
                }

                MonthSummary(full, partial, low)
            }
            .asLiveData()
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private fun buildCalendarCells(ym: YearMonth, records: List<DailyRecord>): List<CalendarCell> {
        val recordMap = records.associateBy { it.date }
        val today     = LocalDate.now()
        val firstDay  = ym.atDay(1)
        val lastDay   = ym.atEndOfMonth()

        // Sunday-first: MONDAY=1 → offset 1, SUNDAY=7 → offset 0
        val offset = firstDay.dayOfWeek.value % 7

        val cells = mutableListOf<CalendarCell>()

        // Leading empty cells
        repeat(offset) { cells.add(CalendarCell.Empty) }

        // Day cells
        for (day in 1..lastDay.dayOfMonth) {
            val date    = ym.atDay(day)
            val dateStr = date.toString()
            val record  = recordMap[dateStr]
            cells.add(
                CalendarCell.Day(
                    date              = date,
                   completionPercent = record?.completionPercentage ?: 0,
                    hasRecord         = record != null,
                    isToday           = date == today
                )
            )
        }

        return cells
    }
}
