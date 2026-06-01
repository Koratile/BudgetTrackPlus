package com.example.budgettrackplus.fragments.budget

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.entities.Badge
import com.example.budgettrackplus.viewmodels.BadgesViewModel
import kotlinx.coroutines.launch

class BadgesFragment : Fragment() {

    private val viewModel: BadgesViewModel by viewModels()
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEarnedCount: TextView
    private lateinit var tvTotalCount: TextView
    private lateinit var tvEmptyState: TextView
    private lateinit var adapter: BadgesAdapter

    companion object {
        private const val TAG = "BadgesFragment"
        private val TOTAL_BADGES = 5
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_badges, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupRecyclerView()
        observeData()
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.rvBadges)
        progressBar = view.findViewById(R.id.progressBar)
        tvEarnedCount = view.findViewById(R.id.tvEarnedCount)
        tvTotalCount = view.findViewById(R.id.tvTotalCount)
        tvEmptyState = view.findViewById(R.id.tvEmptyState)

        tvTotalCount.text = "/ $TOTAL_BADGES"
    }

    private fun setupRecyclerView() {
        adapter = BadgesAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun observeData() {
        viewModel.badges.observe(viewLifecycleOwner) { badges ->
            Log.d(TAG, "Received ${badges.size} badges")
            progressBar.visibility = View.GONE

            if (badges.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
                tvEarnedCount.text = "0"
            } else {
                tvEmptyState.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                val earnedCount = badges.count { it.isEarned }
                tvEarnedCount.text = earnedCount.toString()
                adapter.submitList(badges)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    // RecyclerView Adapter
    inner class BadgesAdapter : RecyclerView.Adapter<BadgesAdapter.BadgeViewHolder>() {

        private var badges = listOf<Badge>()

        fun submitList(newList: List<Badge>) {
            badges = newList
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BadgeViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_badge, parent, false)
            return BadgeViewHolder(view)
        }

        override fun onBindViewHolder(holder: BadgeViewHolder, position: Int) {
            holder.bind(badges[position])
        }

        override fun getItemCount(): Int = badges.size

        inner class BadgeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val card: CardView = itemView.findViewById(R.id.cardBadge)
            private val ivIcon: ImageView = itemView.findViewById(R.id.ivBadgeIcon)
            private val tvName: TextView = itemView.findViewById(R.id.tvBadgeName)
            private val tvDescription: TextView = itemView.findViewById(R.id.tvBadgeDescription)
            private val tvEarnedDate: TextView = itemView.findViewById(R.id.tvEarnedDate)
            private val ivLocked: ImageView = itemView.findViewById(R.id.ivLocked)

            fun bind(badge: Badge) {
                tvName.text = badge.badgeName
                tvDescription.text = badge.badgeDescription

                if (badge.isEarned) {
                    // Earned badge
                    ivIcon.setImageResource(badge.badgeIcon)
                    ivIcon.alpha = 1.0f
                    ivLocked.visibility = View.GONE
                    card.alpha = 1.0f

                    val date = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
                        .format(java.util.Date(badge.earnedAt))
                    tvEarnedDate.text = "Earned: $date"
                    tvEarnedDate.visibility = View.VISIBLE
                } else {
                    // Locked badge
                    ivIcon.setImageResource(badge.badgeIcon)
                    ivIcon.alpha = 0.3f
                    ivLocked.visibility = View.VISIBLE
                    card.alpha = 0.6f
                    tvEarnedDate.visibility = View.GONE
                }
            }
        }
    }
}