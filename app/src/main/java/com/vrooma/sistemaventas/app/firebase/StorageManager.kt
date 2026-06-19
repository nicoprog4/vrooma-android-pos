package com.vrooma.sistemaventas.app.firebase

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

object StorageManager {

    private val storage = FirebaseStorage.getInstance().reference

    fun uploadProductImage(
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val fileName = "productos/${UUID.randomUUID()}.jpg"
        val imageRef = storage.child(fileName)

        imageRef.putFile(imageUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    task.exception?.let { throw it }
                }
                imageRef.downloadUrl
            }
            .addOnSuccessListener { onSuccess(it.toString()) }
            .addOnFailureListener { onError(it) }
    }
}
