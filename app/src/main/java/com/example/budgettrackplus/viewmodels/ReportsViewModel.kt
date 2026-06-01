package com.example.budgettrackplus.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.dao.BudgetDao
import com.example.budgettrackplus.data.dao.CategoryDao
import com.example.budgettrackplus.data.dao.ExpenseDao
import com.example.budgettrackplus.data.entities.CategorySpending
import com.example.budgettrackplus.utils.SpendingAggregator
import kotlinx.coroutines.flow.*
import java.util.*
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReportsViewModel(application: Application) : AndroidViewModel(application) {

    private val expenseDao: ExpenseDao
    private val categoryDao: CategoryDao
    private val budgetDao: BudgetDao

    private val _categorySpending = MutableStateFlow<List<CategorySpending>>(emptyList())
    val categorySpending: StateFlow<List<CategorySpending>> = _categorySpending.asStateFlow()

    private val _totalSpent = MutableStateFlow(0.0)
    val totalSpent: StateFlow<Double> = _totalSpent.asStateFlow()

    companion object {
        private const val TAG = "ReportsViewModel"
    }

    init {
        val db = AppDatabase.getDatabase(application)
        expenseDao = db.expenseDao()
        categoryDao = db.categoryDao()
        budgetDao = db.budgetDao()

        Log.d(TAG, "ReportsViewModel initialized")
    }

    suspend fun loadSpendingForPeriod(startDate: Date, endDate: Date) {
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Loading spending for period: $startDate to $endDate")

                val expenses = expenseDao.getExpensesBetweenDates(startDate, endDate).first()
                val categories = categoryDao.getAllCategories().first()

                val categoryLimits = budgetDao.getAllCategoryLimits()
                    .first()
                    .associate { it.categoryId to it.maxLimit }

                val spending = SpendingAggregator.aggregateByCategory(expenses, categories, categoryLimits)

                _categorySpending.value = spending
                _totalSpent.value = spending.sumOf { it.totalSpent }

                Log.d(TAG, "Loaded spending: ${spending.size} categories, Total: ${_totalSpent.value}")
            } catch (e: Exception) {
                Log.e(TAG, "Error loading spending: ${e.message}", e)
                _categorySpending.value = emptyList()
                _totalSpent.value = 0.0
            }
        }
    }
}
