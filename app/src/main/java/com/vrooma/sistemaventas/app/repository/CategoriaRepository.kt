package com.vrooma.sistemaventas.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.vrooma.sistemaventas.app.models.Categoria

object CategoriaRepository {
    private val db = FirebaseFirestore.getInstance()
    private val ref = db.collection("categorias")

    fun listenAll(
        onChange: (List<Categoria>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref.addSnapshotListener { snapshot, e ->
            if (e != null) {
                onError(e)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.map { doc ->
                Categoria(id = doc.id, nombre = doc.getString("nombre") ?: "")
            } ?: emptyList()
            onChange(list)
        }
    }

    fun save(categoria: Categoria, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val data = hashMapOf("nombre" to categoria.nombre)
        if (categoria.id.isBlank()) {
            ref.add(data).addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
        } else {
            ref.document(categoria.id).set(data).addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
        }
    }

    fun delete(id: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        ref.document(id).delete().addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
    }
}
