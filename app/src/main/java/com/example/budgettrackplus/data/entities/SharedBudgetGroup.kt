package com.example.budgettrackplus.data.entities

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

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