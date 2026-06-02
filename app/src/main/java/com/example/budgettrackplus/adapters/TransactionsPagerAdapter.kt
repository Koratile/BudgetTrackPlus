package com.example.budgettrackplus.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.budgettrackplus.fragments.transactions.CategoriesFragment
import com.example.budgettrackplus.fragments.transactions.ExpensesFragment

class TransactionsPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    private val fragments = mutableListOf<Fragment>()

    init {
        fragments.add(CategoriesFragment())
        fragments.add(ExpensesFragment())
    }

    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment {
        return fragments[position]
    }

    fun getFragment(position: Int): Fragment? {
        return if (position in fragments.indices) fragments[position] else null
    }
}