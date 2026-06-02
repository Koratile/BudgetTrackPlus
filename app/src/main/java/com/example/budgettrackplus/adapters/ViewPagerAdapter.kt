package com.example.budgettrackplus.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.budgettrackplus.fragments.transactions.*
import com.example.budgettrackplus.fragments.transactions.ExpensesFragment

class ViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ExpensesFragment()
            1 -> CategoriesFragment()
            else -> ExpensesFragment()
        }
    }
}