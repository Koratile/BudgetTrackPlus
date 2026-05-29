package com.example.budgettrackplus.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.budgettrackplus.data.entities.CategoryLimit
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryLimitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLimit(limit: CategoryLimit)

    @Update
    suspend fun updateLimit(limit: CategoryLimit)

    @Query("SELECT * FROM category_limits WHERE categoryId = :categoryId AND month = :month AND year = :year AND userId = :userId")
    suspend fun getLimitByCategory(categoryId: Long, month: Int, year: Int, userId: Int): CategoryLimit?

    @Query("SELECT * FROM category_limits WHERE month = :month AND year = :year AND userId = :userId")
    fun getAllLimitsForMonth(month: Int, year: Int, userId: Int): Flow<List<CategoryLimit>>

    @Query("DELETE FROM category_limits WHERE categoryId = :categoryId AND month = :month AND year = :year AND userId = :userId")
    suspend fun deleteLimit(categoryId: Long, month: Int, year: Int, userId: Int)

    @Query("DELETE FROM category_limits WHERE month = :month AND year = :year AND userId = :userId")
    suspend fun deleteAllLimitsForMonth(month: Int, year: Int, userId: Int)
}