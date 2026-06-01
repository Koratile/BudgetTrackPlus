package com.example.budgettrackplus.fragments.profile


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.budgettrackplus.R
import com.example.budgettrackplus.activities.DashboardActivity
import com.example.budgettrackplus.data.AppDatabase
import com.example.budgettrackplus.data.repositories.UserRepo
import kotlinx.coroutines.launch

class settings : Fragment(R.layout.fragment_profile) {

    private lateinit var usernameField: EditText
    private lateinit var passwordField: EditText
    private lateinit var loginButton: Button
    private lateinit var userRepo: UserRepo

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        usernameField = view.findViewById(R.id.usernameField)
        passwordField = view.findViewById(R.id.passwordField)
        loginButton = view.findViewById(R.id.loginButton)

        // Initialize Room + Repo
        val userDao = AppDatabase.Companion.getDatabase(requireContext()).userDao()
        userRepo = UserRepo(userDao)

        loginButton.setOnClickListener {
            val username = usernameField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter all fields", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    val success = userRepo.login(username, password)
                    if (success) {
                        val intent = Intent(requireContext(), DashboardActivity::class.java)
                        startActivity(intent)
                        requireActivity().finish()
                    } else {
                        Toast.makeText(requireContext(), "Invalid credentials", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}