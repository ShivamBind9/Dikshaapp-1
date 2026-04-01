package com.diksha.prep.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents one day's sadhana tracking record.
 * date is PRIMARY KEY in "yyyy-MM-dd" format.
 * Total tasks = 9 (5 books + 4 rules).
 */
@Entity(tableName = "daily_records")
data class DailyRecord(
    @PrimaryKey
    val date: String,

    // ── Books ─────────────────────────────────────────────
    val hitChaurasi: Boolean = false,
    val radhaSudhaNidhi: Boolean = false,
    val sevakVaani: Boolean = false,
    val ashtayamSeva: Boolean = false,
    val nityapathRasopasana: Boolean = false,

    // ── Rules ─────────────────────────────────────────────
    val naamJap: Boolean = false,
    val tilak: Boolean = false,
    val satvikFood: Boolean = false,
    val noBadHabits: Boolean = false,

    // ── Optional Note ─────────────────────────────────────
    val note: String = ""
) {
    /** Number of tasks completed (0–9). */
    val completionCount: Int
        get() = listOf(
            hitChaurasi, radhaSudhaNidhi, sevakVaani, ashtayamSeva, nityapathRasopasana,
            naamJap, tilak, satvikFood, noBadHabits
        ).count { it }

    /** Completion as 0–100 integer percent. */
    val completionPercentage: Int
        get() = (completionCount * 100) / TOTAL_TASKS

    companion object {
        const val TOTAL_TASKS = 9
    }
}
