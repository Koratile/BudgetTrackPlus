package com.example.budgettrackplus.fragments.user

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.appcompat.widget.SwitchCompat
import com.example.budgettrackplus.R
import com.example.budgettrackplus.activities.DashboardActivity
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.repositories.UserRepo
import com.google.firebase.auth.FirebaseAuth

class profile : Fragment(R.layout.fragment_profile) {

    private lateinit var userRepo: UserRepo

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Views from YOUR layout
        val tvUserName = view.findViewById<TextView>(R.id.tvUserName)
        val tvUserEmail = view.findViewById<TextView>(R.id.tvUserEmail)

        val btnSharedBudget = view.findViewById<Button>(R.id.btnSharedBudget)
        val btnManageCategories = view.findViewById<Button>(R.id.btnManageCategories)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        // Database
        val db = AppDatabase.getDatabase(requireContext())

        val userDao = db.userDao()
        val expenseDao = db.expenseDao()

        userRepo = UserRepo(userDao, expenseDao)

        // TODO: load current user (example placeholder)
        tvUserName.text = "Current User"
        tvUserEmail.text = "user@example.com"

        btnSharedBudget.setOnClickListener {
            Toast.makeText(requireContext(), "Shared Budget clicked", Toast.LENGTH_SHORT).show()
        }

        btnManageCategories.setOnClickListener {
            Toast.makeText(requireContext(), "Manage Categories clicked", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            Toast.makeText(requireContext(), "Logging out...", Toast.LENGTH_SHORT).show()

            startActivity(Intent(requireContext(), DashboardActivity::class.java))
            requireActivity().finish()
        }
    }
}