package com.example.smartwaste.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartwaste.R
import com.example.smartwaste.models.Report
import java.text.SimpleDateFormat
import java.util.*

class ReportAdapter(private val reports: List<Report>) :
    RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

    class ReportViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val locationText: TextView = view.findViewById(R.id.locationText)
        val statusText: TextView = view.findViewById(R.id.statusText)
        val descriptionText: TextView = view.findViewById(R.id.descriptionText)
        val dateText: TextView = view.findViewById(R.id.dateText)
        val wasteTypeText: TextView = view.findViewById(R.id.wasteTypeText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]

        holder.locationText.text = report.location
        holder.statusText.text = report.status
        holder.descriptionText.text = report.description
        holder.wasteTypeText.text = report.wasteType

        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        holder.dateText.text = sdf.format(Date(report.timestamp))
    }

    override fun getItemCount(): Int = reports.size
}
