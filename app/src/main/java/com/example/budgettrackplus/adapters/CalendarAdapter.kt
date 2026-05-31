package com.example.budgettrackplus.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import java.util.*

class CalendarAdapter(
    private val days: List<Date?>,
    private val onDateClick: (Date) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    class CalendarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dayNumber: TextView = view.findViewById(R.id.dayNumber)
        val statusIndicator: View = view.findViewById(R.id.statusIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_calendar_day, parent, false)
        return CalendarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        val date = days[position]
        if (date != null) {
            val calendar = Calendar.getInstance()
            calendar.time = date
            holder.dayNumber.text = calendar.get(Calendar.DAY_OF_MONTH).toString()
            holder.itemView.setOnClickListener { onDateClick(date) }
            
            // Placeholder for status logic
            holder.statusIndicator.visibility = View.VISIBLE
            // Default to green, can be updated based on spending
            holder.statusIndicator.setBackgroundResource(R.drawable.circle_indicator)
        } else {
            holder.dayNumber.text = ""
            holder.statusIndicator.visibility = View.GONE
            holder.itemView.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int = days.size
}
