package com.example.budgettrackplus.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.example.budgettrackplus.data.entities.Badge

@Dao
interface BadgeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadge(badge: Badge)

    @Update
    suspend fun updateBadge(badge: Badge)

    @Delete
    suspend fun deleteBadge(badge: Badge)

    // Get all badges for a user
    @Query("SELECT * FROM badges WHERE userId = :userId")
    fun getBadgesByUser(userId: String): Flow<List<Badge>>

    // Get a specific badge by type
    @Query("SELECT * FROM badges WHERE userId = :userId AND badgeType = :badgeType LIMIT 1")
    suspend fun getBadge(userId: String, badgeType: String): Badge?

    // Count earned badges
    @Query("SELECT COUNT(*) FROM badges WHERE userId = :userId AND isEarned = 1")
    suspend fun getEarnedBadgeCount(userId: String): Int

    // Delete all badges for a user
    @Query("DELETE FROM badges WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}
