package com.example.budgettrackplus.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.budgettrackplus.MainPagerAdapter
import com.example.budgettrackplus.*
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.FirebaseFirestore
import com.example.budgettrackplus.ExpenseRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var repo: ExpenseRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)

        viewPager.adapter = MainPagerAdapter(this)

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Welcome"
                1 -> "Register"
                2 -> "Login"
                else -> ""
            }
        }.attach()

        viewPager.currentItem = 0

        // 👉 CALL TEST HERE
        repo = ExpenseRepository(this)

        lifecycleScope.launch {
            repo.syncExpensesFromFirebase(1)
        }
    }

    // ✅ PUT IT INSIDE THE CLASS
    private fun testFirestore() {
        val db = FirebaseFirestore.getInstance()

        val testData = hashMapOf(
            "message" to "Firebase is working!",
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("test")
            .add(testData)
            .addOnSuccessListener {
                android.util.Log.d("FIREBASE_TEST", "Write successful: ${it.id}")
            }
            .addOnFailureListener {
                android.util.Log.e("FIREBASE_TEST", "Write failed", it)
            }
    }
}

