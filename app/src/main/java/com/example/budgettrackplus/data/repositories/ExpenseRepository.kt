package com.example.budgettrackplus.data.repositories

import android.content.Context
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.entities.Category
import com.example.budgettrackplus.data.entities.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.Date

class ExpenseRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val expenseDao = database.expenseDao()
    private val categoryDao = database.categoryDao()

    // Category operations
    suspend fun addCategory(name: String, color: String = "#1A6B5A", icon: String = "shopping_cart"): Long {
        val category = Category(name = name, color = color, icon = icon)
        return categoryDao.insertCategory(category)
    }

    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }

    // Expense operations
    suspend fun addExpense(
        amount: Double,
        date: Date,
        description: String,
        categoryId: Long,
        receiptPath: String? = null,
        userId: Int = 1 // Default to 1 for now
    ): Long {
        // Extract month and year from date
        val calendar = Calendar.getInstance()
        calendar.time = date
        val month = calendar.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-based
        val year = calendar.get(Calendar.YEAR)

        val expense = Expense(
            userId = userId,
            amount = amount,
            date = date,
            month = month,
            year = year,
            description = description,
            categoryId = categoryId,
            receiptPath = receiptPath
        )
        return expenseDao.insertExpense(expense)
    }

    fun getAllExpenses(): Flow<List<Expense>> = expenseDao.getAllExpenses()

    fun getExpensesBetweenDates(startDate: Date, endDate: Date): Flow<List<Expense>> =
        expenseDao.getExpensesBetweenDates(startDate, endDate)

    fun searchExpenses(query: String): Flow<List<Expense>> = expenseDao.searchExpenses(query)

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }

    // Get expenses with category names for display
    fun getExpensesWithCategories(): Flow<List<ExpenseWithCategory>> {
        return getAllExpenses().map { expenses ->
            expenses.mapNotNull { expense ->
                val category = categoryDao.getCategoryById(expense.categoryId)
                if (category != null) {
                    ExpenseWithCategory(expense, category)
                } else null
            }
        }
    }

    fun getExpensesWithCategoriesBetweenDates(startDate: Date, endDate: Date): Flow<List<ExpenseWithCategory>> {
        return getExpensesBetweenDates(startDate, endDate).map { expenses ->
            expenses.mapNotNull { expense ->
                val category = categoryDao.getCategoryById(expense.categoryId)
                if (category != null) {
                    ExpenseWithCategory(expense, category)
                } else null
            }
        }
    }
}

data class ExpenseWithCategory(
    val expense: Expense,
    val category: Category
)