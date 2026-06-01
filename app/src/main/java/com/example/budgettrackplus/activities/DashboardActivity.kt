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
                R.id.navigation_expenses -> {
                    viewPager.currentItem = 0
                    true
                }
                R.id.navigation_reports -> {
                    viewPager.currentItem = 1
                    true
                }
                R.id.navigation_categories -> {
                    viewPager.currentItem = 2
                    true
                }
                R.id.navigation_shared -> {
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
                    0 -> bottomNavigation.selectedItemId = R.id.navigation_expenses
                    1 -> bottomNavigation.selectedItemId = R.id.navigation_reports
                    2 -> bottomNavigation.selectedItemId = R.id.navigation_categories
                    3 -> bottomNavigation.selectedItemId = R.id.navigation_shared
                }

                // Change FAB visibility based on current tab
                when (position) {
                    0 -> fabAdd.show()  // Show FAB on Expenses tab
                    1 -> fabAdd.show()  // Show FAB on Reports tab
                    2 -> fabAdd.hide()  // Hide on Categories tab
                    3 -> fabAdd.show()  // Show on Shared tab
                }
            }
        })
    }

    private fun setupFAB() {
        fabAdd.setOnClickListener {
            val currentTab = viewPager.currentItem
            when (currentTab) {
                0 -> {
                    // On Expenses tab - add expense
                    showAddExpenseDialog()
                }
                1 -> {
                    // On Reports tab - add expense
                    showAddExpenseDialog()
                }
                2 -> {
                    // On Categories tab - add category
                    showAddCategoryDialog()
                }
                3 -> {
                    // On Shared tab - create shared budget
                    showCreateSharedBudgetDialog()
                }
                else -> {
                    // Default - add expense
                    showAddExpenseDialog()
                }
            }
        }
    }

    private fun showAddExpenseDialog() {
        val options = arrayOf("Quick Expense", "Detailed Expense", "Split Expense")
        AlertDialog.Builder(this)
            .setTitle("Add Expense")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> Toast.makeText(this, "Quick expense form", Toast.LENGTH_SHORT).show()
                    1 -> Toast.makeText(this, "Detailed expense form", Toast.LENGTH_SHORT).show()
                    2 -> Toast.makeText(this, "Split expense with friends", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun showAddCategoryDialog() {
        AlertDialog.Builder(this)
            .setTitle("Add Category")
            .setMessage("Enter category name:")
            .setPositiveButton("Add") { _, _ ->
                Toast.makeText(this, "New category added", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCreateSharedBudgetDialog() {
        AlertDialog.Builder(this)
            .setTitle("Create Shared Budget")
            .setMessage("Enter group name:")
            .setPositiveButton("Create") { _, _ ->
                Toast.makeText(this, "Shared budget group created", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}