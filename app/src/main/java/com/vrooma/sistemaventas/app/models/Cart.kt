package com.vrooma.sistemaventas.app.models

data class Cart(
    var id: String = "",
    var userId: String = "",
    var items: List<CartItem> = emptyList(),
    var subtotal: Double = 0.0,
    var taxes: Double = 0.0,
    var shipping: Double = 0.0,
    var total: Double = 0.0
)
