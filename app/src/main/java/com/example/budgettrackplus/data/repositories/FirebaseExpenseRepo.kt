package com.example.budgettrackplus.data.repositories

import com.example.budgettrackplus.data.dao.ExpenseDao
import com.example.budgettrackplus.data.entities.Expense
import com.example.budgettrackplus.data.entities.FirestoreExpense
import com.example.budgettrackplus.data.FirebaseRefs
import java.util.Calendar
import java.util.Date
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseExpenseRepo(
    private val expenseDao: ExpenseDao
) {

    private val firestore = FirebaseFirestore.getInstance()

    suspend fun addExpense(
        uid: String,
        amount: Double,
        date: Date,
        description: String,
        categoryId: Long,
        receiptPath: String? = null
    ): Long {

        val calendar = Calendar.getInstance()
        calendar.time = date

        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)

        val expense = Expense(
            uid = uid,
            amount = amount,
            date = date,
            description = description,
            categoryId = categoryId,
            month = month,
            year = year,
            receiptPath = receiptPath
        )

        val localId = expenseDao.insertExpense(expense)

        val expenseMap = hashMapOf(
            "userId" to uid,
            "amount" to amount,
            "date" to date.time,
            "description" to description,
            "categoryId" to categoryId,
            "month" to month,
            "year" to year,
            "receiptPath" to receiptPath
        )

        firestore.collection("users")
            .document(uid)
            .collection("expenses")
            .document(localId.toString())
            .set(expenseMap)

        return localId
    }

    suspend fun sync(uid: String) {
        val snapshot = FirebaseRefs.expenses(uid).get().await()

        snapshot.documents.mapNotNull { doc ->
            doc.toObject(FirestoreExpense::class.java)
        }
    }
}