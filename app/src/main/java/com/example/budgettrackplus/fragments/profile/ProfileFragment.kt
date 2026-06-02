package com.example.budgettrackplus.fragments.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.budgettrackplus.R
import com.example.budgettrackplus.fragments.shared.SharedBudgetFragment
import com.example.budgettrackplus.fragments.CategoriesFragment

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvUserName = view.findViewById<TextView>(R.id.tvUserName)
        val tvUserEmail = view.findViewById<TextView>(R.id.tvUserEmail)
        val btnSharedBudget = view.findViewById<Button>(R.id.btnSharedBudget)
        val btnManageCategories = view.findViewById<Button>(R.id.btnManageCategories)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        tvUserName.text = "Budget User"
        tvUserEmail.text = "user@budgettrack.com"

        btnSharedBudget.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SharedBudgetFragment())
                .addToBackStack(null)
                .commit()
        }

        btnManageCategories.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CategoriesFragment())
                .addToBackStack(null)
                .commit()
        }

        btnLogout.setOnClickListener {
            Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show()
            // Navigate to login
        }
    }
}