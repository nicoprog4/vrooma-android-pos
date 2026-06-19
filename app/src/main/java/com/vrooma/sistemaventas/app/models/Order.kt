package com.vrooma.sistemaventas.app.models

data class Order(
    var id: String = "",
    var orderNumber: String = "",
    var userId: String = "",
    var items: List<OrderItem> = emptyList(),
    var subtotal: Double = 0.0,
    var taxes: Double = 0.0,
    var shipping: Double = 0.0,
    var total: Double = 0.0,
    var paymentMethod: String = "WALLET",
    var paymentStatus: String = "PAID",
    var orderStatus: String = "PENDING", // PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    var createdAt: Long = 0L
)
