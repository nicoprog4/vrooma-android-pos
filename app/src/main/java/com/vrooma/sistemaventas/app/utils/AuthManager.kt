package com.vrooma.sistemaventas.app.utils

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.vrooma.sistemaventas.app.repository.UserRepository

object AuthManager {

    val currentUserUid: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    val isUserSignedIn: Boolean
        get() = FirebaseAuth.getInstance().currentUser != null

    fun ensureSignedIn(onReady: () -> Unit, onNotSignedIn: () -> Unit) {
        if (isUserSignedIn) onReady() else onNotSignedIn()
    }

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                // Ensure user document exists; if missing, create with initial balance
                val user = FirebaseAuth.getInstance().currentUser
                user?.let { u ->
                    val uid = u.uid
                    UserRepository.ref.document(uid).get().addOnSuccessListener { snap ->
                        if (!snap.exists()) {
                            val now = System.currentTimeMillis()
                            val data = hashMapOf(
                                "fullName" to (u.displayName ?: ""),
                                "email" to (u.email ?: email),
                                "role" to "",
                                "walletBalance" to 900000.0,
                                "walletCurrency" to "COP",
                                "totalSpent" to 0.0,
                                "totalOrders" to 0,
                                "createdAt" to now,
                                "updatedAt" to now
                            )
                            UserRepository.ref.document(uid).set(data)
                        }
                    }
                }
                onSuccess()
            }
            .addOnFailureListener { onError(it) }
    }

    fun signUp(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val user = FirebaseAuth.getInstance().currentUser
                user?.let { u ->
                    val uid = u.uid
                    val now = System.currentTimeMillis()
                    val data = hashMapOf(
                        "fullName" to (u.displayName ?: ""),
                        "email" to (u.email ?: email),
                        "role" to "",
                        "walletBalance" to 900000.0,
                        "walletCurrency" to "COP",
                        "totalSpent" to 0.0,
                        "totalOrders" to 0,
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                    UserRepository.ref.document(uid).set(data)
                }
                onSuccess()
            }
            .addOnFailureListener { onError(it) }
    }

    fun signOut() {
        FirebaseAuth.getInstance().signOut()
    }
}
