package com.diksha.prep.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.diksha.prep.DikshaApplication
import com.diksha.prep.data.db.DailyRecord
import kotlinx.coroutines.launch

class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as DikshaApplication).repository

    private val _date = MutableLiveData<String>()

    fun setDate(date: String) { _date.value = date }

    fun getRecordLive(date: String): LiveData<DailyRecord?> =
        repository.getRecordFlow(date).asLiveData()

    fun saveRecord(record: DailyRecord) {
        viewModelScope.launch { repository.upsertRecord(record) }
    }
}
