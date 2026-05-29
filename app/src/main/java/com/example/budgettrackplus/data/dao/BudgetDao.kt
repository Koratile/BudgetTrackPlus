package com.example.budgettrackplus.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.budgettrackplus.data.entities.Budget
import com.example.budgettrackplus.data.entities.CategoryLimit
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Insert
    suspend fun insert(budget: Budget): Long

    @Update
    suspend fun update(budget: Budget)

    @Delete
    suspend fun delete(budget: Budget)

    @Query("""
        SELECT * FROM budgets
        WHERE userId = :userId
        AND month = :month
        AND year = :year
        LIMIT 1
    """)
    suspend fun getBudget(
        userId: Int,
        month: Int,
        year: Int
    ): Budget?

    // ========== New Budget Operations (from second Dao) ==========

    @Query("SELECT * FROM budgets ORDER BY id DESC LIMIT 1")
    suspend fun getCurrentBudget(): Budget?

    @Query("SELECT * FROM budgets ORDER BY id DESC LIMIT 1")
    fun getCurrentBudgetFlow(): Flow<Budget?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget)

    // ========== Category Limits Operations ==========

    @Query("SELECT * FROM category_limits WHERE categoryId = :categoryId")
    suspend fun getCategoryLimit(categoryId: Long): CategoryLimit?

    @Query("SELECT * FROM category_limits")
    fun getAllCategoryLimits(): Flow<List<CategoryLimit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoryLimit(limit: CategoryLimit)

    @Delete
    suspend fun deleteCategoryLimit(limit: CategoryLimit)

    @Query("SELECT SUM(maxLimit) FROM category_limits")
    suspend fun getTotalCategoryLimits(): Double?
}
