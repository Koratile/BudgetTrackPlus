package com.example.budgettrackplus.utils

import com.example.budgettrackplus.data.entities.*
import androidx.core.graphics.toColorInt
import java.util.*

object BudgetCalculator {

    data class BudgetProgress(
        val totalSpent: Double,
        val totalBudget: Double,           // Alias for maximumGoal
        val minimumGoal: Double = 0.0,
        val maximumGoal: Double,
        val percentageUsed: Float,
        val remainingAmount: Double,
        val remainingBudget: Double,        // Alias for remainingAmount
        val status: ProgressStatus,
        val isUnderMinimum: Boolean = false,
        val isOverMaximum: Boolean = false,
        val statusColor: Int,
        val statusMessage: String = ""
    )

    enum class ProgressStatus {
        GOOD,    // Under 75%
        WARNING, // 75-99%
        OVER     // 100%+
    }

    data class CategoryProgress(
        val categoryId: Long,
        val categoryName: String,
        val categoryColor: String,
        val spent: Double,
        val limit: Double,
        val percentage: Float,
        val isOverBudget: Boolean,
        val isOverspent: Boolean,           // Alias for isOverBudget
        val remaining: Double,
        val statusColor: Int
    )

    // ========== Overall Budget Calculations ==========

    fun calculateOverallProgress(
        expenses: List<Expense>,
        budget: Budget?
    ): BudgetProgress {
        if (budget == null || expenses.isEmpty()) {
            val defaultBudget = budget?.maxGoal ?: 0.0
            return BudgetProgress(
                totalSpent = 0.0,
                totalBudget = defaultBudget,
                minimumGoal = budget?.minGoal ?: 0.0,
                maximumGoal = defaultBudget,
                percentageUsed = 0f,
                remainingAmount = defaultBudget,
                remainingBudget = defaultBudget,
                status = ProgressStatus.GOOD,
                isUnderMinimum = false,
                isOverMaximum = false,
                statusColor = getProgressColor(0f),
                statusMessage = "No expenses recorded yet"
            )
        }

        val totalSpent = expenses.sumOf { it.amount }
        val totalBudget = budget.maxGoal
        val minimumGoal = budget.minGoal

        val percentage = (totalSpent / totalBudget).toFloat()
        val remaining = (totalBudget - totalSpent).coerceAtLeast(0.0)

        val status = when {
            percentage >= 1.0f -> ProgressStatus.OVER
            percentage >= 0.75f -> ProgressStatus.WARNING
            else -> ProgressStatus.GOOD
        }

        val isUnderMinimum = totalSpent < minimumGoal
        val isOverMaximum = totalSpent > totalBudget

        val statusMessage = buildStatusMessage(
            totalSpent = totalSpent,
            minimumGoal = minimumGoal,
            maximumGoal = totalBudget,
            remaining = remaining,
            percentage = percentage,
            isUnderMinimum = isUnderMinimum,
            isOverMaximum = isOverMaximum
        )

        return BudgetProgress(
            totalSpent = totalSpent,
            totalBudget = totalBudget,
            minimumGoal = minimumGoal,
            maximumGoal = totalBudget,
            percentageUsed = percentage,
            remainingAmount = remaining,
            remainingBudget = remaining,
            status = status,
            isUnderMinimum = isUnderMinimum,
            isOverMaximum = isOverMaximum,
            statusColor = getProgressColor(percentage),
            statusMessage = statusMessage
        )
    }

    // New method with parameters (from second version)
    fun calculateBudgetProgress(
        totalSpent: Double,
        minimumGoal: Double,
        maximumGoal: Double
    ): BudgetProgress {
        val remaining = (maximumGoal - totalSpent).coerceAtLeast(0.0)
        val percentage = if (maximumGoal > 0) ((totalSpent / maximumGoal) * 100).toFloat() else 0f

        val isUnderMinimum = totalSpent < minimumGoal
        val isOverMaximum = totalSpent > maximumGoal

        val status = when {
            isOverMaximum -> ProgressStatus.OVER
            percentage >= 75f -> ProgressStatus.WARNING
            else -> ProgressStatus.GOOD
        }

        val statusMessage = buildStatusMessage(
            totalSpent = totalSpent,
            minimumGoal = minimumGoal,
            maximumGoal = maximumGoal,
            remaining = remaining,
            percentage = percentage,
            isUnderMinimum = isUnderMinimum,
            isOverMaximum = isOverMaximum
        )

        return BudgetProgress(
            totalSpent = totalSpent,
            totalBudget = maximumGoal,
            minimumGoal = minimumGoal,
            maximumGoal = maximumGoal,
            percentageUsed = percentage,
            remainingAmount = remaining,
            remainingBudget = remaining,
            status = status,
            isUnderMinimum = isUnderMinimum,
            isOverMaximum = isOverMaximum,
            statusColor = getProgressColor(percentage / 100f),
            statusMessage = statusMessage
        )
    }

    // ========== Category Progress Calculations ==========

    fun calculateCategoryProgress(
        expenses: List<Expense>,
        limits: List<CategoryLimit>
    ): List<CategoryProgress> {
        val spentByCategory = expenses.groupBy { it.categoryId }
            .mapValues { it.value.sumOf { expense -> expense.amount } }

        return limits.map { limit ->
            val spent = spentByCategory[limit.categoryId] ?: 0.0
            val percentage = if (limit.maxLimit > 0) (spent / limit.maxLimit).toFloat() else 0f
            val isOverBudget = percentage >= 1.0f
            val remaining = (limit.maxLimit - spent).coerceAtLeast(0.0)
            val statusColor = getProgressBarColor(percentage * 100f)

            CategoryProgress(
                categoryId = limit.categoryId,
                categoryName = "",  // Will be filled by caller
                categoryColor = "", // Will be filled by caller
                spent = spent,
                limit = limit.maxLimit,
                percentage = percentage,
                isOverBudget = isOverBudget,
                isOverspent = isOverBudget,
                remaining = remaining,
                statusColor = statusColor
            )
        }
    }

    // Overloaded method for single category (from second version)
    fun calculateCategoryProgress(spent: Double, limit: Double): CategoryProgress {
        val percentage = if (limit > 0) ((spent / limit) * 100).toFloat() else 0f
        val isOverspent = limit > 0 && spent > limit
        val remaining = (limit - spent).coerceAtLeast(0.0)

        val statusColor = getProgressBarColor(percentage)

        return CategoryProgress(
            categoryId = 0,
            categoryName = "",
            categoryColor = "",
            spent = spent,
            limit = limit,
            percentage = percentage / 100f,
            isOverBudget = isOverspent,
            isOverspent = isOverspent,
            remaining = remaining,
            statusColor = statusColor
        )
    }

    // ========== Helper Methods ==========

    fun getProgressColor(percentage: Float): Int {
        return when {
            percentage >= 1.0f -> Constants.COLOR_DANGER.toColorInt()
            percentage >= 0.75f -> Constants.COLOR_WARNING.toColorInt()
            else -> Constants.COLOR_SUCCESS.toColorInt()
        }
    }

    fun getProgressBarColor(percentage: Float): Int = when {
        percentage >= 100f -> android.R.color.holo_red_dark
        percentage >= 75f -> android.R.color.holo_orange_dark
        else -> android.R.color.holo_green_dark
    }

    private fun buildStatusMessage(
        totalSpent: Double,
        minimumGoal: Double,
        maximumGoal: Double,
        remaining: Double,
        percentage: Float,
        isUnderMinimum: Boolean,
        isOverMaximum: Boolean
    ): String {
        return when {
            isOverMaximum -> String.format(
                Locale.getDefault(),
                "⚠️ Over budget by %.2f",
                (totalSpent - maximumGoal)
            )
            percentage >= 90f -> String.format(
                Locale.getDefault(),
                "⚠️ Near limit! %.0f%% used",
                percentage
            )
            isUnderMinimum -> "💡 You're spending below your minimum goal"
            else -> String.format(
                Locale.getDefault(),
                "✅ On track - %.2f remaining",
                remaining
            )
        }
    }
}