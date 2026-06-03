package com.example.budgettrackplus.data.dao

import androidx.room.*
import com.example.budgettrackplus.data.entities.Expense
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExpensesBetweenDates(startDate: Date, endDate: Date): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE description LIKE '%' || :search || '%' ORDER BY date DESC")
    fun searchExpenses(search: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE uid = :uid AND month = :month AND year = :year ORDER BY date DESC")
    fun getExpensesByMonth(uid: String, month: Int, year: Int): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE uid = :uid AND year = :year ORDER BY date DESC")
    fun getExpensesByYear(uid: String, year: Int): Flow<List<Expense>>

    @Query("SELECT SUM(amount) FROM expenses WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalSpentBetweenDates(startDate: Date, endDate: Date): Double

    @Query("SELECT SUM(amount) FROM expenses WHERE categoryId = :categoryId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalSpentByCategoryBetweenDates(
        categoryId: Long,
        startDate: Date,
        endDate: Date
    ): Double


    @Query("SELECT * FROM expenses WHERE uid = :uid ORDER BY date DESC")
    suspend fun getExpensesByUserId(uid: String): List<Expense>

    @Query("SELECT * FROM expenses WHERE uid = :uid ORDER BY date DESC")
    fun getExpensesByUserIdFlow(uid: String): Flow<List<Expense>>

}
