package com.vrooma.sistemaventas.app.utils

import com.vrooma.sistemaventas.app.models.User
import com.vrooma.sistemaventas.app.repository.UserRepository

object Seeder {

    fun seedUsers(onComplete: () -> Unit = {}) {
        val users = listOf(
            User(
                fullName = "Admin Vrooma",
                email = "admin@vrooma.com",
                role = "ADMIN",
                walletBalance = 0.0
            ),
            User(
                fullName = "Juan Pérez",
                email = "juan@vrooma.com",
                role = "CLIENT",
                walletBalance = 5000000.0
            ),
            User(
                fullName = "María Gómez",
                email = "maria@vrooma.com",
                role = "CLIENT",
                walletBalance = 3000000.0
            ),
            User(
                fullName = "Carlos Rodríguez",
                email = "carlos@vrooma.com",
                role = "CLIENT",
                walletBalance = 10000000.0
            )
        )

        var count = 0
        users.forEach { user ->
            // Check if user exists by email before adding
            UserRepository.ref.whereEqualTo("email", user.email).get().addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    UserRepository.save(user, {
                        count++
                        if (count == users.size) onComplete()
                    }, {
                        count++
                        if (count == users.size) onComplete()
                    })
                } else {
                    count++
                    if (count == users.size) onComplete()
                }
            }
        }
    }

    fun seedProducts(onComplete: () -> Unit = {}) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("productos").get().addOnSuccessListener { snapshot ->
            if (!snapshot.isEmpty) {
                onComplete()
                return@addOnSuccessListener
            }

            val samples = listOf(
                mapOf(
                    "nombre" to "Cojín Liso 40x40",
                    "nombreLower" to "cojín liso 40x40",
                    "categoria" to "Cojín Liso",
                    "color" to "Blanco",
                    "descripcion" to "Cojín liso, tela suave.",
                    "precio" to 25000.0,
                    "stock" to 20,
                    "imageUrl" to "",
                    "createdAt" to System.currentTimeMillis()
                ),
                mapOf(
                    "nombre" to "Riñonera Textura",
                    "nombreLower" to "riñonera textura",
                    "categoria" to "Riñonera Textura",
                    "color" to "Terracota",
                    "descripcion" to "Riñonera con textura elegante.",
                    "precio" to 45000.0,
                    "stock" to 10,
                    "imageUrl" to "",
                    "createdAt" to System.currentTimeMillis()
                ),
                mapOf(
                    "nombre" to "Manta Soft",
                    "nombreLower" to "manta soft",
                    "categoria" to "Mantas",
                    "color" to "Oliva",
                    "descripcion" to "Manta cálida para uso diario.",
                    "precio" to 80000.0,
                    "stock" to 5,
                    "imageUrl" to "",
                    "createdAt" to System.currentTimeMillis()
                )
            )

            var remaining = samples.size
            samples.forEach { data ->
                db.collection("productos").add(data).addOnSuccessListener {
                    remaining--
                    if (remaining <= 0) onComplete()
                }.addOnFailureListener {
                    remaining--
                    if (remaining <= 0) onComplete()
                }
            }
        }.addOnFailureListener {
            onComplete()
        }
    }

    fun seedColors(onComplete: () -> Unit = {}) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("colores").get().addOnSuccessListener { snapshot ->
            if (!snapshot.isEmpty) {
                onComplete(); return@addOnSuccessListener
            }

            val colors = listOf(
                mapOf("nombre" to "Blanco", "hex" to "#FFFFFF", "createdAt" to System.currentTimeMillis()),
                mapOf("nombre" to "Negro", "hex" to "#000000", "createdAt" to System.currentTimeMillis()),
                mapOf("nombre" to "Terracota", "hex" to "#E07A5F", "createdAt" to System.currentTimeMillis()),
                mapOf("nombre" to "Oliva", "hex" to "#8AAE3F", "createdAt" to System.currentTimeMillis()),
                mapOf("nombre" to "Azul Marino", "hex" to "#003049", "createdAt" to System.currentTimeMillis()),
                mapOf("nombre" to "Mostaza", "hex" to "#FFB703", "createdAt" to System.currentTimeMillis())
            )

            var remaining = colors.size
            colors.forEach { c ->
                db.collection("colores").add(c).addOnSuccessListener {
                    remaining--
                    if (remaining <= 0) onComplete()
                }.addOnFailureListener {
                    remaining--
                    if (remaining <= 0) onComplete()
                }
            }
        }.addOnFailureListener { onComplete() }
    }

}
