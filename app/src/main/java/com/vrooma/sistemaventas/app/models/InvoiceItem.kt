package com.vrooma.sistemaventas.app.models

/**
 * Representa un ítem dentro de una factura.
 * Cada ítem contiene la información del producto comprado y el precio total
 * para esa cantidad.
 */
 data class InvoiceItem(
    var productId: String = "",
    var productName: String = "",
    var unitPrice: Double = 0.0,
    var quantity: Int = 0,
    var totalPrice: Double = 0.0
)
