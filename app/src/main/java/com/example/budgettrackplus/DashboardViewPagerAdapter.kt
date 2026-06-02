package com.example.budgettrackplus.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.budgettrackplus.fragments.dashboard.ReportsFragment
import com.example.budgettrackplus.fragments.home.HomeDashboardFragment
import com.example.budgettrackplus.fragments.profile.ProfileFragment
import com.example.budgettrackplus.fragments.transactions.TransactionsContainerFragment  // CHANGE THIS

class DashboardViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    companion object {
        val TAB_TITLES = arrayOf(
            "Home",
            "Reports",
            "Transactions",
            "Profile"
        )
    }

    override fun getItemCount(): Int = TAB_TITLES.size

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeDashboardFragment()
            1 -> ReportsFragment()
            2 -> TransactionsContainerFragment()
            3 -> ProfileFragment()
            else -> HomeDashboardFragment()
        }
    }

    fun getTabTitle(position: Int): String {
        return TAB_TITLES[position]
    }
}