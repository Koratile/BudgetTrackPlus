package com.example.budgettrackplus.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.viewpager2.widget.ViewPager2
import com.example.budgettrackplus.R
import com.example.budgettrackplus.adapters.DashboardViewPagerAdapter
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DashboardActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        viewPager = findViewById(R.id.viewPager)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        setupViewPager()
        setupBottomNavigation()
    }

    private fun setupViewPager() {
        val adapter = DashboardViewPagerAdapter(this)
        viewPager.adapter = adapter
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.navigation_home -> {
                    viewPager.currentItem = 0
                    true
                }
                R.id.navigation_reports -> {
                    viewPager.currentItem = 1
                    true
                }
                R.id.navigation_transactions -> {
                    viewPager.currentItem = 2
                    true
                }
                R.id.navigation_profile -> {
                    viewPager.currentItem = 3
                    true
                }
                else -> false
            }
        }

        // Update bottom nav selection when swiping
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> bottomNavigation.selectedItemId = R.id.navigation_home
                    1 -> bottomNavigation.selectedItemId = R.id.navigation_reports
                    2 -> bottomNavigation.selectedItemId = R.id.navigation_transactions
                    3 -> bottomNavigation.selectedItemId = R.id.navigation_profile
                }
            }
        })
    }

    private fun setupFAB() {
        fabAdd.setOnClickListener {
            val options = arrayOf("Add Expense", "Add Category")
            AlertDialog.Builder(this)
                .setTitle("What would you like to add?")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            // Go to Add Expense
                            viewPager.currentItem = 1
                            Toast.makeText(this, "Add your expense", Toast.LENGTH_SHORT).show()
                        }
                        1 -> {
                            // Go to Categorise
                            viewPager.currentItem = 2
                            Toast.makeText(this, "Add your category", Toast.LENGTH_SHORT).show()
                        }
                        2  -> {
                            // Go to Profile
                            viewPager.currentItem = 3
                            Toast.makeText(this, "Examine Profile", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .show()
        }
    }
}