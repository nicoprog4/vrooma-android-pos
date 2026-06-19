package com.vrooma.sistemaventas.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.vrooma.sistemaventas.app.R
import com.vrooma.sistemaventas.app.databinding.ItemAdminGenericBinding
import com.vrooma.sistemaventas.app.models.WalletTransaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionAdapter : RecyclerView.Adapter<TransactionAdapter.VH>() {

    private var items = listOf<WalletTransaction>()

    class VH(val binding: ItemAdminGenericBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        // Reusing item_admin_generic for simplicity, but I should customize it if I had more time.
        // For now, it has a title and some buttons I can repurpose or hide.
        return VH(ItemAdminGenericBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val tx = items[position]
        val b = holder.binding
        
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val dateStr = sdf.format(Date(tx.createdAt))
        
        b.tvNombre.text = "${tx.description} ($dateStr)"
        
        val sign = if (tx.type == "CREDIT" || tx.type == "REFUND") "+" else "-"
        b.btnEdit.text = "$sign$${"%.2f".format(tx.amount)}"
        b.btnEdit.isEnabled = false
        b.btnDelete.visibility = android.view.View.GONE
        
        val color = if (sign == "+") android.graphics.Color.parseColor("#4CAF50") else android.graphics.Color.parseColor("#E57373")
        b.btnEdit.setTextColor(color)
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<WalletTransaction>) {
        items = newList
        notifyDataSetChanged()
    }
}
