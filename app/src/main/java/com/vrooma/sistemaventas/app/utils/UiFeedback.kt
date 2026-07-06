package com.vrooma.sistemaventas.app.utils

import android.view.View
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.vrooma.sistemaventas.app.R

object UiFeedback {

    fun showElegantMessage(anchor: View, message: String) {
        Snackbar.make(anchor, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(ContextCompat.getColor(anchor.context, R.color.rose_primary))
            .setTextColor(ContextCompat.getColor(anchor.context, R.color.text_on_primary))
            .show()
    }

    fun showElegantMessage(anchor: View, message: String, anchorView: View?) {
        val snackbar = Snackbar.make(anchor, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(ContextCompat.getColor(anchor.context, R.color.rose_primary))
            .setTextColor(ContextCompat.getColor(anchor.context, R.color.text_on_primary))

        if (anchorView != null) {
            snackbar.setAnchorView(anchorView)
        }

        snackbar.show()
    }
}
