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
import kotlinx.coroutines.launch
import com.example.budgettrackplus.auth.FirebaseAuthManager
import com.example.budgettrackplus.data.repositories.UserRepo

class Login : Fragment(R.layout.login) {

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
        val database = AppDatabase.getDatabase(requireContext())
        val userDao = database.userDao()
        val expenseDao = database.expenseDao()
        userRepo = UserRepo(userDao, expenseDao)

        loginButton.setOnClickListener {
            val email = usernameField.text.toString().trim()
            val password = passwordField.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val authManager = FirebaseAuthManager(requireContext())

            authManager.login(email, password) { success, error ->

                if (success) {
                    Toast.makeText(
                        requireContext(),
                        "Login successful!",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(requireContext(), DashboardActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Login failed: $error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
