package com.example.budgettrackplus.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.budgettrackplus.CategoriesFragment
import com.example.budgettrackplus.ExpensesFragment
import com.example.budgettrackplus.fragments.dashboard.ReportsFragment
import com.example.budgettrackplus.fragments.shared.SharedBudgetFragment

class DashboardViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    companion object {
        val TAB_TITLES = arrayOf(
            "Expenses",
            "Reports",
            "Categories",
            "Shared Budget"
        )
    }

    override fun getItemCount(): Int = TAB_TITLES.size

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ExpensesFragment()
            1 -> ReportsFragment()
            2 -> CategoriesFragment()
            3 -> SharedBudgetFragment()
            else -> ExpensesFragment()
        }
    }

    fun getTabTitle(position: Int): String {
        return TAB_TITLES[position]
    }
}