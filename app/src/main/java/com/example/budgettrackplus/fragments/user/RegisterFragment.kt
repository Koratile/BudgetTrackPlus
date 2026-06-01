package com.example.budgettrackplus.fragments.user

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.budgettrackplus.*
import com.example.budgettrackplus.activities.DashboardActivity
import com.example.budgettrackplus.activities.MainActivity
import com.example.budgettrackplus.data.*
import com.example.budgettrackplus.data.dao.*
import com.example.budgettrackplus.data.repositories.UserRepo
import kotlinx.coroutines.launch

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private lateinit var usernameField: EditText
    private lateinit var passwordField: EditText
    private lateinit var confirmPasswordField: EditText
    private lateinit var registerButton: Button
    private lateinit var userRepo: UserRepo

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        usernameField = view.findViewById(R.id.usernameField)
        passwordField = view.findViewById(R.id.passwordField)
        confirmPasswordField = view.findViewById(R.id.confirmPasswordField)
        registerButton = view.findViewById(R.id.registerButton)

        // Initialize Room + Repo (use getDatabase, not getInstance)
        val userDao: UserDao = AppDatabase.getDatabase(requireContext()).userDao()
        userRepo = UserRepo(userDao)

        registerButton.setOnClickListener {
            val username = usernameField.text.toString().trim()
            val password = passwordField.text.toString().trim()
            val confirmPassword = confirmPasswordField.text.toString().trim()

            if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
            } else if (password != confirmPassword) {
                Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    val success = userRepo.register(username, password)
                    if (success) {
                        Toast.makeText(requireContext(), "Registration successful!", Toast.LENGTH_SHORT).show()

                        val intent = Intent(requireContext(), DashboardActivity::class.java)
                        startActivity(intent)
                        requireActivity().finish()
                    } else {
                        Toast.makeText(requireContext(), "Registration failed (username may already exist)", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
