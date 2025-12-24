package com.example.smartwaste

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartwaste.databinding.ActivityReportBinding
import com.example.smartwaste.models.Report
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        setupSpinner()
        setupClickListeners()
    }

    private fun setupSpinner() {
        val wasteTypes = arrayOf("Organik", "Anorganik", "B3 (Berbahaya)", "Campuran")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, wasteTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.wasteTypeSpinner.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.submitButton.setOnClickListener {
            submitReport()
        }

        binding.backButton.setOnClickListener {
            finish()
        }
    }

    private fun submitReport() {
        val location = binding.locationInput.text.toString().trim()
        val description = binding.descriptionInput.text.toString().trim()
        val wasteType = binding.wasteTypeSpinner.selectedItem.toString()

        if (location.isEmpty()) {
            binding.locationInput.error = "Lokasi diperlukan"
            return
        }

        if (description.isEmpty()) {
            binding.descriptionInput.error = "Deskripsi diperlukan"
            return
        }

        val userId = auth.currentUser?.uid ?: return
        val reportId = database.child("reports").push().key ?: return

        // Get user name first
        database.child("users").child(userId).get().addOnSuccessListener { snapshot ->
            val userName = snapshot.child("name").getValue(String::class.java) ?: "Anonymous"

            val report = Report(
                reportId = reportId,
                userId = userId,
                userName = userName,
                location = location,
                description = description,
                wasteType = wasteType,
                status = "Menunggu",
                timestamp = System.currentTimeMillis()
            )

            database.child("reports").child(reportId).setValue(report)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Add points to user
                        addPointsToUser(userId, 10)
                        Toast.makeText(this, "Laporan berhasil dikirim! +10 Poin", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal mengirim laporan", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }

    private fun addPointsToUser(userId: String, points: Int) {
        database.child("users").child(userId).child("points").get()
            .addOnSuccessListener { snapshot ->
                val currentPoints = snapshot.getValue(Int::class.java) ?: 0
                database.child("users").child(userId).child("points")
                    .setValue(currentPoints + points)
            }
    }
}