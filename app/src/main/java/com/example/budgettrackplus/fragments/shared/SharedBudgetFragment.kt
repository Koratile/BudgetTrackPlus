package com.example.budgettrackplus.fragments.shared

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.repositories.FirebaseRepository
import kotlinx.coroutines.launch

class SharedBudgetFragment : Fragment() {

    private lateinit var repository: FirebaseRepository
    private lateinit var groupsRecyclerView: RecyclerView
    private lateinit var groupsAdapter: SharedGroupsAdapter
    private var groupsList = mutableListOf<com.example.budgettrackplus.data.entities.SharedBudgetGroup>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_shared_budget, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = FirebaseRepository()
        setupRecyclerView(view)
        setupButtons(view)
        loadGroups()
    }

    private fun setupRecyclerView(view: View) {
        groupsRecyclerView = view.findViewById(R.id.groupsRecyclerView)
        groupsAdapter = SharedGroupsAdapter(
            groups = groupsList,
            onGroupClick = { group -> openGroupDetails(group) }
        )
        groupsRecyclerView.layoutManager = LinearLayoutManager(context)
        groupsRecyclerView.adapter = groupsAdapter
    }

    private fun setupButtons(view: View) {
        val btnCreateGroup = view.findViewById<Button>(R.id.btnCreateGroup)
        val btnJoinGroup = view.findViewById<Button>(R.id.btnJoinGroup)

        btnCreateGroup.setOnClickListener { showCreateGroupDialog() }
        btnJoinGroup.setOnClickListener { showJoinGroupDialog() }
    }

    private fun loadGroups() {
        lifecycleScope.launch {
            repository.getMySharedGroups().collect { groups ->
                groupsList.clear()
                groupsList.addAll(groups)
                groupsAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun showCreateGroupDialog() {
        val input = EditText(requireContext())
        input.hint = "Group Name"

        AlertDialog.Builder(requireContext())
            .setTitle("Create Shared Budget Group")
            .setMessage("Enter a name for your group")
            .setView(input)
            .setPositiveButton("Create") { _, _ ->
                val groupName = input.text.toString().trim()
                if (groupName.isNotEmpty()) {
                    lifecycleScope.launch {
                        val result = repository.createSharedBudgetGroup(groupName)
                        result.onSuccess { inviteCode ->
                            Toast.makeText(requireContext(), "Group created! Invite code: $inviteCode", Toast.LENGTH_LONG).show()
                            loadGroups()
                        }.onFailure { error ->
                            Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showJoinGroupDialog() {
        val input = EditText(requireContext())
        input.hint = "Enter Invite Code"

        AlertDialog.Builder(requireContext())
            .setTitle("Join Shared Budget Group")
            .setView(input)
            .setPositiveButton("Join") { _, _ ->
                val inviteCode = input.text.toString().trim().uppercase()
                if (inviteCode.isNotEmpty()) {
                    lifecycleScope.launch {
                        val result = repository.joinSharedBudgetGroup(inviteCode)
                        result.onSuccess {
                            Toast.makeText(requireContext(), "Joined group successfully!", Toast.LENGTH_SHORT).show()
                            loadGroups()
                        }.onFailure { error ->
                            Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openGroupDetails(group: com.example.budgettrackplus.data.entities.SharedBudgetGroup) {
        val dialog = GroupDetailsDialogFragment.newInstance(group.id, group.groupName)
        dialog.show(parentFragmentManager, "GroupDetailsDialog")
    }
}