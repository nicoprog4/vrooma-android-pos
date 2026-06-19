package com.vrooma.sistemaventas.app.models

data class CartItem(
    var productId: String = "",
    var productName: String = "",
    var unitPrice: Double = 0.0,
    var quantity: Int = 0,
    var totalPrice: Double = 0.0
)
