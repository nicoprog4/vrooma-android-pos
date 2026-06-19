package com.vrooma.sistemaventas.app.models

data class User(
    var id: String = "",
    var fullName: String = "",
    var email: String = "",
    var role: String = "", // ADMIN or CLIENT
    var walletBalance: Double = 0.0,
    var walletCurrency: String = "COP",
    var totalSpent: Double = 0.0,
    var totalOrders: Int = 0,
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L
)
