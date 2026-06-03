package com.example.budgettrackplus.activities

import android.os.Bundle
import android.util.Log.d
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.budgettrackplus.*
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.FirebaseFirestore
import androidx.lifecycle.lifecycleScope
import com.example.budgettrackplus.data.repositories.*
import com.example.budgettrackplus.adapters.*
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var repo: ExpenseRepo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)

        viewPager.adapter = MainPageAdapter(this)

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Welcome"
                1 -> "Register"
                2 -> "Login"
                else -> ""
            }
        }.attach()

        viewPager.currentItem = 0

        repo = ExpenseRepo(this)

        // Only sync if user is logged in
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            lifecycleScope.launch {
                repo.syncExpensesFromFirebase(uid)
            }
        }
    }

    private fun testFirestore() {
        val db = FirebaseFirestore.getInstance()

        val testData = hashMapOf(
            "message" to "Firebase is working!",
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("test")
            .add(testData)
            .addOnSuccessListener {
                d("FIREBASE_TEST", "Write successful: ${it.id}")
            }
            .addOnFailureListener {
                android.util.Log.e("FIREBASE_TEST", "Write failed", it)
            }
    }
}

