package com.vrooma.sistemaventas.app.utils

object Seeder {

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
