package com.example.smartwaste

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartwaste.adapters.ReportAdapter
import com.example.smartwaste.databinding.ActivityDashboardBinding
import com.example.smartwaste.models.Report
import com.google.firebase.database.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val database = FirebaseDatabase.getInstance().reference
    private val reportsList = mutableListOf<Report>()
    private lateinit var adapter: ReportAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadReports()

        binding.backButton.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = ReportAdapter(reportsList)
        binding.reportsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.reportsRecyclerView.adapter = adapter
    }

    private fun loadReports() {
        database.child("reports").orderByChild("timestamp")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    reportsList.clear()
                    var processed = 0
                    var pending = 0

                    for (snap in snapshot.children) {
                        val report = snap.getValue(Report::class.java)
                        if (report != null) {
                            reportsList.add(0, report)
                            if (report.status == "Selesai") processed++ else pending++
                        }
                    }

                    binding.processedText.text = processed.toString()
                    binding.pendingText.text = pending.toString()
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }
}
