package com.example.budgettrackplus.adapters

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.budgettrackplus.fragments.budget.BudgetGoalFragment
import com.example.budgettrackplus.fragments.reports.ReportsFragment
import com.example.budgettrackplus.fragments.reports.SpendingGraphFragment
import com.example.budgettrackplus.fragments.rewards.RewardsBadgesFragment

class ReportsViewPagerAdapter(fragment: Fragment) :
    FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> BudgetGoalFragment()
            1 -> SpendingGraphFragment()    // was ReportsFragment
            2 -> ReportsFragment()
            3 -> RewardsBadgesFragment()
            else -> BudgetGoalFragment()
        }
    }
}