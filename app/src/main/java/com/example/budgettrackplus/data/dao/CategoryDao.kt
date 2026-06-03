package com.example.budgettrackplus.data.dao

import androidx.room.*
import com.example.budgettrackplus.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("SELECT * FROM categories WHERE uid = :uid ORDER BY name ASC")
    fun getAllCategories(uid: String): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    suspend fun getCategoryById(categoryId: Long): Category?

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    suspend fun deleteCategoryById(categoryId: Long): Category?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLimit(limit: CategoryLimit)

    @Update
    suspend fun updateLimit(limit: CategoryLimit)

    @Query("SELECT * FROM category_limits WHERE categoryId = :categoryId AND month = :month AND year = :year AND uid = :userId")
    suspend fun getLimitByCategory(categoryId: Long, month: Int, year: Int, userId: String): CategoryLimit?

    @Query("SELECT * FROM category_limits WHERE month = :month AND year = :year AND uid = :userId")
    fun getAllLimitsForMonth(month: Int, year: Int, userId: String): Flow<List<CategoryLimit>>

    @Query("DELETE FROM category_limits WHERE categoryId = :categoryId AND month = :month AND year = :year AND uid = :userId")
    suspend fun deleteLimit(categoryId: Long, month: Int, year: Int, userId: String)

    @Query("DELETE FROM category_limits WHERE month = :month AND year = :year AND uid = :userId")
    suspend fun deleteAllLimitsForMonth(month: Int, year: Int, userId: String)
}