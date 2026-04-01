package com.diksha.prep.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.diksha.prep.DikshaApplication
import com.diksha.prep.data.db.DailyRecord
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as DikshaApplication).repository

    val stats: LiveData<DashboardStats> = repository.getAllRecordsFlow().map { records ->
        computeStats(records)
    }.asLiveData()

    private fun computeStats(records: List<DailyRecord>): DashboardStats {
        val sorted = records.sortedBy { it.date }
        val today = LocalDate.now()
        val ym = YearMonth.now()

        // ── Streaks (≥50% counts) ──────────────────────────────────────────────
        var currentStreak = 0
        var bestStreak = 0
        var tempStreak = 0
        var checkDate = today

        // Current streak: walk back from today
        for (r in sorted.reversed()) {
            val d = LocalDate.parse(r.date)
            if (d == checkDate && r.completionPercentage >= 50) {
                currentStreak++
                checkDate = checkDate.minusDays(1)
            } else if (d == checkDate) {
                break
            }
        }

        // Best streak overall
        var prevDate: LocalDate? = null
        for (r in sorted) {
            val d = LocalDate.parse(r.date)
            if (r.completionPercentage >= 50) {
                tempStreak = if (prevDate != null && d == prevDate.plusDays(1)) tempStreak + 1 else 1
                if (tempStreak > bestStreak) bestStreak = tempStreak
            } else {
                tempStreak = 0
            }
            prevDate = d
        }

        // ── This month ────────────────────────────────────────────────────────
        val thisMonth = records.filter {
            val d = LocalDate.parse(it.date)
            YearMonth.of(d.year, d.month) == ym
        }

        // ── Overall full days ─────────────────────────────────────────────────
        val fullCount = records.count { it.completionPercentage >= 100 }
        val overallPct = if (records.isNotEmpty()) (fullCount * 100) / records.size else 0

        return DashboardStats(
            currentStreak        = currentStreak,
            bestStreak           = bestStreak,
            totalDays            = records.size,
            thisMonthFull        = thisMonth.count { it.completionPercentage >= 100 },
            thisMonthPartial     = thisMonth.count { it.completionPercentage in 50..99 },
            thisMonthLow         = thisMonth.count { it.completionPercentage < 50 },
            overallFullPercent   = overallPct
        )
    }
}
