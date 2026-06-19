package com.vrooma.sistemaventas.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.vrooma.sistemaventas.app.models.Cart
import com.vrooma.sistemaventas.app.models.CartItem
import java.util.HashMap
import java.util.Map

object CartRepository {

    val db = FirebaseFirestore.getInstance()
    val ref = db.collection("carts")

    fun listenByUserId(
        userId: String,
        onChange: (Cart?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref.whereEqualTo("userId", userId)
            .limit(1)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }

                val cart = snapshot?.documents?.firstOrNull()?.let { doc ->
                    val items = (doc.get("items") as? List<Map<String, Any>>)?.map { itemMap ->
                        CartItem(
                            productId = itemMap["productId"] as? String ?: "",
                            productName = itemMap["productName"] as? String ?: "",
                            unitPrice = (itemMap["unitPrice"] as? Number)?.toDouble() ?: 0.0,
                            quantity = (itemMap["quantity"] as? Number)?.toInt() ?: 0,
                            totalPrice = (itemMap["totalPrice"] as? Number)?.toDouble() ?: 0.0
                        )
                    } ?: emptyList()

                    Cart(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        items = items,
                        subtotal = doc.getDouble("subtotal") ?: 0.0,
                        taxes = doc.getDouble("taxes") ?: 0.0,
                        shipping = doc.getDouble("shipping") ?: 0.0,
                        total = doc.getDouble("total") ?: 0.0
                    )
                } ?: null

                onChange(cart)
            }
    }

    fun save(
        cart: Cart,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val itemsList = cart.items.map { item ->
            mapOf(
                "productId" to item.productId,
                "productName" to item.productName,
                "unitPrice" to item.unitPrice,
                "quantity" to item.quantity,
                "totalPrice" to item.totalPrice
            )
        }

        val data = hashMapOf(
            "userId" to cart.userId,
            "items" to itemsList,
            "subtotal" to cart.subtotal,
            "taxes" to cart.taxes,
            "shipping" to cart.shipping,
            "total" to cart.total
        )

        if (cart.id.isBlank()) {
            ref.add(data)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it) }
        } else {
            ref.document(cart.id)
                .set(data)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it) }
        }
    }

    fun clearCart(
        cartId: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        ref.document(cartId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }
}
