package com.example.budgettrackplus.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.budgettrackplus.CategoriesFragment
import com.example.budgettrackplus.ExpensesFragment
import com.example.budgettrackplus.fragments.dashboard.ReportsFragment
import com.example.budgettrackplus.fragments.budget.BudgetTabFragment

class DashboardViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ExpensesFragment()      // Home - expense list
            1 -> BudgetTabFragment()       // Reports - charts (placeholder)
            2 -> CategoriesFragment()    // Transactions - categories
            else -> ExpensesFragment()
        }
    }
}