package com.diksha.prep.ui.settings

import android.app.Application
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.fragment.app.viewModels
import com.diksha.prep.DikshaApplication
import com.diksha.prep.databinding.FragmentSettingsBinding
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as DikshaApplication).repository
    var recordCount: Int = 0

    fun loadCount(onResult: (Int) -> Unit) {
        viewModelScope.launch {
            recordCount = repo.getRecordCount()
            onResult(recordCount)
        }
    }

    fun resetAllData(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.deleteAll()
            onDone()
        }
    }
}

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvAppVersion.text = "Diksha Prep v1.0"
        binding.tvTagline.text    = "Track your daily sadhana"

        viewModel.loadCount { count ->
            binding.tvRecordCount.text = "Total records: $count days"
        }

        binding.btnResetData.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Reset All Data?")
                .setMessage("This will permanently delete ALL tracking data. This cannot be undone.")
                .setPositiveButton("Reset") { _, _ ->
                    viewModel.resetAllData {
                        Toast.makeText(requireContext(), "Data reset.", Toast.LENGTH_SHORT).show()
                        binding.tvRecordCount.text = "Total records: 0 days"
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
