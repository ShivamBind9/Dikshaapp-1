package com.diksha.prep.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyRecordDao {

    // ── Single record ──────────────────────────────────────────────────────────

    @Query("SELECT * FROM daily_records WHERE date = :date LIMIT 1")
    suspend fun getRecord(date: String): DailyRecord?

    @Query("SELECT * FROM daily_records WHERE date = :date LIMIT 1")
    fun getRecordFlow(date: String): Flow<DailyRecord?>

    // ── Monthly records ────────────────────────────────────────────────────────

    /** Pass monthPrefix like "2024-03%" to get all records for that month. */
    @Query("SELECT * FROM daily_records WHERE date LIKE :monthPrefix ORDER BY date ASC")
    fun getRecordsForMonth(monthPrefix: String): Flow<List<DailyRecord>>

    // ── All records ────────────────────────────────────────────────────────────

    @Query("SELECT * FROM daily_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<DailyRecord>>

    @Query("SELECT * FROM daily_records ORDER BY date DESC LIMIT 1")
    suspend fun getLatestRecord(): DailyRecord?

    // ── Writes ─────────────────────────────────────────────────────────────────

    /** Insert only if no record exists for that date (IGNORE on conflict). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRecord(record: DailyRecord)

    /** Insert or replace – used when saving user edits. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: DailyRecord)

    // ── Admin ──────────────────────────────────────────────────────────────────

    @Query("DELETE FROM daily_records")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM daily_records")
    suspend fun getRecordCount(): Int
}
