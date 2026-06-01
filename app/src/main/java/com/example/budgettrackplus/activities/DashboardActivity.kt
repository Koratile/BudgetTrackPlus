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
        fabAdd = findViewById(R.id.fabAdd)

        setupViewPager()
        setupBottomNavigation()
        setupFAB()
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

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> bottomNavigation.selectedItemId = R.id.navigation_home
                    1 -> bottomNavigation.selectedItemId = R.id.navigation_reports
                    2 -> bottomNavigation.selectedItemId = R.id.navigation_transactions
                    3 -> bottomNavigation.selectedItemId = R.id.navigation_profile
                }

                // Show FAB only on Transactions tab (position 2)
                if (position == 2) {
                    fabAdd.show()
                } else {
                    fabAdd.hide()
                }
            }
        })
    }

    private fun setupFAB() {
        fabAdd.setOnClickListener {
            // Only show add expense when on Transactions tab
            val options = arrayOf("Add Expense", "Add with Receipt")
            AlertDialog.Builder(this)
                .setTitle("Add New Expense")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> Toast.makeText(this, "Open Quick Add Expense Form", Toast.LENGTH_SHORT).show()
                        1 -> Toast.makeText(this, "Open Detailed Expense with Photo", Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }
    }
}