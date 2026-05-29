package com.example.budgettrackplus.utils

import android.util.Log
import java.text.SimpleDateFormat
import java.util.*

object PeriodFilter {

    enum class Period {
        TODAY,
        THIS_WEEK,
        THIS_MONTH,
        LAST_30_DAYS,
        CUSTOM
    }

    private const val TAG = "PeriodFilter"
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun getDateRange(period: Period, customStart: Date? = null, customEnd: Date? = null): Pair<Date, Date> {
        val calendar = Calendar.getInstance()
        val endDate = Date()

        val startDate = when (period) {
            Period.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.time
            }
            Period.THIS_WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.time
            }
            Period.THIS_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.time
            }
            Period.LAST_30_DAYS -> {
                calendar.add(Calendar.DAY_OF_YEAR, -30)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.time
            }
            Period.CUSTOM -> {
                customStart ?: Date()
            }
        }

        Log.d(TAG, "Date range: ${formatDate(startDate)} to ${formatDate(endDate)}")
        return Pair(startDate, endDate)
    }

    fun formatDate(date: Date): String {
        return dateFormat.format(date)
    }
}