package com.example.budgettrackplus.data.repository

import com.example.budgettrackplus.data.models.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

class UserFirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    fun createUser(user: FirebaseUser, uid: String, onResult: (Boolean) -> Unit) {
        usersCollection.document(uid)
            .set(user)
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    fun getUser(uid: String, onResult: (FirebaseUser?) -> Unit) {
        usersCollection.document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    onResult(doc.toObject(FirebaseUser::class.java))
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}