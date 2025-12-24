package com.example.smartwaste

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartwaste.databinding.ActivityHomeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference
    private var userPoints = 0
    private var userName = "Pengguna"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        loadUserData()
        setupClickListeners()
        loadRecentReports()
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid ?: return

        database.child("users").child(userId).addListenerForSingleValueEvent(
            object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    userName = snapshot.child("name").getValue(String::class.java) ?: "Pengguna"
                    userPoints = snapshot.child("points").getValue(Int::class.java) ?: 0

                    binding.userNameText.text = "Halo, $userName!"
                    binding.pointsText.text = userPoints.toString()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@HomeActivity, "Error loading data", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun loadRecentReports() {
        database.child("reports")
            .orderByChild("timestamp")
            .limitToLast(5)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val count = snapshot.childrenCount
                    binding.totalReportsText.text = "$count"
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun setupClickListeners() {
        binding.reportButton.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }

        binding.guideButton.setOnClickListener {
            startActivity(Intent(this, GuideActivity::class.java))
        }

        binding.scheduleButton.setOnClickListener {
            Toast.makeText(this, "Fitur Jadwal segera hadir!", Toast.LENGTH_SHORT).show()
        }

        binding.dashboardButton.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        binding.profileButton.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.logoutButton.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}