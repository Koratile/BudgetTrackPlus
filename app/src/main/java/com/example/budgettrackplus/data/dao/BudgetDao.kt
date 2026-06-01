package com.example.budgettrackplus.data.dao

import androidx.room.*
import com.example.budgettrackplus.data.entities.Budget
import com.example.budgettrackplus.data.entities.CategoryLimit
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    // ======= Budget CRUD =======
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: Budget): Long

    @Update
    suspend fun update(budget: Budget)

    @Delete
    suspend fun delete(budget: Budget)

    @Query("SELECT * FROM budgets WHERE userId = :userId AND month = :month AND year = :year LIMIT 1")
    suspend fun getBudget(userId: Int, month: Int, year: Int): Budget?

    @Query("SELECT * FROM budgets ORDER BY id DESC LIMIT 1")
    suspend fun getCurrentBudget(): Budget?

    @Query("SELECT * FROM budgets ORDER BY id DESC LIMIT 1")
    fun getCurrentBudgetFlow(): Flow<Budget?>

    @Query("SELECT * FROM budgets WHERE userId = :userId ORDER BY year DESC, month DESC")
    fun getBudgetsByUser(userId: Int): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE id = :budgetId LIMIT 1")
    suspend fun getBudgetById(budgetId: Long): Budget?

    // ======= CategoryLimit CRUD and queries =======
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoryLimit(categoryLimit: CategoryLimit)

    @Update
    suspend fun updateCategoryLimit(categoryLimit: CategoryLimit)

    @Delete
    suspend fun deleteCategoryLimit(categoryLimit: CategoryLimit)

    @Query("""
        SELECT * FROM category_limits
        WHERE categoryId = :categoryId
        LIMIT 1
    """)
    suspend fun getCategoryLimit(categoryId: Long): CategoryLimit?

    @Query("""
        SELECT * FROM category_limits
        WHERE categoryId = :categoryId
          AND month = :month
          AND year = :year
          AND userId = :userId
        LIMIT 1
    """)
    suspend fun getLimitByCategory(categoryId: Long, month: Int, year: Int, userId: Int): CategoryLimit?

    @Query("""
        SELECT * FROM category_limits
        WHERE month = :month
          AND year = :year
          AND userId = :userId
    """)
    fun getAllLimitsForMonth(month: Int, year: Int, userId: Int): Flow<List<CategoryLimit>>

    @Query("SELECT * FROM category_limits WHERE userId = :userId")
    fun getAllCategoryLimits(userId: Int): Flow<List<CategoryLimit>>

    @Query("SELECT * FROM category_limits")
    fun getAllCategoryLimits(): Flow<List<CategoryLimit>>

    @Query("""
        DELETE FROM category_limits
        WHERE categoryId = :categoryId
          AND month = :month
          AND year = :year
          AND userId = :userId
    """)
    suspend fun deleteLimit(categoryId: Long, month: Int, year: Int, userId: Int)

    @Query("""
        DELETE FROM category_limits
        WHERE month = :month
          AND year = :year
          AND userId = :userId
    """)
    suspend fun deleteAllLimitsForMonth(month: Int, year: Int, userId: Int)

    @Query("SELECT SUM(maxLimit) FROM category_limits")
    suspend fun getTotalCategoryLimits(): Double?
}
