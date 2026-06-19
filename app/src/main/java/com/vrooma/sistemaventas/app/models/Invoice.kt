package com.vrooma.sistemaventas.app.models

/**
 * Representa una factura generada después de una compra.
 * Cada factura está vinculada a una orden y contiene los datos de facturación
 * necesarios para presentar al cliente.
 */
data class Invoice(
    var id: String = "",
    var invoiceNumber: String = "",
    var orderId: String = "",
    var userId: String = "",
    var customerName: String = "",
    var customerEmail: String = "",
    var billingAddress: String = "",
    var items: List<InvoiceItem> = emptyList(),
    var subtotal: Double = 0.0,
    var taxes: Double = 0.0,
    var shipping: Double = 0.0,
    var total: Double = 0.0,
    var createdAt: Long = System.currentTimeMillis()
)
