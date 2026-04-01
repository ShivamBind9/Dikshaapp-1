package com.diksha.prep.ui.calendar

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.diksha.prep.databinding.ItemCalendarDayBinding
import java.time.LocalDate

class CalendarDayAdapter(
    private val onDayClick: (LocalDate) -> Unit
) : ListAdapter<CalendarCell, CalendarDayAdapter.DayViewHolder>(DiffCallback()) {

    inner class DayViewHolder(val binding: ItemCalendarDayBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        return DayViewHolder(
            ItemCalendarDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        when (val cell = getItem(position)) {
            is CalendarCell.Empty -> {
                holder.binding.tvDay.visibility = View.INVISIBLE
                holder.binding.root.isClickable = false
                holder.binding.root.isFocusable = false
            }
            is CalendarCell.Day -> {
                holder.binding.tvDay.visibility = View.VISIBLE
                holder.binding.tvDay.text = cell.date.dayOfMonth.toString()

                // Background color
                val bgColor = when {
                    !cell.hasRecord                    -> 0xFF2A2A45.toInt()   // no data – dark slate
                    cell.completionPercent >= 100      -> 0xFF00C853.toInt()   // green
                    cell.completionPercent >= 50       -> 0xFFFFAB00.toInt()   // yellow
                    else                               -> 0xFFD50000.toInt()   // red
                }

                val strokeColor = if (cell.isToday) 0xFFFF9933.toInt() else 0
                val strokeWidth = if (cell.isToday) 4 else 0

                val drawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(bgColor)
                    if (cell.isToday) setStroke(strokeWidth, strokeColor)
                }
                holder.binding.tvDay.background = drawable

                // Text color: dim for future/no-data
                holder.binding.tvDay.setTextColor(
                    if (!cell.hasRecord) 0xFF666688.toInt() else 0xFFFFFFFF.toInt()
                )

                holder.binding.root.setOnClickListener { onDayClick(cell.date) }
                holder.binding.root.isClickable = true
                holder.binding.root.isFocusable = true
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<CalendarCell>() {
        override fun areItemsTheSame(old: CalendarCell, new: CalendarCell): Boolean = when {
            old is CalendarCell.Empty && new is CalendarCell.Empty -> true
            old is CalendarCell.Day && new is CalendarCell.Day -> old.date == new.date
            else -> false
        }

        override fun areContentsTheSame(old: CalendarCell, new: CalendarCell): Boolean =
            old == new
    }
}
