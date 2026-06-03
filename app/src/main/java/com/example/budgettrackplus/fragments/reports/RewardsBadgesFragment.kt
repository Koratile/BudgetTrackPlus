package com.example.budgettrackplus.fragments.reports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.utils.CurrencyUtils
import com.example.budgettrackplus.adapters.BadgeAdapter
import com.example.budgettrackplus.viewmodels.BadgeItem
import com.example.budgettrackplus.viewmodels.RewardsViewModel

class RewardsBadgesFragment : Fragment() {

    private val viewModel: RewardsViewModel by viewModels()

    private lateinit var rvBadges: RecyclerView
    private lateinit var tvUnlockedCount: TextView
    private lateinit var progressOverall: ProgressBar
    private lateinit var tvBestStreak: TextView
    private lateinit var tvTotalSaved: TextView
    private lateinit var tvMonthsUnder: TextView
    private lateinit var statsCard: CardView
    private lateinit var progressBarLoading: ProgressBar

    private lateinit var badgeAdapter: BadgeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_rewards_badges, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupRecyclerView()
        setupObservers()
        loadData()
    }

    private fun initViews(view: View) {
        rvBadges = view.findViewById(R.id.rvBadges)
        tvUnlockedCount = view.findViewById(R.id.tvUnlockedCount)
        progressOverall = view.findViewById(R.id.progressOverall)
        tvBestStreak = view.findViewById(R.id.tvBestStreak)
        tvTotalSaved = view.findViewById(R.id.tvTotalSaved)
        tvMonthsUnder = view.findViewById(R.id.tvMonthsUnder)
        statsCard = view.findViewById(R.id.statsCard)
        progressBarLoading = view.findViewById(R.id.progressBarLoading)
    }

    private fun setupRecyclerView() {
        badgeAdapter = BadgeAdapter()
        rvBadges.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = badgeAdapter
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            progressBarLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.badges.observe(viewLifecycleOwner) { badges ->
            if (badges != null) {
                badgeAdapter.submitList(badges)
                updateStats(badges)
            }
        }

        viewModel.unlockedCount.observe(viewLifecycleOwner) { count ->
            tvUnlockedCount.text = "$count/${viewModel.totalBadges} Badges Unlocked"
            progressOverall.progress = (count * 100 / viewModel.totalBadges)
        }

        viewModel.bestStreak.observe(viewLifecycleOwner) { streak ->
            tvBestStreak.text = "$streak days"
        }

        viewModel.totalSaved.observe(viewLifecycleOwner) { saved ->
            tvTotalSaved.text = CurrencyUtils.format(saved)
        }

        viewModel.monthsUnderBudget.observe(viewLifecycleOwner) { months ->
            tvMonthsUnder.text = months.toString()
        }

        viewModel.newBadgeUnlocked.observe(viewLifecycleOwner) { badge ->
            badge?.let {
                showUnlockAnimation(it)
                viewModel.clearNewBadge()
            }
        }
    }

    private fun loadData() {
        viewModel.loadUserData()
    }

    private fun updateStats(badges: List<BadgeItem>) {
        val unlocked = badges.count { it.isUnlocked }
        tvUnlockedCount.text = "$unlocked/${badges.size} Badges Unlocked"
        progressOverall.progress = (unlocked * 100 / badges.size)
    }

    private fun showUnlockAnimation(badge: BadgeItem) {
        Toast.makeText(requireContext(), "🎉 New Badge Unlocked: ${badge.title}!", Toast.LENGTH_LONG).show()
    }
}