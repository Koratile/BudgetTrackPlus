package com.example.budgettrackplus.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.*
import com.example.budgettrackplus.utils.BudgetCalculator
import com.example.budgettrackplus.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val database: AppDatabase = AppDatabase.getDatabase(application)
    private val expenseDao = database.expenseDao()
    private val categoryDao = database.categoryDao()
    private val categoryLimitDao = database.categoryLimitDao()

    private val _overallProgress = MutableStateFlow<BudgetCalculator.BudgetProgress?>(null)
    val overallProgress: StateFlow<BudgetCalculator.BudgetProgress?> = _overallProgress.asStateFlow()

    private val _categoryProgress = MutableStateFlow<List<BudgetCalculator.CategoryProgress>>(emptyList())
    val categoryProgress: StateFlow<List<BudgetCalculator.CategoryProgress>> = _categoryProgress.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private lateinit var currentUserId: String
    private var currentBudget: Budget? = null

    fun setUserId(userId: Int) {
        currentUserId = userId.toString()
    }

    fun setCurrentBudget(budget: Budget?) {
        currentBudget = budget
    }

    fun loadDashboardData(month: Int = DateUtils.getCurrentMonth(), year: Int = DateUtils.getCurrentYear()) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val expenses = expenseDao.getExpensesByMonth(currentUserId, month, year).first()
                val categories = database.categoryDao()
                    .getAllCategories(currentUserId)
                    .first()

                // Try to get limits, but handle if CategoryLimit table doesn't exist yet
                val limits = try {
                    categoryLimitDao.getAllLimitsForMonth(month, year, currentUserId).first()
                } catch (_: Exception) {
                    emptyList()
                }

                _overallProgress.value = BudgetCalculator.calculateOverallProgress(expenses, currentBudget)

                val categoryProgressList = if (limits.isNotEmpty()) {
                    limits.map { limit ->
                        val category = categories.find { it.id == limit.categoryId }
                        val spent = expenses.filter { it.categoryId == limit.categoryId }.sumOf { it.amount }
                        val percentage = if (limit.maxLimit > 0) (spent / limit.maxLimit).toFloat() else 0f
                        val isOver = percentage >= 1.0f

                        BudgetCalculator.CategoryProgress(
                            categoryId = limit.categoryId,
                            categoryName = category?.name ?: "Unknown",
                            categoryColor = category?.color ?: "#999999",
                            spent = spent,
                            limit = limit.maxLimit,
                            percentage = percentage,
                            isOverBudget = isOver,
                            isOverspent = isOver,
                            remaining = (limit.maxLimit - spent).coerceAtLeast(0.0),
                            statusColor = BudgetCalculator.getProgressBarColor(percentage * 100f)
                        )
                    }
                } else {
                    // Show categories with expenses even without limits
                    expenses.groupBy { it.categoryId }.map { (categoryId, categoryExpenses) ->
                        val category = categories.find { it.id == categoryId }
                        val spent = categoryExpenses.sumOf { it.amount }
                        val limitVal = currentBudget?.maxGoal ?: spent
                        val percentage = if (limitVal > 0) (spent / limitVal).toFloat() else 0f
                        val isOver = percentage >= 1.0f

                        BudgetCalculator.CategoryProgress(
                            categoryId = categoryId,
                            categoryName = category?.name ?: "Unknown",
                            categoryColor = category?.color ?: "#999999",
                            spent = spent,
                            limit = limitVal,
                            percentage = percentage,
                            isOverBudget = isOver,
                            isOverspent = isOver,
                            remaining = (limitVal - spent).coerceAtLeast(0.0),
                            statusColor = BudgetCalculator.getProgressBarColor(percentage * 100f)
                        )
                    }
                }
                _categoryProgress.value = categoryProgressList
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
