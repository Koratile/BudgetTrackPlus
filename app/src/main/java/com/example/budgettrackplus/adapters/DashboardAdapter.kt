package com.example.budgettrackplus.adapters

import androidx.fragment.app.*
import androidx.viewpager2.adapter.*
import com.example.budgettrackplus.*
import com.example.budgettrackplus.fragments.reports.*
import com.example.budgettrackplus.fragments.user.*
import com.example.budgettrackplus.fragments.*
import com.example.budgettrackplus.fragments.transactions.ExpensesFragment

class   DashboardAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DashboardFragment()      // Home - expense list
            1 -> BudgetTabFragment()       // Reports - charts (placeholder)
            2 -> CategoriesFragment()    // Transactions - categories
            3 -> settings() //
            else -> ExpensesFragment()
        }
    }
}