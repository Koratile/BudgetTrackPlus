package com.example.budgettrackplus.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.Budget
import com.example.budgettrackplus.data.entities.Expense
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.min
import com.example.budgettrackplus.data.entities.CategoryLimit

data class BadgeItem(
    val id: String,
    val title: String,
    val description: String,
    val iconRes: Int,
    val isUnlocked: Boolean,
    val unlockedDate: String? = null,
    val progress: Int = 0,
    val target: Int = 100
)

class RewardsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val expenseDao = database.expenseDao()
    private val budgetDao = database.budgetDao()
    private val categoryDao = database.categoryDao()

    private val sharedPref = application.getSharedPreferences("rewards_prefs", Application.MODE_PRIVATE)

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _badges = MutableLiveData<List<BadgeItem>>()
    val badges: LiveData<List<BadgeItem>> = _badges

    private val _unlockedCount = MutableLiveData<Int>()
    val unlockedCount: LiveData<Int> = _unlockedCount

    private val _bestStreak = MutableLiveData<Int>()
    val bestStreak: LiveData<Int> = _bestStreak

    private val _totalSaved = MutableLiveData<Double>()
    val totalSaved: LiveData<Double> = _totalSaved

    private val _monthsUnderBudget = MutableLiveData<Int>()
    val monthsUnderBudget: LiveData<Int> = _monthsUnderBudget

    private val _newBadgeUnlocked = MutableLiveData<BadgeItem?>()
    val newBadgeUnlocked: LiveData<BadgeItem?> = _newBadgeUnlocked

    val totalBadges = 8

    private var currentUserId = 1

    /*fun loadUserData(userId: Int = 1) {
        currentUserId = userId
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val allExpenses = expenseDao.getAllExpensesForUser(currentUserId)
                val budget = budgetDao.getCurrentBudget()

                // FIX: Properly collect from Flow
                val categoryLimits = try {
                    budgetDao.getAllCategoryLimits(currentUserId).first()
                } catch (e: Exception) {
                    emptyList()
                }

                val streak = calculateLoggingStreak(allExpenses)
                val saved = calculateTotalSaved(allExpenses, budget)
                val monthsUnder = calculateMonthsUnderBudget(allExpenses, budget)

                _bestStreak.value = streak
                _totalSaved.value = saved
                _monthsUnderBudget.value = monthsUnder

                // Call suspend function properly
                val bestCategory = findBestCategory(allExpenses, categoryLimits)
                val badges = evaluateAllBadges(allExpenses, budget, categoryLimits, streak, saved, monthsUnder, bestCategory)
                _badges.value = badges

                val unlockedCount = badges.count { it.isUnlocked }
                _unlockedCount.value = unlockedCount

                checkForNewBadges(badges)

            } catch (e: Exception) {
                Log.e("RewardsViewModel", "Error loading data", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

     */

    fun loadUserData(userId: Int = 1) {
        currentUserId = userId

        viewModelScope.launch {
            _isLoading.value = true

            try {
                val allExpenses = expenseDao.getAllExpenses().first()
                val budget = budgetDao.getCurrentBudget()

                val categoryLimits = try {
                    budgetDao.getAllCategoryLimits().first()
                } catch (e: Exception) {
                    emptyList<CategoryLimit>()
                }

                val streak = calculateLoggingStreak(allExpenses)
                val saved = calculateTotalSaved(allExpenses, budget)
                val monthsUnder = calculateMonthsUnderBudget(allExpenses, budget)

                _bestStreak.value = streak
                _totalSaved.value = saved
                _monthsUnderBudget.value = monthsUnder

                val bestCategory = findBestCategory(allExpenses, categoryLimits)

                val badges = evaluateAllBadges(
                    allExpenses,
                    budget,
                    categoryLimits,
                    streak,
                    saved,
                    monthsUnder,
                    bestCategory
                )

                _badges.value = badges

                val unlockedCount = badges.count { it.isUnlocked }
                _unlockedCount.value = unlockedCount

                checkForNewBadges(badges)

            } catch (e: Exception) {
                Log.e("RewardsViewModel", "Error loading data", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun calculateLoggingStreak(expenses: List<Expense>): Int {
        if (expenses.isEmpty()) return 0

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dates = expenses.map { dateFormat.format(it.date) }.distinct().sortedDescending()

        var streak = 0
        val today = dateFormat.format(Date())

        for (i in dates.indices) {
            val expectedDate = if (i == 0) today else {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -i)
                dateFormat.format(cal.time)
            }

            if (dates[i] == expectedDate) {
                streak++
            } else {
                break
            }
        }

        return streak
    }

    private fun calculateTotalSaved(expenses: List<Expense>, budget: Budget?): Double {
        if (budget == null) return 0.0

        val currentMonthTotal = expenses
            .filter { isCurrentMonth(it.date) }
            .sumOf { it.amount }

        return maxOf(0.0, budget.maxGoal - currentMonthTotal)
    }

    private fun calculateMonthsUnderBudget(expenses: List<Expense>, budget: Budget?): Int {
        if (budget == null) return 0

        val monthlyTotals = expenses.groupBy {
            val cal = Calendar.getInstance()
            cal.time = it.date
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}"
        }.mapValues { it.value.sumOf { expense -> expense.amount } }

        return monthlyTotals.count { it.value <= budget.maxGoal }
    }

    private suspend fun findBestCategory(expenses: List<Expense>, limits: List<CategoryLimit>): CategoryPerformance? {
        val currentMonthExpenses = expenses.filter { isCurrentMonth(it.date) }

        return limits.mapNotNull { limit ->
            val spent = currentMonthExpenses
                .filter { it.categoryId == limit.categoryId }
                .sumOf { it.amount }

            if (spent <= limit.maxLimit) {
                val category = categoryDao.getCategoryById(limit.categoryId)
                CategoryPerformance(
                    categoryId = limit.categoryId,
                    categoryName = category?.name ?: "Category ${limit.categoryId}",
                    spent = spent,
                    limit = limit.maxLimit
                )
            } else null
        }.minByOrNull { it.spent / it.limit }
    }

    private fun calculateCategoryProgress(expenses: List<Expense>, limits: List<CategoryLimit>): Int {
        if (limits.isEmpty()) return 0

        var totalProgress = 0
        limits.forEach { limit ->
            val spent = expenses
                .filter { it.categoryId == limit.categoryId && isCurrentMonth(it.date) }
                .sumOf { it.amount }

            val progress = if (limit.maxLimit > 0) {
                min((spent / limit.maxLimit * 100).toInt(), 100)
            } else 0
            totalProgress += progress
        }

        return if (limits.isNotEmpty()) totalProgress / limits.size else 0
    }

    private fun evaluateAllBadges(
        expenses: List<Expense>,
        budget: Budget?,
        categoryLimits: List<CategoryLimit>,
        streak: Int,
        saved: Double,
        monthsUnder: Int,
        bestCategory: CategoryPerformance?
    ): List<BadgeItem> {
        val badges = mutableListOf<BadgeItem>()
        val unlockedSet = sharedPref.getStringSet("unlocked_badges", emptySet()) ?: emptySet()

        // 1. Streak Badge - 7 days
        badges.add(BadgeItem(
            id = "streak_7",
            title = "7-Day Warrior",
            description = "Logged expenses for 7 days in a row",
            iconRes = R.drawable.ic_badge_streak,
            isUnlocked = streak >= 7,
            unlockedDate = if (streak >= 7) getUnlockedDate("streak_7") else null,
            progress = min(streak * 100 / 7, 100),
            target = 7
        ))

        // 2. Streak Badge - 30 days
        badges.add(BadgeItem(
            id = "streak_30",
            title = "Monthly Legend",
            description = "Logged expenses for 30 days in a row",
            iconRes = R.drawable.ic_badge_streak,
            isUnlocked = streak >= 30,
            unlockedDate = if (streak >= 30) getUnlockedDate("streak_30") else null,
            progress = min(streak * 100 / 30, 100),
            target = 30
        ))

        // 3. Budget Master
        val currentMonthSpent = expenses.filter { isCurrentMonth(it.date) }.sumOf { it.amount }
        val isUnderBudget = budget != null && currentMonthSpent <= budget.maxGoal
        badges.add(BadgeItem(
            id = "budget_master",
            title = "Budget Master",
            description = "Stayed under monthly budget",
            iconRes = R.drawable.ic_badge_budget,
            isUnlocked = isUnderBudget,
            unlockedDate = if (isUnderBudget) getUnlockedDate("budget_master") else null,
            progress = if (budget != null && budget.maxGoal > 0) {
                min(((budget.maxGoal - currentMonthSpent) / budget.maxGoal * 100).toInt(), 100)
            } else 0,
            target = 100
        ))

        // 4. Savings Hero
        badges.add(BadgeItem(
            id = "savings_hero",
            title = "Savings Hero",
            description = "Saved over R500 this month",
            iconRes = R.drawable.ic_badge_savings,
            isUnlocked = saved >= 500,
            unlockedDate = if (saved >= 500) getUnlockedDate("savings_hero") else null,
            progress = min((saved / 500 * 100).toInt(), 100),
            target = 500
        ))

        // 5. Category Champion
        badges.add(BadgeItem(
            id = "category_champ",
            title = "${bestCategory?.categoryName ?: "Category"} Champion",
            description = "Stayed under ${bestCategory?.categoryName ?: "category"} limit",
            iconRes = R.drawable.ic_badge_categories,
            isUnlocked = bestCategory != null,
            unlockedDate = if (bestCategory != null) getUnlockedDate("category_champ") else null,
            progress = if (bestCategory != null) 100 else calculateCategoryProgress(expenses, categoryLimits),
            target = 100
        ))

        // 6. Consistent Logger
        val uniqueLogDays = expenses.map {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(it.date)
        }.distinct().size
        badges.add(BadgeItem(
            id = "consistent_logger",
            title = "Consistent Logger",
            description = "Logged expenses on 7 different days",
            iconRes = R.drawable.ic_badge_log,
            isUnlocked = uniqueLogDays >= 7,
            unlockedDate = if (uniqueLogDays >= 7) getUnlockedDate("consistent_logger") else null,
            progress = min(uniqueLogDays * 100 / 7, 100),
            target = 7
        ))

        // 7. Frugal Month
        badges.add(BadgeItem(
            id = "frugal_month",
            title = "Frugal Month",
            description = "3 months in a row under budget",
            iconRes = R.drawable.ic_badge_frugal,
            isUnlocked = monthsUnder >= 3,
            unlockedDate = if (monthsUnder >= 3) getUnlockedDate("frugal_month") else null,
            progress = min(monthsUnder * 100 / 3, 100),
            target = 3
        ))

        // 8. Big Saver
        badges.add(BadgeItem(
            id = "big_saver",
            title = "Big Saver",
            description = "Saved over R2000 total",
            iconRes = R.drawable.ic_badge_savings,
            isUnlocked = saved >= 2000,
            unlockedDate = if (saved >= 2000) getUnlockedDate("big_saver") else null,
            progress = min((saved / 2000 * 100).toInt(), 100),
            target = 2000
        ))

        return badges
    }

    private fun isCurrentMonth(date: Date): Boolean {
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH)

        cal.time = date
        return cal.get(Calendar.YEAR) == currentYear && cal.get(Calendar.MONTH) == currentMonth
    }

    private fun getUnlockedDate(badgeId: String): String {
        val savedDate = sharedPref.getString("${badgeId}_date", null)
        if (savedDate != null) return savedDate

        val currentDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        sharedPref.edit().putString("${badgeId}_date", currentDate).apply()
        return currentDate
    }

    private fun checkForNewBadges(currentBadges: List<BadgeItem>) {
        val previouslyUnlocked = sharedPref.getStringSet("unlocked_badges", emptySet()) ?: emptySet()
        val newUnlocked = currentBadges.filter { it.isUnlocked && !previouslyUnlocked.contains(it.id) }

        newUnlocked.forEach { badge ->
            val updatedSet = previouslyUnlocked.toMutableSet()
            updatedSet.add(badge.id)
            sharedPref.edit().putStringSet("unlocked_badges", updatedSet).apply()
            _newBadgeUnlocked.value = badge
        }
    }

    fun clearNewBadge() {
        _newBadgeUnlocked.value = null
    }

    data class CategoryPerformance(
        val categoryId: Long,
        val categoryName: String,
        val spent: Double,
        val limit: Double
    )
}