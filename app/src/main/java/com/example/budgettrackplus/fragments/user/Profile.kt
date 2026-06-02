package com.example.budgettrackplus.fragments.user

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import com.example.budgettrackplus.R
import com.example.budgettrackplus.activities.MainActivity

class Profile : Fragment(R.layout.profile) {

    private lateinit var profileName: TextView
    private lateinit var profileEmail: TextView
    private lateinit var logoutButton: Button
    private lateinit var darkModeSwitch: SwitchCompat
    private lateinit var saveChangesButton: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            // Initialize views with IDs from profile.xml
            profileName = view.findViewById(R.id.profileName)
            profileEmail = view.findViewById(R.id.profileEmail)
            logoutButton = view.findViewById(R.id.logoutButton)
            darkModeSwitch = view.findViewById(R.id.darkModeSwitch)
            saveChangesButton = view.findViewById(R.id.saveChangesButton)

            // Set placeholder data
            profileName.text = "BudgetTrack+ User"
            profileEmail.text = "user@budgettrackplus.com"

            // Setup logout button
            logoutButton.setOnClickListener {
                val intent = Intent(requireContext(), MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }

            // Setup save changes button
            saveChangesButton.setOnClickListener {
                Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show()
            }

            // Dark mode switch listener
            darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
                val mode = if (isChecked) "Dark Mode On" else "Dark Mode Off"
                Toast.makeText(requireContext(), mode, Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error initializing profile: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
