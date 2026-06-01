package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "badges")
data class Badge(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val badgeType: String, // first_expense, seven_day_streak, under_budget_month, five_categories, ten_receipts
    val badgeName: String,
    val badgeDescription: String,
    val badgeIcon: Int, // Drawable resource ID
    val earnedAt: Long = System.currentTimeMillis(),
    val progress: Int = 0,
    val target: Int = 100,
    val isEarned: Boolean = false
)