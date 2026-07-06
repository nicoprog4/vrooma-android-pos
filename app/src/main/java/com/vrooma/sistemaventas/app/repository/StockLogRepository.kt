package com.vrooma.sistemaventas.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.vrooma.sistemaventas.app.models.StockLog

object StockLogRepository {

    val db = FirebaseFirestore.getInstance()
    val ref = db.collection("stockLogs")

    fun listenAll(
        onChange: (List<StockLog>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.map { doc ->
                    StockLog(
                        id = doc.id,
                        productId = doc.getString("productId") ?: "",
                        productName = doc.getString("productName") ?: "",
                        categoria = doc.getString("categoria") ?: "",
                        tipoMovimiento = doc.getString("tipoMovimiento") ?: "",
                        cantidadAntes = (doc.get("cantidadAntes") as? Number)?.toInt() ?: 0,
                        cantidadDelta = (doc.get("cantidadDelta") as? Number)?.toInt() ?: 0,
                        cantidadDespues = (doc.get("cantidadDespues") as? Number)?.toInt() ?: 0,
                        notas = doc.getString("notas") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                } ?: emptyList()
                onChange(list)
            }
    }

    fun add(log: StockLog, onSuccess: () -> Unit = {}, onError: (Exception) -> Unit = {}) {
        val data = hashMapOf(
            "productId" to log.productId,
            "productName" to log.productName,
            "categoria" to log.categoria,
            "tipoMovimiento" to log.tipoMovimiento,
            "cantidadAntes" to log.cantidadAntes,
            "cantidadDelta" to log.cantidadDelta,
            "cantidadDespues" to log.cantidadDespues,
            "notas" to log.notas,
            "createdAt" to System.currentTimeMillis()
        )
        ref.add(data)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }
}
