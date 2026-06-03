package com.example.budgettrackplus.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import java.util.Date

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String, // Firebase UID
    val amount: Double,
    val date: Date,
    val description: String,
    val categoryId: Long,
    val month: Int,
    val year: Int,
    val receiptPath: String? = null
)

data class FirestoreExpense (
    @DocumentId
    val id: String = "",
    val amount: Double,
    val date: Timestamp,
    val description: String,
    val categoryId: String,
    val categoryName: String,
    val userId: String,
    val receiptUrl: String? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)

data class SharedExpense(
    @DocumentId
    val id: String = "",
    val amount: Double,
    val description: String,
    val paidByUserId: String,
    val paidByName: String,
    val splitBetween: List<String> = emptyList(),
    val groupId: String,
    val date: Timestamp = Timestamp.now(),
    val category: String = "General"
)