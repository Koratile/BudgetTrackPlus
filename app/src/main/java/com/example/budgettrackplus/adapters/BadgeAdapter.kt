package com.example.budgettrackplus.fragments.rewards

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.viewmodels.BadgeItem

class BadgeAdapter : RecyclerView.Adapter<BadgeAdapter.BadgeViewHolder>() {

    private var badges = listOf<BadgeItem>()

    fun submitList(newList: List<BadgeItem>) {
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

    override fun getItemCount() = badges.size

    class BadgeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card: CardView = itemView.findViewById(R.id.cardBadge)
        private val ivIcon: ImageView = itemView.findViewById(R.id.ivBadgeIcon)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvBadgeTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvBadgeDescription)
        private val tvProgress: TextView = itemView.findViewById(R.id.tvProgress)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progressBadge)
        private val tvUnlockedDate: TextView = itemView.findViewById(R.id.tvUnlockedDate)

        fun bind(badge: BadgeItem) {
            tvTitle.text = badge.title
            tvDescription.text = badge.description

            if (badge.isUnlocked) {
                card.alpha = 1.0f
                ivIcon.setImageResource(badge.iconRes)
                ivIcon.alpha = 1.0f
                tvTitle.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.black))
                tvDescription.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.darker_gray))
                progressBar.visibility = View.GONE
                tvProgress.visibility = View.GONE
                tvUnlockedDate.visibility = View.VISIBLE
                tvUnlockedDate.text = "Unlocked: ${badge.unlockedDate ?: ""}"
            } else {
                card.alpha = 0.6f
                ivIcon.setImageResource(badge.iconRes)
                ivIcon.alpha = 0.4f
                tvTitle.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.darker_gray))
                tvDescription.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.darker_gray))
                progressBar.visibility = View.VISIBLE
                tvProgress.visibility = View.VISIBLE
                tvUnlockedDate.visibility = View.GONE

                progressBar.progress = badge.progress
                tvProgress.text = "${badge.progress}% complete"
            }
        }
    }
}