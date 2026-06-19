package com.vrooma.sistemaventas.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.ListenerRegistration
import com.vrooma.sistemaventas.app.models.Order
import com.vrooma.sistemaventas.app.models.OrderItem
import java.util.HashMap
import java.util.Map

    object OrderRepository {
    
        val db = FirebaseFirestore.getInstance()
        val ref = db.collection("orders")

    fun listenByUserId(
        userId: String,
        onChange: (List<Order>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref.whereEqualTo("userId", userId)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }

                val orders = snapshot?.documents?.map { doc ->
                    val items = (doc.get("items") as? List<Map<String, Any>>)?.map { itemMap ->
                        OrderItem(
                            productId = itemMap["productId"] as? String ?: "",
                            productName = itemMap["productName"] as? String ?: "",
                            unitPrice = (itemMap["unitPrice"] as? Number)?.toDouble() ?: 0.0,
                            quantity = (itemMap["quantity"] as? Number)?.toInt() ?: 0,
                            totalPrice = (itemMap["totalPrice"] as? Number)?.toDouble() ?: 0.0
                        )
                    } ?: emptyList()

                    Order(
                        id = doc.id,
                        orderNumber = doc.getString("orderNumber") ?: "",
                        userId = doc.getString("userId") ?: "",
                        items = items,
                        subtotal = doc.getDouble("subtotal") ?: 0.0,
                        taxes = doc.getDouble("taxes") ?: 0.0,
                        shipping = doc.getDouble("shipping") ?: 0.0,
                        total = doc.getDouble("total") ?: 0.0,
                        paymentMethod = doc.getString("paymentMethod") ?: "WALLET",
                        paymentStatus = doc.getString("paymentStatus") ?: "PAID",
                        orderStatus = doc.getString("orderStatus") ?: "PENDING",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                } ?: emptyList()

                onChange(orders)
            }
    }

    fun listenAll(
        onChange: (List<Order>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref.orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }

                val orders = snapshot?.documents?.map { doc ->
                    val items = (doc.get("items") as? List<Map<String, Any>>)?.map { itemMap ->
                        OrderItem(
                            productId = itemMap["productId"] as? String ?: "",
                            productName = itemMap["productName"] as? String ?: "",
                            unitPrice = (itemMap["unitPrice"] as? Number)?.toDouble() ?: 0.0,
                            quantity = (itemMap["quantity"] as? Number)?.toInt() ?: 0,
                            totalPrice = (itemMap["totalPrice"] as? Number)?.toDouble() ?: 0.0
                        )
                    } ?: emptyList()

                    Order(
                        id = doc.id,
                        orderNumber = doc.getString("orderNumber") ?: "",
                        userId = doc.getString("userId") ?: "",
                        items = items,
                        subtotal = doc.getDouble("subtotal") ?: 0.0,
                        taxes = doc.getDouble("taxes") ?: 0.0,
                        shipping = doc.getDouble("shipping") ?: 0.0,
                        total = doc.getDouble("total") ?: 0.0,
                        paymentMethod = doc.getString("paymentMethod") ?: "WALLET",
                        paymentStatus = doc.getString("paymentStatus") ?: "PAID",
                        orderStatus = doc.getString("orderStatus") ?: "PENDING",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                } ?: emptyList()

                onChange(orders)
            }
    }

    fun save(
        order: Order,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val itemsList = order.items.map { item ->
            mapOf(
                "productId" to item.productId,
                "productName" to item.productName,
                "unitPrice" to item.unitPrice,
                "quantity" to item.quantity,
                "totalPrice" to item.totalPrice
            )
        }

        val data = hashMapOf(
            "orderNumber" to order.orderNumber,
            "userId" to order.userId,
            "items" to itemsList,
            "subtotal" to order.subtotal,
            "taxes" to order.taxes,
            "shipping" to order.shipping,
            "total" to order.total,
            "paymentMethod" to order.paymentMethod,
            "paymentStatus" to order.paymentStatus,
            "orderStatus" to order.orderStatus,
            "createdAt" to if (order.createdAt == 0L) System.currentTimeMillis() else order.createdAt
        )

        if (order.id.isBlank()) {
            ref.add(data)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it) }
        } else {
            ref.document(order.id)
                .set(data)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it) }
        }
    }

    fun updateOrderStatus(
        orderId: String,
        status: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        ref.document(orderId)
            .update("orderStatus", status, "updatedAt", System.currentTimeMillis())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun getById(
        orderId: String,
        onSuccess: (Order?) -> Unit,
        onError: (Exception) -> Unit
    ) {
        ref.document(orderId)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    onSuccess(null)
                    return@addOnSuccessListener
                }

                val items = (doc.get("items") as? List<Map<String, Any>>)?.map { itemMap ->
                    OrderItem(
                        productId = itemMap["productId"] as? String ?: "",
                        productName = itemMap["productName"] as? String ?: "",
                        unitPrice = (itemMap["unitPrice"] as? Number)?.toDouble() ?: 0.0,
                        quantity = (itemMap["quantity"] as? Number)?.toInt() ?: 0,
                        totalPrice = (itemMap["totalPrice"] as? Number)?.toDouble() ?: 0.0
                    )
                } ?: emptyList()

                val order = Order(
                    id = doc.id,
                    orderNumber = doc.getString("orderNumber") ?: "",
                    userId = doc.getString("userId") ?: "",
                    items = items,
                    subtotal = doc.getDouble("subtotal") ?: 0.0,
                    taxes = doc.getDouble("taxes") ?: 0.0,
                    shipping = doc.getDouble("shipping") ?: 0.0,
                    total = doc.getDouble("total") ?: 0.0,
                    paymentMethod = doc.getString("paymentMethod") ?: "WALLET",
                    paymentStatus = doc.getString("paymentStatus") ?: "PAID",
                    orderStatus = doc.getString("orderStatus") ?: "PENDING",
                    createdAt = doc.getLong("createdAt") ?: 0L
                )

                onSuccess(order)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }
    fun processCheckout(
        userId: String,
        cart: com.vrooma.sistemaventas.app.models.Cart,
        onSuccess: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        // Read user and product docs first, then commit writes in a batch.
        val userRef = db.collection("users").document(userId)
        userRef.get()
            .addOnSuccessListener { userSnap ->
                if (!userSnap.exists()) {
                    onError(Exception("Usuario no encontrado"))
                    return@addOnSuccessListener
                }
                val balance = userSnap.getDouble("walletBalance") ?: 0.0
                if (balance < cart.total) {
                    onError(Exception("Saldo insuficiente"))
                    return@addOnSuccessListener
                }

                // Fetch product snapshots
                val prodTasks = cart.items.map { item -> db.collection("productos").document(item.productId).get() }
                Tasks.whenAllSuccess<com.google.firebase.firestore.DocumentSnapshot>(prodTasks)
                    .addOnSuccessListener { snaps ->
                        // Validate stock
                        for (i in snaps.indices) {
                            val snap = snaps[i] as com.google.firebase.firestore.DocumentSnapshot
                            val item = cart.items[i]
                            val currentStock = snap.getLong("stock")?.toInt() ?: 0
                            if (currentStock < item.quantity) {
                                onError(Exception("Stock insuficiente para: ${item.productName}"))
                                return@addOnSuccessListener
                            }
                        }

                        // All validations OK -> create a batch to write updates
                        val batch = db.batch()

                        // Update stocks
                        for (i in snaps.indices) {
                            val snap = snaps[i] as com.google.firebase.firestore.DocumentSnapshot
                            val item = cart.items[i]
                            val prodRef = snap.reference
                            val currentStock = snap.getLong("stock")?.toInt() ?: 0
                            batch.update(prodRef, "stock", currentStock - item.quantity)
                        }

                        // Update user wallet and stats
                        val newBalance = balance - cart.total
                        val currentSpent = userSnap.getDouble("totalSpent") ?: 0.0
                        val currentOrders = userSnap.getLong("totalOrders")?.toInt() ?: 0
                        batch.update(userRef,
                            "walletBalance", newBalance,
                            "totalSpent", currentSpent + cart.total,
                            "totalOrders", currentOrders + 1,
                            "updatedAt", System.currentTimeMillis()
                        )

                        // Create order
                        val orderRef = ref.document()
                        val orderNumber = "ORD-${System.currentTimeMillis() % 1000000}"
                        // Build items with per-line calculations (subtotal, impuestos, total)
                        val IVA = 0.19
                        var orderSubtotal = 0.0
                        var orderTaxes = 0.0
                        val itemsList = cart.items.map { item ->
                            val lineaSubtotal = item.unitPrice * item.quantity
                            val lineaImpuesto = lineaSubtotal * IVA
                            val lineaTotal = lineaSubtotal + lineaImpuesto
                            orderSubtotal += lineaSubtotal
                            orderTaxes += lineaImpuesto
                            mapOf(
                                "productId" to item.productId,
                                "productName" to item.productName,
                                "unitPrice" to item.unitPrice,
                                "quantity" to item.quantity,
                                "subtotalLinea" to lineaSubtotal,
                                "impuestosLinea" to lineaImpuesto,
                                "totalPrice" to lineaTotal
                            )
                        }

                        val orderTotal = orderSubtotal + orderTaxes + (cart.shipping)

                        val orderData = hashMapOf(
                            "orderNumber" to orderNumber,
                            "userId" to userId,
                            "items" to itemsList,
                            "subtotal" to orderSubtotal,
                            "taxes" to orderTaxes,
                            "shipping" to cart.shipping,
                            "total" to orderTotal,
                            "paymentMethod" to "WALLET",
                            "paymentStatus" to "PAID",
                            "orderStatus" to "COMPLETED",
                            "createdAt" to System.currentTimeMillis()
                        )
                        batch.set(orderRef, orderData)

                        // Wallet transaction
                        val txRef = db.collection("walletTransactions").document()
                        val txData = hashMapOf(
                            "userId" to userId,
                            "type" to "PURCHASE",
                            "amount" to orderTotal,
                            "balanceBefore" to balance,
                            "balanceAfter" to newBalance,
                            "description" to "Compra $orderNumber",
                            "createdAt" to System.currentTimeMillis()
                        )
                        batch.set(txRef, txData)

                        // Commit batch
                        batch.commit()
                            .addOnSuccessListener { onSuccess(orderRef.id) }
                            .addOnFailureListener { e -> onError(e) }
                    }
                    .addOnFailureListener { e -> onError(e) }
            }
            .addOnFailureListener { e -> onError(e) }
    }
}
