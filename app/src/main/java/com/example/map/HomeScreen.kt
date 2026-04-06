package com.example.map

import com.example.map.databinding.ActivityHomeScreenBinding
import com.google.android.gms.location.LocationServices
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore


class HomeScreen : AppCompatActivity() {

    private lateinit var binding: ActivityHomeScreenBinding
    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    private var currentLat = 0.0
    private var currentLng = 0.0

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Binding and Auth
        binding = ActivityHomeScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Header update logic ---
        val userName = auth.currentUser?.displayName ?: "User"
        binding.tvUserName.text = "WELCOME, ${userName.uppercase()}"

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {

            // 1. Get Location
            btnGetLocation.setOnClickListener {
                getLocation()
            }

            // 2. Save Location to Firestore
            btnSaveLocation.setOnClickListener {
                if (currentLat != 0.0 && currentLng != 0.0) {
                    saveLocation()
                } else {
                    Toast.makeText(this@HomeScreen, "Please get location first", Toast.LENGTH_SHORT).show()
                }
            }

            // 3. Show Map Activity
            btnShowMap.setOnClickListener {
                val intent = Intent(this@HomeScreen, Maps::class.java)
                intent.putExtra("latitude", currentLat)
                intent.putExtra("longitude", currentLng)
                startActivity(intent)
            }

            // 4. Logout Button (As per your design)
            btnLogout.setOnClickListener {
                auth.signOut()
                val intent = Intent(this@HomeScreen, LogIn::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }

    private fun getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                currentLat = location.latitude
                currentLng = location.longitude
                Toast.makeText(this, "Location Detected: $currentLat, $currentLng", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please turn on GPS/Location", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveLocation() {
        val userId = auth.currentUser?.uid ?: return
        val data = hashMapOf(
            "latitude" to currentLat,
            "longitude" to currentLng,
            "timestamp" to System.currentTimeMillis()
        )

        // Saving inside user's specific location collection
        db.collection("Users").document(userId)
            .collection("locations").add(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Location saved to Cloud!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save location", Toast.LENGTH_SHORT).show()
            }
    }
}