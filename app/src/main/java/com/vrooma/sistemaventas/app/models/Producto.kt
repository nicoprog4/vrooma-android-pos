package com.vrooma.sistemaventas.app.models

data class Producto(
    var id: String = "",
    var nombre: String = "",
    var nombreLower: String = "",
    var categoria: String = "",
    var color: String = "",
    var descripcion: String = "",
    var precio: Double = 0.0,
    var stock: Int = 0,
    var imageUrl: String = "",
    var createdAt: Long = 0L
)
