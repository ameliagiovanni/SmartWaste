package com.example.smartwaste

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartwaste.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        loadUserData()
        setupClickListeners()
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid ?: return

        database.child("users").child(userId).addListenerForSingleValueEvent(
            object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val name = snapshot.child("name").getValue(String::class.java) ?: ""
                    val email = snapshot.child("email").getValue(String::class.java) ?: ""
                    val points = snapshot.child("points").getValue(Int::class.java) ?: 0

                    binding.nameInput.setText(name)
                    binding.emailText.text = email
                    binding.pointsText.text = points.toString()
                    binding.levelText.text = when {
                        points < 50 -> "Pemula"
                        points < 100 -> "Aktif"
                        else -> "Expert"
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            }
        )

        // Load report count
        database.child("reports").orderByChild("userId").equalTo(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    binding.reportCountText.text = snapshot.childrenCount.toString()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun setupClickListeners() {
        binding.saveButton.setOnClickListener {
            saveUserData()
        }

        binding.backButton.setOnClickListener {
            finish()
        }
    }

    private fun saveUserData() {
        val userId = auth.currentUser?.uid ?: return
        val newName = binding.nameInput.text.toString().trim()

        if (newName.isEmpty()) {
            binding.nameInput.error = "Nama tidak boleh kosong"
            return
        }

        database.child("users").child(userId).child("name").setValue(newName)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Gagal memperbarui profil", Toast.LENGTH_SHORT).show()
                }
            }
    }
}