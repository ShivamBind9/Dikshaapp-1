package com.diksha.prep.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.diksha.prep.DikshaApplication
import java.time.LocalDate

/**
 * Runs daily in the background.
 * Ensures every day from the install date to today has a record in the DB.
 * Missing days are created as all-false (Red on calendar).
 */
class DailyRecordWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val app = applicationContext as DikshaApplication
            val prefs = app.getSharedPreferences(DikshaApplication.PREFS_NAME, Context.MODE_PRIVATE)
            val installDate = prefs.getString(
                DikshaApplication.KEY_INSTALL_DATE,
                LocalDate.now().toString()
            )!!
            app.repository.backfillFromDate(installDate)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
