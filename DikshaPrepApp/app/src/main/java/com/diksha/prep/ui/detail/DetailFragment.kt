package com.diksha.prep.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.diksha.prep.R
import com.diksha.prep.data.db.DailyRecord
import com.diksha.prep.databinding.FragmentDetailBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DetailViewModel by viewModels()
    private val args: DetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dateStr = args.date
        val date = LocalDate.parse(dateStr)
        binding.tvDetailDate.text = date.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"))

        viewModel.getRecordLive(dateStr).observe(viewLifecycleOwner) { record ->
            val r = record ?: DailyRecord(date = dateStr)
            populateUI(r)
            updateProgress(r)
        }

        // Live progress
        val switches = listOf(
            binding.switchDetailHitChaurasi, binding.switchDetailRadhaSudhaNidhi,
            binding.switchDetailSevakVaani, binding.switchDetailAshtayamSeva,
            binding.switchDetailNityapathRasopasana, binding.switchDetailNaamJap,
            binding.switchDetailTilak, binding.switchDetailSatvikFood, binding.switchDetailNoBadHabits
        )
        switches.forEach { sw -> sw.setOnCheckedChangeListener { _, _ -> liveProgress() } }

        binding.btnDetailSave.setOnClickListener {
            saveRecord(dateStr)
        }

        binding.btnDetailBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun populateUI(r: DailyRecord) {
        binding.switchDetailHitChaurasi.isChecked        = r.hitChaurasi
        binding.switchDetailRadhaSudhaNidhi.isChecked    = r.radhaSudhaNidhi
        binding.switchDetailSevakVaani.isChecked          = r.sevakVaani
        binding.switchDetailAshtayamSeva.isChecked        = r.ashtayamSeva
        binding.switchDetailNityapathRasopasana.isChecked = r.nityapathRasopasana
        binding.switchDetailNaamJap.isChecked             = r.naamJap
        binding.switchDetailTilak.isChecked               = r.tilak
        binding.switchDetailSatvikFood.isChecked          = r.satvikFood
        binding.switchDetailNoBadHabits.isChecked         = r.noBadHabits
        binding.etDetailNotes.setText(r.note)
        updateProgress(r)
    }

    private fun liveProgress() {
        val count = listOf(
            binding.switchDetailHitChaurasi.isChecked,
            binding.switchDetailRadhaSudhaNidhi.isChecked,
            binding.switchDetailSevakVaani.isChecked,
            binding.switchDetailAshtayamSeva.isChecked,
            binding.switchDetailNityapathRasopasana.isChecked,
            binding.switchDetailNaamJap.isChecked,
            binding.switchDetailTilak.isChecked,
            binding.switchDetailSatvikFood.isChecked,
            binding.switchDetailNoBadHabits.isChecked
        ).count { it }
        val pct = (count * 100) / DailyRecord.TOTAL_TASKS
        binding.progressDetail.progress = pct
        binding.tvDetailProgress.text   = getString(R.string.progress_format, pct, count, DailyRecord.TOTAL_TASKS)
        val color = completionColor(pct)
        binding.tvDetailProgress.setTextColor(color)
        binding.progressDetail.progressTintList = android.content.res.ColorStateList.valueOf(color)
    }

    private fun updateProgress(r: DailyRecord) {
        val pct = r.completionPercentage
        binding.progressDetail.progress   = pct
        binding.tvDetailProgress.text     = getString(R.string.progress_format, pct, r.completionCount, DailyRecord.TOTAL_TASKS)
        val color = completionColor(pct)
        binding.tvDetailProgress.setTextColor(color)
        binding.progressDetail.progressTintList = android.content.res.ColorStateList.valueOf(color)
    }

    private fun saveRecord(dateStr: String) {
        val record = DailyRecord(
            date                 = dateStr,
            hitChaurasi          = binding.switchDetailHitChaurasi.isChecked,
            radhaSudhaNidhi      = binding.switchDetailRadhaSudhaNidhi.isChecked,
            sevakVaani           = binding.switchDetailSevakVaani.isChecked,
            ashtayamSeva         = binding.switchDetailAshtayamSeva.isChecked,
            nityapathRasopasana  = binding.switchDetailNityapathRasopasana.isChecked,
            naamJap              = binding.switchDetailNaamJap.isChecked,
            tilak                = binding.switchDetailTilak.isChecked,
            satvikFood           = binding.switchDetailSatvikFood.isChecked,
            noBadHabits          = binding.switchDetailNoBadHabits.isChecked,
            note                 = binding.etDetailNotes.text.toString().trim()
        )
        viewModel.saveRecord(record)
        Toast.makeText(requireContext(), "✅ Saved!", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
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
