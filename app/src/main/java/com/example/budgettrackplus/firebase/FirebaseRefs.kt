package com.example.budgettrackplus.firebase

import com.google.firebase.firestore.FirebaseFirestore

object FirebaseRefs {

    private val db = FirebaseFirestore.getInstance()

    fun user(uid: String) = db.collection("users").document(uid)

    fun categories(uid: String) =
        user(uid).collection("categories")

    fun expenses(uid: String) =
        user(uid).collection("expenses")

    fun budgets(uid: String) =
        user(uid).collection("budgets")
}