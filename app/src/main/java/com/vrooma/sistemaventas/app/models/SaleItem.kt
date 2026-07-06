package com.vrooma.sistemaventas.app.models

data class SaleItem(
    var productId: String = "",
    var productName: String = "",
    var categoria: String = "",
    var color: String = "",
    var precioUnitario: Double = 0.0,
    var cantidad: Int = 0,
    var totalLinea: Double = 0.0
)
