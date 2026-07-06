package com.vrooma.sistemaventas.app.models

data class StockLog(
    var id: String = "",
    var productId: String = "",
    var productName: String = "",
    var categoria: String = "",
    var tipoMovimiento: String = "",
    var cantidadAntes: Int = 0,
    var cantidadDelta: Int = 0,
    var cantidadDespues: Int = 0,
    var notas: String = "",
    var createdAt: Long = 0L
)
