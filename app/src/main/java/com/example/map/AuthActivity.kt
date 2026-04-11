package com.example.map

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.map.UserRepository.UserRepository
import com.example.map.databinding.ActivityAuthBinding
import com.example.map.viewModels.AuthViewModel

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var viewModel: AuthViewModel   // 🔥 better control

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ ViewBinding
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Initialize repo + ViewModel safely
        val repo = UserRepository()

        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                    return AuthViewModel(repo) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        })[AuthViewModel::class.java]

        // 🔹 LOGIN
        binding.btnLogin.setOnClickListener {
            val email = binding.email.text.toString().trim()
            val password = binding.password.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter email & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }

        // 🔹 REGISTER
        binding.btnRegister.setOnClickListener {
            val email = binding.email.text.toString().trim()
            val password = binding.password.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter email & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.register(email, password)
        }

        // 🔹 OBSERVE REGISTER
        viewModel.registerState.observe(this) { result ->
            result?.let { (success, message) ->
                if (success) {
                    Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show()
                    navigateToFriendList()
                } else {
                    Toast.makeText(this, message ?: "Registration Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 🔹 OBSERVE LOGIN
        viewModel.loginState.observe(this) { result ->
            result?.let { (success, message) ->
                if (success) {
                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                    navigateToFriendList()
                } else {
                    Toast.makeText(this, message ?: "Login Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // 🔹 NAVIGATION
    private fun navigateToFriendList() {
        val intent = Intent(this, FriendList::class.java)
        startActivity(intent)
        finish()
    }
}