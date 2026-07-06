package com.vrooma.sistemaventas.app.models

data class SaleRecord(
    var id: String = "",
    var saleNumber: String = "",
    var items: List<SaleItem> = emptyList(),
    var totalVenta: Double = 0.0,
    var notas: String = "",
    var creadoPor: String = "admin",
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L
)
