package com.diksha.prep.data.repository

import com.diksha.prep.data.db.DailyRecord
import com.diksha.prep.data.db.DailyRecordDao
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class DailyRepository(private val dao: DailyRecordDao) {

    // ── Read ───────────────────────────────────────────────────────────────────

    fun getRecordFlow(date: String): Flow<DailyRecord?> =
        dao.getRecordFlow(date)

    /**
     * Returns a Flow of records for a given year/month.
     * e.g. year=2024, month=3  → LIKE "2024-03%"
     */
    fun getRecordsForMonth(year: Int, month: Int): Flow<List<DailyRecord>> {
        val prefix = String.format("%04d-%02d%%", year, month)
        return dao.getRecordsForMonth(prefix)
    }

    fun getAllRecordsFlow(): Flow<List<DailyRecord>> = dao.getAllRecords()

    suspend fun getLatestRecord(): DailyRecord? = dao.getLatestRecord()

    // ── Write ──────────────────────────────────────────────────────────────────

    /** Create an empty record for the date only if one doesn't already exist. */
    suspend fun ensureRecordExists(date: String) {
        if (dao.getRecord(date) == null) {
            dao.insertRecord(DailyRecord(date = date))
        }
    }

    /**
     * Fill every missing date from [startDateStr] to today with an empty record.
     * Capped at 365 days to avoid huge initial writes.
     */
    suspend fun backfillFromDate(startDateStr: String) {
        try {
            val startDate  = LocalDate.parse(startDateStr)
            val today      = LocalDate.now()
            // Never backfill more than 365 days into the past
            val effectiveStart = if (startDate.isBefore(today.minusDays(365))) {
                today.minusDays(365)
            } else {
                startDate
            }

            var current = effectiveStart
            while (!current.isAfter(today)) {
                ensureRecordExists(current.toString())
                current = current.plusDays(1)
            }
        } catch (e: Exception) {
            // Fallback – at minimum ensure today has a record
            ensureRecordExists(LocalDate.now().toString())
        }
    }

    /** Save (insert or replace) a user-edited record. */
    suspend fun upsertRecord(record: DailyRecord) = dao.upsertRecord(record)

    // ── Admin ──────────────────────────────────────────────────────────────────

    suspend fun deleteAll() = dao.deleteAll()

    suspend fun getRecordCount(): Int = dao.getRecordCount()
}
