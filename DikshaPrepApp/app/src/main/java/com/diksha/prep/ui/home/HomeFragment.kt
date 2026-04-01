package com.diksha.prep.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.diksha.prep.R
import com.diksha.prep.data.db.DailyRecord
import com.diksha.prep.databinding.FragmentHomeBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Show today's date
        val today = LocalDate.now()
        binding.tvDate.text = today.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"))

        // Observe today's record
        viewModel.todayRecord.observe(viewLifecycleOwner) { record ->
            val r = record ?: DailyRecord(date = viewModel.today)
            populateUI(r)
            updateProgressUI(r)
        }

        // Live progress as user toggles switches
        val switches = listOf(
            binding.switchHitChaurasi, binding.switchRadhaSudhaNidhi,
            binding.switchSevakVaani, binding.switchAshtayamSeva,
            binding.switchNityapathRasopasana, binding.switchNaamJap,
            binding.switchTilak, binding.switchSatvikFood, binding.switchNoBadHabits
        )
        switches.forEach { sw ->
            sw.setOnCheckedChangeListener { _, _ ->
                updateProgressFromSwitches()
            }
        }

        // Save button
        binding.btnSave.setOnClickListener { saveToday() }
    }

    private fun populateUI(r: DailyRecord) {
        binding.switchHitChaurasi.isChecked       = r.hitChaurasi
        binding.switchRadhaSudhaNidhi.isChecked   = r.radhaSudhaNidhi
        binding.switchSevakVaani.isChecked         = r.sevakVaani
        binding.switchAshtayamSeva.isChecked       = r.ashtayamSeva
        binding.switchNityapathRasopasana.isChecked = r.nityapathRasopasana
        binding.switchNaamJap.isChecked            = r.naamJap
        binding.switchTilak.isChecked              = r.tilak
        binding.switchSatvikFood.isChecked         = r.satvikFood
        binding.switchNoBadHabits.isChecked        = r.noBadHabits
        binding.etNotes.setText(r.note)
    }

    private fun updateProgressUI(r: DailyRecord) {
        val pct = r.completionPercentage
        binding.progressBar.progress = pct
        binding.tvProgress.text =
            getString(R.string.progress_format, pct, r.completionCount, DailyRecord.TOTAL_TASKS)
        val color = completionColor(pct)
        binding.tvProgress.setTextColor(color)
        binding.progressBar.progressTintList =
            android.content.res.ColorStateList.valueOf(color)
    }

    private fun updateProgressFromSwitches() {
        val count = listOf(
            binding.switchHitChaurasi.isChecked,
            binding.switchRadhaSudhaNidhi.isChecked,
            binding.switchSevakVaani.isChecked,
            binding.switchAshtayamSeva.isChecked,
            binding.switchNityapathRasopasana.isChecked,
            binding.switchNaamJap.isChecked,
            binding.switchTilak.isChecked,
            binding.switchSatvikFood.isChecked,
            binding.switchNoBadHabits.isChecked
        ).count { it }
        val pct = (count * 100) / DailyRecord.TOTAL_TASKS
        binding.progressBar.progress = pct
        binding.tvProgress.text = getString(R.string.progress_format, pct, count, DailyRecord.TOTAL_TASKS)
        val color = completionColor(pct)
        binding.tvProgress.setTextColor(color)
        binding.progressBar.progressTintList = android.content.res.ColorStateList.valueOf(color)
    }

    private fun saveToday() {
        val record = DailyRecord(
            date                 = viewModel.today,
            hitChaurasi          = binding.switchHitChaurasi.isChecked,
            radhaSudhaNidhi      = binding.switchRadhaSudhaNidhi.isChecked,
            sevakVaani           = binding.switchSevakVaani.isChecked,
            ashtayamSeva         = binding.switchAshtayamSeva.isChecked,
            nityapathRasopasana  = binding.switchNityapathRasopasana.isChecked,
            naamJap              = binding.switchNaamJap.isChecked,
            tilak                = binding.switchTilak.isChecked,
            satvikFood           = binding.switchSatvikFood.isChecked,
            noBadHabits          = binding.switchNoBadHabits.isChecked,
            note                 = binding.etNotes.text.toString().trim()
        )
        viewModel.saveRecord(record)
        Toast.makeText(requireContext(), "✅ Saved!", Toast.LENGTH_SHORT).show()
    }

    private fun completionColor(pct: Int): Int = when {
        pct >= 100 -> 0xFF00C853.toInt()
        pct >= 50  -> 0xFFFFAB00.toInt()
        pct > 0    -> 0xFFD50000.toInt()
        else       -> 0xFF808080.toInt()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
