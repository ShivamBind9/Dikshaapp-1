package com.diksha.prep.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.diksha.prep.DikshaApplication
import com.diksha.prep.data.db.DailyRecord
import kotlinx.coroutines.launch
import java.time.LocalDate

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as DikshaApplication).repository

    val today: String = LocalDate.now().toString()

    /** Reactive live data for today's record (null until backfill creates it). */
    val todayRecord = repository.getRecordFlow(today).asLiveData()

    fun saveRecord(record: DailyRecord) {
        viewModelScope.launch {
            repository.upsertRecord(record)
        }
    }
}
