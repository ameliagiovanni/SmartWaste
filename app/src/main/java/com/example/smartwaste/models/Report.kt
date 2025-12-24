package com.example.smartwaste.models

data class Report(
    var reportId: String = "",
    var userId: String = "",
    var userName: String = "",
    var location: String = "",
    var description: String = "",
    var wasteType: String = "",
    var status: String = "Menunggu",
    var timestamp: Long = 0
)