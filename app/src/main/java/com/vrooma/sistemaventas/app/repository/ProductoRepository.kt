package com.vrooma.sistemaventas.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.vrooma.sistemaventas.app.models.Producto
import com.vrooma.sistemaventas.app.models.StockLog
import java.util.Locale

object ProductoRepository {

    val db = FirebaseFirestore.getInstance()
    val ref = db.collection("productos")

    private fun numberToDouble(value: Any?): Double {
        return when (value) {
            is Number -> value.toDouble()
            else -> 0.0
        }
    }

    private fun numberToInt(value: Any?): Int {
        return when (value) {
            is Number -> value.toInt()
            else -> 0
        }
    }

    private fun numberToLong(value: Any?): Long {
        return when (value) {
            is Number -> value.toLong()
            else -> 0L
        }
    }

    fun listenAll(
        onChange: (List<Producto>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref.addSnapshotListener { snapshot, e ->
            if (e != null) {
                onError(e)
                return@addSnapshotListener
            }

            val list = snapshot?.documents?.map { doc ->
                Producto(
                    id = doc.id,
                    nombre = doc.getString("nombre") ?: "",
                    nombreLower = doc.getString("nombreLower") ?: "",
                    categoria = doc.getString("categoria") ?: "",
                    color = doc.getString("color") ?: "",
                    descripcion = doc.getString("descripcion") ?: "",
                    precio = numberToDouble(doc.get("precio")),
                    stock = numberToInt(doc.get("stock")),
                    imageUrl = doc.getString("imageUrl") ?: "",
                    createdAt = numberToLong(doc.get("createdAt"))
                )
            } ?: emptyList()

            onChange(list)
        }
    }

    fun getById(
        id: String,
        onSuccess: (Producto?) -> Unit,
        onError: (Exception) -> Unit
    ) {
        ref.document(id)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    onSuccess(null)
                    return@addOnSuccessListener
                }

                val producto = Producto(
                    id = doc.id,
                    nombre = doc.getString("nombre") ?: "",
                    nombreLower = doc.getString("nombreLower") ?: "",
                    categoria = doc.getString("categoria") ?: "",
                    color = doc.getString("color") ?: "",
                    descripcion = doc.getString("descripcion") ?: "",
                    precio = numberToDouble(doc.get("precio")),
                    stock = numberToInt(doc.get("stock")),
                    imageUrl = doc.getString("imageUrl") ?: "",
                    createdAt = numberToLong(doc.get("createdAt"))
                )

                onSuccess(producto)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun save(
        producto: Producto,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val data = hashMapOf(
            "nombre" to producto.nombre,
            "nombreLower" to producto.nombre.lowercase(Locale.getDefault()),
            "categoria" to producto.categoria,
            "color" to producto.color,
            "descripcion" to producto.descripcion,
            "precio" to producto.precio,
            "stock" to producto.stock,
            "imageUrl" to producto.imageUrl,
            "createdAt" to if (producto.createdAt == 0L) System.currentTimeMillis() else producto.createdAt
        )

        if (producto.id.isBlank()) {
            ref.add(data)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it) }
        } else {
            ref.document(producto.id)
                .set(data)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it) }
        }
    }

    fun delete(
        id: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        ref.document(id)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun changeStock(
        id: String,
        delta: Int,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.runTransaction { transaction ->
            val docRef = ref.document(id)
            val snapshot = transaction.get(docRef)
            val current = numberToInt(snapshot.get("stock"))
            val newStock = (current + delta).coerceAtLeast(0)
            transaction.update(docRef, "stock", newStock)
        }
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun changeStockWithLog(
        producto: Producto,
        delta: Int,
        tipoMovimiento: String,
        notas: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.runTransaction { transaction ->
            val docRef = ref.document(producto.id)
            val snapshot = transaction.get(docRef)
            val current = numberToInt(snapshot.get("stock"))
            val newStock = (current + delta).coerceAtLeast(0)
            transaction.update(docRef, "stock", newStock)
        }
            .addOnSuccessListener {
                StockLogRepository.add(
                    StockLog(
                        productId = producto.id,
                        productName = producto.nombre,
                        categoria = producto.categoria,
                        tipoMovimiento = tipoMovimiento,
                        cantidadAntes = producto.stock,
                        cantidadDelta = delta,
                        cantidadDespues = (producto.stock + delta).coerceAtLeast(0),
                        notas = notas,
                        createdAt = System.currentTimeMillis()
                    )
                )
                onSuccess()
            }
            .addOnFailureListener { onError(it) }
    }
}
