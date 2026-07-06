package com.vrooma.sistemaventas.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.vrooma.sistemaventas.app.models.ColorItem

object ColorRepository {
    private val db = FirebaseFirestore.getInstance()
    private val ref = db.collection("colores")

    fun listenAll(
        onChange: (List<ColorItem>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return ref.addSnapshotListener { snapshot, e ->
            if (e != null) {
                onError(e)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.map { doc ->
                ColorItem(id = doc.id, nombre = doc.getString("nombre") ?: "", hex = doc.getString("hex") ?: "#CCCCCC")
            } ?: emptyList()
            onChange(list)
        }
    }

    fun save(color: ColorItem, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val data = hashMapOf("nombre" to color.nombre, "hex" to color.hex)
        if (color.id.isBlank()) {
            ref.add(data).addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
        } else {
            ref.document(color.id).set(data).addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
        }
    }

    fun delete(id: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        ref.document(id).delete().addOnSuccessListener { onSuccess() }.addOnFailureListener { onError(it) }
    }
}
