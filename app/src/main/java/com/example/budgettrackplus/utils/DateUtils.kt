package com.example.budgettrackplus.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {

    fun getCurrentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    fun getCurrentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun formatDate(timestamp: Long): String {
        val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return format.format(Date(timestamp))
    }

    fun getBudgetCycleDates(payDay: Int): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)

        val startDate = Calendar.getInstance()
        val endDate = Calendar.getInstance()

        if (currentDay >= payDay) {
            // We're in the cycle that started this month on payDay
            startDate.set(Calendar.DAY_OF_MONTH, payDay)
            endDate.add(Calendar.MONTH, 1)
            endDate.set(Calendar.DAY_OF_MONTH, payDay - 1)
        } else {
            // We're in the cycle that started last month on payDay
            startDate.add(Calendar.MONTH, -1)
            startDate.set(Calendar.DAY_OF_MONTH, payDay)
            endDate.set(Calendar.DAY_OF_MONTH, payDay - 1)
        }

        startDate.set(Calendar.HOUR_OF_DAY, 0)
        startDate.set(Calendar.MINUTE, 0)
        startDate.set(Calendar.SECOND, 0)

        endDate.set(Calendar.HOUR_OF_DAY, 23)
        endDate.set(Calendar.MINUTE, 59)
        endDate.set(Calendar.SECOND, 59)

        return Pair(startDate.timeInMillis, endDate.timeInMillis)
    }

    fun getMonthYearString(month: Int, year: Int): String {
        val calendar = Calendar.getInstance()
        calendar.set(year, month - 1, 1)
        val format = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        return format.format(calendar.time)
    }
}