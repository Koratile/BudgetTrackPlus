package com.example.budgettrackplus.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.auth.FirebaseAuth
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.dao.BudgetDao
import com.example.budgettrackplus.data.dao.CategoryDao
import com.example.budgettrackplus.data.dao.ExpenseDao
import com.example.budgettrackplus.data.entities.CategorySpending
import com.example.budgettrackplus.utils.SpendingAggregator
import kotlinx.coroutines.flow.*
import java.util.*

class ReportsViewModel(application: Application) : AndroidViewModel(application) {

    private val expenseDao: ExpenseDao
    private val categoryDao: CategoryDao
    private val budgetDao: BudgetDao

    private val _categorySpending = MutableStateFlow<List<CategorySpending>>(emptyList())
    val categorySpending: StateFlow<List<CategorySpending>> = _categorySpending.asStateFlow()

    private val _totalSpent = MutableStateFlow(0.0)
    val totalSpent: StateFlow<Double> = _totalSpent.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        expenseDao = db.expenseDao()
        categoryDao = db.categoryDao()
        budgetDao = db.budgetDao()
    }

    suspend fun loadSpendingForPeriod(startDate: Date, endDate: Date) {
        try {
            val expenses = expenseDao.getExpensesBetweenDates(startDate, endDate).first()
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
            val categories = categoryDao.getAllCategories(uid).first()
            val categoryLimits = budgetDao.getAllCategoryLimits().first().associate { it.categoryId to it.maxLimit }

            val spending = SpendingAggregator.aggregateByCategory(expenses, categories, categoryLimits)

            _categorySpending.value = spending
            _totalSpent.value = spending.sumOf { it.totalSpent }
        } catch (e: Exception) {
            _categorySpending.value = emptyList()
            _totalSpent.value = 0.0
        }
    }
}
