package com.example.budgettrackplus.utils

import android.content.Context
import android.util.Log
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.Badge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.*

object BadgeManager {
    private const val TAG = "BadgeManager"

    const val BADGE_FIRST_EXPENSE = "first_expense"
    const val BADGE_SEVEN_DAY_STREAK = "seven_day_streak"
    const val BADGE_UNDER_BUDGET_MONTH = "under_budget_month"
    const val BADGE_FIVE_CATEGORIES = "five_categories"
    const val BADGE_TEN_RECEIPTS = "ten_receipts"

    fun checkAndAwardBadges(context: Context, userId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getDatabase(context)
            val badgeDao = database.badgeDao()
            val expenseDao = database.expenseDao()
            val categoryDao = database.categoryDao()
            val budgetDao = database.budgetDao()

            try {
                // 1. First Expense Badge
                val allExpenses = expenseDao.getAllExpenses().first()
                val userExpenses = allExpenses.filter { it.userId == userId }
                if (userExpenses.isNotEmpty()) {
                    awardIfNotEarned(badgeDao, userId, BADGE_FIRST_EXPENSE,
                        "First Steps", "Logged your first expense", R.drawable.ic_badge_first_expense)
                }

                // 2. Five Categories Badge
                val allCategories = categoryDao.getAllCategories().first()
                if (allCategories.size >= 5) {
                    awardIfNotEarned(badgeDao, userId, BADGE_FIVE_CATEGORIES,
                        "Category Master", "Created 5+ spending categories", R.drawable.ic_badge_categories)
                }

                // 3. Under Budget Month Badge
                val currentMonth = DateUtils.getCurrentMonth()
                val currentYear = DateUtils.getCurrentYear()
                val budget = budgetDao.getBudget(userId, currentMonth, currentYear)
                val monthExpenses = expenseDao.getExpensesByMonth(userId, currentMonth, currentYear).first()
                val totalSpent = monthExpenses.sumOf { it.amount }
                if (budget != null && totalSpent <= budget.maxGoal && totalSpent >= budget.minGoal) {
                    awardIfNotEarned(badgeDao, userId, BADGE_UNDER_BUDGET_MONTH,
                        "Budget Hero", "Stayed within budget for a full month", R.drawable.ic_badge_hero)
                }

                // 4. Ten Receipts Badge
                val receiptsCount = userExpenses.count { !it.receiptPath.isNullOrEmpty() }
                if (receiptsCount >= 10) {
                    awardIfNotEarned(badgeDao, userId, BADGE_TEN_RECEIPTS,
                        "Receipt Collector", "Attached 10 receipts to expenses", R.drawable.ic_badge_receipt)
                }

                // 5. Seven Day Streak Badge
                checkSevenDayStreak(badgeDao, userId, userExpenses)

            } catch (e: Exception) {
                Log.e(TAG, "Error checking badges: ${e.message}", e)
            }
        }
    }

    private suspend fun awardIfNotEarned(
        badgeDao: com.example.budgettrackplus.data.dao.BadgeDao,
        userId: Int,
        badgeType: String,
        name: String,
        description: String,
        iconRes: Int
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
                progress = 100,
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

    private suspend fun checkSevenDayStreak(
        badgeDao: com.example.budgettrackplus.data.dao.BadgeDao,
        userId: Int,
        userExpenses: List<com.example.budgettrackplus.data.entities.Expense>
    ) {
        if (userExpenses.isEmpty()) return

        // Get unique dates (day-of-year)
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
            } else {
                currentStreak = 1
            }
        }

        if (longestStreak >= 7) {
            awardIfNotEarned(badgeDao, userId, BADGE_SEVEN_DAY_STREAK,
                "On Fire!", "Logged expenses for 7 days in a row", R.drawable.ic_badge_streak)
        }
    }
}