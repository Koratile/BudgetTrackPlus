package com.example.budgettrackplus.utils

import com.example.budgettrackplus.data.entities.CategorySpending
import com.example.budgettrackplus.data.entities.Expense
import com.example.budgettrackplus.data.entities.Category
import android.util.Log
import android.graphics.Color
import androidx.core.graphics.toColorInt

object SpendingAggregator {

    private const val TAG = "SpendingAggregator"

    fun aggregateByCategory(
        expenses: List<Expense>,
        categories: List<Category>,
        categoryLimits: Map<Long, Double> = emptyMap()
    ): List<CategorySpending> {

        Log.d(TAG, "Aggregating ${expenses.size} expenses across ${categories.size} categories")

        val totalSpent = expenses.sumOf { it.amount }

        val spendingByCategory = expenses.groupBy { it.categoryId }
            .mapValues { (_, expensesList) -> expensesList.sumOf { it.amount } }

        val result = categories.map { category ->
            val spent = spendingByCategory[category.id] ?: 0.0
            val limit = categoryLimits[category.id] ?: 0.0
            val percentage = if (totalSpent > 0) (spent / totalSpent * 100).toFloat() else 0f
            val isOverspent = limit > 0 && spent > limit

            val colorInt = try {
                category.color.toColorInt()
            } catch (_: Exception) {
                Color.GRAY
            }

            CategorySpending(
                categoryId = category.id,
                uid = category.uid,
                categoryName = category.name,
                categoryIcon = 0, // Icons are stored as strings in Category, but CategorySpending expects Int.
                categoryColor = colorInt,
                totalSpent = spent,
                percentageOfTotal = percentage,
                limit = limit,
                isOverspent = isOverspent
            )
        }.filter { it.totalSpent > 0 || it.limit > 0 }
            .sortedByDescending { it.totalSpent }

        Log.d(TAG, "Aggregation complete: ${result.size} categories with spending")
        return result
    }

    fun getTopSpendingCategory(spending: List<CategorySpending>): CategorySpending? {
        return spending.maxByOrNull { it.totalSpent }
    }

    fun getTotalSpent(spending: List<CategorySpending>): Double {
        return spending.sumOf { it.totalSpent }
    }
}
