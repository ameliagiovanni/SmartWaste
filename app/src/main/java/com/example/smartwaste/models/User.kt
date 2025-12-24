package com.example.smartwaste.models

data class User(
    var userId: String = "",
    var name: String = "",
    var email: String = "",
    var points: Int = 0
)