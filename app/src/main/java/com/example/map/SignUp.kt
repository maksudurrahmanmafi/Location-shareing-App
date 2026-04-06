package com.example.map

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.map.databinding.ActivitySignUpBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest

class SignUp : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {
            btnSignUp.setOnClickListener {
                val name = etName.text.toString().trim()
                val email = etEmailSignUp.text.toString().trim()
                val pass = etPasswordSignUp.text.toString().trim()
                val confirmPass = etConfirmPasswordSignUp.text.toString().trim()

                tilPasswordSignUp.error = null
                tilConfirmPasswordSignUp.error = null

                if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
                    Toast.makeText(this@SignUp, "Fill all fields", Toast.LENGTH_SHORT).show()
                } else if (pass.length < 6) {
                    tilPasswordSignUp.error = "Password must be at least 6 characters"
                } else if (pass != confirmPass) {
                    tilConfirmPasswordSignUp.error = "Passwords do not match"
                } else {
                    // Pass the 'name' to the firebase function
                    signUpWithFirebase(email, pass, name)
                }
            }

            tvSignInLink.setOnClickListener { finish() }
            ivBack.setOnClickListener { finish() }
        }
    }

    private fun signUpWithFirebase(email: String, pass: String, name: String) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Update the user's display name in Firebase
                    val user = auth.currentUser
                    val profileUpdates = userProfileChangeRequest {
                        displayName = name
                    }

                    user?.updateProfile(profileUpdates)?.addOnCompleteListener { profileTask ->
                        if (profileTask.isSuccessful) {
                            Toast.makeText(this, "Welcome, $name!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, HomeScreen::class.java))
                            finishAffinity()
                        }
                    }
                } else {
                    Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}