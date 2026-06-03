package com.example.budgettrackplus.utils

import android.content.Context
import android.util.Log
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.AppDatabase

import com.example.budgettrackplus.data.entities.Badge
import com.example.budgettrackplus.data.entities.CategoryLimit
import com.example.budgettrackplus.data.entities.Expense
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.*

object BadgeManager {
    private const val TAG = "BadgeManager"

    // Badge Types
    const val BADGE_FIRST_EXPENSE = "first_expense"
    const val BADGE_SEVEN_DAY_STREAK = "seven_day_streak"
    const val BADGE_UNDER_BUDGET_MONTH = "under_budget_month"
    const val BADGE_FIVE_CATEGORIES = "five_categories"
    const val BADGE_TEN_RECEIPTS = "ten_receipts"

    // NEW BADGES for your requirements
    const val BADGE_THIRTY_DAY_STREAK = "thirty_day_streak"
    const val BADGE_THREE_MONTHS_UNDER = "three_months_under"
    const val BADGE_CATEGORY_CHAMPION = "category_champion"
    const val BADGE_SAVINGS_HERO = "savings_hero"
    const val BADGE_PERFECT_MONTH = "perfect_month"

    fun checkAndAwardBadges(context: Context, userId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getDatabase(context)
            val badgeDao = database.badgeDao()
            val expenseDao = database.expenseDao()
            val categoryDao = database.categoryDao()
            val budgetDao = database.budgetDao()

            try {
                // Get all data once for efficiency
                val allExpenses = expenseDao.getAllExpenses().first()
                val userExpenses = allExpenses.filter { it.userId == userId }
                val allCategories = categoryDao.getAllCategories().first()
                val currentMonth = DateUtils.getCurrentMonth()
                val currentYear = DateUtils.getCurrentYear()
                val currentBudget = budgetDao.getBudget(userId, currentMonth, currentYear)
                val currentMonthExpenses = expenseDao.getExpensesByMonth(userId, currentMonth, currentYear).first()

                // 1. First Expense Badge
                if (userExpenses.isNotEmpty()) {
                    awardIfNotEarned(badgeDao, userId, BADGE_FIRST_EXPENSE,
                        "First Steps", "Logged your first expense", R.drawable.ic_badge_first_expense, 100)
                }

                // 2. Five Categories Badge
                if (allCategories.size >= 5) {
                    awardIfNotEarned(badgeDao, userId, BADGE_FIVE_CATEGORIES,
                        "Category Master", "Created 5+ spending categories", R.drawable.ic_badge_categories, 100)
                }

                // 3. Ten Receipts Badge
                val receiptsCount = userExpenses.count { !it.receiptPath.isNullOrEmpty() }
                val receiptProgress = minOf((receiptsCount * 100 / 10), 100)
                if (receiptsCount >= 10) {
                    awardIfNotEarned(badgeDao, userId, BADGE_TEN_RECEIPTS,
                        "Receipt Collector", "Attached 10 receipts to expenses", R.drawable.ic_badge_receipt, receiptProgress)
                } else {
                    updateBadgeProgress(badgeDao, userId, BADGE_TEN_RECEIPTS, receiptProgress, 100)
                }

                // 4. Seven Day Streak Badge
                val longestStreak = calculateLongestStreak(userExpenses)
                val streak7Progress = minOf((longestStreak * 100 / 7), 100)
                if (longestStreak >= 7) {
                    awardIfNotEarned(badgeDao, userId, BADGE_SEVEN_DAY_STREAK,
                        "On Fire!", "Logged expenses for 7 days in a row", R.drawable.ic_badge_streak, streak7Progress)
                } else {
                    updateBadgeProgress(badgeDao, userId, BADGE_SEVEN_DAY_STREAK, streak7Progress, 100)
                }

                // 5. NEW: Thirty Day Streak Badge
                val streak30Progress = minOf((longestStreak * 100 / 30), 100)
                if (longestStreak >= 30) {
                    awardIfNotEarned(badgeDao, userId, BADGE_THIRTY_DAY_STREAK,
                        "Discipline Master", "30-day logging streak!", R.drawable.ic_badge_streak_gold, streak30Progress)
                } else {
                    updateBadgeProgress(badgeDao, userId, BADGE_THIRTY_DAY_STREAK, streak30Progress, 100)
                }

                // 6. Under Budget Month Badge
                if (currentBudget != null && currentMonthExpenses.isNotEmpty()) {
                    val totalSpent = currentMonthExpenses.sumOf { it.amount }
                    val isUnderBudget = totalSpent <= currentBudget.maxGoal && totalSpent >= currentBudget.minGoal
                    val budgetProgress = if (currentBudget.maxGoal > 0) {
                        minOf(((currentBudget.maxGoal - totalSpent) / currentBudget.maxGoal * 100).toInt(), 100)
                    } else 0

                    if (isUnderBudget) {
                        awardIfNotEarned(badgeDao, userId, BADGE_UNDER_BUDGET_MONTH,
                            "Budget Hero", "Stayed within budget for a full month", R.drawable.ic_badge_hero, budgetProgress)
                    } else {
                        updateBadgeProgress(badgeDao, userId, BADGE_UNDER_BUDGET_MONTH, budgetProgress, 100)
                    }

                    // 7. NEW: Perfect Month (zero overspending in any category)
                    val categoryLimits = budgetDao.getAllLimitsForMonth(currentMonth, currentYear, userId).first()
                    val isPerfectMonth = checkPerfectMonth(currentMonthExpenses, categoryLimits)
                    if (isPerfectMonth) {
                        awardIfNotEarned(badgeDao, userId, BADGE_PERFECT_MONTH,
                            "Perfect Month", "No category exceeded its limit", R.drawable.ic_badge_perfect, 100)
                    }
                }

                // 8. NEW: Three Months Under Budget
                val consecutiveMonthsUnder = calculateConsecutiveMonthsUnderBudget(budgetDao, userId)
                val threeMonthProgress = minOf((consecutiveMonthsUnder * 100 / 3), 100)
                if (consecutiveMonthsUnder >= 3) {
                    awardIfNotEarned(badgeDao, userId, BADGE_THREE_MONTHS_UNDER,
                        "Consistency King", "3 months under budget!", R.drawable.ic_badge_consistency, threeMonthProgress)
                } else {
                    updateBadgeProgress(badgeDao, userId, BADGE_THREE_MONTHS_UNDER, threeMonthProgress, 100)
                }

                // 9. NEW: Category Champion
                if (currentBudget != null && categoryLimits.isNotEmpty()) {
                    val bestCategory = findBestPerformingCategory(currentMonthExpenses, categoryLimits, categoryDao)
                    if (bestCategory != null) {
                        awardIfNotEarned(badgeDao, userId, BADGE_CATEGORY_CHAMPION,
                            "${bestCategory.first} Champion", "Stayed under ${bestCategory.first} limit by ${bestCategory.second}%",
                            R.drawable.ic_badge_category_champ, 100)
                    }
                }

                // 10. NEW: Savings Hero
                if (currentBudget != null) {
                    val totalSpent = currentMonthExpenses.sumOf { it.amount }
                    val savedAmount = currentBudget.maxGoal - totalSpent
                    val savingsProgress = minOf(((savedAmount / 500.0) * 100).toInt(), 100)

                    if (savedAmount >= 500) {
                        awardIfNotEarned(badgeDao, userId, BADGE_SAVINGS_HERO,
                            "Savings Hero", "Saved R${savedAmount.toInt()} this month!",
                            R.drawable.ic_badge_savings, 100)
                    } else if (savedAmount > 0) {
                        updateBadgeProgress(badgeDao, userId, BADGE_SAVINGS_HERO, savingsProgress, 100)
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error checking badges: ${e.message}", e)
            }
        }
    }

    // Helper function to update badge progress without awarding
    private suspend fun updateBadgeProgress(
        badgeDao: com.example.budgettrackplus.data.dao.BadgeDao,
        userId: Int,
        badgeType: String,
        progress: Int,
        target: Int
    ) {
        val existing = badgeDao.getBadge(userId, badgeType)
        if (existing != null && !existing.isEarned && progress > existing.progress) {
            val updatedBadge = existing.copy(progress = progress, target = target)
            badgeDao.update(updatedBadge)
            Log.d(TAG, "Updated $badgeType progress to $progress for user $userId")
        } else if (existing == null) {
            // Create unearned badge with progress
            val badge = Badge(
                userId = userId,
                badgeType = badgeType,
                badgeName = getDefaultBadgeName(badgeType),
                badgeDescription = getDefaultBadgeDescription(badgeType),
                badgeIcon = getDefaultBadgeIcon(badgeType),
                earnedAt = System.currentTimeMillis(),
                progress = progress,
                target = target,
                isEarned = false
            )
            badgeDao.insert(badge)
        }
    }

    private suspend fun awardIfNotEarned(
        badgeDao: com.example.budgettrackplus.data.dao.BadgeDao,
        userId: Int,
        badgeType: String,
        name: String,
        description: String,
        iconRes: Int,
        progress: Int = 100
    ) {
        val existing = badgeDao.getBadge(userId, badgeType)
        if (existing == null || !existing.isEarned) {
            val badge = Badge(
                userId = userId,
                badgeType = badgeType,
                badgeName = name,
                badgeDescription = description,
                badgeIcon = iconRes,
                earnedAt = System.currentTimeMillis(),
                progress = progress,
                target = 100,
                isEarned = true
            )
            if (existing == null) {
                badgeDao.insert(badge)
            } else {
                badgeDao.update(badge.copy(id = existing.id))
            }
            Log.d(TAG, "Awarded $badgeType badge to user $userId")
        }
    }

    private fun calculateLongestStreak(userExpenses: List<Expense>): Int {
        if (userExpenses.isEmpty()) return 0

        val dates = userExpenses.map {
            val cal = Calendar.getInstance().apply { time = it.date }
            cal.get(Calendar.DAY_OF_YEAR)
        }.distinct().sorted()

        var longestStreak = 1
        var currentStreak = 1

        for (i in 1 until dates.size) {
            if (dates[i] == dates[i-1] + 1) {
                currentStreak++
                if (currentStreak > longestStreak) longestStreak = currentStreak
            } else if (dates[i] != dates[i-1]) {
                currentStreak = 1
            }
        }

        return longestStreak
    }

    private suspend fun calculateConsecutiveMonthsUnderBudget(
        budgetDao: com.example.budgettrackplus.data.dao.BudgetDao,
        userId: Int
    ): Int {
        var consecutive = 0
        val calendar = Calendar.getInstance()

        for (i in 0 until 6) { // Check last 6 months
            val month = calendar.get(Calendar.MONTH)
            val year = calendar.get(Calendar.YEAR)

            val budget = budgetDao.getBudget(userId, month, year)
            val expenses = getExpensesForMonth(budgetDao, userId, month, year)
            val totalSpent = expenses.sumOf { it.amount }

            if (budget != null && totalSpent <= budget.maxGoal && totalSpent >= budget.minGoal) {
                consecutive++
            } else {
                break
            }

            // Move to previous month
            calendar.add(Calendar.MONTH, -1)
        }

        return consecutive
    }

    // Helper to get expenses for a specific month (you may need to add this to ExpenseDao)
    private suspend fun getExpensesForMonth(
        budgetDao: com.example.budgettrackplus.data.dao.BudgetDao,
        userId: Int,
        month: Int,
        year: Int
    ): List<Expense> {
        // Use your existing ExpenseDao method
        val expenseDao = AppDatabase.getDatabase(null).expenseDao()
        return expenseDao.getExpensesByMonth(userId, month, year).first()
    }

    private fun checkPerfectMonth(
        monthExpenses: List<Expense>,
        categoryLimits: List<CategoryLimit>
    ): Boolean {
        val spentByCategory = monthExpenses.groupBy { it.categoryId }
            .mapValues { it.value.sumOf { expense -> expense.amount } }

        for (limit in categoryLimits) {
            val spent = spentByCategory[limit.categoryId] ?: 0.0
            if (spent > limit.maxLimit) {
                return false
            }
        }

        return true
    }

    private suspend fun findBestPerformingCategory(
        monthExpenses: List<Expense>,
        categoryLimits: List<CategoryLimit>,
        categoryDao: com.example.budgettrackplus.data.dao.CategoryDao
    ): Pair<String, Int>? {
        val spentByCategory = monthExpenses.groupBy { it.categoryId }
            .mapValues { it.value.sumOf { expense -> expense.amount } }

        var bestCategory: Pair<String, Int>? = null
        var bestPercentage = 0

        for (limit in categoryLimits) {
            val spent = spentByCategory[limit.categoryId] ?: 0.0
            if (limit.maxLimit > 0 && spent <= limit.maxLimit) {
                val percentage = ((limit.maxLimit - spent) / limit.maxLimit * 100).toInt()
                if (percentage > bestPercentage && percentage >= 50) { // At least 50% under
                    bestPercentage = percentage
                    // Get category name
                    val category = categoryDao.getCategoryById(limit.categoryId)
                    bestCategory = Pair(category?.name ?: "Category", bestPercentage)
                }
            }
        }

        return bestCategory
    }

    private fun getDefaultBadgeName(badgeType: String): String = when (badgeType) {
        BADGE_SEVEN_DAY_STREAK -> "7-Day Warrior"
        BADGE_THIRTY_DAY_STREAK -> "Discipline Master"
        BADGE_THREE_MONTHS_UNDER -> "Consistency King"
        BADGE_CATEGORY_CHAMPION -> "Category Champion"
        BADGE_SAVINGS_HERO -> "Savings Hero"
        BADGE_PERFECT_MONTH -> "Perfect Month"
        BADGE_FIRST_EXPENSE -> "First Steps"
        BADGE_FIVE_CATEGORIES -> "Category Master"
        BADGE_TEN_RECEIPTS -> "Receipt Collector"
        BADGE_UNDER_BUDGET_MONTH -> "Budget Hero"
        else -> "Badge"
    }

    private fun getDefaultBadgeDescription(badgeType: String): String = when (badgeType) {
        BADGE_SEVEN_DAY_STREAK -> "Log expenses for 7 days straight"
        BADGE_THIRTY_DAY_STREAK -> "Log expenses for 30 days straight"
        BADGE_THREE_MONTHS_UNDER -> "Stay under budget for 3 months"
        BADGE_CATEGORY_CHAMPION -> "Stay 50% under budget in any category"
        BADGE_SAVINGS_HERO -> "Save R500+ in one month"
        BADGE_PERFECT_MONTH -> "No category exceeds its limit"
        BADGE_FIRST_EXPENSE -> "Log your first expense"
        BADGE_FIVE_CATEGORIES -> "Create 5 spending categories"
        BADGE_TEN_RECEIPTS -> "Attach 10 receipts"
        BADGE_UNDER_BUDGET_MONTH -> "Stay within monthly budget"
        else -> "Earn this badge by achieving goals"
    }

    private fun getDefaultBadgeIcon(badgeType: String): Int = when (badgeType) {
        BADGE_SEVEN_DAY_STREAK -> R.drawable.ic_badge_streak
        BADGE_THIRTY_DAY_STREAK -> R.drawable.ic_badge_streak_gold
        BADGE_THREE_MONTHS_UNDER -> R.drawable.ic_badge_consistency
        BADGE_CATEGORY_CHAMPION -> R.drawable.ic_badge_category_champ
        BADGE_SAVINGS_HERO -> R.drawable.ic_badge_savings
        BADGE_PERFECT_MONTH -> R.drawable.ic_badge_perfect
        BADGE_FIRST_EXPENSE -> R.drawable.ic_badge_first_expense
        BADGE_FIVE_CATEGORIES -> R.drawable.ic_badge_categories
        BADGE_TEN_RECEIPTS -> R.drawable.ic_badge_receipt
        BADGE_UNDER_BUDGET_MONTH -> R.drawable.ic_badge_hero
        else -> R.drawable.ic_badge_default
    }
}

// Add this extension function to DateUtils
fun DateUtils.Companion.isCurrentMonth(date: Date): Boolean {
    val cal = Calendar.getInstance().apply { time = date }
    val now = Calendar.getInstance()
    return cal.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
            cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
}