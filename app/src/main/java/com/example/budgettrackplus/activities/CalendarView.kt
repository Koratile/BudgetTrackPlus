package com.example.budgettrackplus.activities

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.adapters.CalendarAdapter
import java.text.SimpleDateFormat
import java.util.*

class CalendarView : AppCompatActivity() {

    private lateinit var monthTitle: TextView
    private lateinit var calendarGrid: RecyclerView
    private lateinit var selectedDateText: TextView
    private lateinit var expenseSummary: TextView
    
    private var currentMonth = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        monthTitle = findViewById(R.id.monthTitle)
        calendarGrid = findViewById(R.id.calendarGrid)
        selectedDateText = findViewById(R.id.selectedDate)
        expenseSummary = findViewById(R.id.expenseSummary)

        setupCalendar()
        updateMonthDisplay()
        setupFilters()
    }

    private fun setupCalendar() {
        calendarGrid.layoutManager = GridLayoutManager(this, 7)
        val days = getDaysInMonth(currentMonth.time)
        calendarGrid.adapter = CalendarAdapter(days) { date ->
            val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
            selectedDateText.text = sdf.format(date)
            // TODO: Fetch expenses for this date from database
            expenseSummary.text = "No expenses recorded for this day"
        }
    }

    private fun updateMonthDisplay() {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        monthTitle.text = sdf.format(currentMonth.time)
    }

    private fun setupFilters() {
        findViewById<Button>(R.id.filterDay).setOnClickListener {
            Toast.makeText(this, "Day filter selected", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.filterWeek).setOnClickListener {
            Toast.makeText(this, "Week filter selected", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.filterMonth).setOnClickListener {
            Toast.makeText(this, "Month filter selected", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getDaysInMonth(date: Date): List<Date?> {
        val days = mutableListOf<Date?>()
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        
        val month = calendar.get(Calendar.MONTH)
        // Adjusting to make Monday the first day or Sunday? 
        // Calendar.SUNDAY is 1.
        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
        
        // Add empty spaces for days of the previous month
        for (i in 0 until firstDayOfWeek) {
            days.add(null)
        }
        
        while (calendar.get(Calendar.MONTH) == month) {
            days.add(calendar.time)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        
        return days
    }
}
