package com.example.budgettrackplus.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.budgettrackplus.data.entities.Expense
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insertExpense(expense: Expense): Long

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    // ADD THIS METHOD:
    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC")
    suspend fun getAllExpensesForUser(userId: Int): List<Expense>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExpensesBetweenDates(startDate: Date, endDate: Date): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE description LIKE '%' || :search || '%' ORDER BY date DESC")
    fun searchExpenses(search: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND month = :month AND year = :year ORDER BY date DESC")
    fun getExpensesByMonth(
        userId: Int,
        month: Int,
        year: Int
    ): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND year = :year ORDER BY date DESC")
    fun getExpensesByYear(
        userId: Int,
        year: Int
    ): Flow<List<Expense>>

    @Query("SELECT SUM(amount) FROM expenses WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalSpentBetweenDates(startDate: Date, endDate: Date): Double

    @Query("SELECT SUM(amount) FROM expenses WHERE categoryId = :categoryId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalSpentByCategoryBetweenDates(categoryId: Long, startDate: Date, endDate: Date): Double
}