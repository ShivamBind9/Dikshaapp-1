package com.diksha.prep.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.diksha.prep.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.stats.observe(viewLifecycleOwner) { s ->
            binding.tvCurrentStreak.text  = "🔥 ${s.currentStreak} days"
            binding.tvBestStreak.text     = "🏆 ${s.bestStreak} days"
            binding.tvTotalDays.text      = "${s.totalDays}"
            binding.tvMonthFull.text      = "✅ ${s.thisMonthFull}"
            binding.tvMonthPartial.text   = "🟡 ${s.thisMonthPartial}"
            binding.tvMonthLow.text       = "🔴 ${s.thisMonthLow}"
            binding.tvOverallConsistency.text = "${s.overallFullPercent}%"
            binding.progressConsistency.progress = s.overallFullPercent

            // Color the consistency bar
            val color = when {
                s.overallFullPercent >= 80 -> 0xFF00C853.toInt()
                s.overallFullPercent >= 50 -> 0xFFFFAB00.toInt()
                else                       -> 0xFFD50000.toInt()
            }
            binding.progressConsistency.progressTintList =
                android.content.res.ColorStateList.valueOf(color)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
