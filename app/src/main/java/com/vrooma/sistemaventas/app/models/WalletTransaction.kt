package com.vrooma.sistemaventas.app.models

data class WalletTransaction(
    var id: String = "",
    var userId: String = "",
    var type: String = "", // CREDIT, DEBIT, PURCHASE, REFUND, ADJUSTMENT
    var amount: Double = 0.0,
    var balanceBefore: Double = 0.0,
    var balanceAfter: Double = 0.0,
    var description: String = "",
    var createdAt: Long = 0L
)
