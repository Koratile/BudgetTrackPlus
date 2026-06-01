package com.example.budgettrackplus.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.Budget
import com.example.budgettrackplus.data.entities.CategoryLimit
import com.example.budgettrackplus.utils.Constants
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*
import androidx.core.content.edit

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val database: AppDatabase = AppDatabase.getDatabase(application)
    private val budgetDao = database.budgetDao()
    private val expenseDao = database.expenseDao()
    private val categoryDao = database.categoryDao()
    private val sharedPref = application.getSharedPreferences(Constants.PREFS_NAME, Application.MODE_PRIVATE)

    // ========== State Flows for UI ==========

    private val _budget = MutableStateFlow<Budget?>(null)
    val budget: StateFlow<Budget?> = _budget.asStateFlow()

    private val _categoryLimits = MutableStateFlow<List<CategoryLimit>>(emptyList())
    val categoryLimits: StateFlow<List<CategoryLimit>> = _categoryLimits.asStateFlow()

    private val _currentMonthTotalSpent = MutableStateFlow(0.0)
    val currentMonthTotalSpent: StateFlow<Double> = _currentMonthTotalSpent.asStateFlow()

    val budgetProgress: StateFlow<com.example.budgettrackplus.utils.BudgetCalculator.BudgetProgress?> = 
        combine(_budget, _currentMonthTotalSpent) { budget, spent ->
            budget?.let {
                com.example.budgettrackplus.utils.BudgetCalculator.calculateBudgetProgress(
                    spent, it.minGoal, it.maxGoal
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _categoryProgress = MutableStateFlow<List<com.example.budgettrackplus.utils.BudgetCalculator.CategoryProgress>>(emptyList())
    val categoryProgress: StateFlow<List<com.example.budgettrackplus.utils.BudgetCalculator.CategoryProgress>> = _categoryProgress.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _saveSuccess = MutableStateFlow<Boolean?>(null)
    val saveSuccess: StateFlow<Boolean?> = _saveSuccess.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var currentUserId: Int = 1

    companion object {
        private const val TAG = "BudgetViewModel"
    }

    init {
        loadCurrentBudget()
        loadCategoryLimits()
        loadCurrentMonthSpending()
        Log.d(TAG, "BudgetViewModel initialized")
    }

    fun setUserId(userId: Int) {
        currentUserId = userId
        loadCurrentBudget()
        loadCurrentMonthSpending()
        Log.d(TAG, "User ID set to: $userId")
    }

    private fun loadCurrentBudget() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val calendar = Calendar.getInstance()
                val currentMonth = calendar.get(Calendar.MONTH) + 1
                val currentYear = calendar.get(Calendar.YEAR)

                var currentBudget = budgetDao.getBudget(currentUserId, currentMonth, currentYear)

                if (currentBudget == null) {
                    currentBudget = budgetDao.getCurrentBudget()
                }

                _budget.value = currentBudget
                Log.d(TAG, "Budget loaded: $currentBudget")
            } catch (e: Exception) {
                _error.value = "Failed to load budget: ${e.message}"
                Log.e(TAG, "Error loading budget", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveBudget(minGoal: Double, maxGoal: Double, payDay: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _saveSuccess.value = null
            _error.value = null

            try {
                if (minGoal < 0 || maxGoal < 0) throw IllegalArgumentException("Goals cannot be negative")
                if (minGoal > maxGoal) throw IllegalArgumentException("Minimum cannot exceed Maximum")
                if (payDay !in 1..31) throw IllegalArgumentException("Invalid pay day")

                val calendar = Calendar.getInstance()
                val currentMonth = calendar.get(Calendar.MONTH) + 1
                val currentYear = calendar.get(Calendar.YEAR)

                val existingBudget = budgetDao.getBudget(currentUserId, currentMonth, currentYear)

                val budget = Budget(
                    id = existingBudget?.id ?: 0,
                    userId = currentUserId,
                    month = currentMonth,
                    year = currentYear,
                    minGoal = minGoal,
                    maxGoal = maxGoal,
                    payDay = payDay
                )

                if (existingBudget == null) {
                    budgetDao.insert(budget)
                } else {
                    budgetDao.update(budget)
                }

                sharedPref.edit { putInt(Constants.KEY_PAY_DAY, payDay) }
                _saveSuccess.value = true
                _budget.value = budget

                loadCurrentMonthSpending()
            } catch (e: Exception) {
                _error.value = e.message
                _saveSuccess.value = false
                Log.e(TAG, "Error saving budget: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Made public so fragment can trigger reload after manual update
    fun loadCategoryLimits() {
        viewModelScope.launch {
            try {
                val limits = budgetDao.getAllCategoryLimits().first()
                _categoryLimits.value = limits
                Log.d(TAG, "Loaded ${limits.size} category limits")
            } catch (e: Exception) {
                Log.e(TAG, "Error loading category limits: ${e.message}", e)
            }
        }
    }

    suspend fun saveCategoryLimit(categoryId: Long, limit: Double) {
        try {
            val existingLimit = budgetDao.getCategoryLimit(categoryId)
            val calendar = Calendar.getInstance()
            val categoryLimit = existingLimit?.copy(maxLimit = limit)
                ?: CategoryLimit(
                    categoryId = categoryId,
                    minLimit = 0.0,
                    maxLimit = limit,
                    month = calendar.get(Calendar.MONTH) + 1,
                    year = calendar.get(Calendar.YEAR),
                    userId = currentUserId
                )
            budgetDao.insertCategoryLimit(categoryLimit)
            Log.d(TAG, "Category limit saved for category $categoryId: $limit")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving category limit: ${e.message}", e)
            throw e
        }
    }

    private fun loadCurrentMonthSpending() {
        viewModelScope.launch {
            try {
                val total = withContext(Dispatchers.IO) {
                    val start = getStartOfBudgetCycle()
                    val end = getEndOfBudgetCycle()
                    expenseDao.getTotalSpentBetweenDates(start, end)
                }
                _currentMonthTotalSpent.value = total
                Log.d(TAG, "Current month spending loaded: $total")
            } catch (e: Exception) {
                Log.e(TAG, "Error loading spending: ${e.message}", e)
            }
        }
    }

    private fun getStartOfBudgetCycle(): Date {
        val calendar = Calendar.getInstance()
        val payday = _budget.value?.payDay ?: getPayDay()

        calendar.set(Calendar.DAY_OF_MONTH, payday)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        if (calendar.time.after(Date())) {
            calendar.add(Calendar.MONTH, -1)
        }
        return calendar.time
    }

    private fun getEndOfBudgetCycle(): Date {
        val calendar = Calendar.getInstance()
        calendar.time = getStartOfBudgetCycle()
        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        return calendar.time
    }

    fun getPayDay(): Int = sharedPref.getInt(Constants.KEY_PAY_DAY, Constants.DEFAULT_PAY_DAY)

    suspend fun getCategoryName(categoryId: Long): String? {
        return try {
            categoryDao.getCategoryById(categoryId)?.name
        } catch (e: Exception) {
            Log.e(TAG, "Error getting category name: ${e.message}", e)
            null
        }
    }

    suspend fun getCategorySpent(categoryId: Long): Double {
        return try {
            val start = getStartOfBudgetCycle()
            val end = getEndOfBudgetCycle()
            expenseDao.getTotalSpentByCategoryBetweenDates(categoryId, start, end)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting category spent: ${e.message}", e)
            0.0
        }
    }

    fun clearSaveSuccess() {
        _saveSuccess.value = null
    }

    fun clearError() {
        _error.value = null
    }
}