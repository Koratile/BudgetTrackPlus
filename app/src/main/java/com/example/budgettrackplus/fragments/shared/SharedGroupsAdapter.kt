package com.example.budgettrackplus.fragments.shared

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.entities.SharedBudgetGroup

class SharedGroupsAdapter(
    private val groups: List<SharedBudgetGroup>,
    private val onGroupClick: (SharedBudgetGroup) -> Unit
) : RecyclerView.Adapter<SharedGroupsAdapter.GroupViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shared_group, parent, false)
        return GroupViewHolder(view)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        val group = groups[position]
        holder.bind(group)
        holder.itemView.setOnClickListener { onGroupClick(group) }
    }

    override fun getItemCount(): Int = groups.size

    class GroupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvGroupName: TextView = itemView.findViewById(R.id.tvGroupName)
        private val tvInviteCode: TextView = itemView.findViewById(R.id.tvInviteCode)
        private val tvMemberCount: TextView = itemView.findViewById(R.id.tvMemberCount)

        fun bind(group: SharedBudgetGroup) {
            tvGroupName.text = group.groupName
            tvInviteCode.text = "Code: ${group.inviteCode}"
            tvMemberCount.text = "${group.members.size} members"
        }
    }
}