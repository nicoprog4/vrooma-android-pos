package com.vrooma.sistemaventas.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.vrooma.sistemaventas.app.models.User
import java.util.Locale

object UserRepository {

    val db = FirebaseFirestore.getInstance()
    val ref = db.collection("users")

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
        onChange: (List<User>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref.addSnapshotListener { snapshot, e ->
            if (e != null) {
                onError(e)
                return@addSnapshotListener
            }

            val users = snapshot?.documents?.map { it ->
                User(
                    id = it.id,
                    fullName = it.getString("fullName") ?: "",
                    email = it.getString("email") ?: "",
                    role = it.getString("role") ?: "",
                    walletBalance = numberToDouble(it.get("walletBalance")),
                    walletCurrency = it.getString("walletCurrency") ?: "COP",
                    totalSpent = numberToDouble(it.get("totalSpent")),
                    totalOrders = numberToInt(it.get("totalOrders")),
                    createdAt = numberToLong(it.get("createdAt")),
                    updatedAt = numberToLong(it.get("updatedAt"))
                )
            } ?: emptyList()

            onChange(users)
        }
    }

    fun listenById(
        userId: String,
        onChange: (User?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref.document(userId).addSnapshotListener { snapshot, e ->
            if (e != null) {
                onError(e)
                return@addSnapshotListener
            }

            val user = snapshot?.let {
                if (!it.exists()) {
                    null
                } else {
                    User(
                        id = it.id,
                        fullName = it.getString("fullName") ?: "",
                        email = it.getString("email") ?: "",
                        role = it.getString("role") ?: "",
                        walletBalance = numberToDouble(it.get("walletBalance")),
                        walletCurrency = it.getString("walletCurrency") ?: "COP",
                        totalSpent = numberToDouble(it.get("totalSpent")),
                        totalOrders = numberToInt(it.get("totalOrders")),
                        createdAt = numberToLong(it.get("createdAt")),
                        updatedAt = numberToLong(it.get("updatedAt"))
                    )
                }
            }

            onChange(user)
        }
    }

    fun save(
        user: User,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val data = hashMapOf(
            "fullName" to user.fullName,
            "email" to user.email,
            "role" to user.role,
            "walletBalance" to user.walletBalance,
            "walletCurrency" to user.walletCurrency,
            "totalSpent" to user.totalSpent,
            "totalOrders" to user.totalOrders,
            "createdAt" to if (user.createdAt == 0L) System.currentTimeMillis() else user.createdAt,
            "updatedAt" to System.currentTimeMillis()
        )

        if (user.id.isBlank()) {
            ref.add(data)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it) }
        } else {
            ref.document(user.id)
                .set(data)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { onError(it) }
        }
    }

    fun updateWallet(
        userId: String,
        amount: Double,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.runTransaction { transaction ->
            val docRef = ref.document(userId)
            val snapshot = transaction.get(docRef)

            if (!snapshot.exists()) {
                // If the user document does not exist, create it with initial fields
                val initialBalance = if (amount < 0.0) {
                    // Prevent creating a doc with negative balance
                    throw Exception("Cannot withdraw from a non-existent wallet")
                } else {
                    amount
                }
                val data = hashMapOf(
                    "fullName" to "",
                    "email" to "",
                    "role" to "",
                    "walletBalance" to initialBalance,
                    "walletCurrency" to "COP",
                    "totalSpent" to 0.0,
                    "totalOrders" to 0,
                    "createdAt" to System.currentTimeMillis(),
                    "updatedAt" to System.currentTimeMillis()
                )
                transaction.set(docRef, data)
            } else {
                val currentBalance = numberToDouble(snapshot.get("walletBalance"))
                val newBalance = currentBalance + amount
                transaction.update(docRef, "walletBalance", newBalance, "updatedAt", System.currentTimeMillis())
            }
        }
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun updateOrderStats(
        userId: String,
        amountSpent: Double,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.runTransaction { transaction ->
            val docRef = ref.document(userId)
            val snapshot = transaction.get(docRef)
            val currentSpent = numberToDouble(snapshot.get("totalSpent"))
            val currentOrders = numberToInt(snapshot.get("totalOrders"))
            val newSpent = currentSpent + amountSpent
            val newOrders = currentOrders + 1
            transaction.update(docRef, "totalSpent", newSpent)
            transaction.update(docRef, "totalOrders", newOrders)
            transaction.update(docRef, "updatedAt", System.currentTimeMillis())
        }
        .addOnSuccessListener { onSuccess() }
        .addOnFailureListener { onError(it) }
    }
    fun listenTransactions(
        userId: String,
        onChange: (List<com.vrooma.sistemaventas.app.models.WalletTransaction>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return db.collection("walletTransactions")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onError(e)
                    return@addSnapshotListener
                }

                val transactions = snapshot?.documents?.map { doc ->
                    com.vrooma.sistemaventas.app.models.WalletTransaction(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        type = doc.getString("type") ?: "",
                        amount = numberToDouble(doc.get("amount")),
                        balanceBefore = numberToDouble(doc.get("balanceBefore")),
                        balanceAfter = numberToDouble(doc.get("balanceAfter")),
                        description = doc.getString("description") ?: "",
                        createdAt = numberToLong(doc.get("createdAt"))
                    )
                } ?: emptyList()

                onChange(transactions)
            }
    }

    fun setAllWallets(
        amount: Double,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("users").get().addOnSuccessListener { snapshot ->
            val batch = db.batch()
            snapshot.documents.forEach { doc ->
                val refDoc = doc.reference
                batch.update(refDoc, "walletBalance", amount, "updatedAt", System.currentTimeMillis())

                // create a transaction record for audit
                val txRef = db.collection("walletTransactions").document()
                val txData = hashMapOf(
                    "userId" to refDoc.id,
                    "type" to "ADMIN_TOPUP",
                    "amount" to amount,
                    "balanceBefore" to (doc.getDouble("walletBalance") ?: 0.0),
                    "balanceAfter" to amount,
                    "description" to "Top-up masivo por administrador",
                    "createdAt" to System.currentTimeMillis()
                )
                batch.set(txRef, txData)
            }
            batch.commit().addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
        }.addOnFailureListener { onError(it) }
    }
}
