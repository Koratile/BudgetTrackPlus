package com.example.budgettrackplus.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import java.text.SimpleDateFormat
import java.util.*

class CalendarAdapter(
    private val days: List<Date?>,
    private val onDayClick: (Date) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.DayViewHolder>() {

    // Example status enum
    enum class Status { ON_BUDGET, NEAR_LIMIT, OVER_BUDGET, NONE }

    // Dummy map for demo (replace with DB query results)
    private val dayStatusMap: Map<String, Status> = mapOf(
        "2026-03-15" to Status.ON_BUDGET,
        "2026-03-12" to Status.NEAR_LIMIT,
        "2026-03-10" to Status.OVER_BUDGET
    )

    private val dayAmountMap: Map<String, String> = mapOf(
        "2026-03-15" to "R360",
        "2026-03-12" to "R120",
        "2026-03-10" to "R200"
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return DayViewHolder(view)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val date = days[position]
        if (date == null) {
            holder.dayText.text = ""
            holder.amountText.text = ""
            holder.statusDot.visibility = View.INVISIBLE
        } else {
            val sdf = SimpleDateFormat("d", Locale.getDefault())
            val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val key = keyFormat.format(date)

            holder.dayText.text = sdf.format(date)
            holder.amountText.text = dayAmountMap[key] ?: ""

            // Set status dot color
            val status = dayStatusMap[key] ?: Status.NONE
            when (status) {
                Status.ON_BUDGET -> {
                    holder.statusDot.visibility = View.VISIBLE
                    holder.statusDot.setColorFilter(
                        ContextCompat.getColor(holder.itemView.context, R.color.green)
                    )
                }
                Status.NEAR_LIMIT -> {
                    holder.statusDot.visibility = View.VISIBLE
                    holder.statusDot.setColorFilter(
                        ContextCompat.getColor(holder.itemView.context, R.color.orange)
                    )
                }
                Status.OVER_BUDGET -> {
                    holder.statusDot.visibility = View.VISIBLE
                    holder.statusDot.setColorFilter(
                        ContextCompat.getColor(holder.itemView.context, R.color.red)
                    )
                }
                Status.NONE -> holder.statusDot.visibility = View.INVISIBLE
            }

            holder.itemView.setOnClickListener { onDayClick(date) }
        }
    }

    override fun getItemCount(): Int = days.size

    class DayViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dayText: TextView = view.findViewById(R.id.dayText)
        val amountText: TextView = view.findViewById(R.id.amountText)
        val statusDot: ImageView = view.findViewById(R.id.statusDot)
    }
}
