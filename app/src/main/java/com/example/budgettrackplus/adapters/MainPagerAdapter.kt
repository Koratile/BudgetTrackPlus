package com.example.budgettrackplus.adapters

import androidx.fragment.app.*
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.budgettrackplus.fragments.user.*

class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3 // Only Splash + Login + Register

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> LogoFragment()     // First page: logo splash
            1 -> RegisterFragment() // Second page: register
            2 -> LoginFragment()    // Third page: login
            else -> throw IllegalStateException("Invalid position $position")
        }
    }
}
