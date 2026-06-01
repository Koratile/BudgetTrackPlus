package com.example.budgettrackplus.adapters

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.budgettrackplus.fragments.budget.BudgetGoalFragment
import com.example.budgettrackplus.fragments.dashboard.SpendingGraphFragment

class BudgetViewPagerAdapter(fragment: Fragment) :
    FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> BudgetGoalFragment()
            1 -> SpendingGraphFragment()    // was ReportsFragment
            else -> BudgetGoalFragment()
        }
    }
}