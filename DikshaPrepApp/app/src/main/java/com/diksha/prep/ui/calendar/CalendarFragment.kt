package com.diksha.prep.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.diksha.prep.databinding.FragmentCalendarBinding
import java.time.format.DateTimeFormatter

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CalendarViewModel by viewModels()
    private lateinit var adapter: CalendarDayAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupNavButtons()
    }

    private fun setupRecyclerView() {
        adapter = CalendarDayAdapter { date ->
            // Navigate to detail screen for the tapped date
            val action = CalendarFragmentDirections
                .actionCalendarFragmentToDetailFragment(date.toString())
            findNavController().navigate(action)
        }
        binding.rvCalendar.apply {
            layoutManager = GridLayoutManager(requireContext(), 7)
            adapter = this@CalendarFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupObservers() {
        viewModel.displayedMonth.observe(viewLifecycleOwner) { ym ->
            binding.tvMonthYear.text =
                ym.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        }

        viewModel.calendarData.observe(viewLifecycleOwner) { (_, cells) ->
            adapter.submitList(cells)
        }

        viewModel.monthSummary.observe(viewLifecycleOwner) { summary ->
            binding.tvFullDays.text    = "✅  Full days: ${summary.full}"
            binding.tvPartialDays.text = "🟡  Partial days: ${summary.partial}"
            binding.tvLowDays.text     = "🔴  Low days: ${summary.low}"
        }
    }

    private fun setupNavButtons() {
        binding.btnPrevMonth.setOnClickListener { viewModel.prevMonth() }
        binding.btnNextMonth.setOnClickListener { viewModel.nextMonth() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
