package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "badges")
data class Badge(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val badgeType: String,
    val badgeName: String,
    val badgeDescription: String,
    val badgeIcon: Int,
    val earnedAt: Long = System.currentTimeMillis(),
    val progress: Int = 0,
    val target: Int = 100,
    val isEarned: Boolean = false
)