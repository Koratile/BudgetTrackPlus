package com.example.budgettrackplus.fragments.user

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.budgettrackplus.*
import com.example.budgettrackplus.activities.DashboardActivity
import com.example.budgettrackplus.data.*
import com.example.budgettrackplus.data.dao.*
import kotlinx.coroutines.launch
import com.example.budgettrackplus.auth.FirebaseAuthManager
import com.example.budgettrackplus.data.repositories.UserRepo


class Register : Fragment(R.layout.register) {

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

        // Initialize Room + Repo
        val database = AppDatabase.getDatabase(requireContext())
        val userDao = database.userDao()
        val expenseDao = database.expenseDao()
        userRepo = UserRepo(userDao, expenseDao)

        registerButton.setOnClickListener {
            val email = usernameField.text.toString().trim()
            val password = passwordField.text.toString().trim()
            val confirmPassword = confirmPasswordField.text.toString().trim()

            if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(requireContext(), "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val authManager = FirebaseAuthManager(requireContext())

            authManager.register(email, password) { success, error ->

                if (success) {
                    Toast.makeText(
                        requireContext(),
                        "Registration successful!",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(requireContext(), DashboardActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Registration failed: $error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
                }
            }

