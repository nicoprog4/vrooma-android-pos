package com.vrooma.sistemaventas.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.vrooma.sistemaventas.app.models.SaleItem
import com.vrooma.sistemaventas.app.models.SaleRecord

object SaleRepository {

    val db = FirebaseFirestore.getInstance()
    val ref = db.collection("ventas")

    fun listenAll(
        onChange: (List<SaleRecord>) -> Unit,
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
                    val rawItems = (doc.get("items") as? List<Map<String, Any>>) ?: emptyList()
                    val items = rawItems.map { m ->
                        SaleItem(
                            productId = m["productId"] as? String ?: "",
                            productName = m["productName"] as? String ?: "",
                            categoria = m["categoria"] as? String ?: "",
                            color = m["color"] as? String ?: "",
                            precioUnitario = (m["precioUnitario"] as? Number)?.toDouble() ?: 0.0,
                            cantidad = (m["cantidad"] as? Number)?.toInt() ?: 0,
                            totalLinea = (m["totalLinea"] as? Number)?.toDouble() ?: 0.0
                        )
                    }
                    SaleRecord(
                        id = doc.id,
                        saleNumber = doc.getString("saleNumber") ?: "",
                        items = items,
                        totalVenta = (doc.get("totalVenta") as? Number)?.toDouble() ?: 0.0,
                        notas = doc.getString("notas") ?: "",
                        creadoPor = doc.getString("creadoPor") ?: "admin",
                        createdAt = doc.getLong("createdAt") ?: 0L,
                        updatedAt = doc.getLong("updatedAt") ?: 0L
                    )
                } ?: emptyList()
                onChange(list)
            }
    }

    fun saveSaleAndUpdateStock(
        sale: SaleRecord,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val batch = db.batch()
        val saleRef = if (sale.id.isBlank()) ref.document() else ref.document(sale.id)
        val isNew = sale.id.isBlank()
        val now = System.currentTimeMillis()
        val saleNumber = if (isNew) "VTA-${now % 1000000}" else sale.saleNumber

        val itemsList = sale.items.map { item ->
            mapOf(
                "productId" to item.productId,
                "productName" to item.productName,
                "categoria" to item.categoria,
                "color" to item.color,
                "precioUnitario" to item.precioUnitario,
                "cantidad" to item.cantidad,
                "totalLinea" to item.totalLinea
            )
        }

        val saleData = hashMapOf(
            "saleNumber" to saleNumber,
            "items" to itemsList,
            "totalVenta" to sale.totalVenta,
            "notas" to sale.notas,
            "creadoPor" to sale.creadoPor,
            "createdAt" to (if (isNew) now else sale.createdAt),
            "updatedAt" to now
        )
        batch.set(saleRef, saleData)

        batch.commit()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun delete(
        saleId: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        ref.document(saleId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun deleteAndRestoreStock(
        saleId: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        getById(saleId, { sale ->
            if (sale == null) { onSuccess(); return@getById }
            // Restaurar stock para cada item
            val productosRef = db.collection("productos")
            var completed = 0
            val total = sale.items.size
            if (total == 0) {
                delete(saleId, onSuccess, onError)
                return@getById
            }
            for (item in sale.items) {
                val delta = item.cantidad  // positivo = devolver al inventario
                db.runTransaction { transaction ->
                    val docRef = productosRef.document(item.productId)
                    val snapshot = transaction.get(docRef)
                    val current = (snapshot.get("stock") as? Number)?.toInt() ?: 0
                    transaction.update(docRef, "stock", current + delta)
                }.addOnSuccessListener {
                    StockLogRepository.add(com.vrooma.sistemaventas.app.models.StockLog(
                        productId = item.productId,
                        productName = item.productName,
                        categoria = item.categoria,
                        tipoMovimiento = "ENTRADA_DEVOLUCION",
                        cantidadDelta = delta,
                        notas = "Eliminación de venta $saleId",
                        createdAt = System.currentTimeMillis()
                    ))
                    completed++
                    if (completed == total) {
                        delete(saleId, onSuccess, onError)
                    }
                }.addOnFailureListener { e ->
                    completed++
                    if (completed == total) {
                        delete(saleId, onSuccess, onError)
                    }
                }
            }
        }, { e -> onError(e) })
    }

    fun getById(
        saleId: String,
        onSuccess: (SaleRecord?) -> Unit,
        onError: (Exception) -> Unit
    ) {
        ref.document(saleId).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) { onSuccess(null); return@addOnSuccessListener }
                val rawItems = (doc.get("items") as? List<Map<String, Any>>) ?: emptyList()
                val items = rawItems.map { m ->
                    SaleItem(
                        productId = m["productId"] as? String ?: "",
                        productName = m["productName"] as? String ?: "",
                        categoria = m["categoria"] as? String ?: "",
                        color = m["color"] as? String ?: "",
                        precioUnitario = (m["precioUnitario"] as? Number)?.toDouble() ?: 0.0,
                        cantidad = (m["cantidad"] as? Number)?.toInt() ?: 0,
                        totalLinea = (m["totalLinea"] as? Number)?.toDouble() ?: 0.0
                    )
                }
                onSuccess(SaleRecord(
                    id = doc.id,
                    saleNumber = doc.getString("saleNumber") ?: "",
                    items = items,
                    totalVenta = (doc.get("totalVenta") as? Number)?.toDouble() ?: 0.0,
                    notas = doc.getString("notas") ?: "",
                    creadoPor = doc.getString("creadoPor") ?: "admin",
                    createdAt = doc.getLong("createdAt") ?: 0L,
                    updatedAt = doc.getLong("updatedAt") ?: 0L
                ))
            }
            .addOnFailureListener { onError(it) }
    }
}
