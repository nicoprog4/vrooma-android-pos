package com.vrooma.sistemaventas.app.models

data class OrderItem(
    var productId: String = "",
    var productName: String = "",
    var unitPrice: Double = 0.0,
    var quantity: Int = 0,
    var subtotalLinea: Double = 0.0,      // ← agregar
    var impuestosLinea: Double = 0.0,     // ← agregar
    var totalPrice: Double = 0.0
)