package com.diksha.prep

import android.app.Application
import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.diksha.prep.data.db.AppDatabase
import com.diksha.prep.data.repository.DailyRepository
import com.diksha.prep.worker.DailyRecordWorker
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class DikshaApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository: DailyRepository by lazy { DailyRepository(database.dailyRecordDao()) }

    override fun onCreate() {
        super.onCreate()
        initInstallDate()
        scheduleDailyWorker()
    }

    private fun initInstallDate() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_INSTALL_DATE)) {
            prefs.edit().putString(KEY_INSTALL_DATE, LocalDate.now().toString()).apply()
        }
    }

    private fun scheduleDailyWorker() {
        val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyRecordWorker>(
            1, TimeUnit.DAYS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            WORKER_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            dailyWorkRequest
        )
    }

    companion object {
        const val PREFS_NAME = "diksha_prefs"
        const val KEY_INSTALL_DATE = "install_date"
        const val WORKER_NAME = "DailyRecordWorker"
    }
}
