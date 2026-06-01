package com.example.budgettrackplus.data.dao

import androidx.room.*
import com.example.budgettrackplus.data.entities.Badge
import kotlinx.coroutines.flow.Flow

@Dao
interface BadgeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(badge: Badge)

    @Update
    suspend fun update(badge: Badge)

    @Delete
    suspend fun delete(badge: Badge)

    @Query("SELECT * FROM badges WHERE userId = :userId ORDER BY earnedAt DESC")
    fun getBadgesByUser(userId: Int): Flow<List<Badge>>

    @Query("SELECT * FROM badges WHERE userId = :userId AND badgeType = :badgeType LIMIT 1")
    suspend fun getBadge(userId: Int, badgeType: String): Badge?

    @Query("SELECT COUNT(*) FROM badges WHERE userId = :userId AND isEarned = 1")
    suspend fun getEarnedBadgeCount(userId: Int): Int

    @Query("DELETE FROM badges WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: Int)
}