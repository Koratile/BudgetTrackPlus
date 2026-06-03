package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val month: Int,
    val year: Int,
    val minGoal: Double,
    val maxGoal: Double,
    val payDay: Int = 1
)

data class SharedBudgetGroup(
    @DocumentId
    val id: String = "",
    val groupName: String,
    val inviteCode: String,
    val createdBy: String,
    val members: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val createdAt: Timestamp = Timestamp.now()
)

