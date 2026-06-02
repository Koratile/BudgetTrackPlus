package com.example.budgettrackplus.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.Expense
import com.example.budgettrackplus.utils.CurrencyUtils
import com.example.budgettrackplus.utils.DateUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class SpendingGraphViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val expenseDao = database.expenseDao()
    private val budgetDao = database.budgetDao()

    private val _graphData = MutableLiveData<Triple<List<Float>, List<Double>, List<String>>?>(null)
    val graphData: LiveData<Triple<List<Float>, List<Double>, List<String>>?> = _graphData

    private val _budgetLimits = MutableLiveData<Pair<Double, Double>?>(null)
    val budgetLimits: LiveData<Pair<Double, Double>?> = _budgetLimits

    private val _insightText = MutableLiveData<String>("")
    val insightText: LiveData<String> = _insightText

    companion object {
        private const val TAG = "SpendingGraphViewModel"
    }

    fun loadDataForPeriod(days: Int, userId: String) {
        viewModelScope.launch {
            try {
                val (startDate, endDate, periodName) = getDateRange(days)
                Log.d(TAG, "Loading data for $periodName: $startDate to $endDate")

                val expenses = expenseDao.getExpensesBetweenDates(startDate, endDate).first()
                Log.d(TAG, "Found ${expenses.size} expenses")

                val groupedData = groupExpensesByDate(expenses, startDate, endDate)

                _graphData.value = groupedData

                // Load budget limits for the current month
                val currentMonth = DateUtils.getCurrentMonth()
                val currentYear = DateUtils.getCurrentYear()
                val budget = budgetDao.getBudget(userId, currentMonth, currentYear)

                if (budget != null) {
                    _budgetLimits.value = Pair(budget.minGoal, budget.maxGoal)
                    Log.d(TAG, "Budget limits: Min=${budget.minGoal}, Max=${budget.maxGoal}")
                } else {
                    _budgetLimits.value = null
                    Log.d(TAG, "No budget set for current month")
                }

                // Generate insight text
                generateInsight(expenses, periodName)

            } catch (e: Exception) {
                Log.e(TAG, "Error loading graph data: ${e.message}", e)
                _graphData.value = null
            }
        }
    }

    private fun getDateRange(days: Int): Triple<Date, Date, String> {
        val calendar = Calendar.getInstance()
        val endDate = Date()

        val startDate = when (days) {
            0 -> { // This Month
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.time
            }
            -1 -> { // Last Month
                calendar.add(Calendar.MONTH, -1)
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                val lastMonthStart = calendar.time

                calendar.add(Calendar.MONTH, 1)
                calendar.add(Calendar.DAY_OF_MONTH, -1)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                return Triple(lastMonthStart, calendar.time, "Last Month")
            }
            else -> {
                calendar.add(Calendar.DAY_OF_YEAR, -days)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.time
            }
        }

        val periodName = when (days) {
            7 -> "Last 7 Days"
            30 -> "Last 30 Days"
            90 -> "Last 90 Days"
            0 -> "This Month"
            else -> "Custom Period"
        }

        return Triple(startDate, endDate, periodName)
    }

    private fun groupExpensesByDate(
        expenses: List<Expense>,
        startDate: Date,
        endDate: Date
    ): Triple<List<Float>, List<Double>, List<String>> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val displayFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

        // Create a map of date -> total spent
        val dailyTotals = mutableMapOf<String, Double>()
        expenses.forEach { expense ->
            val dateKey = dateFormat.format(expense.date)
            dailyTotals[dateKey] = dailyTotals.getOrDefault(dateKey, 0.0) + expense.amount
        }

        // Generate all dates in range
        val calendar = Calendar.getInstance()
        calendar.time = startDate
        val datesInRange = mutableListOf<Date>()
        val dateKeys = mutableListOf<String>()

        while (calendar.time <= endDate) {
            datesInRange.add(calendar.time)
            dateKeys.add(dateFormat.format(calendar.time))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        // Build the data lists
        val xValues = mutableListOf<Float>()
        val yValues = mutableListOf<Double>()
        val dateLabels = mutableListOf<String>()

        dateKeys.forEachIndexed { index, dateKey ->
            xValues.add(index.toFloat())
            yValues.add(dailyTotals[dateKey] ?: 0.0)
            dateLabels.add(displayFormat.format(datesInRange[index]))
        }

        return Triple(xValues, yValues, dateLabels)
    }

    private suspend fun generateInsight(expenses: List<Expense>, periodName: String) {
        if (expenses.isEmpty()) {
            _insightText.value = "No expenses recorded for $periodName. Add some expenses to see insights!"
            return
        }

        val totalSpent = expenses.sumOf { it.amount }
        val averagePerDay = if (expenses.isNotEmpty()) totalSpent / expenses.size else 0.0
        val highestExpense = expenses.maxByOrNull { it.amount }
        val categorySpending = expenses.groupBy { it.categoryId }.mapValues { it.value.sumOf { e -> e.amount } }
        val topCategory = categorySpending.maxByOrNull { it.value }

        val insight = buildString {
            append("📊 $periodName Summary:\n")
            append("Total spent: ${CurrencyUtils.format(totalSpent)}\n")
            append("Average per expense: ${CurrencyUtils.format(averagePerDay)}\n")
            if (highestExpense != null) {
                append("Largest expense: ${CurrencyUtils.format(highestExpense.amount)}\n")
            }
            if (topCategory != null && expenses.isNotEmpty()) {
                val category = database.categoryDao().getCategoryById(topCategory.key)?.name
                append("Top category: ${category ?: "Unknown"} (${CurrencyUtils.format(topCategory.value)})")
            }
        }

        _insightText.value = insight
    }
}